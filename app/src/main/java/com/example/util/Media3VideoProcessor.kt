package com.example.util

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.core.content.FileProvider
import androidx.media3.common.C
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.audio.SpeedProvider
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.ChannelMixingAudioProcessor
import androidx.media3.common.audio.ChannelMixingMatrix
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Brightness
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.Presentation
import androidx.media3.effect.RgbAdjustment
import androidx.media3.effect.RgbFilter
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.example.data.VideoProjectEntity
import com.example.editor.TimelineClip
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

sealed interface VideoExportOutcome {
    data class Success(
        val contentUri: Uri,
        val filePath: String,
        val fileSizeMb: Float
    ) : VideoExportOutcome

    data class Error(val message: String) : VideoExportOutcome
}

@UnstableApi
object Media3VideoProcessor {

    fun buildVideoEffects(
        project: VideoProjectEntity,
        targetHeight: Int? = null,
        includeColorAndLut: Boolean = project.layerVfxVisible,
        targetAspectRatio: String? = null
    ): List<Effect> {
        val effects = mutableListOf<Effect>()

        // 1. Transformasi Geometri & Anamorphic Desqueeze
        val anamorphicYScale = when {
            project.anamorphicDesqueeze.startsWith("1.33") -> 0.80f
            project.anamorphicDesqueeze.startsWith("1.5") -> 0.72f
            project.anamorphicDesqueeze.startsWith("2.0") -> 0.62f
            else -> 1.0f
        }
        val effectiveScale = project.zoomScale.coerceIn(0.5f, 3.0f)
        val hasRotation = abs(project.rotationAngle) > 0.5f
        val hasScale = abs(effectiveScale - 1.0f) > 0.02f || abs(anamorphicYScale - 1.0f) > 0.02f
        if (hasRotation || hasScale) {
            effects.add(
                ScaleAndRotateTransformation.Builder()
                    .setScale(effectiveScale, effectiveScale * anamorphicYScale)
                    .setRotationDegrees(-project.rotationAngle)
                    .build()
            )
        }

        if (includeColorAndLut) {
            // 2. Preset Filter Sinematik & LUT (match both activeFilter and selectedLutFilter)
            val isFilterOriginal = project.activeFilter.isBlank() ||
                project.activeFilter.equals("Original", ignoreCase = true) ||
                project.activeFilter.equals("Normal", ignoreCase = true)
            val isLutOriginal = project.selectedLutFilter.isBlank() ||
                project.selectedLutFilter.startsWith("None", ignoreCase = true)
            val isOriginal = isFilterOriginal && isLutOriginal

            if (!isOriginal) {
                val combinedPreset = "${project.activeFilter} ${project.selectedLutFilter}"
                when {
                    "B&W" in combinedPreset || "Noir 35mm" in combinedPreset || "Monochrome" in combinedPreset -> {
                        effects.add(RgbFilter.createGrayscaleFilter())
                    }
                    "Bleach" in combinedPreset -> {
                        effects.add(Contrast(0.22f))
                        effects.add(HslAdjustment.Builder().adjustSaturation(-32f).build())
                    }
                    "Emerald" in combinedPreset -> {
                        effects.add(
                            RgbAdjustment.Builder()
                                .setRedScale(0.90f)
                                .setGreenScale(1.09f)
                                .setBlueScale(1.02f)
                                .build()
                        )
                    }
                    "Fuji" in combinedPreset || "Eterna" in combinedPreset -> {
                        effects.add(
                            RgbAdjustment.Builder()
                                .setRedScale(0.97f)
                                .setGreenScale(1.04f)
                                .setBlueScale(1.02f)
                                .build()
                        )
                        effects.add(Contrast(-0.06f))
                    }
                    "Anamorphic" in combinedPreset -> {
                        effects.add(
                            RgbAdjustment.Builder()
                                .setRedScale(0.90f)
                                .setGreenScale(1.00f)
                                .setBlueScale(1.16f)
                                .build()
                        )
                    }
                    "Golden" in combinedPreset -> {
                        effects.add(
                            RgbAdjustment.Builder()
                                .setRedScale(1.14f)
                                .setGreenScale(1.05f)
                                .setBlueScale(0.82f)
                                .build()
                        )
                    }
                    "Vintage" in combinedPreset || "Warm" in combinedPreset || "Kodak" in combinedPreset || "Portra" in combinedPreset -> {
                        effects.add(
                            RgbAdjustment.Builder()
                                .setRedScale(1.12f)
                                .setGreenScale(1.02f)
                                .setBlueScale(0.84f)
                                .build()
                        )
                    }
                    "Cyberpunk" in combinedPreset || "Neon" in combinedPreset -> {
                        effects.add(
                            RgbAdjustment.Builder()
                                .setRedScale(0.95f)
                                .setGreenScale(1.04f)
                                .setBlueScale(1.18f)
                                .build()
                        )
                        effects.add(HslAdjustment.Builder().adjustSaturation(28f).build())
                    }
                    "Teal" in combinedPreset -> {
                        effects.add(
                            RgbAdjustment.Builder()
                                .setRedScale(1.08f)
                                .setGreenScale(0.98f)
                                .setBlueScale(1.10f)
                                .build()
                        )
                    }
                    "HDR" in combinedPreset -> {
                        effects.add(Contrast(0.16f))
                        effects.add(HslAdjustment.Builder().adjustSaturation(18f).build())
                    }
                }
            }

            // 3. Brightness + Color Wheels Lift/Gain
            val brightnessDelta = (
                (project.brightness - 1.0f) +
                    project.liftShadows * 0.25f +
                    project.gainHighlights * 0.25f
                ).coerceIn(-0.85f, 0.85f)
            if (abs(brightnessDelta) > 0.02f) {
                effects.add(Brightness(brightnessDelta))
            }

            // 4. Contrast + Gamma Midtones
            val contrastDelta = (
                (project.contrast - 1.0f) +
                    project.gammaMidtones * 0.35f
                ).coerceIn(-0.85f, 0.85f)
            if (abs(contrastDelta) > 0.02f) {
                effects.add(Contrast(contrastDelta))
            }

            // 5. Saturation (HSL)
            val saturationDelta = ((project.saturation - 1.0f) * 65f).coerceIn(-95f, 95f)
            if (abs(saturationDelta) > 2f) {
                effects.add(HslAdjustment.Builder().adjustSaturation(saturationDelta).build())
            }

            // 6. White Balance Temperature & Tint
            val tempOffset = ((project.colorTemperature - 5600) / 4000f).coerceIn(-0.6f, 0.6f)
            val tintOffset = (project.colorTint / 100f).coerceIn(-0.35f, 0.35f)
            if (abs(tempOffset) > 0.03f || abs(tintOffset) > 0.02f) {
                val redScale = (1f + tempOffset * 0.22f + tintOffset * 0.15f).coerceIn(0.65f, 1.45f)
                val greenScale = (1f - tintOffset * 0.22f).coerceIn(0.65f, 1.45f)
                val blueScale = (1f - tempOffset * 0.22f + tintOffset * 0.15f).coerceIn(0.65f, 1.45f)
                effects.add(
                    RgbAdjustment.Builder()
                        .setRedScale(redScale)
                        .setGreenScale(greenScale)
                        .setBlueScale(blueScale)
                        .build()
                )
            }
        }

        // 7. Target Resolution & Optional Platform Aspect Ratio untuk Ekspor
        if (targetHeight != null) {
            val presentation = when (targetAspectRatio) {
                "9:16" -> {
                    val w = if (targetHeight >= 2160) 2160 else if (targetHeight >= 1080) 1080 else 720
                    val h = if (targetHeight >= 2160) 3840 else if (targetHeight >= 1080) 1920 else 1280
                    Presentation.createForWidthAndHeight(w, h, Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP)
                }
                "16:9" -> {
                    val w = if (targetHeight >= 2160) 3840 else if (targetHeight >= 1080) 1920 else 1280
                    val h = if (targetHeight >= 2160) 2160 else if (targetHeight >= 1080) 1080 else 720
                    Presentation.createForWidthAndHeight(w, h, Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP)
                }
                "1:1" -> {
                    val size = if (targetHeight >= 2160) 2160 else if (targetHeight >= 1080) 1080 else 720
                    Presentation.createForWidthAndHeight(size, size, Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP)
                }
                else -> Presentation.createForHeight(targetHeight)
            }
            effects.add(presentation)
        }

        return effects
    }

    suspend fun exportProject(
        context: Context,
        project: VideoProjectEntity,
        clips: List<TimelineClip>,
        resolutionLabel: String,
        codecLabel: String,
        targetAspectRatio: String? = null,
        onProgress: (Float) -> Unit
    ): VideoExportOutcome {
        val rawUri = project.videoUri?.takeIf { it.isNotBlank() }
            ?: clips.firstOrNull { it.sourceUri.isNotBlank() }?.sourceUri
            ?: return VideoExportOutcome.Error("Tidak ada sumber video untuk dirender.")

        val targetHeight = when {
            "4K" in resolutionLabel -> 2160
            "720" in resolutionLabel -> 720
            else -> 1080
        }

        val mimeType = when {
            "H.265" in codecLabel || "HEVC" in codecLabel -> MimeTypes.VIDEO_H265
            "AV1" in codecLabel -> MimeTypes.VIDEO_AV1
            else -> MimeTypes.VIDEO_H264
        }

        val exportDir = File(context.filesDir, "exports").apply { if (!exists()) mkdirs() }
        val safeTitle = project.title
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .take(24)
            .ifBlank { "CineCraft" }
        val outputFile = File(exportDir, "${safeTitle}_${System.currentTimeMillis()}.mp4")

        val videoEffects = buildVideoEffects(
            project = project,
            targetHeight = targetHeight,
            targetAspectRatio = targetAspectRatio
        )
        val activeClips = clips.ifEmpty {
            listOf(
                TimelineClip(
                    id = "main",
                    label = project.videoFileName ?: "Klip Utama",
                    sourceStartMs = 0L,
                    sourceEndMs = (project.durationSec.coerceAtLeast(1) * 1000L),
                    sourceUri = rawUri
                )
            )
        }

        val masterAudioMuted = project.isAudioMuted || !project.layerAudioVisible

        return withContext(Dispatchers.Main) {
            val resultDeferred = CompletableDeferred<VideoExportOutcome>()
            var transformer: Transformer? = null

            try {
                val editedItems = activeClips.map { clip ->
                    val clipUriStr = clip.sourceUri.ifBlank { rawUri }
                    val clipping = MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(clip.sourceStartMs.coerceAtLeast(0L))
                        .setEndPositionMs(clip.sourceEndMs.coerceAtLeast(clip.sourceStartMs + 500L))
                        .build()

                    val mediaItem = MediaItem.Builder()
                        .setUri(Uri.parse(clipUriStr))
                        .setClippingConfiguration(clipping)
                        .build()

                    val clipGain = (project.masterVolume * clip.volume).coerceIn(0f, 1.5f)
                    val removeClipAudio = masterAudioMuted || clip.isMuted || clipGain < 0.02f
                    val audioProcessors = if (!removeClipAudio && abs(clipGain - 1.0f) > 0.03f) {
                        listOf(createGainAudioProcessor(clipGain))
                    } else {
                        emptyList()
                    }

                    val clipSpeed = clip.speed.coerceIn(0.25f, 4.0f)
                    val itemBuilder = EditedMediaItem.Builder(mediaItem)
                        .setRemoveAudio(removeClipAudio)
                        .setEffects(Effects(audioProcessors, videoEffects))
                    if (abs(clipSpeed - 1.0f) > 0.02f) {
                        itemBuilder.setSpeed(object : SpeedProvider {
                            override fun getSpeed(timeUs: Long): Float = clipSpeed
                            override fun getNextSpeedChangeTimeUs(timeUs: Long): Long = C.TIME_UNSET
                        })
                    }
                    itemBuilder.build()
                }

                val musicUriStr = project.audioTrackUri?.takeIf { it.isNotBlank() }
                val useBackgroundMusic = musicUriStr != null && !masterAudioMuted && project.musicVolume > 0.02f
                val backgroundAudioSequence = if (useBackgroundMusic) {
                    val musicItem = MediaItem.fromUri(Uri.parse(musicUriStr))
                    val musicProcessors = if (abs(project.musicVolume - 1.0f) > 0.03f) {
                        listOf(createGainAudioProcessor(project.musicVolume.coerceIn(0.05f, 1.5f)))
                    } else {
                        emptyList()
                    }
                    val editedMusic = EditedMediaItem.Builder(musicItem)
                        .setRemoveVideo(true)
                        .setEffects(Effects(musicProcessors, emptyList()))
                        .build()
                    EditedMediaItemSequence.withAudioFrom(listOf(editedMusic))
                        .buildUpon()
                        .setIsLooping(true)
                        .build()
                } else {
                    null
                }

                val listener = object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                        if (!resultDeferred.isCompleted) {
                            val sizeMb = (outputFile.length() / (1024f * 1024f)).coerceAtLeast(0.1f)
                            val shareUri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                outputFile
                            )
                            resultDeferred.complete(
                                VideoExportOutcome.Success(
                                    contentUri = shareUri,
                                    filePath = outputFile.absolutePath,
                                    fileSizeMb = sizeMb
                                )
                            )
                        }
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException
                    ) {
                        if (!resultDeferred.isCompleted) {
                            resultDeferred.complete(
                                VideoExportOutcome.Error(
                                    "Gagal merender video (${exportException.errorCodeName}). Coba resolusi 1080p atau codec H.264."
                                )
                            )
                        }
                    }
                }

                transformer = Transformer.Builder(context)
                    .setVideoMimeType(mimeType)
                    .setLooper(Looper.getMainLooper())
                    .addListener(listener)
                    .build()

                if (editedItems.size == 1 && backgroundAudioSequence == null) {
                    transformer.start(editedItems.first(), outputFile.absolutePath)
                } else {
                    val videoSequence = EditedMediaItemSequence.withAudioAndVideoFrom(editedItems)
                    val composition = if (backgroundAudioSequence != null) {
                        Composition.Builder(videoSequence, backgroundAudioSequence).build()
                    } else {
                        Composition.Builder(videoSequence).build()
                    }
                    transformer.start(composition, outputFile.absolutePath)
                }

                val progressHolder = ProgressHolder()
                val mainHandler = Handler(Looper.getMainLooper())
                while (!resultDeferred.isCompleted && isActive) {
                    val state = transformer.getProgress(progressHolder)
                    if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                        onProgress((progressHolder.progress / 100f).coerceIn(0f, 0.99f))
                    }
                    delay(120L)
                }
                mainHandler.removeCallbacksAndMessages(null)
                onProgress(1f)
                resultDeferred.await()
            } catch (t: Throwable) {
                transformer?.cancel()
                VideoExportOutcome.Error(
                    t.localizedMessage ?: "Terjadi kesalahan saat memproses video."
                )
            }
        }
    }

    private fun createGainAudioProcessor(gain: Float): AudioProcessor {
        val safeGain = gain.coerceIn(0f, 1.5f)
        return ChannelMixingAudioProcessor().apply {
            putChannelMixingMatrix(ChannelMixingMatrix(1, 1, floatArrayOf(safeGain)))
            putChannelMixingMatrix(ChannelMixingMatrix(2, 2, floatArrayOf(safeGain, 0f, 0f, safeGain)))
        }
    }
}
