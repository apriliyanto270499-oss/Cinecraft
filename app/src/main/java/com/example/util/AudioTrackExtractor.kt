package com.example.util

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer

private const val TAG = "AudioTrackExtractor"
private const val MAX_INLINE_AUDIO_BYTES = 18 * 1024 * 1024 // Safely under 20 MB inline limit
private const val MAX_DIRECT_READ_BYTES = 18 * 1024 * 1024
private const val MAX_MUX_DURATION_US = 300_000_000L // 5 min cap for inline payload safety

sealed interface AudioExtractResult {
    data class Success(
        val audioBytes: ByteArray,
        val mimeType: String,
        val durationMs: Long,
        val wasTruncated: Boolean
    ) : AudioExtractResult {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Success) return false
            return audioBytes.contentEquals(other.audioBytes) &&
                mimeType == other.mimeType &&
                durationMs == other.durationMs &&
                wasTruncated == other.wasTruncated
        }

        override fun hashCode(): Int {
            var result = audioBytes.contentHashCode()
            result = 31 * result + mimeType.hashCode()
            result = 31 * result + durationMs.hashCode()
            result = 31 * result + wasTruncated.hashCode()
            return result
        }
    }

    data class NoAudioTrack(val message: String) : AudioExtractResult
    data class Error(val message: String) : AudioExtractResult
}

/**
 * Extracts compressed audio samples from a local video or audio URI into an MP4/M4A buffer
 * suitable for Firebase AI Logic multimodal speech transcription.
 */
suspend fun extractAudioForTranscription(
    context: Context,
    mediaUriString: String,
    isStandaloneAudio: Boolean = false
): AudioExtractResult = withContext(Dispatchers.IO) {
    val uri = runCatching { Uri.parse(mediaUriString) }.getOrNull()
        ?: return@withContext AudioExtractResult.Error("Invalid media URI.")

    // For standalone audio files already small enough, read directly with detected MIME type.
    if (isStandaloneAudio) {
        try {
            val detectedMime = context.contentResolver.getType(uri)
                ?.takeIf { it.startsWith("audio/") }
                ?: "audio/mpeg"
            val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(16 * 1024)
                var total = 0
                while (true) {
                    val read = stream.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_DIRECT_READ_BYTES) {
                        return@withContext AudioExtractResult.Error(
                            "Audio file exceeds the 18 MB limit for transcription. Please trim or use a shorter clip."
                        )
                    }
                    out.write(buf, 0, read)
                }
                out.toByteArray()
            } ?: return@withContext AudioExtractResult.Error("Unable to read selected audio file.")

            if (bytes.isEmpty()) {
                return@withContext AudioExtractResult.NoAudioTrack("Selected audio file is empty.")
            }

            val durationMs = readDurationMs(context, uri)
            return@withContext AudioExtractResult.Success(
                audioBytes = bytes,
                mimeType = detectedMime,
                durationMs = durationMs.coerceAtLeast(1000L),
                wasTruncated = false
            )
        } catch (e: Exception) {
            Log.e(TAG, "Direct audio read failed", e)
            return@withContext AudioExtractResult.Error(
                e.localizedMessage ?: "Failed to read audio file."
            )
        }
    }

    // For video tracks, demux the audio stream into a clean audio-only .m4a container.
    val extractor = MediaExtractor()
    var muxer: MediaMuxer? = null
    val tempFile = File.createTempFile("caption_audio_", ".m4a", context.cacheDir)

    try {
        extractor.setDataSource(context, uri, null)

        var audioTrackIndex = -1
        var audioFormat: MediaFormat? = null
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
            if (mime.startsWith("audio/")) {
                audioTrackIndex = i
                audioFormat = format
                break
            }
        }

        if (audioTrackIndex < 0 || audioFormat == null) {
            return@withContext AudioExtractResult.NoAudioTrack(
                "This video does not contain an audio track to transcribe."
            )
        }

        val trackMime = audioFormat.getString(MediaFormat.KEY_MIME).orEmpty()
        val trackDurationUs = if (audioFormat.containsKey(MediaFormat.KEY_DURATION)) {
            audioFormat.getLong(MediaFormat.KEY_DURATION)
        } else {
            0L
        }

        // MediaMuxer MPEG_4 output supports AAC directly (mp4a-latm).
        val muxerSupportsCodec = trackMime.equals(MediaFormat.MIMETYPE_AUDIO_AAC, ignoreCase = true) ||
            trackMime.equals("audio/mp4a-latm", ignoreCase = true)

        if (!muxerSupportsCodec) {
            // Fall back to sending raw video bytes only if tiny (< 18 MB).
            return@withContext readSmallVideoFallback(context, uri, trackDurationUs / 1000L)
        }

        extractor.selectTrack(audioTrackIndex)
        muxer = MediaMuxer(tempFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val muxTrackIndex = muxer.addTrack(audioFormat)
        muxer.start()

        val maxInputSize = if (audioFormat.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
            audioFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE).coerceAtLeast(64 * 1024)
        } else {
            256 * 1024
        }
        val buffer = ByteBuffer.allocate(maxInputSize)
        val bufferInfo = MediaCodec.BufferInfo()
        var writtenBytes = 0L
        var lastTimestampUs = 0L
        var wasTruncated = false

        while (true) {
            bufferInfo.offset = 0
            bufferInfo.size = extractor.readSampleData(buffer, 0)
            if (bufferInfo.size < 0) break

            val sampleTimeUs = extractor.sampleTime
            if (sampleTimeUs > MAX_MUX_DURATION_US || writtenBytes + bufferInfo.size > MAX_INLINE_AUDIO_BYTES) {
                wasTruncated = true
                break
            }

            bufferInfo.presentationTimeUs = sampleTimeUs.coerceAtLeast(lastTimestampUs)
            lastTimestampUs = bufferInfo.presentationTimeUs
            bufferInfo.flags = extractor.sampleFlags
            muxer.writeSampleData(muxTrackIndex, buffer, bufferInfo)
            writtenBytes += bufferInfo.size
            extractor.advance()
        }

        muxer.stop()
        muxer.release()
        muxer = null

        val outputBytes = tempFile.readBytes()
        if (outputBytes.isEmpty()) {
            return@withContext AudioExtractResult.NoAudioTrack(
                "No audio samples were found in this video."
            )
        }

        val finalDurationMs = maxOf(lastTimestampUs / 1000L, if (wasTruncated) lastTimestampUs / 1000L else trackDurationUs / 1000L)
            .coerceAtLeast(1000L)

        AudioExtractResult.Success(
            audioBytes = outputBytes,
            mimeType = "audio/mp4",
            durationMs = finalDurationMs,
            wasTruncated = wasTruncated
        )
    } catch (e: Exception) {
        Log.e(TAG, "Audio demux failed for $mediaUriString", e)
        AudioExtractResult.Error(
            e.localizedMessage ?: "Failed to extract audio from video track."
        )
    } finally {
        runCatching { muxer?.release() }
        runCatching { extractor.release() }
        runCatching { if (tempFile.exists()) tempFile.delete() }
    }
}

private fun readDurationMs(context: Context, uri: Uri): Long {
    val extractor = MediaExtractor()
    return try {
        extractor.setDataSource(context, uri, null)
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            if (format.containsKey(MediaFormat.KEY_DURATION)) {
                return (format.getLong(MediaFormat.KEY_DURATION) / 1000L).coerceAtLeast(1000L)
            }
        }
        10_000L
    } catch (_: Exception) {
        10_000L
    } finally {
        runCatching { extractor.release() }
    }
}

private fun readSmallVideoFallback(
    context: Context,
    uri: Uri,
    durationMs: Long
): AudioExtractResult {
    return try {
        val detectedMime = context.contentResolver.getType(uri)
            ?.takeIf { it.startsWith("video/") }
            ?: "video/mp4"
        val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
            val out = java.io.ByteArrayOutputStream()
            val buf = ByteArray(16 * 1024)
            var total = 0
            while (true) {
                val read = stream.read(buf)
                if (read <= 0) break
                total += read
                if (total > MAX_DIRECT_READ_BYTES) {
                    return AudioExtractResult.Error(
                        "Unsupported video audio codec and clip exceeds 18 MB. Try an AAC/MP4 video or attach an MP3/M4A voiceover track."
                    )
                }
                out.write(buf, 0, read)
            }
            out.toByteArray()
        } ?: return AudioExtractResult.Error("Unable to open video file.")

        AudioExtractResult.Success(
            audioBytes = bytes,
            mimeType = detectedMime,
            durationMs = durationMs.coerceAtLeast(1000L),
            wasTruncated = false
        )
    } catch (e: Exception) {
        Log.e(TAG, "Video fallback read failed", e)
        AudioExtractResult.Error(e.localizedMessage ?: "Failed to read media for transcription.")
    }
}
