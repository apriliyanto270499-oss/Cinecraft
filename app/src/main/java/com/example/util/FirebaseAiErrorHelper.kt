package com.example.util

import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.ServerException
import org.json.JSONException
import java.io.IOException
import java.net.UnknownHostException

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

object FirebaseAiErrorHelper {

    /**
     * Returns true only for transient availability errors (timeouts, 429 quota, 503/504 overload)
     * where automatic failover to gemini-3.5-flash-lite is safe and expected.
     * Never fails over on HTTP 400 invalid request or HTTP 403 App Check attestation failures.
     */
    fun isTransientAiFailure(e: Exception): Boolean {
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

    /**
     * Formats authentic Firebase AI Logic exceptions into clear, actionable Bahasa Indonesia
     * messages while preserving the real underlying diagnostic detail.
     */
    fun formatErrorMessage(e: Exception, fallbackMessage: String): String {
        val raw = e.message.orEmpty().trim()
        val lower = raw.lowercase()
        return when {
            e is ResponseStoppedException ->
                "Respons AI terhenti sebelum selesai (batas token tercapai). Coba persingkat klip atau permintaan Anda."

            e is JSONException ->
                "Format respons AI tidak lengkap untuk diproses. Silakan coba ulangi permintaan."

            "app check" in lower || Regex("\\b403\\b").containsMatchIn(lower) -> {
                val detail = raw.take(180).ifBlank { "HTTP 403" }
                "Verifikasi Firebase App Check ditolak ($detail). Pastikan layanan Firebase AI Logic aktif dan aplikasi dijalankan dari build yang terdaftar."
            }

            e is QuotaExceededException || Regex("\\b429\\b").containsMatchIn(lower) || "quota" in lower || "resource_exhausted" in lower ->
                "Batas kuota atau permintaan AI sedang penuh. Tunggu beberapa saat lalu coba lagi."

            e is RequestTimeoutException || "deadline exceeded" in lower ->
                "Permintaan ke server AI melewati batas waktu. Periksa koneksi internet dan coba lagi."

            Regex("\\b400\\b").containsMatchIn(lower) -> {
                val detail = raw.take(180).ifBlank { "HTTP 400" }
                "Permintaan AI ditolak karena parameter atau format media tidak valid ($detail)."
            }

            Regex("\\b(?:503|504)\\b").containsMatchIn(lower) || "unavailable" in lower || "overloaded" in lower ->
                "Server AI sedang sibuk sementara. Silakan coba beberapa saat lagi."

            e is UnknownHostException || (e is IOException && ("unable to resolve" in lower || "network" in lower || "failed to connect" in lower)) ->
                "Tidak dapat terhubung ke server AI. Periksa koneksi internet Anda lalu coba lagi."

            raw.isNotBlank() -> raw
            else -> e.localizedMessage?.takeIf { it.isNotBlank() } ?: fallbackMessage
        }
    }
}
