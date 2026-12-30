package com.example.editor

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.util.FirebaseAiErrorHelper
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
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
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.UUID

private const val TAG = "VoiceoverStudioEngine"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

enum class VoiceoverTone(
    val id: String,
    val title: String,
    val subtitle: String,
    val promptInstruction: String,
    val recommendedStyle: String
) {
    CINEMATIC_POETIC(
        id = "cinematic",
        title = "Sinematik & Puitis",
        subtitle = "Narasi mendalam, reflektif, dan berwibawa",
        promptInstruction = "Gaya sinematik teatrikal bioskop, puitis, mendalam, ritme pelan dan emosional.",
        recommendedStyle = "Typewriter"
    ),
    VLOG_CASUAL(
        id = "vlog",
        title = "Vlog Santai & Energik",
        subtitle = "Bahasa akrab, dinamis, dan ramah penonton",
        promptInstruction = "Gaya vlogger YouTube/TikTok kasual, ramah, antusias, tidak kaku, bahasa Indonesia gaul/sehari-hari yang sopan.",
        recommendedStyle = "Bounce"
    ),
    COMMERCIAL_PROMO(
        id = "commercial",
        title = "Iklan & Penjualan",
        subtitle = "Meyakinkan, kuat, dan memikat perhatian cepat",
        promptInstruction = "Gaya promosi iklan komersial, berenergi tinggi, fokus pada keunggulan, ajakan bertindak (call to action) kuat.",
        recommendedStyle = "Karaoke Pop"
    ),
    DOCUMENTARY_INFO(
        id = "documentary",
        title = "Dokumenter Edukasi",
        subtitle = "Faktual, objektif, jernih, dan informatif",
        promptInstruction = "Gaya narator dokumenter National Geographic / BBC, tenang, informatif, artikulasi jelas, bahasa baku elegan.",
        recommendedStyle = "Berita"
    ),
    MYSTERY_SUSPENSE(
        id = "mystery",
        title = "Misteri & Suspense",
        subtitle = "Menegangkan, penuh intrik, dan atmosfer gelap",
        promptInstruction = "Gaya cerita misteri / thriller mencekam, penuh jeda dramatis, bisikan halus dan atmosferik.",
        recommendedStyle = "Cyberpunk"
    )
}

data class VoiceoverCue(
    val id: String = UUID.randomUUID().toString(),
    val startMs: Long,
    val endMs: Long,
    val text: String,
    val emotion: String = "Normal"
)

sealed interface VoiceoverUiState {
    data object Idle : VoiceoverUiState
    data class Generating(val progressMessage: String) : VoiceoverUiState
    data class Success(
        val tone: VoiceoverTone,
        val fullScript: String,
        val cues: List<VoiceoverCue>
    ) : VoiceoverUiState
    data class Error(val message: String) : VoiceoverUiState
}

class VoiceoverViewModel : ViewModel(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private val _uiState = MutableStateFlow<VoiceoverUiState>(VoiceoverUiState.Idle)
    val uiState: StateFlow<VoiceoverUiState> = _uiState.asStateFlow()

    private val _isTtsPlaying = MutableStateFlow(false)
    val isTtsPlaying: StateFlow<Boolean> = _isTtsPlaying.asStateFlow()

    private var activeJob: Job? = null

    fun initializeTts(context: Context) {
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsReady = true
            val idLocale = Locale("id", "ID")
            val result = tts?.setLanguage(idLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.language = Locale.US
            }
        } else {
            isTtsReady = false
        }
    }

    private val voiceoverSchema = Schema.obj(
        properties = mapOf(
            "fullScript" to Schema.string(description = "Naskah narasi lengkap yang utuh dan mengalir"),
            "cues" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "startSec" to Schema.double(description = "Waktu mulai cue dalam detik"),
                        "endSec" to Schema.double(description = "Waktu selesai cue dalam detik"),
                        "text" to Schema.string(description = "Teks narasi untuk potongan segmen waktu ini"),
                        "emotion" to Schema.string(description = "Nuansa emosi atau intonasi (misal: Tenang, Bersemangat, Dramatis)")
                    ),
                    optionalProperties = listOf("emotion")
                ),
                description = "Daftar segmen narasi berurutan yang mencakup durasi video"
            )
        )
    )

    private fun buildModelConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = voiceoverSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildModelConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildModelConfig(ThinkingLevel.MINIMAL)
        )
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms, falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!FirebaseAiErrorHelper.isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model transient failure, falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun generateVoiceover(
        projectTitle: String,
        totalTimelineMs: Long,
        clipCount: Int,
        tone: VoiceoverTone,
        userTopicDescription: String
    ) {
        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            _uiState.value = VoiceoverUiState.Generating("Menyusun naskah suara dengan AI...")
            stopTts()

            val durationSec = (totalTimelineMs / 1000L).coerceAtLeast(3L)
            val segmentTargetCount = (durationSec / 4L).coerceIn(2L, 10L)

            val prompt = buildString {
                appendLine("Tugas Anda adalah membuat naskah voiceover / narasi suara berbahasa Indonesia untuk video pendek berdurasi ${durationSec} detik.")
                appendLine("Judul Proyek: $projectTitle")
                appendLine("Jumlah Klip Video: $clipCount klip")
                appendLine("Gaya Nada Suara: ${tone.title} - ${tone.promptInstruction}")
                if (userTopicDescription.isNotBlank()) {
                    appendLine("Konteks / Topik Video yang diminta pengguna: $userTopicDescription")
                } else {
                    appendLine("Konteks: Buat naskah sinematik yang sesuai dengan judul dan durasi.")
                }
                appendLine()
                appendLine("Ketentuan Penting:")
                appendLine("1. Naskah harus pas dibacakan dalam rentang 0 hingga ${durationSec} detik (jangan melebihi total waktu).")
                appendLine("2. Bagi naskah menjadi sekitar $segmentTargetCount segmen cue berurutan dengan waktu startSec dan endSec yang masuk akal.")
                appendLine("3. Pastikan teks narasi terdengar alami, memikat, dan berkualitas siaran profesional.")
                appendLine("4. Output wajib berupa format JSON sesuai skema.")
            }

            try {
                val jsonResponse = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val t = chunk.text
                        if (!t.isNullOrEmpty()) {
                            buffer.append(t)
                        }
                    }
                    buffer.toString()
                }

                if (jsonResponse.isBlank()) {
                    _uiState.value = VoiceoverUiState.Error("Model AI tidak mengembalikan naskah. Silakan coba lagi.")
                    return@launch
                }

                val parsed = parseVoiceoverJson(jsonResponse, durationSec * 1000L)
                if (parsed.second.isEmpty() && parsed.first.isBlank()) {
                    _uiState.value = VoiceoverUiState.Error("Format naskah tidak terbaca. Silakan coba kembali.")
                } else {
                    _uiState.value = VoiceoverUiState.Success(
                        tone = tone,
                        fullScript = parsed.first,
                        cues = parsed.second
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Voiceover generation timed out", e)
                _uiState.value = VoiceoverUiState.Error("Waktu pembuatan naskah habis. Silakan periksa koneksi dan coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Voiceover generation failed", e)
                val friendly = FirebaseAiErrorHelper.formatErrorMessage(e, "Gagal menyusun naskah voiceover.")
                _uiState.value = VoiceoverUiState.Error(friendly)
            }
        }
    }

    private fun parseVoiceoverJson(rawJson: String, maxTimelineMs: Long): Pair<String, List<VoiceoverCue>> {
        return try {
            val root = JSONObject(rawJson)
            val fullScript = root.optString("fullScript", "").trim()
            val cuesArray = root.optJSONArray("cues") ?: JSONArray()
            val list = mutableListOf<VoiceoverCue>()

            for (i in 0 until cuesArray.length()) {
                val obj = cuesArray.getJSONObject(i)
                val startSec = obj.optDouble("startSec", 0.0)
                val endSec = obj.optDouble("endSec", startSec + 3.0)
                val text = obj.optString("text", "").trim()
                val emotion = obj.optString("emotion", "Normal")

                if (text.isNotBlank()) {
                    val sMs = (startSec * 1000.0).toLong().coerceIn(0L, maxTimelineMs)
                    val eMs = (endSec * 1000.0).toLong().coerceIn(sMs + 500L, maxTimelineMs)
                    list.add(
                        VoiceoverCue(
                            startMs = sMs,
                            endMs = eMs,
                            text = text,
                            emotion = emotion
                        )
                    )
                }
            }

            Pair(fullScript, list)
        } catch (_: Exception) {
            Pair("", emptyList())
        }
    }

    fun playTts(text: String, speedRate: Float = 1.0f, pitch: Float = 1.0f) {
        if (!isTtsReady || tts == null) return
        try {
            tts?.setSpeechRate(speedRate.coerceIn(0.6f, 1.6f))
            tts?.setPitch(pitch.coerceIn(0.6f, 1.6f))
            _isTtsPlaying.value = true
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "voiceover_tts_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Log.e(TAG, "TTS playback error", e)
            _isTtsPlaying.value = false
        }
    }

    fun stopTts() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _isTtsPlaying.value = false
    }

    fun reset() {
        stopTts()
        activeJob?.cancel()
        _uiState.value = VoiceoverUiState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        stopTts()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}
