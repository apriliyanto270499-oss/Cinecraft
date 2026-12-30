package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import com.example.data.VideoProjectEntity
import com.example.editor.EasingCurvePresets
import com.example.editor.TextOverlayEngine
import com.example.editor.TextOverlayItem
import com.example.editor.TimelineClip
import com.example.editor.formatTimecode
import com.example.ui.theme.AccentRed
import com.example.ui.theme.CinematicBorder
import com.example.ui.theme.CinematicTextPrimary
import com.example.ui.theme.CinematicTextSecondary
import com.example.ui.theme.MonoTimecodeStyle
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun FullscreenPreviewOverlay(
    project: VideoProjectEntity,
    exoPlayer: ExoPlayer,
    hasAnyVideo: Boolean,
    clips: List<TimelineClip> = emptyList(),
    textOverlays: List<TextOverlayItem>,
    playheadMs: Long,
    totalTimelineMs: Long,
    activeClipIndex: Int,
    totalClipCount: Int,
    isPlaying: Boolean,
    isMuted: Boolean,
    onTogglePlay: () -> Unit,
    onToggleMute: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onZoomChange: (Float) -> Unit,
    onResetZoom: () -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    var controlsVisible by remember { mutableStateOf(true) }
    var isScrubbing by remember { mutableStateOf(false) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var interactionTick by remember { mutableStateOf(0) }

    // Auto-hide HUD while playing after a short idle window, keeping controls visible when paused or scrubbing.
    LaunchedEffect(isPlaying, controlsVisible, isScrubbing, interactionTick) {
        if (isPlaying && controlsVisible && !isScrubbing) {
            delay(3500L)
            controlsVisible = false
        }
    }

    val activeTextOverlays = remember(textOverlays, playheadMs) {
        TextOverlayEngine.activeOverlaysAt(textOverlays, playheadMs)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged { canvasSize = it }
            .pointerInput(hasAnyVideo) {
                if (hasAnyVideo) {
                    detectTransformGestures { _, _, zoom, _ ->
                        if (abs(zoom - 1f) > 0.005f) {
                            onZoomChange(zoom)
                            controlsVisible = true
                            interactionTick++
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        controlsVisible = !controlsVisible
                        if (controlsVisible) interactionTick++
                    },
                    onDoubleTap = {
                        if (hasAnyVideo) {
                            onTogglePlay()
                            controlsVisible = true
                            interactionTick++
                        }
                    }
                )
            }
            .testTag("fullscreen_preview_container")
    ) {
        // Video Surface
        if (hasAnyVideo) {
            ContentFrame(
                player = exoPlayer,
                surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
            CinematicTransitionOverlay(
                transitionEffect = project.transitionEffect,
                clips = clips,
                playheadMs = playheadMs
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada video untuk diputar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CinematicTextSecondary
                )
            }
        }

        // Mask border preview
        val overlayAlpha = project.keyframeOpacity.coerceIn(0.15f, 1.0f)
        val timelineProgress = (playheadMs.toFloat() / totalTimelineMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
        val easedTimelineFactor = EasingCurvePresets.evaluateByLabel(project.keyframeInterpolation, timelineProgress)
        if (project.maskShape != "None" && project.layerPiPVisible) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(
                        x = (project.keyframePositionX * 0.6f * easedTimelineFactor).dp,
                        y = (project.keyframePositionY * 0.6f * easedTimelineFactor).dp
                    )
                    .size(260.dp, 174.dp)
                    .border(
                        BorderStroke(
                            1.5.dp,
                            if (project.maskInverted) NeonPurple.copy(alpha = 0.85f * overlayAlpha)
                            else NeonCyan.copy(alpha = 0.85f * overlayAlpha)
                        ),
                        shape = if (project.maskShape == "Radial Vignette") CircleShape else RoundedCornerShape(8.dp)
                    )
            )
        }

        // Cinematic Letterbox Bars
        val topBarHeight = when (project.cinematicLetterboxBars) {
            "2.39:1 CinemaScope" -> 42.dp
            "1.85:1 VistaVision" -> 22.dp
            else -> 0.dp
        }
        if (topBarHeight > 0.dp) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topBarHeight)
                    .align(Alignment.TopCenter)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (project.cinematicLetterboxBars == "2.39:1 CinemaScope") {
                    Text(
                        text = "2.39:1 CINEMASCOPE",
                        color = Color.Gray.copy(alpha = 0.5f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(topBarHeight)
                    .align(Alignment.BottomCenter)
                    .background(Color.Black)
            )
        } else if (project.cinematicLetterboxBars == "4:3 Classic Academy") {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(42.dp)
                    .align(Alignment.CenterStart)
                    .background(Color.Black)
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(42.dp)
                    .align(Alignment.CenterEnd)
                    .background(Color.Black)
            )
        }

        // Stylized Animated Text & Caption Overlays
        if (project.layerTextVisible) {
            activeTextOverlays.forEach { textItem ->
                val pxOffsetX = (textItem.posXFraction * canvasSize.width).roundToInt()
                val pxOffsetY = (textItem.posYFraction * canvasSize.height).roundToInt()
                val entranceProgress = ((playheadMs - textItem.startMs).toFloat() / 650f).coerceIn(0f, 1f)
                val easedEntrance = EasingCurvePresets.evaluateByLabel(project.keyframeInterpolation, entranceProgress)
                val textEntranceScale = 0.85f + (0.15f * easedEntrance)
                val segmentDurationMs = (textItem.endMs - textItem.startMs).coerceAtLeast(400L)
                val segmentProgress = ((playheadMs - textItem.startMs).toFloat() / segmentDurationMs).coerceIn(0f, 1f)

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(pxOffsetX, pxOffsetY) }
                        .graphicsLayer {
                            scaleX = textEntranceScale
                            scaleY = textEntranceScale
                            alpha = easedEntrance.coerceIn(0.25f, 1f)
                        }
                        .widthIn(max = 420.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    StylizedAnimatedCaptionContent(
                        text = textItem.text,
                        styleKey = textItem.style,
                        progress = segmentProgress,
                        overlayAlpha = overlayAlpha,
                        isSelected = false
                    )
                }
            }
        }

        // Top Bar Controls
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.82f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CinematicTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(project.aspectRatio)
                            if (totalClipCount > 0) {
                                append(" · Klip ${activeClipIndex + 1}/$totalClipCount")
                            }
                            if (project.activeFilter != "Original" && project.activeFilter != "Normal") {
                                append(" · ${project.activeFilter}")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (abs(project.zoomScale - 1.0f) > 0.03f) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.75.dp, NeonCyan.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onResetZoom()
                                interactionTick++
                            }
                            .testTag("fullscreen_reset_zoom_btn")
                    ) {
                        Text(
                            text = "${String.format("%.2fx", project.zoomScale)} Reset",
                            style = MonoTimecodeStyle.copy(fontSize = 10.sp),
                            color = NeonCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        onToggleMute()
                        interactionTick++
                    },
                    modifier = Modifier.testTag("fullscreen_mute_btn")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
                        contentDescription = if (isMuted) "Aktifkan suara" else "Bisukan",
                        tint = if (isMuted) AccentRed else CinematicTextPrimary
                    )
                }

                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("exit_fullscreen_preview_btn")
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = CircleShape,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.FullscreenExit,
                                contentDescription = "Keluar layar penuh",
                                tint = NeonCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Center Play/Pause Button (when controls visible or paused)
        AnimatedVisibility(
            visible = hasAnyVideo && (controlsVisible || !isPlaying),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.62f),
                border = BorderStroke(1.25.dp, NeonCyan.copy(alpha = 0.8f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(68.dp)
                    .clip(CircleShape)
                    .clickable {
                        onTogglePlay()
                        controlsVisible = true
                        interactionTick++
                    }
                    .testTag("fullscreen_center_play_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = if (isPlaying) "Jeda" else "Putar",
                        tint = NeonCyan,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        // Bottom Transport Scrubber & Controls
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.86f))
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Slider(
                    value = playheadMs.toFloat().coerceIn(0f, totalTimelineMs.toFloat().coerceAtLeast(1000f)),
                    onValueChange = {
                        isScrubbing = true
                        interactionTick++
                        onSeekTo(it.toLong())
                    },
                    onValueChangeFinished = {
                        isScrubbing = false
                        interactionTick++
                    },
                    valueRange = 0f..totalTimelineMs.toFloat().coerceAtLeast(1000f),
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyan,
                        activeTrackColor = NeonCyan,
                        inactiveTrackColor = CinematicBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fullscreen_seek_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${formatTimecode(playheadMs)} / ${formatTimecode(totalTimelineMs)}",
                        style = MonoTimecodeStyle.copy(fontSize = 12.sp),
                        color = NeonCyan
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                onSeekTo(playheadMs - 1000L)
                                interactionTick++
                            },
                            modifier = Modifier.testTag("fullscreen_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SkipPrevious,
                                contentDescription = "Mundur 1 detik",
                                tint = CinematicTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = {
                                onTogglePlay()
                                interactionTick++
                            },
                            modifier = Modifier.testTag("fullscreen_play_btn")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(NeonCyan, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = if (isPlaying) "Jeda" else "Putar",
                                    tint = Color.Black,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = {
                                onSeekTo(playheadMs + 1000L)
                                interactionTick++
                            },
                            modifier = Modifier.testTag("fullscreen_forward_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SkipNext,
                                contentDescription = "Maju 1 detik",
                                tint = CinematicTextPrimary
                            )
                        }
                    }

                    IconButton(
                        onClick = onExit,
                        modifier = Modifier.testTag("fullscreen_exit_bottom_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FullscreenExit,
                            contentDescription = "Tutup layar penuh",
                            tint = CinematicTextSecondary
                        )
                    }
                }
            }
        }
    }
}
