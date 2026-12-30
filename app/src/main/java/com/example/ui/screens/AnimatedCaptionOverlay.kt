package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import kotlin.math.abs
import kotlin.math.sin

/**
 * Stylized, time-synchronized caption renderer driven by [progress] in `0f..1f`.
 * Supports Karaoke Pop, Bounce, Typewriter, Cyberpunk Neon Frame, Berita TV, and Klasik styles.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StylizedAnimatedCaptionContent(
    text: String,
    styleKey: String,
    progress: Float,
    overlayAlpha: Float = 1f,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val safeProgress = progress.coerceIn(0f, 1f)
    val words = remember(text) {
        text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    }

    when {
        styleKey.contains("Karaoke", ignoreCase = true) -> {
            val activeIndex = if (words.isEmpty()) 0 else {
                (safeProgress * words.size).toInt().coerceIn(0, words.lastIndex)
            }
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.72f * overlayAlpha))
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) NeonCyan else Color.White.copy(alpha = 0.16f * overlayAlpha),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    words.forEachIndexed { idx, word ->
                        val isActive = idx == activeIndex
                        val isSpoken = idx < activeIndex
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    val pop = if (isActive) 1.12f else 1f
                                    scaleX = pop
                                    scaleY = pop
                                }
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    if (isActive) NeonCyan.copy(alpha = 0.92f * overlayAlpha)
                                    else Color.Transparent
                                )
                                .padding(horizontal = if (isActive) 4.dp else 1.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = word,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = when {
                                    isActive -> Color.Black.copy(alpha = overlayAlpha)
                                    isSpoken -> Color.White.copy(alpha = 0.95f * overlayAlpha)
                                    else -> Color.White.copy(alpha = 0.52f * overlayAlpha)
                                }
                            )
                        }
                    }
                }
            }
        }

        styleKey.contains("Bounce", ignoreCase = true) -> {
            val activeIndex = if (words.isEmpty()) 0 else {
                (safeProgress * words.size).toInt().coerceIn(0, words.lastIndex)
            }
            val wordWindow = if (words.isEmpty()) 1f else 1f / words.size
            val localT = ((safeProgress - activeIndex * wordWindow) / wordWindow).coerceIn(0f, 1f)
            val bounceLift = -abs(sin(localT * Math.PI)).toFloat() * 6f

            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.48f * overlayAlpha))
                    .border(
                        width = if (isSelected) 1.5.dp else 0.dp,
                        color = if (isSelected) NeonCyan else Color.Transparent,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    words.forEachIndexed { idx, word ->
                        val isActive = idx == activeIndex
                        val isRevealed = idx <= activeIndex
                        Text(
                            text = word.uppercase(),
                            style = TextStyle(
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.9f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 6f
                                )
                            ),
                            color = when {
                                isActive -> Color(0xFFFFD166).copy(alpha = overlayAlpha)
                                isRevealed -> Color.White.copy(alpha = overlayAlpha)
                                else -> Color.White.copy(alpha = 0.28f * overlayAlpha)
                            },
                            modifier = Modifier.graphicsLayer {
                                translationY = if (isActive) bounceLift else 0f
                                val sc = if (isActive) 1.16f else 1f
                                scaleX = sc
                                scaleY = sc
                            }
                        )
                    }
                }
            }
        }

        styleKey.contains("Typewriter", ignoreCase = true) -> {
            val revealCount = (text.length * safeProgress.coerceAtLeast(0.1f)).toInt()
                .coerceIn(0, text.length)
            val showCursor = (safeProgress < 0.98f) && ((safeProgress * 12f).toInt() % 2 == 0)
            val rendered = text.take(revealCount) + if (showCursor) "▌" else ""

            Surface(
                modifier = modifier,
                color = Color(0xFF0B0D14).copy(alpha = 0.84f * overlayAlpha),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) NeonCyan else NeonPurple.copy(alpha = 0.55f * overlayAlpha)
                )
            ) {
                Text(
                    text = rendered,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = overlayAlpha),
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        styleKey.contains("Cyberpunk", ignoreCase = true) -> {
            Surface(
                modifier = modifier,
                color = Color.Black.copy(alpha = 0.88f * overlayAlpha),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.3.dp,
                    color = NeonCyan.copy(alpha = (if (isSelected) 1f else 0.82f) * overlayAlpha)
                )
            ) {
                Text(
                    text = text.uppercase(),
                    style = TextStyle(
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 0.8.sp,
                        shadow = Shadow(
                            color = NeonCyan.copy(alpha = 0.6f),
                            offset = Offset.Zero,
                            blurRadius = 10f
                        )
                    ),
                    color = Color.White.copy(alpha = overlayAlpha),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        styleKey.contains("Berita", ignoreCase = true) -> {
            Surface(
                modifier = modifier,
                color = Color(0xFFFBC02D).copy(alpha = overlayAlpha),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) NeonCyan else Color.Black.copy(alpha = 0.7f * overlayAlpha)
                )
            ) {
                Text(
                    text = text.uppercase(),
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.4.sp,
                    color = Color.Black.copy(alpha = overlayAlpha),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                )
            }
        }

        else -> {
            Surface(
                modifier = modifier,
                color = Color.Black.copy(alpha = 0.72f * overlayAlpha),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) NeonCyan else NeonPurple.copy(alpha = 0.65f * overlayAlpha)
                )
            ) {
                Text(
                    text = text,
                    fontFamily = BodyFontFamily,
                    color = Color.White.copy(alpha = overlayAlpha),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
