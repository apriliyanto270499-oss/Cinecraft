package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.editor.EasingCurvePreset
import com.example.editor.EasingCurvePresets
import com.example.ui.theme.CinematicBorder
import com.example.ui.theme.CinematicCard
import com.example.ui.theme.CinematicSurface
import com.example.ui.theme.CinematicTextPrimary
import com.example.ui.theme.CinematicTextSecondary
import com.example.ui.theme.MonoTimecodeStyle
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import kotlinx.coroutines.delay

@Composable
fun EasingCurveInspector(
    selectedLabel: String,
    onSelectCurve: (EasingCurvePreset) -> Unit,
    modifier: Modifier = Modifier
) {
    val activePreset = remember(selectedLabel) { EasingCurvePresets.findByLabel(selectedLabel) }
    val progressAnim = remember { Animatable(0f) }
    var replayToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(activePreset.id, replayToken) {
        progressAnim.snapTo(0f)
        delay(120L)
        progressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1150, easing = LinearEasing)
        )
    }

    val rawProgress = progressAnim.value
    val easedValue = activePreset.evaluate(rawProgress)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Kurva Easing Animasi",
                    style = MaterialTheme.typography.titleSmall,
                    color = CinematicTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = activePreset.shortDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = CinematicTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { replayToken++ },
                modifier = Modifier.testTag("easing_replay_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Replay,
                    contentDescription = "Putar ulang pratinjau kurva",
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Visual Curve Graph + Live Motion Preview Track
        Surface(
            color = CinematicCard,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CinematicBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Live Mathematical Curve Plot
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CinematicSurface)
                        .padding(8.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val gridColor = Color.White.copy(alpha = 0.08f)

                        // Gridlines
                        for (i in 1..3) {
                            val gx = w * (i / 4f)
                            val gy = h * (i / 4f)
                            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                            drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                        }

                        // Reference linear diagonal (dashed)
                        drawLine(
                            color = Color.White.copy(alpha = 0.22f),
                            start = Offset(0f, h),
                            end = Offset(w, 0f),
                            strokeWidth = 1.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                        )

                        // Active Easing Curve Path
                        val samples = 48
                        val path = Path()
                        for (i in 0..samples) {
                            val t = i / samples.toFloat()
                            val yVal = activePreset.evaluate(t).coerceIn(-0.08f, 1.08f)
                            val px = t * w
                            val py = h - (yVal * h)
                            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        }
                        drawPath(
                            path = path,
                            color = NeonCyan,
                            style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )

                        // Animated traveling marker dot
                        val dotX = rawProgress * w
                        val dotY = h - (easedValue.coerceIn(-0.08f, 1.08f) * h)
                        drawCircle(
                            color = NeonPurple.copy(alpha = 0.45f),
                            radius = 9f,
                            center = Offset(dotX, dotY)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4.5f,
                            center = Offset(dotX, dotY)
                        )
                    }
                }

                // Live Linear Motion Track demonstrating the curve feel
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = activePreset.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = CinematicSurface,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.75.dp, CinematicBorder)
                        ) {
                            Text(
                                text = activePreset.formulaTag,
                                style = MonoTimecodeStyle.copy(fontSize = 10.sp),
                                color = CinematicTextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Motion Rail
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                    ) {
                        val railY = size.height / 2f
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.12f),
                            topLeft = Offset(0f, railY - 3f),
                            size = Size(size.width, 6f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        val pad = 12f
                        val travelWidth = (size.width - pad * 2f).coerceAtLeast(1f)
                        val puckX = pad + (travelWidth * easedValue).coerceIn(-pad * 0.4f, travelWidth + pad * 0.4f)
                        drawLine(
                            color = NeonCyan.copy(alpha = 0.65f),
                            start = Offset(pad, railY),
                            end = Offset(puckX, railY),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = NeonCyan,
                            radius = 10f,
                            center = Offset(puckX, railY)
                        )
                        drawCircle(
                            color = Color.Black,
                            radius = 4f,
                            center = Offset(puckX, railY)
                        )
                    }

                    Text(
                        text = "Pratinjau gerak (${(rawProgress * 100).toInt()}%) · Efek diterapkan saat video diputar",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = CinematicTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Scrollable Preset Cards with Mini Sparkline Curve Icons
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(EasingCurvePresets.all, key = { it.id }) { preset ->
                val isSelected = activePreset.id == preset.id
                Surface(
                    color = if (isSelected) NeonCyan.copy(alpha = 0.14f) else CinematicCard,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) NeonCyan else CinematicBorder
                    ),
                    modifier = Modifier
                        .width(90.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            onSelectCurve(preset)
                            replayToken++
                        }
                        .testTag("easing_preset_${preset.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Canvas(
                            modifier = Modifier
                                .size(width = 44.dp, height = 24.dp)
                        ) {
                            val w = size.width
                            val h = size.height
                            val path = Path()
                            val steps = 24
                            for (i in 0..steps) {
                                val t = i / steps.toFloat()
                                val yVal = preset.evaluate(t).coerceIn(-0.08f, 1.08f)
                                val px = t * w
                                val py = h - (yVal * h)
                                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                            }
                            drawPath(
                                path = path,
                                color = if (isSelected) NeonCyan else CinematicTextSecondary,
                                style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) NeonCyan else CinematicTextPrimary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
