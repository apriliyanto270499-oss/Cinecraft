package com.example.editor

import kotlin.math.pow

data class EasingCurvePreset(
    val id: String,
    val name: String,
    val storageLabel: String,
    val shortDescription: String,
    val formulaTag: String,
    val evaluate: (Float) -> Float
)

object EasingCurvePresets {
    private val easeOutBounce: (Float) -> Float = { x ->
        val n1 = 7.5625f
        val d1 = 2.75f
        val t = x.coerceIn(0f, 1f)
        when {
            t < 1f / d1 -> n1 * t * t
            t < 2f / d1 -> {
                val u = t - 1.5f / d1
                n1 * u * u + 0.75f
            }
            t < 2.5f / d1 -> {
                val u = t - 2.25f / d1
                n1 * u * u + 0.9375f
            }
            else -> {
                val u = t - 2.625f / d1
                n1 * u * u + 0.984375f
            }
        }
    }

    val all: List<EasingCurvePreset> = listOf(
        EasingCurvePreset(
            id = "linear",
            name = "Linear",
            storageLabel = "Linear Precision",
            shortDescription = "Kecepatan konstan dari awal sampai akhir.",
            formulaTag = "t",
            evaluate = { it.coerceIn(0f, 1f) }
        ),
        EasingCurvePreset(
            id = "ease_in",
            name = "Ease In",
            storageLabel = "Ease In Cubic",
            shortDescription = "Mulai perlahan lalu melaju cepat ke target.",
            formulaTag = "t³",
            evaluate = {
                val t = it.coerceIn(0f, 1f)
                t * t * t
            }
        ),
        EasingCurvePreset(
            id = "ease_out",
            name = "Ease Out",
            storageLabel = "Ease Out Cubic",
            shortDescription = "Meluncur cepat lalu mendarat sangat halus.",
            formulaTag = "1-(1-t)³",
            evaluate = {
                val t = it.coerceIn(0f, 1f)
                1f - (1f - t).pow(3)
            }
        ),
        EasingCurvePreset(
            id = "smooth",
            name = "Smooth",
            storageLabel = "Smooth Bezier S-Curve",
            shortDescription = "Halus di awal dan di akhir (Ease In-Out).",
            formulaTag = "S-Curve",
            evaluate = {
                val t = it.coerceIn(0f, 1f)
                if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).pow(3) / 2f
            }
        ),
        EasingCurvePreset(
            id = "exponential",
            name = "Exponential",
            storageLabel = "Exponential Punch",
            shortDescription = "Akselerasi tajam dramatis untuk zoom & reveal.",
            formulaTag = "1-2⁻¹⁰ᵗ",
            evaluate = {
                val t = it.coerceIn(0f, 1f)
                if (t >= 1f) 1f else 1f - 2f.pow(-10f * t)
            }
        ),
        EasingCurvePreset(
            id = "bounce",
            name = "Bounce",
            storageLabel = "Bounce Elastic",
            shortDescription = "Memantul lembut saat tiba di posisi akhir.",
            formulaTag = "Bounce",
            evaluate = easeOutBounce
        )
    )

    fun findByLabel(label: String): EasingCurvePreset {
        return all.firstOrNull { it.storageLabel.equals(label, ignoreCase = true) }
            ?: when {
                label.contains("Bounce", ignoreCase = true) || label.contains("Elastic", ignoreCase = true) ->
                    all.first { it.id == "bounce" }
                label.contains("Exp", ignoreCase = true) ->
                    all.first { it.id == "exponential" }
                label.contains("Ease In", ignoreCase = true) || label.contains("Ease-In", ignoreCase = true) -> {
                    if (label.contains("Out", ignoreCase = true)) all.first { it.id == "smooth" }
                    else all.first { it.id == "ease_in" }
                }
                label.contains("Ease Out", ignoreCase = true) ->
                    all.first { it.id == "ease_out" }
                label.contains("Linear", ignoreCase = true) ->
                    all.first { it.id == "linear" }
                else -> all.first { it.id == "smooth" }
            }
    }

    fun evaluateByLabel(label: String, progress: Float): Float {
        return findByLabel(label).evaluate(progress)
    }
}
