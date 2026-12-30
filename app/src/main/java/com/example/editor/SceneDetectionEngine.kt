package com.example.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Rect
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID
import kotlin.math.abs
import kotlin.math.min

private const val TAG = "SceneDetectionEngine"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_AI_CANDIDATES = 10

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

enum class SceneSensitivity(
    val label: String,
    val deltaThreshold: Float,
    val minSpacingMs: Long,
    val hint: String
) {
    HIGH(
        label = "Tinggi",
        deltaThreshold = 0.20f,
        minSpacingMs = 750L,
        hint = "Tangkap potongan cepat & ganti sudut kamera"
    ),
    MEDIUM(
        label = "Sedang",
        deltaThreshold = 0.30f,
        minSpacingMs = 1100L,
        hint = "Seimbang untuk vlog, reel & video umum"
    ),
    LOW(
        label = "Rendah",
        deltaThreshold = 0.42f,
        minSpacingMs = 1600L,
        hint = "Hanya perpindahan adegan atau lokasi besar"
    )
}

data class DetectedSceneCut(
    val id: String = UUID.randomUUID().toString().take(8),
    val sourceTimeMs: Long,
    val beforeFrame: Bitmap? = null,
    val afterFrame: Bitmap? = null,
    val visualDeltaScore: Float,
    val cutType: String = "Scene Cut",
    val label: String = "Adegan Baru",
    val confidence: Int = 80,
    val isSelected: Boolean = true,
    val aiVerified: Boolean = false
)

sealed interface SceneDetectionUiState {
    data object Idle : SceneDetectionUiState
    data class ScanningFrames(val progress: Float, val message: String) : SceneDetectionUiState
    data class AnalyzingWithAi(val candidateCount: Int) : SceneDetectionUiState
    data class Results(
        val targetClipId: String,
        val targetClipLabel: String,
        val targetClipStartOnTimelineMs: Long,
        val targetClipSourceStartMs: Long,
        val targetClipSpeed: Float,
        val cuts: List<DetectedSceneCut>,
        val aiSummary: String? = null
    ) : SceneDetectionUiState
    data class Error(val message: String) : SceneDetectionUiState
}

private data class SampledFrame(
    val sourceTimeMs: Long,
    val smallBitmap: Bitmap
)

class SceneDetectionViewModel : ViewModel() {

    private val sceneSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(
                description = "Brief 1-sentence summary of the detected shot transitions."
            ),
            "cuts" to Schema.array(
                description = "Verification entry for each candidate boundary row shown in the contact sheet image.",
                items = Schema.obj(
                    properties = mapOf(
                        "index" to Schema.integer(description = "1-based row number matching the label '#1', '#2', etc."),
                        "isRealCut" to Schema.boolean(description = "True if the AFTER frame is a distinct new shot, angle, or scene boundary."),
                        "cutType" to Schema.string(description = "Short label: 'Hard Cut', 'Angle Change', 'Scene Change', 'Dissolve', or 'Motion Only'."),
                        "shotLabel" to Schema.string(description = "Concise 2-3 word label describing the new shot after the cut."),
                        "confidence" to Schema.integer(description = "Confidence score 0-100.")
                    )
                )
            )
        ),
        optionalProperties = listOf("summary")
    )

    private fun createSceneModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = sceneSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400.
        createSceneModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createSceneModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<SceneDetectionUiState>(SceneDetectionUiState.Idle)
    val uiState: StateFlow<SceneDetectionUiState> = _uiState.asStateFlow()

    private var scanJob: Job? = null

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary scene model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary scene model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun analyzeClipScenes(
        context: Context,
        clip: TimelineClip,
        clipStartOnTimelineMs: Long,
        sensitivity: SceneSensitivity
    ) {
        if (clip.sourceUri.isBlank()) {
            _uiState.value = SceneDetectionUiState.Error(
                "Klip ini belum memiliki video. Impor video terlebih dahulu."
            )
            return
        }

        val clipDurationMs = clip.sourceDurationMs
        if (clipDurationMs < 1500L) {
            _uiState.value = SceneDetectionUiState.Error(
                "Durasi klip terlalu pendek untuk dideteksi batas adegannya (minimal 1.5 detik)."
            )
            return
        }

        scanJob?.cancel()
        val appContext = context.applicationContext
        scanJob = viewModelScope.launch {
            try {
                _uiState.value = SceneDetectionUiState.ScanningFrames(
                    progress = 0.08f,
                    message = "Membaca frame video dari klip..."
                )

                val candidates = extractCandidateCuts(
                    context = appContext,
                    clip = clip,
                    sensitivity = sensitivity,
                    onProgress = { p, msg ->
                        _uiState.value = SceneDetectionUiState.ScanningFrames(p, msg)
                    }
                )

                if (candidates.isEmpty()) {
                    _uiState.value = SceneDetectionUiState.Error(
                        "Tidak ditemukan kandidat perpindahan adegan. Coba turunkan ambang ke sensitivitas \"Tinggi\"."
                    )
                    return@launch
                }

                _uiState.value = SceneDetectionUiState.AnalyzingWithAi(candidates.size)

                val contactSheet = withContext(Dispatchers.Default) {
                    buildComparisonContactSheet(candidates)
                }

                val candidateDescriptions = candidates.mapIndexed { idx, cut ->
                    "#${idx + 1}: t=${formatTimecode(cut.sourceTimeMs)}, visualDelta=${(cut.visualDeltaScore * 100).toInt()}%"
                }.joinToString("\n")

                val prompt = content {
                    image(contactSheet)
                    text(
                        """
                        You are a professional film editor inspecting candidate shot boundaries inside a single video clip.
                        Each numbered horizontal row in the attached image shows TWO frames:
                        LEFT = frame just BEFORE the candidate cut, RIGHT = frame just AFTER the candidate cut.

                        Candidates:
                        $candidateDescriptions

                        For EVERY numbered row (#1 to #${candidates.size}):
                        - Decide isRealCut = true ONLY if LEFT and RIGHT represent a genuine new shot, camera angle change, or scene/location change.
                        - Mark isRealCut = false if it is merely camera shake, motion blur, blinking, or gradual lighting change in the same continuous shot.
                        - Assign cutType ('Hard Cut', 'Angle Change', 'Scene Change', 'Dissolve', or 'Motion Only').
                        - Assign a concise 2-3 word shotLabel describing what is visible in the RIGHT frame (in Bahasa Indonesia or simple visual words).
                        - Provide confidence (0-100).
                        """.trimIndent()
                    )
                }

                val jsonString = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        buffer.append(chunk.text.orEmpty())
                    }
                    buffer.toString()
                }

                contactSheet.recycle()

                if (jsonString.isBlank()) {
                    _uiState.value = SceneDetectionUiState.Error(
                        "AI mengembalikan respons kosong saat memeriksa adegan."
                    )
                    return@launch
                }

                val root = JSONObject(jsonString)
                val summary = root.optString("summary", "").takeIf { it.isNotBlank() }
                val cutsArray = root.optJSONArray("cuts")

                val verifiedByIndex = mutableMapOf<Int, JSONObject>()
                if (cutsArray != null) {
                    for (i in 0 until cutsArray.length()) {
                        val obj = cutsArray.optJSONObject(i) ?: continue
                        val idx = obj.optInt("index", -1)
                        if (idx in 1..candidates.size) {
                            verifiedByIndex[idx] = obj
                        }
                    }
                }

                val enriched = candidates.mapIndexed { i, cut ->
                    val aiObj = verifiedByIndex[i + 1]
                    if (aiObj != null) {
                        val isReal = aiObj.optBoolean("isRealCut", cut.visualDeltaScore >= sensitivity.deltaThreshold)
                        val cutType = aiObj.optString("cutType", "Scene Change").ifBlank { "Scene Change" }
                        val shotLabel = aiObj.optString("shotLabel", "Adegan ${i + 2}").ifBlank { "Adegan ${i + 2}" }
                        val confidence = aiObj.optInt("confidence", 80).coerceIn(0, 100)
                        cut.copy(
                            isSelected = isReal,
                            cutType = cutType,
                            label = shotLabel,
                            confidence = confidence,
                            aiVerified = true
                        )
                    } else {
                        cut.copy(
                            label = "Adegan ${i + 2}",
                            aiVerified = false
                        )
                    }
                }

                _uiState.value = SceneDetectionUiState.Results(
                    targetClipId = clip.id,
                    targetClipLabel = clip.label,
                    targetClipStartOnTimelineMs = clipStartOnTimelineMs,
                    targetClipSourceStartMs = clip.sourceStartMs,
                    targetClipSpeed = clip.speed,
                    cuts = enriched,
                    aiSummary = summary
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Scene detection timed out", e)
                _uiState.value = SceneDetectionUiState.Error(
                    "Analisis adegan AI melewati batas waktu. Coba lagi."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Scene detection failed", e)
                _uiState.value = SceneDetectionUiState.Error(
                    e.localizedMessage ?: "Deteksi adegan gagal dijalankan."
                )
            }
        }
    }

    fun toggleCutSelection(cutId: String) {
        val current = _uiState.value as? SceneDetectionUiState.Results ?: return
        _uiState.value = current.copy(
            cuts = current.cuts.map { if (it.id == cutId) it.copy(isSelected = !it.isSelected) else it }
        )
    }

    fun selectOnlyAiVerified() {
        val current = _uiState.value as? SceneDetectionUiState.Results ?: return
        _uiState.value = current.copy(
            cuts = current.cuts.map { it.copy(isSelected = !it.cutType.contains("Motion", ignoreCase = true)) }
        )
    }

    fun selectAllCuts() {
        val current = _uiState.value as? SceneDetectionUiState.Results ?: return
        _uiState.value = current.copy(cuts = current.cuts.map { it.copy(isSelected = true) })
    }

    fun reset() {
        scanJob?.cancel()
        _uiState.value = SceneDetectionUiState.Idle
    }

    private suspend fun extractCandidateCuts(
        context: Context,
        clip: TimelineClip,
        sensitivity: SceneSensitivity,
        onProgress: (Float, String) -> Unit
    ): List<DetectedSceneCut> = withContext(Dispatchers.IO) {
        val uri = Uri.parse(clip.sourceUri)
        val retriever = MediaMetadataRetriever()
        val sampled = mutableListOf<SampledFrame>()

        try {
            retriever.setDataSource(context, uri)
            val spanMs = clip.sourceDurationMs.coerceAtLeast(1500L)
            val sampleCount = (spanMs / 500L).toInt().coerceIn(10, 32)
            val stepMs = spanMs.toDouble() / sampleCount.toDouble()

            for (i in 0..sampleCount) {
                currentCoroutineContext().ensureActive()
                val tMs = (clip.sourceStartMs + (i * stepMs)).toLong()
                    .coerceIn(clip.sourceStartMs, clip.sourceEndMs - 50L)
                val frame = retrieveScaledBitmap(retriever, tMs * 1000L, 128, 72)
                if (frame != null) {
                    sampled.add(SampledFrame(tMs, frame))
                }
                val progress = 0.08f + (i.toFloat() / sampleCount.coerceAtLeast(1)) * 0.62f
                onProgress(progress, "Memindai frame ${i + 1}/${sampleCount + 1}...")
            }

            if (sampled.size < 2) return@withContext emptyList()

            // Compute visual difference scores between consecutive frames.
            val scoredIndices = mutableListOf<Pair<Int, Float>>()
            for (i in 1 until sampled.size) {
                val delta = computeVisualDeltaScore(sampled[i - 1].smallBitmap, sampled[i].smallBitmap)
                scoredIndices.add(i to delta)
            }

            // Pick local peaks above threshold with minimum spacing.
            val picked = mutableListOf<Pair<Int, Float>>()
            val candidatesByScore = scoredIndices
                .filter { it.second >= sensitivity.deltaThreshold }
                .sortedByDescending { it.second }

            for ((idx, score) in candidatesByScore) {
                val tMs = sampled[idx].sourceTimeMs
                val tooCloseToEdge = (tMs - clip.sourceStartMs < 550L) || (clip.sourceEndMs - tMs < 550L)
                if (tooCloseToEdge) continue
                val tooCloseToExisting = picked.any { abs(sampled[it.first].sourceTimeMs - tMs) < sensitivity.minSpacingMs }
                if (!tooCloseToExisting) {
                    picked.add(idx to score)
                }
                if (picked.size >= MAX_AI_CANDIDATES) break
            }

            // If no strong spikes exceeded the threshold, surface top 3 transitions so Gemini can still catch subtle dissolves.
            val finalPairs = if (picked.isNotEmpty()) {
                picked.sortedBy { it.first }
            } else {
                scoredIndices
                    .filter { (idx, _) ->
                        val tMs = sampled[idx].sourceTimeMs
                        (tMs - clip.sourceStartMs >= 600L) && (clip.sourceEndMs - tMs >= 600L)
                    }
                    .sortedByDescending { it.second }
                    .take(3)
                    .sortedBy { it.first }
            }

            onProgress(0.82f, "Menyiapkan pratinjau ${finalPairs.size} batas adegan...")

            finalPairs.mapIndexed { idx, (sampleIdx, score) ->
                val beforeSample = sampled[sampleIdx - 1]
                val afterSample = sampled[sampleIdx]
                // Pull slightly larger crisp thumbnails for UI & AI contact sheet.
                val beforeThumb = retrieveScaledBitmap(retriever, beforeSample.sourceTimeMs * 1000L, 240, 135)
                    ?: beforeSample.smallBitmap.copy(Bitmap.Config.ARGB_8888, false)
                val afterThumb = retrieveScaledBitmap(retriever, afterSample.sourceTimeMs * 1000L, 240, 135)
                    ?: afterSample.smallBitmap.copy(Bitmap.Config.ARGB_8888, false)
                val midpointMs = ((beforeSample.sourceTimeMs + afterSample.sourceTimeMs) / 2L)
                    .coerceIn(clip.sourceStartMs + 500L, (clip.sourceEndMs - 500L).coerceAtLeast(clip.sourceStartMs + 500L))
                DetectedSceneCut(
                    sourceTimeMs = midpointMs,
                    beforeFrame = beforeThumb,
                    afterFrame = afterThumb,
                    visualDeltaScore = score,
                    cutType = if (score >= 0.45f) "Hard Cut" else "Scene Change",
                    label = "Adegan ${idx + 2}",
                    confidence = (score * 160f).toInt().coerceIn(50, 96),
                    isSelected = score >= sensitivity.deltaThreshold
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Frame sampling failed", e)
            emptyList()
        } finally {
            sampled.forEach { runCatching { it.smallBitmap.recycle() } }
            runCatching { retriever.release() }
        }
    }

    private fun retrieveScaledBitmap(
        retriever: MediaMetadataRetriever,
        timeUs: Long,
        targetW: Int,
        targetH: Int
    ): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                retriever.getScaledFrameAtTime(
                    timeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    targetW,
                    targetH
                )
            } else {
                retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { raw ->
                    val scaled = Bitmap.createScaledBitmap(raw, targetW, targetH, true)
                    if (scaled !== raw) raw.recycle()
                    scaled
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Combines normalized mean-absolute pixel difference with luminance/color histogram distance
     * so hard cuts and angle shifts score cleanly while slight camera shake stays low.
     */
    private fun computeVisualDeltaScore(a: Bitmap, b: Bitmap): Float {
        val w = min(a.width, b.width).coerceAtMost(64)
        val h = min(a.height, b.height).coerceAtMost(36)
        if (w <= 0 || h <= 0) return 0f

        val histBins = 16
        val histA = FloatArray(histBins * 3)
        val histB = FloatArray(histBins * 3)
        var diffSum = 0L
        val stepX = (min(a.width, b.width).toFloat() / w).coerceAtLeast(1f)
        val stepY = (min(a.height, b.height).toFloat() / h).coerceAtLeast(1f)
        var count = 0

        for (y in 0 until h) {
            val py = (y * stepY).toInt().coerceIn(0, min(a.height, b.height) - 1)
            for (x in 0 until w) {
                val px = (x * stepX).toInt().coerceIn(0, min(a.width, b.width) - 1)
                val c1 = a.getPixel(px, py)
                val c2 = b.getPixel(px, py)

                val r1 = (c1 shr 16) and 0xFF
                val g1 = (c1 shr 8) and 0xFF
                val b1 = c1 and 0xFF
                val r2 = (c2 shr 16) and 0xFF
                val g2 = (c2 shr 8) and 0xFF
                val b2 = c2 and 0xFF

                diffSum += abs(r1 - r2) + abs(g1 - g2) + abs(b1 - b2)
                histA[(r1 * histBins) / 256] += 1f
                histA[histBins + (g1 * histBins) / 256] += 1f
                histA[histBins * 2 + (b1 * histBins) / 256] += 1f
                histB[(r2 * histBins) / 256] += 1f
                histB[histBins + (g2 * histBins) / 256] += 1f
                histB[histBins * 2 + (b2 * histBins) / 256] += 1f
                count++
            }
        }

        if (count == 0) return 0f
        val pixelDelta = diffSum.toFloat() / (count * 3f * 255f)
        var histDiff = 0f
        val norm = (count * 3f)
        for (i in histA.indices) {
            histDiff += abs(histA[i] - histB[i]) / norm
        }
        val histScore = (histDiff * 0.5f).coerceIn(0f, 1f)
        return (pixelDelta * 0.55f + histScore * 0.45f).coerceIn(0f, 1f)
    }

    private fun buildComparisonContactSheet(candidates: List<DetectedSceneCut>): Bitmap {
        val cellW = 240
        val cellH = 135
        val gap = 8
        val labelStripW = 64
        val totalW = labelStripW + cellW * 2 + gap * 3
        val totalH = candidates.size * (cellH + gap) + gap

        val sheet = Bitmap.createBitmap(totalW, totalH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        canvas.drawColor(AndroidColor.rgb(16, 18, 26))

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(0, 229, 255)
            textSize = 24f
            isFakeBoldText = true
        }
        val dividerPaint = Paint().apply {
            color = AndroidColor.rgb(255, 255, 255)
            strokeWidth = 3f
        }

        candidates.forEachIndexed { idx, cut ->
            val top = gap + idx * (cellH + gap)
            canvas.drawText("#${idx + 1}", 14f, top + cellH / 2f + 8f, textPaint)

            val leftRect = Rect(labelStripW, top, labelStripW + cellW, top + cellH)
            val rightStart = labelStripW + cellW + gap
            val rightRect = Rect(rightStart, top, rightStart + cellW, top + cellH)

            cut.beforeFrame?.let { bmp ->
                canvas.drawBitmap(bmp, null, leftRect, null)
            }
            cut.afterFrame?.let { bmp ->
                canvas.drawBitmap(bmp, null, rightRect, null)
            }
            val lineX = (labelStripW + cellW + gap / 2f)
            canvas.drawLine(lineX, top.toFloat(), lineX, (top + cellH).toFloat(), dividerPaint)
        }

        return sheet
    }
}
