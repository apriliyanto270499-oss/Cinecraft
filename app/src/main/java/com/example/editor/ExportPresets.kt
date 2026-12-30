package com.example.editor

enum class ExportPlatformCategory(val label: String) {
    ALL("Semua"),
    SHORT_FORM("Video Pendek"),
    LONG_FORM("YouTube & Web"),
    SOCIAL_CHAT("Sosial & Chat")
}

data class ExportPlatformPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: ExportPlatformCategory,
    val recommendedAspectRatio: String,
    val resolutionLabel: String,
    val shortResolution: String,
    val fpsLabel: String,
    val shortFps: String,
    val codecLabel: String,
    val colorSpaceLabel: String,
    val bitrateMbps: Float,
    val maxDurationBadge: String,
    val recommendationTip: String
)

object ExportPlatformPresets {
    val all: List<ExportPlatformPreset> = listOf(
        ExportPlatformPreset(
            id = "tiktok",
            name = "TikTok",
            subtitle = "FYP & HD Vertikal",
            category = ExportPlatformCategory.SHORT_FORM,
            recommendedAspectRatio = "9:16",
            resolutionLabel = "1080p Full HD",
            shortResolution = "1080p",
            fpsLabel = "60fps Pro",
            shortFps = "60fps",
            codecLabel = "H.264 High Profile",
            colorSpaceLabel = "Rec.709 Standard",
            bitrateMbps = 20f,
            maxDurationBadge = "Maks 10 mnt",
            recommendationTip = "Rasio 9:16 dengan 1080p 60fps SDR (Rec.709) menjaga gerakan halus dan warna tetap akurat setelah kompresi TikTok."
        ),
        ExportPlatformPreset(
            id = "ig_reels",
            name = "Instagram Reels",
            subtitle = "Reels Tajam & Stabil",
            category = ExportPlatformCategory.SHORT_FORM,
            recommendedAspectRatio = "9:16",
            resolutionLabel = "1080p Full HD",
            shortResolution = "1080p",
            fpsLabel = "30fps",
            shortFps = "30fps",
            codecLabel = "H.264 High Profile",
            colorSpaceLabel = "Rec.709 Standard",
            bitrateMbps = 18f,
            maxDurationBadge = "Maks 15 mnt",
            recommendationTip = "30fps H.264 dengan bitrate 18 Mbps paling aman menghindari penurunan ketajaman otomatis di feed Instagram Reels."
        ),
        ExportPlatformPreset(
            id = "yt_shorts",
            name = "YouTube Shorts",
            subtitle = "Shorts 60fps Jernih",
            category = ExportPlatformCategory.SHORT_FORM,
            recommendedAspectRatio = "9:16",
            resolutionLabel = "1080p Full HD",
            shortResolution = "1080p",
            fpsLabel = "60fps Pro",
            shortFps = "60fps",
            codecLabel = "H.264 High Profile",
            colorSpaceLabel = "Rec.709 Standard",
            bitrateMbps = 28f,
            maxDurationBadge = "Maks 3 mnt",
            recommendationTip = "Bitrate 28 Mbps memberi detail ekstra pada transisi cepat sebelum YouTube melakukan transcoding ulang."
        ),
        ExportPlatformPreset(
            id = "yt_4k",
            name = "YouTube 4K",
            subtitle = "Ultra HD Kualitas Tinggi",
            category = ExportPlatformCategory.LONG_FORM,
            recommendedAspectRatio = "16:9",
            resolutionLabel = "4K Ultra HD",
            shortResolution = "4K UHD",
            fpsLabel = "60fps Pro",
            shortFps = "60fps",
            codecLabel = "H.265 / HEVC 10-bit",
            colorSpaceLabel = "DCI-P3 10-Bit HDR",
            bitrateMbps = 65f,
            maxDurationBadge = "Rasio 16:9",
            recommendationTip = "Upload 4K HEVC memicu codec VP9/AV1 YouTube sehingga hasil playback terlihat jauh lebih tajam tanpa blok kompresi."
        ),
        ExportPlatformPreset(
            id = "yt_1080",
            name = "YouTube 1080p",
            subtitle = "Vlog & Tutorial Hemat",
            category = ExportPlatformCategory.LONG_FORM,
            recommendedAspectRatio = "16:9",
            resolutionLabel = "1080p Full HD",
            shortResolution = "1080p",
            fpsLabel = "30fps",
            shortFps = "30fps",
            codecLabel = "H.264 High Profile",
            colorSpaceLabel = "Rec.709 Standard",
            bitrateMbps = 24f,
            maxDurationBadge = "Render Cepat",
            recommendationTip = "Pilihan seimbang untuk vlog, podcast video, dan tutorial harian dengan waktu render cepat dan file ringkas."
        ),
        ExportPlatformPreset(
            id = "ig_feed",
            name = "Instagram Feed",
            subtitle = "Square 1:1 Klasik",
            category = ExportPlatformCategory.SOCIAL_CHAT,
            recommendedAspectRatio = "1:1",
            resolutionLabel = "1080p Full HD",
            shortResolution = "1080p",
            fpsLabel = "30fps",
            shortFps = "30fps",
            codecLabel = "H.264 High Profile",
            colorSpaceLabel = "Rec.709 Standard",
            bitrateMbps = 16f,
            maxDurationBadge = "Rasio 1:1",
            recommendationTip = "Rasio kotak 1:1 dengan profil warna standar memastikan tampilan rapi di carousel maupun grid profil Instagram."
        ),
        ExportPlatformPreset(
            id = "whatsapp",
            name = "WhatsApp",
            subtitle = "Ringkas Cepat Kirim",
            category = ExportPlatformCategory.SOCIAL_CHAT,
            recommendedAspectRatio = "9:16",
            resolutionLabel = "720p",
            shortResolution = "720p",
            fpsLabel = "30fps",
            shortFps = "30fps",
            codecLabel = "H.264 High Profile",
            colorSpaceLabel = "Rec.709 Standard",
            bitrateMbps = 15f,
            maxDurationBadge = "Ukuran Hemat",
            recommendationTip = "Resolusi 720p dengan bitrate ringan mengurangi kompresi agresif saat video dibagikan lewat chat atau Status WA."
        ),
        ExportPlatformPreset(
            id = "cinema_master",
            name = "Sinema Master",
            subtitle = "Arsip & Grading 24fps",
            category = ExportPlatformCategory.LONG_FORM,
            recommendedAspectRatio = "16:9",
            resolutionLabel = "4K Ultra HD",
            shortResolution = "4K UHD",
            fpsLabel = "24fps Cinema",
            shortFps = "24fps",
            codecLabel = "Apple ProRes 422 HQ",
            colorSpaceLabel = "DCI-P3 10-Bit HDR",
            bitrateMbps = 120f,
            maxDurationBadge = "Master 24fps",
            recommendationTip = "Standar 24fps dengan ruang warna 10-Bit DCI-P3 dan bitrate tinggi untuk pengarsipan master atau editing lanjutan."
        )
    )

    fun findMatchingPreset(
        resolutionLabel: String,
        fpsLabel: String,
        codecLabel: String,
        colorSpaceLabel: String,
        bitrateMbps: Float
    ): ExportPlatformPreset? {
        return all.firstOrNull { preset ->
            preset.resolutionLabel == resolutionLabel &&
                preset.fpsLabel == fpsLabel &&
                preset.codecLabel == codecLabel &&
                preset.colorSpaceLabel == colorSpaceLabel &&
                kotlin.math.abs(preset.bitrateMbps - bitrateMbps) < 1.5f
        }
    }

    fun recommendedForAspectRatio(aspectRatio: String): List<ExportPlatformPreset> {
        return all.filter { it.recommendedAspectRatio == aspectRatio }
    }
}
