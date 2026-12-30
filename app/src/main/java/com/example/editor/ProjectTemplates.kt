package com.example.editor

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.VideoProjectEntity
import java.util.UUID

enum class TemplateCategory(val label: String) {
    ALL("Semua"),
    INTRO("Intro Sinema"),
    VLOG("Vlog"),
    TRAILER("Trailer")
}

data class TemplateTextBeat(
    val text: String,
    val startFraction: Float,
    val endFraction: Float,
    val posXFraction: Float = 0f,
    val posYFraction: Float = 0f,
    val style: String = "Klasik"
)

data class ProjectTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: TemplateCategory,
    val aspectRatio: String,
    val durationSec: Int,
    val lutPresetId: String,
    val easingCurveId: String,
    val transitionEffect: String,
    val letterboxBars: String,
    val vignette: Float,
    val audioTrackName: String,
    val audioEqualizer: String,
    val beatPreset: String,
    val musicVolume: Float,
    val masterVolume: Float,
    val speedRamping: String,
    val recommendedUse: String,
    val highlights: List<String>,
    val textBeats: List<TemplateTextBeat>,
    @param:DrawableRes val previewRes: Int,
    val accentHex: Long,
    val secondaryAccentHex: Long,
    val isFeatured: Boolean = false
) {
    val lutPreset: CinematicLutPreset
        get() = CinematicLutPresets.all.firstOrNull { it.id == lutPresetId }
            ?: CinematicLutPresets.all.first()

    val easingPreset: EasingCurvePreset
        get() = EasingCurvePresets.all.firstOrNull { it.id == easingCurveId }
            ?: EasingCurvePresets.all.first()

    fun buildProject(
        customTitle: String? = null,
        videoUri: String? = null,
        videoFileName: String? = null,
        videoResolution: String? = null,
        videoDurationSec: Int? = null
    ): VideoProjectEntity {
        val safeDurationSec = (videoDurationSec ?: durationSec).coerceAtLeast(3)
        val totalMs = safeDurationSec * 1000L

        val overlays = textBeats.mapIndexed { index, beat ->
            val startMs = (totalMs * beat.startFraction.coerceIn(0f, 0.92f)).toLong()
            val rawEndMs = (totalMs * beat.endFraction.coerceIn(0.08f, 1f)).toLong()
            val endMs = rawEndMs.coerceAtLeast(startMs + 800L).coerceAtMost(totalMs)
            TextOverlayItem(
                id = "tpl_${id}_$index",
                text = beat.text,
                startMs = startMs.coerceAtMost((endMs - 500L).coerceAtLeast(0L)),
                endMs = endMs,
                posXFraction = beat.posXFraction,
                posYFraction = beat.posYFraction,
                style = beat.style
            )
        }

        val clipsJson = if (!videoUri.isNullOrBlank()) {
            val baseLabel = videoFileName
                ?.substringBeforeLast(".")
                ?.take(18)
                ?.ifBlank { title.take(18) }
                ?: title.take(18)
            val clip = TimelineClip(
                id = UUID.randomUUID().toString().take(8),
                label = baseLabel,
                sourceStartMs = 0L,
                sourceEndMs = totalMs,
                speed = TimelineEngine.parseSpeedMultiplier(speedRamping),
                volume = masterVolume,
                isMuted = false,
                transitionIn = transitionEffect,
                sourceUri = videoUri,
                maxSourceDurationMs = totalMs
            )
            TimelineEngine.serializeClips(listOf(clip))
        } else {
            ""
        }

        val summary = if (!videoFileName.isNullOrBlank()) {
            "$videoFileName · Template ${category.label}"
        } else {
            "Template ${category.label} · ${overlays.size} teks siap pakai"
        }

        val base = VideoProjectEntity(
            title = customTitle?.trim()?.takeIf { it.isNotBlank() } ?: title,
            aspectRatio = aspectRatio,
            durationSec = safeDurationSec,
            videoUri = videoUri,
            videoFileName = videoFileName,
            videoResolution = videoResolution,
            clipsSummary = summary,
            audioTrackName = audioTrackName,
            vignette = vignette,
            audioEqualizer = audioEqualizer,
            speedRamping = speedRamping,
            transitionEffect = transitionEffect,
            beatPreset = beatPreset,
            keyframeInterpolation = easingPreset.storageLabel,
            cinematicLetterboxBars = letterboxBars,
            timelineClipsJson = clipsJson,
            trimStartMs = 0L,
            trimEndMs = totalMs,
            masterVolume = masterVolume,
            musicVolume = musicVolume,
            textOverlaysJson = TextOverlayEngine.serializeOverlays(overlays),
            animatedCaptionText = overlays.firstOrNull()?.text ?: title,
            layerTextVisible = true,
            layerVfxVisible = true,
            layerAudioVisible = true,
            updatedAt = System.currentTimeMillis()
        )
        return lutPreset.applyToProject(base)
    }
}

object ProjectTemplates {
    val all: List<ProjectTemplate> = listOf(
        ProjectTemplate(
            id = "cyber_action_trailer",
            title = "Cyber Action Trailer",
            subtitle = "Opening dramatis ala Hollywood dengan letterbox 2.39:1 & grading Teal & Orange.",
            category = TemplateCategory.TRAILER,
            aspectRatio = "16:9",
            durationSec = 30,
            lutPresetId = "teal_orange",
            easingCurveId = "exponential",
            transitionEffect = "Flash White",
            letterboxBars = "2.39:1 CinemaScope",
            vignette = 0.25f,
            audioTrackName = "Impact Braams Score.wav",
            audioEqualizer = "Cinematic EQ",
            beatPreset = "Trailer Hit (110 BPM)",
            musicVolume = 0.80f,
            masterVolume = 1.0f,
            speedRamping = "Normal (1x)",
            recommendedUse = "Trailer film pendek, teaser event, dan promo game.",
            highlights = listOf("Teal & Orange LUT", "4 Beat Judul", "2.39:1 Scope", "Exponential Punch"),
            textBeats = listOf(
                TemplateTextBeat("MEREKA BILANG MUSTAHIL", 0.04f, 0.18f, 0f, 0.0f, "Cyberpunk"),
                TemplateTextBeat("SATU KESEMPATAN TERAKHIR", 0.27f, 0.42f, 0f, 0.02f, "Klasik"),
                TemplateTextBeat("TAK ADA JALAN KEMBALI", 0.54f, 0.70f, 0f, 0.0f, "Cyberpunk"),
                TemplateTextBeat("SEGERA TAYANG", 0.78f, 0.96f, 0f, 0.0f, "Klasik")
            ),
            previewRes = R.drawable.img_template_trailer,
            accentHex = 0xFF00E5FF,
            secondaryAccentHex = 0xFFE07A3F,
            isFeatured = true
        ),
        ProjectTemplate(
            id = "anamorphic_opener",
            title = "Anamorphic Opener",
            subtitle = "Intro pembuka biru dingin dengan tipografi berlapis dan kurva gerak tajam.",
            category = TemplateCategory.INTRO,
            aspectRatio = "16:9",
            durationSec = 12,
            lutPresetId = "anamorphic_blue",
            easingCurveId = "exponential",
            transitionEffect = "Cross Dissolve",
            letterboxBars = "2.39:1 CinemaScope",
            vignette = 0.30f,
            audioTrackName = "Anamorphic Rise.wav",
            audioEqualizer = "Cinematic EQ",
            beatPreset = "Slow Build (90 BPM)",
            musicVolume = 0.75f,
            masterVolume = 0.85f,
            speedRamping = "Normal (1x)",
            recommendedUse = "Pembuka YouTube sinematik, showreel, dan film indie.",
            highlights = listOf("Anamorphic Blue", "3 Layer Judul", "2.39:1 Scope", "12 Detik Cepat"),
            textBeats = listOf(
                TemplateTextBeat("A STUDIO PRODUCTION", 0.05f, 0.36f, 0f, -0.06f, "Klasik"),
                TemplateTextBeat("JUDUL UTAMA", 0.34f, 0.76f, 0f, 0.0f, "Cyberpunk"),
                TemplateTextBeat("2026 EDITION", 0.70f, 0.96f, 0f, 0.16f, "Klasik")
            ),
            previewRes = R.drawable.img_template_intro,
            accentHex = 0xFF6FB1FC,
            secondaryAccentHex = 0xFF00E5FF
        ),
        ProjectTemplate(
            id = "golden_studio_intro",
            title = "Golden Horizon Intro",
            subtitle = "Opening elegan hangat dengan transisi halus untuk dokumenter & channel kreatif.",
            category = TemplateCategory.INTRO,
            aspectRatio = "16:9",
            durationSec = 10,
            lutPresetId = "fuji_eterna",
            easingCurveId = "ease_out",
            transitionEffect = "Fade Black",
            letterboxBars = "1.85:1 VistaVision",
            vignette = 0.18f,
            audioTrackName = "Horizon Strings.wav",
            audioEqualizer = "Acoustic Warm",
            beatPreset = "Ambient Flow (80 BPM)",
            musicVolume = 0.70f,
            masterVolume = 0.90f,
            speedRamping = "Normal (1x)",
            recommendedUse = "Intro dokumenter alam, podcast visual, dan profil brand.",
            highlights = listOf("Fuji Eterna LUT", "2 Layer Judul", "1.85:1 Frame", "Ease Out Halus"),
            textBeats = listOf(
                TemplateTextBeat("MEMPERSEMBAHKAN", 0.06f, 0.40f, 0f, -0.05f, "Klasik"),
                TemplateTextBeat("NAMA CHANNEL ANDA", 0.36f, 0.92f, 0f, 0.02f, "Klasik")
            ),
            previewRes = R.drawable.img_template_docu,
            accentHex = 0xFFFFB74D,
            secondaryAccentHex = 0xFF5A827A
        ),
        ProjectTemplate(
            id = "coastal_travel_vlog",
            title = "Coastal Travel Vlog",
            subtitle = "Nuansa hangat Kodak Portra dengan penanda episode, lokasi, dan penutup CTA.",
            category = TemplateCategory.VLOG,
            aspectRatio = "16:9",
            durationSec = 45,
            lutPresetId = "kodak_portra",
            easingCurveId = "smooth",
            transitionEffect = "Cross Dissolve",
            letterboxBars = "Off",
            vignette = 0.10f,
            audioTrackName = "Sunset Drive Lo-Fi.mp3",
            audioEqualizer = "Vocal Boost",
            beatPreset = "Chill Groove (96 BPM)",
            musicVolume = 0.55f,
            masterVolume = 1.0f,
            speedRamping = "Normal (1x)",
            recommendedUse = "Vlog liburan, road trip, dan video cerita harian YouTube.",
            highlights = listOf("Kodak Portra", "3 Penanda Vlog", "Smooth Curve", "Rasio 16:9"),
            textBeats = listOf(
                TemplateTextBeat("EP. 01 · PERJALANAN BARU", 0.02f, 0.14f, 0f, 0.22f, "Klasik"),
                TemplateTextBeat("Pantai Selatan · 17:15", 0.20f, 0.34f, -0.14f, 0.28f, "Berita"),
                TemplateTextBeat("Jangan lupa subscribe!", 0.84f, 0.98f, 0f, 0.24f, "Klasik")
            ),
            previewRes = R.drawable.img_template_vlog,
            accentHex = 0xFFFFD166,
            secondaryAccentHex = 0xFFC58F65
        ),
        ProjectTemplate(
            id = "daily_reels_vlog",
            title = "Daily Reels Vlog",
            subtitle = "Format vertikal 9:16 cerah dengan potongan cepat dan gerak teks Bounce.",
            category = TemplateCategory.VLOG,
            aspectRatio = "9:16",
            durationSec = 30,
            lutPresetId = "vibrant_hdr",
            easingCurveId = "bounce",
            transitionEffect = "Cut",
            letterboxBars = "Off",
            vignette = 0.0f,
            audioTrackName = "Upbeat Morning Pop.mp3",
            audioEqualizer = "Vocal Boost",
            beatPreset = "Drop Sync (128 BPM)",
            musicVolume = 0.62f,
            masterVolume = 1.0f,
            speedRamping = "Normal (1x)",
            recommendedUse = "TikTok, Instagram Reels, dan YouTube Shorts harian.",
            highlights = listOf("Vibrant HDR", "Format 9:16", "Bounce Easing", "Siap Reels/TikTok"),
            textBeats = listOf(
                TemplateTextBeat("DAY IN MY LIFE", 0.02f, 0.16f, 0f, -0.05f, "Cyberpunk"),
                TemplateTextBeat("07:30 · Ngopi Pagi", 0.24f, 0.42f, 0f, 0.24f, "Berita"),
                TemplateTextBeat("Follow untuk part 2", 0.80f, 0.97f, 0f, 0.22f, "Klasik")
            ),
            previewRes = R.drawable.img_template_docu,
            accentHex = 0xFF34D399,
            secondaryAccentHex = 0xFF00E5FF
        ),
        ProjectTemplate(
            id = "noir_mystery_trailer",
            title = "Noir Mystery Trailer",
            subtitle = "Atmosfer hitam-putih 35mm kontras tinggi untuk thriller, misteri, & drama.",
            category = TemplateCategory.TRAILER,
            aspectRatio = "16:9",
            durationSec = 25,
            lutPresetId = "noir_bw",
            easingCurveId = "ease_in",
            transitionEffect = "Fade Black",
            letterboxBars = "2.39:1 CinemaScope",
            vignette = 0.40f,
            audioTrackName = "Midnight Tension Drone.wav",
            audioEqualizer = "Deep Sub",
            beatPreset = "Suspense Pulse (74 BPM)",
            musicVolume = 0.78f,
            masterVolume = 0.95f,
            speedRamping = "Normal (1x)",
            recommendedUse = "Teaser thriller, short film monokrom, dan trailer cerita misteri.",
            highlights = listOf("Noir 35mm B&W", "3 Beat Misteri", "2.39:1 Scope", "Ease In Tegang"),
            textBeats = listOf(
                TemplateTextBeat("SETIAP BAYANGAN PUNYA RAHASIA", 0.06f, 0.26f, 0f, 0.0f, "Klasik"),
                TemplateTextBeat("MALAM INI", 0.42f, 0.62f, 0f, 0.0f, "Klasik"),
                TemplateTextBeat("NOIR CHRONICLES", 0.74f, 0.96f, 0f, 0.0f, "Klasik")
            ),
            previewRes = R.drawable.img_template_noir,
            accentHex = 0xFFD1D1D6,
            secondaryAccentHex = 0xFF5A5A60
        )
    )

    val featured: ProjectTemplate
        get() = all.firstOrNull { it.isFeatured } ?: all.first()

    fun filterByCategory(category: TemplateCategory): List<ProjectTemplate> {
        return if (category == TemplateCategory.ALL) all
        else all.filter { it.category == category }
    }
}
