package com.example.editor

import com.example.data.VideoProjectEntity

enum class LutCategory(val label: String) {
    ALL("Semua"),
    CINEMA("Sinema"),
    FILM("Film"),
    MOODY("Moody"),
    VIBRANT("Cerah"),
    MONO("B&W")
}

data class CinematicLutPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: LutCategory,
    val activeFilterValue: String,
    val selectedLutValue: String,
    val swatchColorsArgb: List<Long>,
    val brightness: Float = 1.0f,
    val contrast: Float = 1.0f,
    val saturation: Float = 1.0f,
    val liftShadows: Float = 0.0f,
    val gammaMidtones: Float = 0.0f,
    val gainHighlights: Float = 0.0f,
    val colorTemperature: Int = 5600,
    val colorTint: Float = 0.0f,
    val tempBadge: String = "5600K"
) {
    fun applyToProject(project: VideoProjectEntity): VideoProjectEntity {
        return project.copy(
            activeFilter = activeFilterValue,
            selectedLutFilter = selectedLutValue,
            brightness = brightness,
            contrast = contrast,
            saturation = saturation,
            liftShadows = liftShadows,
            gammaMidtones = gammaMidtones,
            gainHighlights = gainHighlights,
            colorTemperature = colorTemperature,
            colorTint = colorTint,
            layerVfxVisible = if (id == "original") project.layerVfxVisible else true,
            updatedAt = System.currentTimeMillis()
        )
    }
}

object CinematicLutPresets {
    val all: List<CinematicLutPreset> = listOf(
        CinematicLutPreset(
            id = "original",
            name = "Original",
            subtitle = "Warna asli tanpa LUT",
            category = LutCategory.ALL,
            activeFilterValue = "Original",
            selectedLutValue = "None (Original)",
            swatchColorsArgb = listOf(0xFF3A3E4A, 0xFF6B7280, 0xFF9CA3AF),
            brightness = 1.0f,
            contrast = 1.0f,
            saturation = 1.0f,
            tempBadge = "Netral"
        ),
        CinematicLutPreset(
            id = "teal_orange",
            name = "Teal & Orange",
            subtitle = "Blockbuster Hollywood",
            category = LutCategory.CINEMA,
            activeFilterValue = "Teal & Orange",
            selectedLutValue = "Hollywood Teal & Orange Pro 3D LUT",
            swatchColorsArgb = listOf(0xFF0A4D5C, 0xFF1F7A8C, 0xFFE07A3F),
            brightness = 1.02f,
            contrast = 1.14f,
            saturation = 1.12f,
            liftShadows = -0.08f,
            gammaMidtones = 0.05f,
            gainHighlights = 0.10f,
            colorTemperature = 5900,
            colorTint = -2f,
            tempBadge = "5900K"
        ),
        CinematicLutPreset(
            id = "anamorphic_blue",
            name = "Anamorphic Blue",
            subtitle = "Sci-fi malam dingin",
            category = LutCategory.CINEMA,
            activeFilterValue = "Anamorphic Blue",
            selectedLutValue = "Anamorphic Cobalt Flare LUT",
            swatchColorsArgb = listOf(0xFF0B1F3A, 0xFF1C4E80, 0xFF6FB1FC),
            brightness = 0.96f,
            contrast = 1.16f,
            saturation = 0.95f,
            liftShadows = -0.10f,
            gammaMidtones = 0.04f,
            gainHighlights = 0.06f,
            colorTemperature = 4300,
            colorTint = 4f,
            tempBadge = "4300K"
        ),
        CinematicLutPreset(
            id = "bleach_bypass",
            name = "Bleach Bypass",
            subtitle = "Kontras perak dramatis",
            category = LutCategory.CINEMA,
            activeFilterValue = "Bleach Bypass",
            selectedLutValue = "Silver Bleach Bypass 3D LUT",
            swatchColorsArgb = listOf(0xFF1C2124, 0xFF535D63, 0xFFB9C0C2),
            brightness = 0.98f,
            contrast = 1.28f,
            saturation = 0.58f,
            liftShadows = -0.12f,
            gammaMidtones = 0.10f,
            gainHighlights = 0.12f,
            colorTemperature = 5200,
            colorTint = -3f,
            tempBadge = "5200K"
        ),
        CinematicLutPreset(
            id = "kodak_portra",
            name = "Kodak Portra",
            subtitle = "Warna kulit hangat lembut",
            category = LutCategory.FILM,
            activeFilterValue = "Vintage Warm",
            selectedLutValue = "Kodak Portra 400 Film Stock LUT",
            swatchColorsArgb = listOf(0xFF6B4C3B, 0xFFC58F65, 0xFFF2D3B1),
            brightness = 1.05f,
            contrast = 0.96f,
            saturation = 0.94f,
            liftShadows = 0.06f,
            gammaMidtones = 0.03f,
            gainHighlights = 0.04f,
            colorTemperature = 6400,
            colorTint = 5f,
            tempBadge = "6400K"
        ),
        CinematicLutPreset(
            id = "fuji_eterna",
            name = "Fuji Eterna",
            subtitle = "Pastel sinema Jepang",
            category = LutCategory.FILM,
            activeFilterValue = "Fuji Eterna",
            selectedLutValue = "Fuji Eterna Cinema Grade LUT",
            swatchColorsArgb = listOf(0xFF28423F, 0xFF5A827A, 0xFFD9C7B2),
            brightness = 1.03f,
            contrast = 0.94f,
            saturation = 0.86f,
            liftShadows = 0.05f,
            gammaMidtones = -0.02f,
            gainHighlights = -0.02f,
            colorTemperature = 5400,
            colorTint = -4f,
            tempBadge = "5400K"
        ),
        CinematicLutPreset(
            id = "vintage_vibe",
            name = "Retro 16mm",
            subtitle = "Nuansa nostalgia sepia",
            category = LutCategory.FILM,
            activeFilterValue = "Vintage Vibe",
            selectedLutValue = "Retro 16mm Warm Print LUT",
            swatchColorsArgb = listOf(0xFF473123, 0xFF8C6239, 0xFFE3C08D),
            brightness = 1.01f,
            contrast = 1.06f,
            saturation = 0.80f,
            liftShadows = 0.04f,
            gammaMidtones = 0.02f,
            gainHighlights = -0.04f,
            colorTemperature = 6800,
            colorTint = 2f,
            tempBadge = "6800K"
        ),
        CinematicLutPreset(
            id = "emerald_moody",
            name = "Emerald Moody",
            subtitle = "Hutan gelap atmosferik",
            category = LutCategory.MOODY,
            activeFilterValue = "Emerald Moody",
            selectedLutValue = "Moody Dark Emerald Tone LUT",
            swatchColorsArgb = listOf(0xFF0E2620, 0xFF1F5445, 0xFF6B8F7E),
            brightness = 0.93f,
            contrast = 1.15f,
            saturation = 0.84f,
            liftShadows = -0.10f,
            gammaMidtones = -0.02f,
            gainHighlights = 0.02f,
            colorTemperature = 4900,
            colorTint = -8f,
            tempBadge = "4900K"
        ),
        CinematicLutPreset(
            id = "cyberpunk",
            name = "Cyberpunk 2077",
            subtitle = "Neon magenta & cyan",
            category = LutCategory.MOODY,
            activeFilterValue = "Cyberpunk",
            selectedLutValue = "Cyberpunk Neon Noir 2077 LUT",
            swatchColorsArgb = listOf(0xFF1F0C3D, 0xFF9D2EC5, 0xFF00E5FF),
            brightness = 1.00f,
            contrast = 1.22f,
            saturation = 1.32f,
            liftShadows = -0.08f,
            gammaMidtones = 0.06f,
            gainHighlights = 0.08f,
            colorTemperature = 4400,
            colorTint = 12f,
            tempBadge = "4400K"
        ),
        CinematicLutPreset(
            id = "golden_hour",
            name = "Golden Hour",
            subtitle = "Cahaya sore keemasan",
            category = LutCategory.VIBRANT,
            activeFilterValue = "Golden Hour",
            selectedLutValue = "Golden Hour Sun Glow LUT",
            swatchColorsArgb = listOf(0xFF6E3B16, 0xFFD9822B, 0xFFFFD166),
            brightness = 1.06f,
            contrast = 1.08f,
            saturation = 1.16f,
            liftShadows = 0.02f,
            gammaMidtones = 0.04f,
            gainHighlights = 0.08f,
            colorTemperature = 7000,
            colorTint = 3f,
            tempBadge = "7000K"
        ),
        CinematicLutPreset(
            id = "vibrant_hdr",
            name = "Vibrant HDR",
            subtitle = "Tajam untuk Reels & Travel",
            category = LutCategory.VIBRANT,
            activeFilterValue = "Vibrant HDR",
            selectedLutValue = "Crisp Travel HDR LUT",
            swatchColorsArgb = listOf(0xFF1A5E8A, 0xFF2EC4B6, 0xFFFF9F1C),
            brightness = 1.04f,
            contrast = 1.18f,
            saturation = 1.28f,
            liftShadows = 0.02f,
            gammaMidtones = 0.05f,
            gainHighlights = 0.10f,
            colorTemperature = 5700,
            colorTint = 0f,
            tempBadge = "5700K"
        ),
        CinematicLutPreset(
            id = "noir_bw",
            name = "Noir 35mm",
            subtitle = "Hitam putih kontras tinggi",
            category = LutCategory.MONO,
            activeFilterValue = "Noir B&W",
            selectedLutValue = "Classic Noir 35mm Monochrome LUT",
            swatchColorsArgb = listOf(0xFF0E0E10, 0xFF5A5A60, 0xFFE5E5EA),
            brightness = 0.99f,
            contrast = 1.26f,
            saturation = 0.0f,
            liftShadows = -0.10f,
            gammaMidtones = 0.06f,
            gainHighlights = 0.12f,
            colorTemperature = 5600,
            colorTint = 0f,
            tempBadge = "Mono"
        ),
        CinematicLutPreset(
            id = "soft_mono",
            name = "Soft Matte B&W",
            subtitle = "Monokrom halus editorial",
            category = LutCategory.MONO,
            activeFilterValue = "B&W Matte",
            selectedLutValue = "Soft Matte Editorial B&W LUT",
            swatchColorsArgb = listOf(0xFF2C2C30, 0xFF7D7D84, 0xFFD1D1D6),
            brightness = 1.04f,
            contrast = 0.95f,
            saturation = 0.0f,
            liftShadows = 0.08f,
            gammaMidtones = -0.02f,
            gainHighlights = -0.04f,
            colorTemperature = 5600,
            colorTint = 0f,
            tempBadge = "Matte"
        )
    )

    fun filterByCategory(category: LutCategory): List<CinematicLutPreset> {
        return if (category == LutCategory.ALL) all
        else all.filter { it.category == category || it.id == "original" }
    }

    fun findMatchingPreset(project: VideoProjectEntity): CinematicLutPreset? {
        return all.firstOrNull { preset ->
            preset.activeFilterValue == project.activeFilter &&
                preset.selectedLutValue == project.selectedLutFilter
        } ?: all.firstOrNull { preset ->
            preset.activeFilterValue == project.activeFilter
        }
    }
}
