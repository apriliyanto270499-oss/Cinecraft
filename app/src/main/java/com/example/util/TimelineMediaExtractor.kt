package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

object TimelineMediaExtractor {
    private val thumbnailCache = ConcurrentHashMap<String, List<Bitmap>>()
    private val waveformCache = ConcurrentHashMap<String, List<Float>>()

    suspend fun extractClipThumbnails(
        context: Context,
        uriString: String,
        startMs: Long,
        endMs: Long,
        frameCount: Int
    ): List<Bitmap> {
        if (uriString.isBlank() || frameCount <= 0) return emptyList()
        val safeEnd = endMs.coerceAtLeast(startMs + 500L)
        val cacheKey = "$uriString|$startMs|$safeEnd|$frameCount"
        thumbnailCache[cacheKey]?.let { return it }

        return withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            val bitmaps = mutableListOf<Bitmap>()
            try {
                val uri = Uri.parse(uriString)
                retriever.setDataSource(context, uri)
                val durationSpan = (safeEnd - startMs).coerceAtLeast(250L)
                val targetWidth = 96
                val targetHeight = 54

                for (i in 0 until frameCount) {
                    val fraction = if (frameCount == 1) 0.5f else i.toFloat() / (frameCount - 1).toFloat()
                    val frameTimeUs = (startMs + (durationSpan * fraction).toLong()) * 1000L
                    val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                        retriever.getScaledFrameAtTime(
                            frameTimeUs,
                            MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                            targetWidth,
                            targetHeight
                        )
                    } else {
                        retriever.getFrameAtTime(frameTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.let { raw ->
                            val scaled = Bitmap.createScaledBitmap(raw, targetWidth, targetHeight, true)
                            if (scaled != raw) raw.recycle()
                            scaled
                        }
                    }
                    if (bitmap != null) {
                        bitmaps.add(bitmap)
                    }
                }
            } catch (_: Exception) {
                // Gracefully return whatever frames succeeded (or empty)
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }

            if (bitmaps.isNotEmpty()) {
                if (thumbnailCache.size > 40) thumbnailCache.clear()
                thumbnailCache[cacheKey] = bitmaps
            }
            bitmaps
        }
    }

    suspend fun extractAudioWaveform(
        context: Context,
        uriString: String,
        barCount: Int = 52
    ): List<Float> {
        if (uriString.isBlank() || barCount <= 0) return emptyList()
        val cacheKey = "$uriString|$barCount"
        waveformCache[cacheKey]?.let { return it }

        return withContext(Dispatchers.IO) {
            val extractor = MediaExtractor()
            try {
                val uri = Uri.parse(uriString)
                extractor.setDataSource(context, uri, null)

                var audioTrackIndex = -1
                var durationUs = 0L
                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                    if (mime.startsWith("audio/")) {
                        audioTrackIndex = i
                        if (format.containsKey(MediaFormat.KEY_DURATION)) {
                            durationUs = format.getLong(MediaFormat.KEY_DURATION)
                        }
                        break
                    }
                }

                if (audioTrackIndex < 0 || durationUs <= 0L) {
                    return@withContext emptyList()
                }

                extractor.selectTrack(audioTrackIndex)
                val rawMagnitudes = FloatArray(barCount)
                val stepUs = (durationUs / barCount.toLong()).coerceAtLeast(1000L)

                for (i in 0 until barCount) {
                    val targetUs = i * stepUs
                    extractor.seekTo(targetUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                    var sum = 0f
                    var count = 0
                    for (j in 0 until 3) {
                        val size = extractor.sampleSize
                        if (size <= 0) break
                        sum += size.toFloat()
                        count++
                        if (!extractor.advance()) break
                    }
                    rawMagnitudes[i] = if (count > 0) sum / count else 0f
                }

                val maxVal = rawMagnitudes.maxOrNull()?.coerceAtLeast(1f) ?: 1f
                val normalized = rawMagnitudes.map { raw ->
                    (raw / maxVal).coerceIn(0.12f, 1.0f)
                }

                if (waveformCache.size > 24) waveformCache.clear()
                waveformCache[cacheKey] = normalized
                normalized
            } catch (_: Exception) {
                emptyList()
            } finally {
                try {
                    extractor.release()
                } catch (_: Exception) {
                }
            }
        }
    }
}
