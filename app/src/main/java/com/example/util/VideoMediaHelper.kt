package com.example.util

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ImportedVideoInfo(
    val persistedUri: String,
    val displayName: String,
    val durationSec: Int,
    val resolution: String,
    val detectedAspectRatio: String
)

sealed interface VideoImportResult {
    data class Success(val info: ImportedVideoInfo) : VideoImportResult
    data class Error(val message: String) : VideoImportResult
}

suspend fun importVideoFromUri(
    context: Context,
    sourceUri: Uri
): VideoImportResult = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    val displayName = resolveDisplayName(context, sourceUri)

    val mimeType = try {
        resolver.getType(sourceUri)
    } catch (_: Exception) {
        null
    }
    if (mimeType != null && !mimeType.startsWith("video/")) {
        return@withContext VideoImportResult.Error("File yang dipilih bukan format video yang didukung.")
    }

    val finalUri: Uri = try {
        resolver.takePersistableUriPermission(
            sourceUri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
        sourceUri
    } catch (_: Exception) {
        copyVideoToAppStorage(context, sourceUri)
            ?: return@withContext VideoImportResult.Error("Gagal mengakses file video. Coba pilih ulang dari galeri.")
    }

    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(context, finalUri)
        val hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
        if (hasVideo == "no") {
            return@withContext VideoImportResult.Error("File tidak memiliki track video yang valid.")
        }

        val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull() ?: 30_000L
        val rawWidth = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            ?.toIntOrNull() ?: 1920
        val rawHeight = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            ?.toIntOrNull() ?: 1080
        val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
            ?.toIntOrNull() ?: 0

        val (width, height) = if (rotation == 90 || rotation == 270) {
            rawHeight to rawWidth
        } else {
            rawWidth to rawHeight
        }

        val durationSec = (durationMs / 1000L).toInt().coerceAtLeast(1)
        val resolution = if (width > 0 && height > 0) "${width}x${height}" else "HD"
        val aspectRatio = when {
            height > width * 1.15f -> "9:16"
            width > height * 1.15f -> "16:9"
            else -> "1:1"
        }

        VideoImportResult.Success(
            ImportedVideoInfo(
                persistedUri = finalUri.toString(),
                displayName = displayName,
                durationSec = durationSec,
                resolution = resolution,
                detectedAspectRatio = aspectRatio
            )
        )
    } catch (_: Exception) {
        VideoImportResult.Error("Tidak dapat membaca metadata video. Pastikan file berformat MP4/MOV dan tidak rusak.")
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
    }
}

private fun resolveDisplayName(context: Context, uri: Uri): String {
    var name: String? = null
    try {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    name = cursor.getString(idx)
                }
            }
        }
    } catch (_: Exception) {
    }
    return name?.takeIf { it.isNotBlank() } ?: "Video_${System.currentTimeMillis() % 10000}.mp4"
}

private fun copyVideoToAppStorage(context: Context, uri: Uri): Uri? {
    return try {
        val dir = File(context.filesDir, "imported_videos")
        if (!dir.exists()) dir.mkdirs()
        val targetFile = File(dir, "clip_${System.currentTimeMillis()}.mp4")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                input.copyTo(output, bufferSize = 8192)
            }
        } ?: return null
        Uri.fromFile(targetFile)
    } catch (_: Exception) {
        null
    }
}

data class ImportedAudioInfo(
    val persistedUri: String,
    val displayName: String,
    val durationSec: Int
)

sealed interface AudioImportResult {
    data class Success(val info: ImportedAudioInfo) : AudioImportResult
    data class Error(val message: String) : AudioImportResult
}

suspend fun importAudioFromUri(
    context: Context,
    sourceUri: Uri
): AudioImportResult = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    val displayName = resolveDisplayName(context, sourceUri).let {
        if (it.endsWith(".mp4")) "Musik_${System.currentTimeMillis() % 10000}.mp3" else it
    }

    val mimeType = try {
        resolver.getType(sourceUri)
    } catch (_: Exception) {
        null
    }
    if (mimeType != null && !mimeType.startsWith("audio/")) {
        return@withContext AudioImportResult.Error("File yang dipilih bukan format audio (MP3/WAV/AAC).")
    }

    val finalUri: Uri = try {
        resolver.takePersistableUriPermission(
            sourceUri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
        sourceUri
    } catch (_: Exception) {
        copyAudioToAppStorage(context, sourceUri)
            ?: return@withContext AudioImportResult.Error("Gagal membaca file audio. Coba pilih file musik lain.")
    }

    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(context, finalUri)
        val hasAudio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO)
        if (hasAudio == "no") {
            return@withContext AudioImportResult.Error("File tidak memiliki track audio yang valid.")
        }
        val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            ?.toLongOrNull() ?: 30_000L
        AudioImportResult.Success(
            ImportedAudioInfo(
                persistedUri = finalUri.toString(),
                displayName = displayName,
                durationSec = (durationMs / 1000L).toInt().coerceAtLeast(1)
            )
        )
    } catch (_: Exception) {
        AudioImportResult.Error("Tidak dapat memutar file audio ini.")
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
    }
}

private fun copyAudioToAppStorage(context: Context, uri: Uri): Uri? {
    return try {
        val dir = File(context.filesDir, "imported_audio")
        if (!dir.exists()) dir.mkdirs()
        val targetFile = File(dir, "audio_${System.currentTimeMillis()}.m4a")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                input.copyTo(output, bufferSize = 8192)
            }
        } ?: return null
        Uri.fromFile(targetFile)
    } catch (_: Exception) {
        null
    }
}
