package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "video_projects")
data class VideoProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val aspectRatio: String = "16:9",
    val durationSec: Int = 30,
    val thumbnailUri: String? = null,
    val videoUri: String? = null,
    val videoFileName: String? = null,
    val videoResolution: String? = null,
    val pipVideoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val clipsSummary: String = "3 Clips (10s each)",
    val activeFilter: String = "Cinematic",
    val audioTrackName: String = "Epic BGM.mp3",
    val scriptContent: String? = null,
    val brightness: Float = 1.0f,
    val contrast: Float = 1.0f,
    val saturation: Float = 1.0f,
    val vignette: Float = 0.0f,
    val audioEqualizer: String = "Cinematic EQ",
    val speedRamping: String = "Normal (1x)",
    val isProUnlocked: Boolean = true,
    val chromaKeyColor: String = "Green",
    val chromaTolerance: Float = 0.5f,
    val zoomScale: Float = 1.0f,
    val rotationAngle: Float = 0.0f,
    val voiceEffect: String = "Normal",
    val transitionEffect: String = "Cross Dissolve",
    val autoBeatEnabled: Boolean = true,
    val beatPreset: String = "Drop Sync (128 BPM)",
    // AI Video & Motion Features
    val cameraTrackingMode: String = "Subject Lock",
    val autoReframeMode: String = "Smart 9:16 Center",
    val aiStabilization: String = "Rock Steady Pro",
    val deflickerEnabled: Boolean = true,
    val aiMotionStyle: String = "Slow-Mo Optical Flow",
    val aiAvatarContent: String = "Digital Creator Avatar",
    // AI Audio Features & Auto Caption
    val vocalIsolationMode: String = "Vokal Jernih (Vocal Only)",
    val audioEnhancePreset: String = "Studio Podcast Master",
    val smartNoiseReduction: Float = 0.85f,
    val captionLanguage: String = "Bahasa Indonesia",
    val captionAnimationStyle: String = "Karaoke Pop (Neon Highlight)",
    val animatedCaptionText: String = "Halo teman-teman! Selamat datang di CineCraft AI Studio ✨",
    // AI Image & Background Features
    val bgRemovalMode: String = "Hapus Latar Belakang Presisi AI",
    val bgFeathering: Float = 0.6f,
    val chromaSpillSuppression: Float = 0.85f,
    val chromaShadowPreserve: Boolean = true,
    val imageDenoiseLevel: Float = 0.8f,
    val aiRelightPreset: String = "Golden Hour Sun (Matahari Sore)",
    val aiRelightIntensity: Float = 0.85f,
    val imageEnhanceMode: String = "4K Super-Resolution AI",
    // Premium Assets, Effects & Commercial Licensing
    val selectedLutFilter: String = "Hollywood Teal & Orange Pro 3D LUT",
    val complexEffect: String = "Glitch Cyberpunk 3D Hologram",
    val premiumSticker: String = "Cyberpunk HUD Reticle & Neon Sparks",
    val commercialSfx: String = "Cinematic Whoosh & Glitch Impact",
    val commercialLicenseTier: String = "Lisensi Komersial Lengkap (Royalty-Free 100% Monetizable)",
    val commercialCertId: String = "LIC-CRAFT-2026-X89",
    // Keyframe Animation & Multi-layer Timeline
    val keyframeCount: Int = 4,
    val currentKeyframeIndex: Int = 1,
    val keyframeInterpolation: String = "Smooth Bezier S-Curve",
    val keyframePositionX: Float = 12f,
    val keyframePositionY: Float = -8f,
    val keyframeScale: Float = 1.25f,
    val keyframeRotation: Float = 15f,
    val keyframeOpacity: Float = 1.0f,
    val layerPiPVisible: Boolean = true,
    val layerVfxVisible: Boolean = true,
    val layerTextVisible: Boolean = true,
    val layerAudioVisible: Boolean = true,
    // Fitur Pro Lanjutan (Advanced Pro Editing Tools)
    val liftShadows: Float = 0.0f,
    val gammaMidtones: Float = 0.0f,
    val gainHighlights: Float = 0.0f,
    val colorTemperature: Int = 5600, // Kelvin (Daylight default)
    val colorTint: Float = 0.0f,
    val videoScopesMode: String = "Off", // "Off", "RGB Waveform", "Vectorscope", "False Color"
    val maskShape: String = "None", // "None", "Linear Split", "Radial Vignette", "Box Rectangle"
    val maskFeather: Float = 12.0f,
    val maskInverted: Boolean = false,
    val compositeBlendMode: String = "Normal", // "Normal", "Screen", "Multiply", "Overlay", "Color Dodge", "Soft Light"
    val shutterAngle: String = "180° Cinema Standard",
    val motionBlurSamples: Int = 16,
    val anamorphicDesqueeze: String = "None (1.0x)", // "None (1.0x)", "1.33x Anamorphic", "1.5x Anamorphic", "2.0x CinemaScope"
    val cinematicLetterboxBars: String = "Off", // "Off", "2.39:1 CinemaScope", "1.85:1 VistaVision", "4:3 Classic Academy"
    val proResCodec: String = "Apple ProRes 422 HQ",
    val colorSpaceProfile: String = "DCI-P3 10-Bit HDR",
    val exportBitrateMbps: Int = 85,
    // Real NLE Timeline & Export State
    val timelineClipsJson: String = "",
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 0L,
    val masterVolume: Float = 1.0f,
    val isAudioMuted: Boolean = false,
    val exportedVideoUri: String? = null,
    val audioTrackUri: String? = null,
    val musicVolume: Float = 0.65f,
    val textOverlaysJson: String = "",
    val hasSeenQuickGuide: Boolean = false
)
