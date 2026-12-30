package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.VideoProjectEntity
import com.example.editor.TextOverlayEngine
import com.example.editor.TextOverlayItem
import com.example.editor.TimelineClip
import com.example.editor.TimelineEngine
import com.example.editor.formatTimecode
import com.example.ui.theme.AccentRed
import com.example.ui.theme.CinematicBorder
import com.example.ui.theme.CinematicCard
import com.example.ui.theme.CinematicSurface
import com.example.ui.theme.CinematicTextPrimary
import com.example.ui.theme.CinematicTextSecondary
import com.example.ui.theme.MonoTimecodeStyle
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.util.TimelineMediaExtractor
import kotlin.math.roundToInt

@Composable
fun EnhancedTimelineContent(
    project: VideoProjectEntity,
    clips: List<TimelineClip>,
    textOverlays: List<TextOverlayItem>,
    selectedClipId: String?,
    selectedTextOverlayId: String?,
    playheadMs: Long,
    totalTimelineMs: Long,
    sourceMediaDurationMs: Long,
    isMuted: Boolean,
    isImportingVideo: Boolean,
    activeLayerCount: Int,
    timelineZoom: Float,
    onTimelineZoomChange: (Float) -> Unit,
    onSeekPlayhead: (Long) -> Unit,
    onSelectClip: (String?) -> Unit,
    onUpdateClipsLive: (List<TimelineClip>) -> Unit,
    onCommitClips: (List<TimelineClip>) -> Unit,
    onImportMainVideo: () -> Unit,
    onAppendVideo: () -> Unit,
    onOpenLayers: () -> Unit,
    onOpenTransitions: () -> Unit,
    onToggleTextVisibility: () -> Unit,
    onSelectTextOverlay: (TextOverlayItem?) -> Unit,
    onToggleMute: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val verticalScrollState = rememberScrollState()
    val hasTimelineVideo = !project.videoUri.isNullOrBlank() || clips.any { it.sourceUri.isNotBlank() }
    val safeTotalMs = totalTimelineMs.coerceAtLeast(1000L)

    // Pack overlapping text overlays into separate clean stacked lanes (T1, T2, T3, ...)
    val textLanes: List<List<TextOverlayItem>> = remember(textOverlays) {
        if (textOverlays.isEmpty()) {
            listOf(emptyList())
        } else {
            val sorted = textOverlays.sortedBy { it.startMs }
            val lanes = mutableListOf<MutableList<TextOverlayItem>>()
            sorted.forEach { item ->
                val targetLane = lanes.firstOrNull { lane ->
                    val lastEnd = lane.last().endMs
                    item.startMs >= lastEnd
                }
                if (targetLane != null) {
                    targetLane.add(item)
                } else {
                    lanes.add(mutableListOf(item))
                }
            }
            lanes
        }
    }

    // Real audio waveform extraction (prefers custom background music if attached, else main video audio)
    val waveformSourceUri = remember(project.audioTrackUri, project.videoUri) {
        project.audioTrackUri?.takeIf { it.isNotBlank() } ?: project.videoUri.orEmpty()
    }
    var waveformSamples by remember(waveformSourceUri) { mutableStateOf<List<Float>>(emptyList()) }
    LaunchedEffect(waveformSourceUri) {
        waveformSamples = if (waveformSourceUri.isNotBlank()) {
            TimelineMediaExtractor.extractAudioWaveform(context, waveformSourceUri, barCount = 56)
        } else {
            emptyList()
        }
    }

    // Clip drag-to-reorder state
    var draggingClipId by remember { mutableStateOf<String?>(null) }
    var dragAccumulatedPx by remember { mutableFloatStateOf(0f) }
    var clipWidthsPx by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val currentClips by rememberUpdatedState(clips)

    val zoomLevels = remember { listOf(1f, 2f, 4f) }
    val nextZoomLabel = "${timelineZoom.toInt()}x"

    Column(modifier = modifier.fillMaxSize()) {
        // Header Bar: Live Zoom (1x/2x/4x) + Quick Filter Badge + Layer Shortcut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = CinematicSurface,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.75.dp, CinematicBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            val idx = zoomLevels.indexOfFirst { it == timelineZoom }.takeIf { it >= 0 } ?: 0
                            val next = zoomLevels[(idx + 1) % zoomLevels.size]
                            onTimelineZoomChange(next)
                        }
                        .testTag("timeline_zoom_cycle_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (timelineZoom >= 4f) Icons.Outlined.ZoomOut else Icons.Outlined.ZoomIn,
                            contentDescription = "Zoom timeline",
                            tint = NeonCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Zoom $nextZoomLabel",
                            style = MonoTimecodeStyle.copy(fontSize = 10.sp),
                            color = CinematicTextPrimary
                        )
                    }
                }

                if (draggingClipId != null) {
                    Text(
                        text = "Lepas untuk menukar posisi",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        maxLines = 1
                    )
                } else {
                    Text(
                        text = "Tahan klip untuk geser",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CinematicTextSecondary.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = CinematicSurface,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.75.dp, CinematicBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenFilters)
                        .testTag("timeline_filter_shortcut_btn")
                ) {
                    Text(
                        text = if (project.layerVfxVisible) project.activeFilter else "Asli",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (project.layerVfxVisible) NeonCyan else CinematicTextSecondary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = CinematicSurface,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.8.dp, NeonCyan.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenLayers)
                        .testTag("timeline_layers_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Layers,
                            contentDescription = "Kelola layer",
                            tint = NeonCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Layer ($activeLayerCount/5)",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Main Track Area: Pinned Timecode Ruler + Vertically Scrollable Multi-Layer Body
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val gutterWidth = 34.dp
            val gutterGap = 6.dp
            val viewportWidth = (maxWidth - gutterWidth - gutterGap).coerceAtLeast(120.dp)
            val contentWidth = viewportWidth * timelineZoom.coerceAtLeast(1f)
            val contentWidthPx = with(density) { contentWidth.toPx().coerceAtLeast(1f) }
            val playheadFraction = (playheadMs.toFloat() / safeTotalMs.toFloat()).coerceIn(0f, 1f)
            val playheadOffset = (contentWidth - 2.dp) * playheadFraction

            // Auto-follow playhead slightly when zoomed
            LaunchedEffect(playheadMs, timelineZoom) {
                if (timelineZoom > 1f) {
                    val playheadX = playheadFraction * contentWidthPx
                    val viewPx = with(density) { viewportWidth.toPx() }
                    val targetScroll = (playheadX - viewPx * 0.5f).coerceIn(0f, (contentWidthPx - viewPx).coerceAtLeast(0f))
                    if (kotlin.math.abs(scrollState.value - targetScroll) > viewPx * 0.35f) {
                        scrollState.animateScrollTo(targetScroll.roundToInt())
                    }
                }
            }

            Column(modifier = Modifier.fillMaxSize()) {
                // PINNED TOP ROW: Timecode Ruler (always stays visible while scrolling vertically!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(gutterWidth)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${2 + textLanes.size + 1}L",
                            style = MonoTimecodeStyle.copy(fontSize = 8.sp),
                            color = CinematicTextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(gutterGap))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .horizontalScroll(scrollState, enabled = draggingClipId == null)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(contentWidth)
                                .fillMaxHeight()
                        ) {
                            val tickCount = (3 * timelineZoom.toInt()).coerceIn(3, 12)
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(safeTotalMs, contentWidthPx) {
                                        detectTapGestures { offset ->
                                            val frac = (offset.x / contentWidthPx).coerceIn(0f, 1f)
                                            onSeekPlayhead((frac * safeTotalMs).toLong())
                                        }
                                    }
                                    .pointerInput(safeTotalMs, contentWidthPx) {
                                        detectHorizontalDragGestures { change, _ ->
                                            change.consume()
                                            val frac = (change.position.x / contentWidthPx).coerceIn(0f, 1f)
                                            onSeekPlayhead((frac * safeTotalMs).toLong())
                                        }
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 0..tickCount) {
                                    val markMs = (safeTotalMs * (i.toFloat() / tickCount.toFloat())).toLong()
                                    Text(
                                        text = formatTimecode(markMs),
                                        style = MonoTimecodeStyle.copy(fontSize = 9.sp),
                                        color = if (markMs <= playheadMs) NeonCyan else CinematicTextSecondary.copy(alpha = 0.7f),
                                        maxLines = 1
                                    )
                                }
                            }
                            // Playhead knob pinned on ruler
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = (playheadOffset - 4.dp).coerceAtLeast(0.dp))
                                    .size(9.dp)
                                    .background(NeonCyan, CircleShape)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // VERTICALLY SCROLLABLE MULTI-LAYER BODY (gutter + tracks scroll together!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(verticalScrollState, enabled = draggingClipId == null)
                    ) {
                        // Left Control Gutter (locked 1:1 with each track height)
                        Column(
                            modifier = Modifier.width(gutterWidth),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // V1 label
                            Box(
                                modifier = Modifier
                                    .width(30.dp)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CinematicSurface)
                                    .border(0.5.dp, CinematicBorder, RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("V1", style = MonoTimecodeStyle.copy(fontSize = 9.sp), color = NeonCyan)
                            }

                            // T1..Tn Text lane labels / visibility toggle on T1
                            textLanes.forEachIndexed { laneIdx, _ ->
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(gutterWidth)
                                        .height(36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (laneIdx == 0) {
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(30.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (project.layerTextVisible) NeonPurple.copy(alpha = 0.22f) else CinematicSurface)
                                                .border(0.5.dp, CinematicBorder, RoundedCornerShape(6.dp))
                                                .clickable(onClick = onToggleTextVisibility)
                                                .testTag("timeline_text_visibility_btn"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (project.layerTextVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                                contentDescription = "Tampilkan atau sembunyikan teks",
                                                tint = if (project.layerTextVisible) NeonPurple else CinematicTextSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(NeonPurple.copy(alpha = 0.14f))
                                                .border(0.5.dp, CinematicBorder, RoundedCornerShape(6.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("T${laneIdx + 1}", style = MonoTimecodeStyle.copy(fontSize = 9.sp), color = NeonPurple)
                                        }
                                    }
                                }
                            }

                            // FX / LUT lane label
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(30.dp)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (project.layerVfxVisible) NeonCyan.copy(alpha = 0.14f) else CinematicSurface)
                                    .border(0.5.dp, CinematicBorder, RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("FX", style = MonoTimecodeStyle.copy(fontSize = 9.sp), color = if (project.layerVfxVisible) NeonCyan else CinematicTextSecondary)
                            }

                            // Audio A1 Mute Toggle
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(gutterWidth)
                                    .height(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (isMuted || project.isAudioMuted) CinematicSurface
                                            else NeonCyan.copy(alpha = 0.16f)
                                        )
                                        .border(0.5.dp, CinematicBorder, RoundedCornerShape(6.dp))
                                        .clickable(onClick = onToggleMute)
                                        .testTag("timeline_audio_mute_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isMuted || project.isAudioMuted) Icons.Outlined.VolumeOff else Icons.Outlined.MusicNote,
                                        contentDescription = "Bisukan atau aktifkan audio",
                                        tint = if (isMuted || project.isAudioMuted) AccentRed else NeonCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        Spacer(modifier = Modifier.width(gutterGap))

                        // Horizontally Scrollable Track Stack (V1 + T1..Tn + FX + A1 + Playhead Line)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(scrollState, enabled = draggingClipId == null)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(contentWidth)
                                    .height(IntrinsicSize.Min)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {

                            // 2. Track V1: Multi-Clip with Real Thumbnails, Inline Transition Pills, Trim Handles, Long-Press Drag Reorder
                            if (!hasTimelineVideo) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(NeonCyan.copy(alpha = 0.10f))
                                        .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .clickable(enabled = !isImportingVideo, onClick = onImportMainVideo)
                                        .testTag("timeline_import_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.Add, contentDescription = "Tambah video", tint = NeonCyan, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Ketuk untuk Memasukkan Video ke Timeline",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NeonCyan
                                        )
                                    }
                                }
                            } else {
                                val hasTransition = project.transitionEffect.isNotBlank() &&
                                    !project.transitionEffect.equals("Cut", ignoreCase = true) &&
                                    !project.transitionEffect.equals("None", ignoreCase = true)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CinematicSurface)
                                        .padding(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    clips.forEachIndexed { idx, clip ->
                                        val isSelected = clip.id == selectedClipId
                                        val isDragging = clip.id == draggingClipId
                                        val clipWeight = (clip.effectiveDurationMs.toFloat() / safeTotalMs.toFloat()).coerceAtLeast(0.08f)
                                        val clipMaxMs = clip.resolvedMaxDurationMs(sourceMediaDurationMs)
                                        val thumbUri = clip.sourceUri.ifBlank { project.videoUri.orEmpty() }
                                        val thumbCount = (2 * timelineZoom.toInt()).coerceIn(2, 6)

                                        var clipThumbs by remember(thumbUri, clip.sourceStartMs, clip.sourceEndMs, thumbCount) {
                                            mutableStateOf<List<Bitmap>>(emptyList())
                                        }
                                        LaunchedEffect(thumbUri, clip.sourceStartMs, clip.sourceEndMs, thumbCount) {
                                            if (thumbUri.isNotBlank()) {
                                                clipThumbs = TimelineMediaExtractor.extractClipThumbnails(
                                                    context = context,
                                                    uriString = thumbUri,
                                                    startMs = clip.sourceStartMs,
                                                    endMs = clip.sourceEndMs,
                                                    frameCount = thumbCount
                                                )
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(clipWeight)
                                                .fillMaxHeight()
                                                .zIndex(if (isDragging) 3f else 0f)
                                                .graphicsLayer {
                                                    if (isDragging) {
                                                        translationX = dragAccumulatedPx
                                                        scaleX = 1.03f
                                                        scaleY = 1.06f
                                                        alpha = 0.92f
                                                    }
                                                }
                                                .onSizeChanged { size ->
                                                    clipWidthsPx = clipWidthsPx + (clip.id to size.width)
                                                }
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isSelected) NeonCyan.copy(alpha = 0.24f) else CinematicCard)
                                                .border(
                                                    width = when {
                                                        isDragging -> 2.dp
                                                        isSelected -> 1.5.dp
                                                        else -> 0.75.dp
                                                    },
                                                    color = when {
                                                        isDragging -> NeonCyan
                                                        isSelected -> NeonCyan
                                                        else -> CinematicBorder
                                                    },
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .pointerInput(clip.id, clips.size) {
                                                    detectDragGesturesAfterLongPress(
                                                        onDragStart = {
                                                            draggingClipId = clip.id
                                                            dragAccumulatedPx = 0f
                                                            onSelectClip(clip.id)
                                                        },
                                                        onDragCancel = {
                                                            draggingClipId = null
                                                            dragAccumulatedPx = 0f
                                                        },
                                                        onDragEnd = {
                                                            draggingClipId = null
                                                            dragAccumulatedPx = 0f
                                                            onCommitClips(currentClips)
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragAccumulatedPx += dragAmount.x
                                                            val listNow = currentClips
                                                            val curIdx = listNow.indexOfFirst { it.id == clip.id }
                                                            val curWidth = (clipWidthsPx[clip.id] ?: 120).coerceAtLeast(48).toFloat()
                                                            val threshold = curWidth * 0.55f
                                                            if (dragAccumulatedPx > threshold && curIdx in 0 until listNow.lastIndex) {
                                                                val reordered = TimelineEngine.moveClip(listNow, clip.id, 1)
                                                                onUpdateClipsLive(reordered)
                                                                dragAccumulatedPx -= curWidth
                                                            } else if (dragAccumulatedPx < -threshold && curIdx > 0) {
                                                                val reordered = TimelineEngine.moveClip(listNow, clip.id, -1)
                                                                onUpdateClipsLive(reordered)
                                                                dragAccumulatedPx += curWidth
                                                            }
                                                        }
                                                    )
                                                }
                                                .clickable {
                                                    onSelectClip(if (isSelected) null else clip.id)
                                                    onSeekPlayhead(TimelineEngine.clipStartOnTimelineMs(clips, clip.id))
                                                }
                                                .testTag("clip_item_$idx")
                                        ) {
                                            // Real Video Thumbnail Strip behind Clip Label
                                            if (clipThumbs.isNotEmpty()) {
                                                Row(modifier = Modifier.fillMaxSize()) {
                                                    clipThumbs.forEach { bmp ->
                                                        Image(
                                                            bitmap = bmp.asImageBitmap(),
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .fillMaxHeight()
                                                        )
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(
                                                            Brush.verticalGradient(
                                                                colors = listOf(
                                                                    Color.Black.copy(alpha = 0.58f),
                                                                    Color.Black.copy(alpha = 0.30f),
                                                                    Color.Black.copy(alpha = 0.65f)
                                                                )
                                                            )
                                                        )
                                                )
                                            }

                                            Row(modifier = Modifier.fillMaxSize()) {
                                                if (isSelected && !isDragging) {
                                                    val currentZoom by rememberUpdatedState(timelineZoom)
                                                    Box(
                                                        modifier = Modifier
                                                            .width(16.dp)
                                                            .fillMaxHeight()
                                                            .background(NeonCyan)
                                                            .pointerInput(clip.id, clipMaxMs) {
                                                                detectHorizontalDragGestures(
                                                                    onDragEnd = { onCommitClips(currentClips) }
                                                                ) { change, dragAmount ->
                                                                    change.consume()
                                                                    val liveClip = currentClips.firstOrNull { it.id == clip.id } ?: return@detectHorizontalDragGestures
                                                                    val deltaMs = (dragAmount * (28f / currentZoom.coerceAtLeast(0.5f))).toLong()
                                                                    val updatedClips = TimelineEngine.trimClip(
                                                                        clips = currentClips,
                                                                        clipId = clip.id,
                                                                        newStartMs = liveClip.sourceStartMs + deltaMs,
                                                                        newEndMs = liveClip.sourceEndMs,
                                                                        maxSourceDurationMs = clipMaxMs
                                                                    )
                                                                    onUpdateClipsLive(updatedClips)
                                                                    onSeekPlayhead(TimelineEngine.clipStartOnTimelineMs(updatedClips, clip.id))
                                                                }
                                                            }
                                                            .testTag("clip_trim_left_handle"),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text("◀", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight()
                                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                                    verticalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = clip.label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = String.format("%.1fs", clip.effectiveDurationMs / 1000f),
                                                            style = MonoTimecodeStyle.copy(fontSize = 9.sp),
                                                            color = if (isSelected) NeonCyan else Color.White.copy(alpha = 0.85f)
                                                        )
                                                        if (clip.speed != 1.0f || clip.isMuted) {
                                                            Text(
                                                                text = buildString {
                                                                    if (clip.speed != 1.0f) append("${clip.speed}x")
                                                                    if (clip.isMuted) {
                                                                        if (isNotEmpty()) append(" ")
                                                                        append("Mute")
                                                                    }
                                                                },
                                                                fontSize = 8.sp,
                                                                color = NeonCyan,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                }

                                                if (isSelected && !isDragging) {
                                                    val currentZoom by rememberUpdatedState(timelineZoom)
                                                    Box(
                                                        modifier = Modifier
                                                            .width(16.dp)
                                                            .fillMaxHeight()
                                                            .background(NeonCyan)
                                                            .pointerInput(clip.id, clipMaxMs) {
                                                                detectHorizontalDragGestures(
                                                                    onDragEnd = { onCommitClips(currentClips) }
                                                                ) { change, dragAmount ->
                                                                    change.consume()
                                                                    val liveClip = currentClips.firstOrNull { it.id == clip.id } ?: return@detectHorizontalDragGestures
                                                                    val deltaMs = (dragAmount * (28f / currentZoom.coerceAtLeast(0.5f))).toLong()
                                                                    val updatedClips = TimelineEngine.trimClip(
                                                                        clips = currentClips,
                                                                        clipId = clip.id,
                                                                        newStartMs = liveClip.sourceStartMs,
                                                                        newEndMs = liveClip.sourceEndMs + deltaMs,
                                                                        maxSourceDurationMs = clipMaxMs
                                                                    )
                                                                    onUpdateClipsLive(updatedClips)
                                                                }
                                                            }
                                                            .testTag("clip_trim_right_handle"),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text("▶", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }

                                        // Inline Transition Pill directly between adjacent clips
                                        if (idx < clips.lastIndex) {
                                            val nextClipId = clips[idx + 1].id
                                            val seamMs = TimelineEngine.clipStartOnTimelineMs(clips, nextClipId)
                                            val isPlayheadAtSeam = kotlin.math.abs(playheadMs - seamMs) <= 400L
                                            Box(
                                                modifier = Modifier
                                                    .width(28.dp)
                                                    .fillMaxHeight()
                                                    .zIndex(2f),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Surface(
                                                    color = when {
                                                        isPlayheadAtSeam -> NeonCyan
                                                        hasTransition -> NeonPurple
                                                        else -> CinematicCard
                                                    },
                                                    shape = RoundedCornerShape(6.dp),
                                                    border = BorderStroke(
                                                        width = if (isPlayheadAtSeam || hasTransition) 1.5.dp else 0.75.dp,
                                                        color = if (isPlayheadAtSeam) Color.White else if (hasTransition) NeonCyan else CinematicBorder
                                                    ),
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .size(26.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .clickable {
                                                            onSeekPlayhead(seamMs)
                                                            onOpenTransitions()
                                                        }
                                                        .testTag("clip_transition_pill_$idx")
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.SwapHoriz,
                                                            contentDescription = "Atur transisi: ${project.transitionEffect}",
                                                            tint = when {
                                                                isPlayheadAtSeam -> Color.Black
                                                                hasTransition -> Color.White
                                                                else -> CinematicTextSecondary
                                                            },
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(3.dp))

                                    // 1-Tap Append Video Clip Button
                                    Surface(
                                        color = NeonCyan.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(44.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable(enabled = !isImportingVideo, onClick = onAppendVideo)
                                            .testTag("timeline_append_video_btn")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Outlined.Add, contentDescription = "Tambah video lagi", tint = NeonCyan, modifier = Modifier.size(15.dp))
                                            Text("Video", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = NeonCyan, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // 3. Stacked Text Overlay Lanes (T1, T2, T3... no overlap!)
                            val activeIds = remember(textOverlays, playheadMs) {
                                TextOverlayEngine.activeOverlaysAt(textOverlays, playheadMs).map { it.id }.toSet()
                            }
                            textLanes.forEachIndexed { laneIdx, laneItems ->
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(CinematicSurface)
                                        .border(0.5.dp, CinematicBorder, RoundedCornerShape(6.dp))
                                ) {
                                    if (laneItems.isEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clickable { onSelectTextOverlay(null) }
                                                .padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.TextFields,
                                                contentDescription = null,
                                                tint = CinematicTextSecondary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "Ketuk untuk Tambah Teks di Timeline",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CinematicTextSecondary
                                            )
                                        }
                                    } else {
                                        laneItems.forEach { item ->
                                            val startFrac = (item.startMs.toFloat() / safeTotalMs.toFloat()).coerceIn(0f, 0.96f)
                                            val endFrac = (item.endMs.toFloat() / safeTotalMs.toFloat()).coerceIn(startFrac + 0.04f, 1f)
                                            val xOffset = contentWidth * startFrac
                                            val barWidth = (contentWidth * (endFrac - startFrac)).coerceAtLeast(42.dp)
                                            val isItemSelected = item.id == selectedTextOverlayId || item.id in activeIds

                                            Surface(
                                                color = when {
                                                    !project.layerTextVisible -> CinematicCard.copy(alpha = 0.55f)
                                                    isItemSelected -> NeonPurple.copy(alpha = 0.42f)
                                                    else -> NeonPurple.copy(alpha = 0.24f)
                                                },
                                                shape = RoundedCornerShape(5.dp),
                                                border = BorderStroke(
                                                    width = if (isItemSelected && project.layerTextVisible) 1.25.dp else 0.75.dp,
                                                    color = if (isItemSelected && project.layerTextVisible) NeonCyan else NeonPurple.copy(alpha = 0.7f)
                                                ),
                                                modifier = Modifier
                                                    .offset(x = xOffset)
                                                    .width(barWidth)
                                                    .fillMaxHeight()
                                                    .padding(vertical = 2.dp)
                                                    .clickable {
                                                        onSeekPlayhead(item.startMs)
                                                        onSelectTextOverlay(item)
                                                    }
                                                    .testTag("timeline_text_bar_${laneIdx}_${item.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(horizontal = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.TextFields,
                                                        contentDescription = null,
                                                        tint = if (project.layerTextVisible) Color.White else CinematicTextSecondary,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Text(
                                                        text = item.text,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                        color = if (project.layerTextVisible) Color.White else CinematicTextSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 4. Dedicated FX / LUT Layer Track
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (project.layerVfxVisible) NeonCyan.copy(alpha = 0.12f)
                                        else CinematicSurface
                                    )
                                    .border(0.5.dp, if (project.layerVfxVisible) NeonCyan.copy(alpha = 0.45f) else CinematicBorder, RoundedCornerShape(6.dp))
                                    .clickable(onClick = onOpenFilters)
                                    .padding(horizontal = 8.dp)
                                    .testTag("timeline_fx_track_bar"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.FilterAlt,
                                        contentDescription = null,
                                        tint = if (project.layerVfxVisible) NeonCyan else CinematicTextSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (project.layerVfxVisible) "Color Grade · ${project.activeFilter}" else "Color Grade · Nonaktif",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (project.layerVfxVisible) Color.White else CinematicTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Ubah LUT",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = NeonCyan
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // 5. Track Audio A1 with Real Extracted Audio Waveform Envelope Bars
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (isMuted || project.isAudioMuted) CinematicSurface
                                        else NeonCyan.copy(alpha = 0.10f)
                                    )
                                    .border(0.5.dp, CinematicBorder, RoundedCornerShape(6.dp))
                                    .clickable(onClick = onOpenAudio)
                                    .testTag("timeline_audio_track_bar")
                            ) {
                                // Waveform Canvas derived from real MediaExtractor sample envelope
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    val centerY = size.height / 2f
                                    if (waveformSamples.isEmpty() || isMuted || project.isAudioMuted) {
                                        drawLine(
                                            color = (if (isMuted || project.isAudioMuted) AccentRed else NeonCyan).copy(alpha = 0.28f),
                                            start = Offset(0f, centerY),
                                            end = Offset(size.width, centerY),
                                            strokeWidth = 2f
                                        )
                                    } else {
                                        val count = waveformSamples.size
                                        val stepX = size.width / count.toFloat()
                                        val barStroke = (stepX * 0.45f).coerceIn(2f, 5f)
                                        val volumeGain = (if (project.audioTrackUri.isNullOrBlank()) project.masterVolume else project.musicVolume).coerceIn(0.25f, 1.0f)
                                        waveformSamples.forEachIndexed { idx, amp ->
                                            val barHalf = (size.height * 0.46f * amp * volumeGain).coerceAtLeast(2f)
                                            val x = idx * stepX + stepX * 0.5f
                                            drawLine(
                                                color = NeonCyan.copy(alpha = 0.48f),
                                                start = Offset(x, centerY - barHalf),
                                                end = Offset(x, centerY + barHalf),
                                                strokeWidth = barStroke,
                                                cap = StrokeCap.Round
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val musicName = if (project.audioTrackUri.isNullOrBlank()) "Audio Video Asli · Ketuk Pilih Musik" else project.audioTrackName
                                    Text(
                                        text = musicName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (isMuted || project.isAudioMuted) CinematicTextSecondary else Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isMuted || project.isAudioMuted) "Bisukan"
                                        else "V:${(project.masterVolume * 100).toInt()}% M:${(project.musicVolume * 100).toInt()}%",
                                        style = MonoTimecodeStyle.copy(fontSize = 9.sp),
                                        color = if (isMuted || project.isAudioMuted) AccentRed else NeonCyan,
                                        maxLines = 1
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                                }

                                // Synchronized Playhead Vertical Line across all stacked layers
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .offset(x = playheadOffset.coerceAtLeast(0.dp))
                                        .width(2.dp)
                                        .background(NeonCyan)
                                )
                            }
                        }
                    }

                    // Thin Vertical Scroll Indicator Thumb when layers overflow vertically
                    if (verticalScrollState.maxValue > 0) {
                        val scrollFrac = verticalScrollState.value.toFloat() / verticalScrollState.maxValue.toFloat()
                        BoxWithConstraints(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .width(3.dp)
                                .padding(vertical = 4.dp)
                        ) {
                            val trackH = maxHeight
                            val thumbH = (trackH * 0.36f).coerceAtLeast(22.dp)
                            val thumbOffset = (trackH - thumbH) * scrollFrac
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                            )
                            Box(
                                modifier = Modifier
                                    .offset(y = thumbOffset)
                                    .width(3.dp)
                                    .height(thumbH)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(NeonCyan.copy(alpha = 0.72f))
                            )
                        }
                    }
                }
            }
        }
    }
}
