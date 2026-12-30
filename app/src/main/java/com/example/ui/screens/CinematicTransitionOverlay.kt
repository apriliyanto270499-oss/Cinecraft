package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.editor.TimelineClip
import com.example.ui.theme.NeonCyan
import kotlin.math.abs

@Composable
fun CinematicTransitionOverlay(
    transitionEffect: String,
    clips: List<TimelineClip>,
    playheadMs: Long,
    transitionWindowMs: Long = 750L,
    modifier: Modifier = Modifier
) {
    if (clips.size < 2) return
    val eff = transitionEffect.trim()
    if (eff.equals("Cut", ignoreCase = true) || eff.equals("None", ignoreCase = true) || eff.isBlank()) return

    val halfWindow = transitionWindowMs / 2L
    var currentSeamMs: Long? = null
    var seamAccumMs = 0L

    for (i in 0 until clips.size - 1) {
        seamAccumMs += clips[i].effectiveDurationMs
        if (abs(playheadMs - seamAccumMs) <= halfWindow) {
            currentSeamMs = seamAccumMs
            break
        }
    }

    val activeSeam = currentSeamMs ?: return
    val dist = abs(playheadMs - activeSeam).toFloat()
    val intensity = (1f - (dist / halfWindow.toFloat())).coerceIn(0f, 1f)
    if (intensity <= 0.01f) return

    Box(modifier = modifier.fillMaxSize()) {
        when {
            eff.contains("Dissolve", ignoreCase = true) -> {
                // Soft cinematic cross-dissolve dip overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.52f * intensity))
                )
            }
            eff.contains("Fade Black", ignoreCase = true) || eff.contains("Black", ignoreCase = true) -> {
                // Dip to Black
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = (intensity * 0.94f).coerceIn(0f, 1f)))
                )
            }
            eff.contains("Light Leak", ignoreCase = true) || eff.contains("Flash", ignoreCase = true) -> {
                // Warm anamorphic light leak flare flash bloom
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFD54F).copy(alpha = (intensity * 0.88f).coerceIn(0f, 1f)),
                                    Color(0xFFFF7043).copy(alpha = (intensity * 0.65f).coerceIn(0f, 1f)),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
            eff.contains("Glitch", ignoreCase = true) -> {
                // Digital RGB Glitch scanline slice bands
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.35f)
                            .background(Color(0xFF00E5FF).copy(alpha = 0.45f * intensity))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.30f)
                            .background(Color(0xFFE040FB).copy(alpha = 0.45f * intensity))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.35f)
                            .background(Color.White.copy(alpha = 0.35f * intensity))
                    )
                }
            }
            eff.contains("Wipe", ignoreCase = true) -> {
                // Linear wipe curtain sweep from left to right
                val normPos = ((playheadMs - (activeSeam - halfWindow)).toFloat() / transitionWindowMs.toFloat()).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = normPos)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.75f),
                                    NeonCyan.copy(alpha = 0.85f * intensity),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
            eff.contains("Zoom", ignoreCase = true) || eff.contains("Blur", ignoreCase = true) -> {
                // Zoom punch & radial blur vignette
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xFF18FFFF).copy(alpha = 0.35f * intensity),
                                    Color.Black.copy(alpha = 0.65f * intensity)
                                )
                            )
                        )
                )
            }
            else -> {
                // Subtle default blend dip
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f * intensity))
                )
            }
        }
    }
}
