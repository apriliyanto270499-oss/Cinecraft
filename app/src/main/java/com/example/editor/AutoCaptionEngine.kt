package com.example.editor

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.util.AudioExtractResult
import com.example.util.extractAudioForTranscription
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "AutoCaptionEngine"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

enum class CaptionAnimationPreset(
    val id: String,
    val label: String,
    val storageName: String,
    val overlayStyleKey: String,
    val description: String
) {
    KARAOKE_POP(
        id = "karaoke_pop",
        label = "Karaoke Pop",
        storageName = "Karaoke Pop (Neon Highlight)",
        overlayStyleKey = "Karaoke Pop",
        description = "Kata aktif menyala neon bergantian sesuai tempo bicara"
    ),
    BOUNCE_DYNAMIC(
        id = "bounce",
        label = "Bounce Pop",
        storageName = "Bounce Dynamic (Lompatan Kata)",
        overlayStyleKey = "Bounce",
        description = "Setiap kata memantul masuk secara energik untuk Reels & Shorts"
    ),
    TYPEWRITER(
        id = "typewriter",
        label = "Typewriter",
        storageName = "Typewriter Sinematik",
        overlayStyleKey = "Typewriter",
        description = "Mengetik karakter demi karakter dengan kursor sinematik"
    ),
    CYBERPUNK(
        id = "cyberpunk",
        label = "Neon Frame",
        storageName = "Glowing Cyberpunk",
        overlayStyleKey = "Cyberpunk",
        description = "Bingkai gelap futuristik dengan aksen neon cyan tebal"
    ),
    NEWS_TICKER(
        id = "berita",
        label = "Berita TV",
        storageName = "Subtitle Berita TV",
        overlayStyleKey = "Berita",
        description = "Pita kuning kontras tinggi bergaya siaran resmi"
    );

    companion object {
        fun fromStorage(raw: String): CaptionAnimationPreset {
            return entries.firstOrNull {
                it.storageName.equals(raw, ignoreCase = true) ||
                    it.overlayStyleKey.equals(raw, ignoreCase = true)
            } ?: when {
                raw.contains("Bounce", ignoreCase = true) -> BOUNCE_DYNAMIC
                raw.contains("Typewriter", ignoreCase = true) -> TYPEWRITER
                raw.contains("Cyberpunk", ignoreCase = true) -> CYBERPUNK
                raw.contains("Berita", ignoreCase = true) -> NEWS_TICKER
                else -> KARAOKE_POP
            }
        }
    }
}

enum class CaptionLanguageOption(
    val label: String,
    val storageName: String,
    val promptHint: String
) {
    AUTO(
        label = "Otomatis",
        storageName = "Auto-Detect",
        promptHint = "Detect the spoken language automatically and transcribe faithfully in that exact language."
    ),
    INDONESIAN_CASUAL(
        label = "Indonesia Santai",
        storageName = "Bahasa Indonesia (Santai & Gaul)",
        promptHint = "Transcribe in natural conversational Bahasa Indonesia with clean casual punctuation."
    ),
    INDONESIAN_FORMAL(
        label = "Indonesia Baku",
        storageName = "Bahasa Indonesia (Baku Sinematik)",
        promptHint = "Transcribe in clean standard Bahasa Indonesia suitable for cinematic subtitles."
    ),
    ENGLISH(
        label = "English",
        storageName = "English (United States)",
        promptHint = "Transcribe in clear US English with natural punctuation."
    );

    companion object {
        fun fromStorage(raw: String): CaptionLanguageOption {
            return entries.firstOrNull { it.storageName.equals(raw, ignoreCase = true) }
                ?: when {
                    raw.contains("English", ignoreCase = true) -> ENGLISH
                    raw.contains("Baku", ignoreCase = true) || raw.contains("Formal", ignoreCase = true) -> INDONESIAN_FORMAL
                    raw.contains("Santai", ignoreCase = true) || raw.contains("Gaul", ignoreCase = true) -> INDONESIAN_CASUAL
                    else -> AUTO
                }
        }
    }
}

data class TranscriptSegment(
    val id: String = UUID.randomUUID().toString().take(8),
    val text: String,
    val startMs: Long,
    val endMs: Long
)

sealed interface AutoCaptionUiState {
    data object Idle : AutoCaptionUiState
    data object ExtractingAudio : AutoCaptionUiState
    data class Transcribing(val detail: String) : AutoCaptionUiState
    data class Review(
        val segments: List<TranscriptSegment>,
        val notice: String? = null
    ) : AutoCaptionUiState
    data class Error(val message: String) : AutoCaptionUiState
}

fun List<TranscriptSegment>.toTextOverlays(
    stylePreset: CaptionAnimationPreset,
    totalTimelineMs: Long,
    posYFraction: Float = 0.28f
): List<TextOverlayItem> {
    val maxMs = totalTimelineMs.coerceAtLeast(1000L)
    return mapIndexedNotNull { index, seg ->
        val cleanText = seg.text.trim()
        if (cleanText.isEmpty()) return@mapIndexedNotNull null
        val start = seg.startMs.coerceIn(0L, (maxMs - 400L).coerceAtLeast(0L))
        val end = seg.endMs.coerceIn(start + 400L, maxMs.coerceAtLeast(start + 400L))
        TextOverlayItem(
            id = "cap_${index}_${UUID.randomUUID().toString().take(5)}",
            text = cleanText,
            startMs = start,
            endMs = end,
            posXFraction = 0f,
            posYFraction = posYFraction.coerceIn(-0.42f, 0.42f),
            style = stylePreset.overlayStyleKey
        )
    }
}

class AutoCaptionViewModel : ViewModel() {

    private val captionSchema = Schema.obj(
        properties = mapOf(
            "detectedLanguage" to Schema.string(
                description = "Detected spoken language name, or 'none' if no speech."
            ),
            "segments" to Schema.array(
                description = "Ordered speech caption segments with millisecond timestamps. Empty array if no audible speech.",
                items = Schema.obj(
                    properties = mapOf(
                        "text" to Schema.string(description = "Short readable caption phrase (3 to 8 words)."),
                        "startMs" to Schema.integer(description = "Segment start time in milliseconds from start of audio."),
                        "endMs" to Schema.integer(description = "Segment end time in milliseconds from start of audio.")
                    )
                )
            )
        ),
        optionalProperties = listOf("detectedLanguage")
    )

    private fun createCaptionModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = captionSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400.
        createCaptionModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createCaptionModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<AutoCaptionUiState>(AutoCaptionUiState.Idle)
    val uiState: StateFlow<AutoCaptionUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null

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
            Log.w(TAG, "Primary caption model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary caption model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun transcribeMediaTrack(
        context: Context,
        mediaUriString: String,
        isStandaloneAudio: Boolean,
        languageOption: CaptionLanguageOption,
        timelineDurationMs: Long
    ) {
        activeJob?.cancel()
        val appContext = context.applicationContext
        activeJob = viewModelScope.launch {
            _uiState.value = AutoCaptionUiState.ExtractingAudio

            val extracted = extractAudioForTranscription(
                context = appContext,
                mediaUriString = mediaUriString,
                isStandaloneAudio = isStandaloneAudio
            )

            val audioData = when (extracted) {
                is AudioExtractResult.Success -> extracted
                is AudioExtractResult.NoAudioTrack -> {
                    _uiState.value = AutoCaptionUiState.Error(extracted.message)
                    return@launch
                }
                is AudioExtractResult.Error -> {
                    _uiState.value = AutoCaptionUiState.Error(extracted.message)
                    return@launch
                }
            }

            _uiState.value = AutoCaptionUiState.Transcribing("Mentranskripsi ucapan dari track audio...")

            try {
                val boundedDurationMs = audioData.durationMs.coerceAtLeast(1000L)
                val prompt = content {
                    inlineData(audioData.audioBytes, audioData.mimeType)
                    text(
                        """
                        Transcribe all audible spoken dialogue from this audio track into short, synchronized video subtitle captions.
                        ${languageOption.promptHint}
                        Total audio duration: ${boundedDurationMs}ms.
                        Rules:
                        - Keep each segment concise (3 to 8 words) so it reads smoothly on mobile screens.
                        - Provide accurate non-overlapping millisecond startMs and endMs timestamps within 0..$boundedDurationMs.
                        - Ensure endMs > startMs by at least 400ms.
                        - Do NOT invent dialogue for music, silence, or noise. If there is no clear speech, return an empty segments array.
                        """.trimIndent()
                    )
                }

                val jsonText = runWithFallback { model ->
                    val buffer = StringBuilder()
                    var chunkCount = 0
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            chunkCount += 1
                            if (chunkCount == 1 || chunkCount % 3 == 0) {
                                _uiState.value = AutoCaptionUiState.Transcribing(
                                    "Menyusun segmen caption bernilai waktu..."
                                )
                            }
                        }
                    }
                    buffer.toString()
                }

                if (jsonText.isBlank()) {
                    _uiState.value = AutoCaptionUiState.Error("Model AI mengembalikan respons kosong.")
                    return@launch
                }

                val root = JSONObject(jsonText)
                val detectedLang = root.optString("detectedLanguage", "").trim()
                val arr = root.optJSONArray("segments")
                val parsedSegments = buildList {
                    if (arr != null) {
                        var lastEndMs = 0L
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val rawText = obj.optString("text", "").trim()
                            if (rawText.isEmpty()) continue
                            val targetMaxMs = maxOf(boundedDurationMs, timelineDurationMs.coerceAtLeast(1000L))
                            val startMs = obj.optLong("startMs", lastEndMs)
                                .coerceIn(0L, (targetMaxMs - 400L).coerceAtLeast(0L))
                            val endMs = obj.optLong("endMs", startMs + 2000L)
                                .coerceIn(startMs + 400L, targetMaxMs)
                            lastEndMs = endMs
                            add(
                                TranscriptSegment(
                                    text = rawText,
                                    startMs = startMs,
                                    endMs = endMs
                                )
                            )
                        }
                    }
                }

                if (parsedSegments.isEmpty()) {
                    _uiState.value = AutoCaptionUiState.Error(
                        "Tidak ada ucapan yang terdeteksi pada audio video ini. Pastikan suara berbicara terdengar jelas atau gunakan video/track audio lain."
                    )
                    return@launch
                }

                val notices = buildList {
                    if (detectedLang.isNotBlank() && !detectedLang.equals("none", ignoreCase = true)) {
                        add("Bahasa: $detectedLang")
                    }
                    if (audioData.wasTruncated) {
                        add("Dibatasi 5 menit pertama agar sesuai batas audio inline")
                    }
                }

                _uiState.value = AutoCaptionUiState.Review(
                    segments = parsedSegments,
                    notice = notices.takeIf { it.isNotEmpty() }?.joinToString(" · ")
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Auto-caption transcription timed out", e)
                _uiState.value = AutoCaptionUiState.Error(
                    "Proses transkripsi melewati batas waktu. Coba lagi dengan koneksi lebih stabil atau klip lebih singkat."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Auto-caption transcription failed", e)
                _uiState.value = AutoCaptionUiState.Error(
                    e.localizedMessage ?: "Transkripsi suara gagal diproses."
                )
            }
        }
    }

    fun updateSegmentText(segmentId: String, newText: String) {
        val current = _uiState.value as? AutoCaptionUiState.Review ?: return
        _uiState.value = current.copy(
            segments = current.segments.map { if (it.id == segmentId) it.copy(text = newText) else it }
        )
    }

    fun removeSegment(segmentId: String) {
        val current = _uiState.value as? AutoCaptionUiState.Review ?: return
        val remaining = current.segments.filterNot { it.id == segmentId }
        _uiState.value = if (remaining.isEmpty()) {
            AutoCaptionUiState.Idle
        } else {
            current.copy(segments = remaining)
        }
    }

    fun reset() {
        activeJob?.cancel()
        _uiState.value = AutoCaptionUiState.Idle
    }
}
