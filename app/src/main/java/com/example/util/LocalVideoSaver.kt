package com.example.util

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

private const val TAG = "LocalVideoSaver"

sealed interface LocalSaveResult {
    data class Success(val uri: Uri, val locationLabel: String) : LocalSaveResult
    data class Error(val message: String) : LocalSaveResult
}

/**
 * Menyimpan file video MP4 hasil ekspor ke Galeri lokal (Movies/CineCraft).
 * - Android 10+ (API 29+): Menggunakan MediaStore Scoped Storage (tanpa izin penyimpanan tambahan).
 * - Android 7–9 (API 24–28): Menyimpan ke direktori Movies/CineCraft (memerlukan WRITE_EXTERNAL_STORAGE).
 */
suspend fun saveExportedVideoToGallery(
    context: Context,
    sourceFilePath: String,
    desiredTitle: String
): LocalSaveResult = withContext(Dispatchers.IO) {
    val sourceFile = File(sourceFilePath)
    if (!sourceFile.exists() || sourceFile.length() <= 0L) {
        return@withContext LocalSaveResult.Error("File video hasil render tidak ditemukan.")
    }

    val safeName = desiredTitle
        .replace(Regex("[^a-zA-Z0-9_-]"), "_")
        .take(36)
        .ifBlank { "CineCraft_Export" }
    val fileName = "${safeName}_${System.currentTimeMillis()}.mp4"

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resolver = context.contentResolver
        val relativePath = "${Environment.DIRECTORY_MOVIES}/CineCraft"
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, relativePath)
            put(MediaStore.Video.Media.IS_PENDING, 1)
        }
        val collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        var insertedUri: Uri? = null
        return@withContext try {
            val uri = resolver.insert(collection, values)
                ?: return@withContext LocalSaveResult.Error("Gagal membuat file di Galeri perangkat.")
            insertedUri = uri
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(sourceFile).use { input ->
                    input.copyTo(out, bufferSize = 64 * 1024)
                }
            } ?: return@withContext LocalSaveResult.Error("Tidak dapat menulis data video ke Galeri.")

            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)

            LocalSaveResult.Success(
                uri = uri,
                locationLabel = "Galeri ($relativePath)"
            )
        } catch (e: Exception) {
            Log.e(TAG, "MediaStore save failed", e)
            insertedUri?.let { runCatching { resolver.delete(it, null, null) } }
            LocalSaveResult.Error(e.localizedMessage ?: "Gagal menyimpan video ke Galeri.")
        }
    } else {
        return@withContext try {
            @Suppress("DEPRECATION")
            val moviesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
            val targetDir = File(moviesDir, "CineCraft")
            if (!targetDir.exists() && !targetDir.mkdirs()) {
                return@withContext LocalSaveResult.Error("Tidak dapat membuat folder Movies/CineCraft.")
            }
            val destFile = File(targetDir, fileName)
            FileInputStream(sourceFile).use { input ->
                FileOutputStream(destFile).use { out ->
                    input.copyTo(out, bufferSize = 64 * 1024)
                }
            }
            MediaScannerConnection.scanFile(
                context,
                arrayOf(destFile.absolutePath),
                arrayOf("video/mp4"),
                null
            )
            LocalSaveResult.Success(
                uri = Uri.fromFile(destFile),
                locationLabel = "Galeri (Movies/CineCraft)"
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "Legacy storage permission denied", e)
            LocalSaveResult.Error("Izin penyimpanan diperlukan untuk menyimpan video di Android 7–9.")
        } catch (e: Exception) {
            Log.e(TAG, "Legacy gallery save failed", e)
            LocalSaveResult.Error(e.localizedMessage ?: "Gagal menyimpan video ke penyimpanan lokal.")
        }
    }
}

/**
 * Menyalin video hasil ekspor ke lokasi pilihan pengguna via Storage Access Framework (tanpa izin tambahan).
 */
suspend fun copyExportedVideoToUri(
    context: Context,
    sourceFilePath: String,
    destinationUri: Uri
): LocalSaveResult = withContext(Dispatchers.IO) {
    val sourceFile = File(sourceFilePath)
    if (!sourceFile.exists() || sourceFile.length() <= 0L) {
        return@withContext LocalSaveResult.Error("File video hasil render tidak ditemukan.")
    }
    return@withContext try {
        context.contentResolver.openOutputStream(destinationUri)?.use { out ->
            FileInputStream(sourceFile).use { input ->
                input.copyTo(out, bufferSize = 64 * 1024)
            }
        } ?: return@withContext LocalSaveResult.Error("Tidak dapat membuka lokasi tujuan.")
        LocalSaveResult.Success(
            uri = destinationUri,
            locationLabel = "Folder pilihan Anda"
        )
    } catch (e: Exception) {
        Log.e(TAG, "SAF export copy failed", e)
        LocalSaveResult.Error(e.localizedMessage ?: "Gagal menyalin video ke folder pilihan.")
    }
}
