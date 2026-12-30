package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.CropPortrait
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.CropPortrait
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LibraryAdd
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.BrightnessMedium
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import androidx.window.core.layout.WindowSizeClass
import androidx.compose.foundation.horizontalScroll
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.VideoProjectEntity
import com.example.editor.AutoCaptionViewModel
import com.example.editor.CinematicLutPreset
import com.example.editor.SceneDetectionViewModel
import com.example.editor.CinematicLutPresets
import com.example.editor.EasingCurvePresets
import com.example.editor.EditorHistoryManager
import com.example.editor.EditorSnapshot
import com.example.editor.TextOverlayEngine
import com.example.editor.TextOverlayItem
import com.example.editor.TimelineClip
import com.example.editor.TimelineEngine
import com.example.editor.VoiceoverCue
import com.example.editor.VoiceoverViewModel
import com.example.editor.formatTimecode
import com.example.ui.theme.AccentRed
import com.example.ui.theme.CinematicBorder
import com.example.ui.theme.CinematicCard
import com.example.ui.theme.CinematicDark
import com.example.ui.theme.CinematicSurface
import com.example.ui.theme.CinematicTextPrimary
import com.example.ui.theme.CinematicTextSecondary
import com.example.ui.theme.MonoTimecodeStyle
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.util.AppWidthSizeClass
import com.example.ui.util.isCompactHeight
import com.example.ui.util.isExpandedHeight
import com.example.ui.util.rememberStudioWindowSizeClass
import com.example.ui.util.toWidthSizeClass
import com.example.util.AudioImportResult
import com.example.util.Media3VideoProcessor
import com.example.util.VideoImportResult
import com.example.util.importAudioFromUri
import com.example.util.importVideoFromUri
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, UnstableApi::class)
@Composable
fun EditorScreen(
    project: VideoProjectEntity,
    onBack: () -> Unit,
    onSaveProject: (VideoProjectEntity) -> Unit,
    onOpenExport: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    windowSizeClass: WindowSizeClass = rememberStudioWindowSizeClass(),
    isTabletop: Boolean = false
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val widthClass = windowSizeClass.toWidthSizeClass()
    val isCompactHeight = windowSizeClass.isCompactHeight
    val isExpandedHeight = windowSizeClass.isExpandedHeight

    var currentProject by remember { mutableStateOf(project) }
    var clips by remember { mutableStateOf(TimelineEngine.loadClips(project)) }
    val initialTotalMs = remember(clips) { TimelineEngine.totalDurationMs(clips) }
    var textOverlays by remember { mutableStateOf(TextOverlayEngine.loadOverlays(project, initialTotalMs)) }
    var selectedTextOverlayId by remember { mutableStateOf(textOverlays.firstOrNull()?.id) }
    var overlayText by remember(project.id) { mutableStateOf(textOverlays.firstOrNull()?.text ?: project.animatedCaptionText) }
    var selectedClipId by remember { mutableStateOf<String?>(null) }
    val historyManager = remember { EditorHistoryManager() }
    var historyRevision by remember { mutableIntStateOf(0) }
    var sourceMediaDurationMs by remember {
        mutableLongStateOf((project.durationSec.coerceAtLeast(1) * 1000L))
    }
    var playheadMs by remember { mutableLongStateOf(0L) }

    var isPlaying by remember { mutableStateOf(false) }
    var selectedToolCategory by remember { mutableStateOf("Dasar") }
    var isMuted by remember { mutableStateOf(project.isAudioMuted) }
    var isImportingVideo by remember { mutableStateOf(false) }
    var videoPlaybackError by remember { mutableStateOf<String?>(null) }
    var showQuickGuideBanner by remember(project.id) { mutableStateOf(!project.hasSeenQuickGuide) }
    var liveZoomHudVisible by remember { mutableStateOf(false) }
    var isFullScreenPreview by remember { mutableStateOf(false) }
    var zoomPersistVersion by remember { mutableIntStateOf(0) }
    var pendingMusicSeekOnReady by remember { mutableStateOf(false) }

    val totalTimelineMs = remember(clips) { TimelineEngine.totalDurationMs(clips) }
    val activeClipPos = remember(clips, playheadMs) {
        TimelineEngine.findActiveClipAt(clips, playheadMs)
    }
    val selectedClip = remember(clips, selectedClipId) {
        clips.firstOrNull { it.id == selectedClipId }
    }

    val commitEditFull: (VideoProjectEntity, List<TimelineClip>, List<TextOverlayItem>, Boolean) -> Unit =
        { nextProject, nextClips, nextOverlays, recordUndo ->
            if (recordUndo) {
                historyManager.recordBeforeMutation(EditorSnapshot(currentProject, clips, textOverlays))
                historyRevision++
            }
            val syncedClipsProject = TimelineEngine.syncProjectFromClips(nextProject, nextClips)
            val synced = TextOverlayEngine.syncProject(syncedClipsProject, nextOverlays)
            clips = nextClips
            textOverlays = nextOverlays
            currentProject = synced
            onSaveProject(synced)
        }

    val commitEdit: (VideoProjectEntity, List<TimelineClip>, Boolean) -> Unit = { nextProject, nextClips, recordUndo ->
        commitEditFull(nextProject, nextClips, textOverlays, recordUndo)
    }

    val commitFromBaseline: (VideoProjectEntity, VideoProjectEntity, List<TimelineClip>, Boolean) -> VideoProjectEntity =
        { baselineProject, nextProject, nextClips, recordUndo ->
            if (recordUndo && baselineProject != nextProject) {
                historyManager.recordBeforeMutation(EditorSnapshot(baselineProject, clips, textOverlays))
                historyRevision++
            }
            val syncedClipsProject = TimelineEngine.syncProjectFromClips(nextProject, nextClips)
            val synced = TextOverlayEngine.syncProject(syncedClipsProject, textOverlays)
            clips = nextClips
            currentProject = synced
            onSaveProject(synced)
            synced
        }

    val performUndo: () -> Unit = {
        historyManager.undo(EditorSnapshot(currentProject, clips, textOverlays))?.let { snapshot ->
            currentProject = snapshot.project
            clips = snapshot.clips
            textOverlays = snapshot.textOverlays
            isMuted = snapshot.project.isAudioMuted
            overlayText = snapshot.textOverlays.firstOrNull()?.text.orEmpty()
            selectedTextOverlayId = snapshot.textOverlays.firstOrNull()?.id
            selectedClipId = null
            playheadMs = playheadMs.coerceIn(0L, TimelineEngine.totalDurationMs(snapshot.clips))
            historyRevision++
            onSaveProject(snapshot.project)
        }
    }

    val performRedo: () -> Unit = {
        historyManager.redo(EditorSnapshot(currentProject, clips, textOverlays))?.let { snapshot ->
            currentProject = snapshot.project
            clips = snapshot.clips
            textOverlays = snapshot.textOverlays
            isMuted = snapshot.project.isAudioMuted
            overlayText = snapshot.textOverlays.firstOrNull()?.text.orEmpty()
            selectedTextOverlayId = snapshot.textOverlays.firstOrNull()?.id
            selectedClipId = null
            playheadMs = playheadMs.coerceIn(0L, TimelineEngine.totalDurationMs(snapshot.clips))
            historyRevision++
            onSaveProject(snapshot.project)
        }
    }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
        }
    }

    val musicPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ALL
        }
    }

    val seekPlayheadTo: (Long) -> Unit = { targetMs ->
        val clamped = targetMs.coerceIn(0L, totalTimelineMs)
        playheadMs = clamped
        val hasAnyVideo = !currentProject.videoUri.isNullOrBlank() || clips.any { it.sourceUri.isNotBlank() }
        if (hasAnyVideo) {
            TimelineEngine.findActiveClipAt(clips, clamped)?.let { pos ->
                val relPos = (pos.sourcePositionMs - pos.clip.sourceStartMs).coerceAtLeast(0L)
                exoPlayer.seekTo(pos.clipIndex, relPos)
            }
        }
        if (!currentProject.audioTrackUri.isNullOrBlank()) {
            val musicDur = musicPlayer.duration.takeIf { it > 0L } ?: 1L
            musicPlayer.seekTo(clamped % musicDur)
        }
    }

    val performSplitAtPlayhead: () -> Unit = {
        val nextClips = TimelineEngine.splitAtPlayhead(clips, playheadMs)
        if (nextClips != null) {
            val activeIdx = activeClipPos?.clipIndex ?: 0
            commitEdit(currentProject, nextClips, true)
            selectedClipId = nextClips.getOrNull(activeIdx + 1)?.id ?: nextClips.lastOrNull()?.id
            scope.launch {
                snackbarHostState.showSnackbar("Klip dipotong pada ${formatTimecode(playheadMs)}")
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Geser playhead minimal 0.5 detik dari tepi klip untuk memotong.")
            }
        }
    }

    DisposableEffect(exoPlayer, musicPlayer) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                isPlaying = false
                videoPlaybackError = "Video gagal diputar (${error.errorCodeName}). Coba pilih ulang file video."
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    videoPlaybackError = null
                    val actualDur = exoPlayer.duration
                    if (actualDur > 500L) {
                        sourceMediaDurationMs = actualDur
                    }
                }
            }
        }
        val musicListener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY && pendingMusicSeekOnReady) {
                    pendingMusicSeekOnReady = false
                    val musicDur = musicPlayer.duration
                    if (musicDur > 0L && playheadMs > 0L) {
                        musicPlayer.seekTo(playheadMs % musicDur)
                    }
                }
            }
        }
        exoPlayer.addListener(listener)
        musicPlayer.addListener(musicListener)
        onDispose {
            exoPlayer.removeListener(listener)
            musicPlayer.removeListener(musicListener)
            exoPlayer.release()
            musicPlayer.release()
        }
    }

    val pickMainVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isImportingVideo = true
            videoPlaybackError = null
            scope.launch {
                when (val result = importVideoFromUri(context, uri)) {
                    is VideoImportResult.Success -> {
                        val info = result.info
                        val freshClips = TimelineEngine.resetClipsForNewVideo(
                            fileName = info.displayName,
                            durationSec = info.durationSec,
                            sourceUri = info.persistedUri
                        )
                        val newDurMs = info.durationSec.coerceAtLeast(1) * 1000L
                        val updatedOverlays = textOverlays.map { overlay ->
                            val originalDur = (overlay.endMs - overlay.startMs).coerceAtLeast(500L)
                            val clampedStart = overlay.startMs.coerceIn(0L, (newDurMs - 500L).coerceAtLeast(0L))
                            val clampedEnd = (clampedStart + originalDur).coerceIn(
                                (clampedStart + 500L).coerceAtMost(newDurMs),
                                newDurMs
                            )
                            overlay.copy(startMs = clampedStart, endMs = clampedEnd)
                        }
                        val updated = currentProject.copy(
                            videoUri = info.persistedUri,
                            videoFileName = info.displayName,
                            videoResolution = info.resolution,
                            durationSec = info.durationSec,
                            aspectRatio = info.detectedAspectRatio,
                            trimStartMs = 0L,
                            trimEndMs = newDurMs
                        )
                        sourceMediaDurationMs = newDurMs
                        selectedClipId = null
                        playheadMs = 0L
                        commitEditFull(updated, freshClips, updatedOverlays, !currentProject.videoUri.isNullOrBlank())
                        isPlaying = true
                        snackbarHostState.showSnackbar("Video dimuat: ${info.displayName}")
                    }
                    is VideoImportResult.Error -> {
                        videoPlaybackError = result.message
                        snackbarHostState.showSnackbar(result.message)
                    }
                }
                isImportingVideo = false
            }
        }
    }

    val appendVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isImportingVideo = true
            videoPlaybackError = null
            scope.launch {
                when (val result = importVideoFromUri(context, uri)) {
                    is VideoImportResult.Success -> {
                        val info = result.info
                        val updatedClips = if (currentProject.videoUri.isNullOrBlank() && clips.all { it.sourceUri.isBlank() }) {
                            TimelineEngine.resetClipsForNewVideo(
                                fileName = info.displayName,
                                durationSec = info.durationSec,
                                sourceUri = info.persistedUri
                            )
                        } else {
                            TimelineEngine.appendVideoClip(
                                existingClips = clips,
                                fileName = info.displayName,
                                durationSec = info.durationSec,
                                sourceUri = info.persistedUri
                            )
                        }
                        val updated = if (currentProject.videoUri.isNullOrBlank()) {
                            currentProject.copy(
                                videoUri = info.persistedUri,
                                videoFileName = info.displayName,
                                videoResolution = info.resolution,
                                aspectRatio = info.detectedAspectRatio
                            )
                        } else {
                            currentProject
                        }
                        commitEdit(updated, updatedClips, true)
                        selectedClipId = updatedClips.lastOrNull()?.id
                        snackbarHostState.showSnackbar("Klip ditambahkan: ${info.displayName} (Total ${updatedClips.size} klip)")
                    }
                    is VideoImportResult.Error -> {
                        snackbarHostState.showSnackbar(result.message)
                    }
                }
                isImportingVideo = false
            }
        }
    }

    val pickAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                when (val result = importAudioFromUri(context, uri)) {
                    is AudioImportResult.Success -> {
                        val info = result.info
                        commitEdit(
                            currentProject.copy(
                                audioTrackUri = info.persistedUri,
                                audioTrackName = info.displayName,
                                layerAudioVisible = true,
                                isAudioMuted = false
                            ),
                            clips,
                            true
                        )
                        isMuted = false
                        snackbarHostState.showSnackbar("Musik ditambahkan: ${info.displayName}")
                    }
                    is AudioImportResult.Error -> {
                        snackbarHostState.showSnackbar(result.message)
                    }
                }
            }
        }
    }

    val playbackSignature = remember(clips, currentProject.videoUri) {
        clips.joinToString("|") {
            val uri = it.sourceUri.ifBlank { currentProject.videoUri.orEmpty() }
            "$uri@${it.sourceStartMs}-${it.sourceEndMs}"
        }
    }

    LaunchedEffect(playbackSignature) {
        videoPlaybackError = null
        val mediaItems = clips.mapNotNull { clip ->
            val uriStr = clip.sourceUri.ifBlank { currentProject.videoUri.orEmpty() }
            if (uriStr.isBlank()) {
                null
            } else {
                MediaItem.Builder()
                    .setUri(Uri.parse(uriStr))
                    .setClippingConfiguration(
                        MediaItem.ClippingConfiguration.Builder()
                            .setStartPositionMs(clip.sourceStartMs.coerceAtLeast(0L))
                            .setEndPositionMs(clip.sourceEndMs.coerceAtLeast(clip.sourceStartMs + 500L))
                            .build()
                    )
                    .build()
            }
        }
        if (mediaItems.isNotEmpty()) {
            try {
                val pos = TimelineEngine.findActiveClipAt(clips, playheadMs)
                val targetIndex = (pos?.clipIndex ?: 0).coerceIn(0, mediaItems.lastIndex)
                val targetRelMs = ((pos?.sourcePositionMs ?: 0L) - (pos?.clip?.sourceStartMs ?: 0L)).coerceAtLeast(0L)
                exoPlayer.setMediaItems(mediaItems, targetIndex, targetRelMs)
                exoPlayer.prepare()
                exoPlayer.playWhenReady = isPlaying
            } catch (_: Exception) {
                videoPlaybackError = "Sumber video tidak dapat dibuka. Silakan impor ulang."
            }
        } else {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        }
    }

    LaunchedEffect(currentProject.audioTrackUri) {
        val audioUri = currentProject.audioTrackUri
        if (!audioUri.isNullOrBlank()) {
            try {
                pendingMusicSeekOnReady = playheadMs > 0L
                musicPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(audioUri)))
                musicPlayer.prepare()
                musicPlayer.playWhenReady = isPlaying
            } catch (_: Exception) {
                pendingMusicSeekOnReady = false
            }
        } else {
            pendingMusicSeekOnReady = false
            musicPlayer.stop()
            musicPlayer.clearMediaItems()
        }
    }

    LaunchedEffect(zoomPersistVersion) {
        if (zoomPersistVersion > 0) {
            delay(300L)
            val synced = TextOverlayEngine.syncProject(
                TimelineEngine.syncProjectFromClips(currentProject, clips),
                textOverlays
            )
            currentProject = synced
            onSaveProject(synced)
        }
    }

    // Real-time Media3 OpenGL video effects preview (matches final Transformer export 1:1)
    LaunchedEffect(
        currentProject.videoUri,
        currentProject.activeFilter,
        currentProject.selectedLutFilter,
        currentProject.brightness,
        currentProject.contrast,
        currentProject.saturation,
        currentProject.liftShadows,
        currentProject.gammaMidtones,
        currentProject.gainHighlights,
        currentProject.colorTemperature,
        currentProject.colorTint,
        currentProject.zoomScale,
        currentProject.rotationAngle,
        currentProject.anamorphicDesqueeze,
        currentProject.layerVfxVisible
    ) {
        val hasVideo = !currentProject.videoUri.isNullOrBlank() || clips.any { it.sourceUri.isNotBlank() }
        if (hasVideo) {
            try {
                val effects = Media3VideoProcessor.buildVideoEffects(
                    project = currentProject,
                    includeColorAndLut = currentProject.layerVfxVisible
                )
                exoPlayer.setVideoEffects(effects)
            } catch (_: Exception) {
            }
        }
    }

    val activeClipForPlayback = activeClipPos?.clip
    LaunchedEffect(
        isMuted,
        currentProject.isAudioMuted,
        currentProject.layerAudioVisible,
        currentProject.masterVolume,
        currentProject.musicVolume,
        activeClipForPlayback?.isMuted,
        activeClipForPlayback?.volume
    ) {
        val globalAudioMuted = isMuted || currentProject.isAudioMuted || !currentProject.layerAudioVisible
        val clipMuted = activeClipForPlayback?.isMuted == true
        val effectiveVideoVol = if (globalAudioMuted || clipMuted) 0f else {
            currentProject.masterVolume * (activeClipForPlayback?.volume ?: 1f)
        }
        exoPlayer.volume = effectiveVideoVol.coerceIn(0f, 1.5f)
        musicPlayer.volume = if (globalAudioMuted) 0f else currentProject.musicVolume.coerceIn(0f, 1.5f)
    }

    LaunchedEffect(currentProject.speedRamping, activeClipForPlayback?.speed) {
        val effectiveSpeed = activeClipForPlayback?.speed ?: TimelineEngine.parseSpeedMultiplier(currentProject.speedRamping)
        exoPlayer.setPlaybackSpeed(effectiveSpeed.coerceIn(0.25f, 4.0f))
    }

    LaunchedEffect(isPlaying, playbackSignature, currentProject.audioTrackUri) {
        val hasVideo = !currentProject.videoUri.isNullOrBlank() || clips.any { it.sourceUri.isNotBlank() }
        if (hasVideo) {
            exoPlayer.playWhenReady = isPlaying
            if (!currentProject.audioTrackUri.isNullOrBlank()) {
                musicPlayer.playWhenReady = isPlaying
            }
            while (isPlaying) {
                delay(60L)
                if (exoPlayer.playbackState == Player.STATE_ENDED) {
                    playheadMs = 0L
                    exoPlayer.seekTo(0, 0L)
                    exoPlayer.playWhenReady = true
                    if (!currentProject.audioTrackUri.isNullOrBlank()) {
                        musicPlayer.seekTo(0L)
                        musicPlayer.playWhenReady = true
                    }
                } else {
                    val idx = exoPlayer.currentMediaItemIndex.coerceIn(0, clips.lastIndex)
                    val active = clips[idx]
                    val clipStartTimeline = TimelineEngine.clipStartOnTimelineMs(clips, active.id)
                    val offsetInTimeline = (exoPlayer.currentPosition.coerceAtLeast(0L) / active.speed.coerceIn(0.25f, 4.0f)).toLong()
                    playheadMs = (clipStartTimeline + offsetInTimeline).coerceIn(0L, totalTimelineMs)
                }
            }
        } else {
            if (!currentProject.audioTrackUri.isNullOrBlank()) {
                musicPlayer.playWhenReady = isPlaying
            }
            while (isPlaying) {
                delay(100L)
                val next = playheadMs + 100L
                playheadMs = if (next >= totalTimelineMs) 0L else next
            }
        }
    }

    // Dialog & Sheet states
    var showClipTrimSheet by remember { mutableStateOf(false) }
    var showColorWheelsScopesSheet by remember { mutableStateOf(false) }
    var showMaskBlendingSheet by remember { mutableStateOf(false) }
    var showShutterMotionBlurSheet by remember { mutableStateOf(false) }
    var showAnamorphicFramingSheet by remember { mutableStateOf(false) }
    var showKeyframeStudioSheet by remember { mutableStateOf(false) }
    var showPremiumAssetStudioSheet by remember { mutableStateOf(false) }
    var showAiImageBackgroundSheet by remember { mutableStateOf(false) }
    var showAiRelightSheet by remember { mutableStateOf(false) }
    var showAiAudioStudioSheet by remember { mutableStateOf(false) }
    var showAnimatedCaptionSheet by remember { mutableStateOf(false) }
    var showAiMotionStudioSheet by remember { mutableStateOf(false) }
    var showCameraTrackingSheet by remember { mutableStateOf(false) }
    var showAutoReframeSheet by remember { mutableStateOf(false) }
    var showStabilizerSheet by remember { mutableStateOf(false) }
    var showAiAvatarSheet by remember { mutableStateOf(false) }
    var showAutoBeatSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showColorGradeSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showAudioSheet by remember { mutableStateOf(false) }
    var showChromaKeySheet by remember { mutableStateOf(false) }
    var showMotionSheet by remember { mutableStateOf(false) }
    var showTransitionSheet by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showTextSheet by remember { mutableStateOf(false) }

    val autoCaptionViewModel: AutoCaptionViewModel = viewModel(key = "auto_caption_${project.id}")
    val sceneDetectionViewModel: SceneDetectionViewModel = viewModel(key = "scene_detect_${project.id}")
    val voiceoverViewModel: VoiceoverViewModel = viewModel(key = "voiceover_${project.id}")
    LaunchedEffect(project.id) {
        autoCaptionViewModel.reset()
        sceneDetectionViewModel.reset()
        voiceoverViewModel.reset()
    }
    var showSceneDetectSheet by remember { mutableStateOf(false) }
    var showVoiceoverSheet by remember { mutableStateOf(false) }

    val canUndoNow = remember(historyRevision) { historyManager.canUndo }
    val canRedoNow = remember(historyRevision) { historyManager.canRedo }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CinematicCard,
                    contentColor = CinematicTextPrimary,
                    actionColor = NeonCyan
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = currentProject.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = CinematicTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${currentProject.aspectRatio} · ${formatTimecode(totalTimelineMs)} · ${clips.size} Klip",
                            style = MaterialTheme.typography.labelSmall,
                            color = CinematicTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            val synced = TextOverlayEngine.syncProject(
                                TimelineEngine.syncProjectFromClips(currentProject, clips),
                                textOverlays
                            )
                            onSaveProject(synced)
                            onBack()
                        },
                        modifier = Modifier.testTag("editor_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali",
                            tint = CinematicTextPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = performUndo,
                        enabled = canUndoNow,
                        modifier = Modifier.testTag("undo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Undo,
                            contentDescription = "Urungkan",
                            tint = if (canUndoNow) CinematicTextPrimary else CinematicTextSecondary.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = performRedo,
                        enabled = canRedoNow,
                        modifier = Modifier.testTag("redo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Redo,
                            contentDescription = "Ulangi",
                            tint = if (canRedoNow) CinematicTextPrimary else CinematicTextSecondary.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val synced = TextOverlayEngine.syncProject(
                                TimelineEngine.syncProjectFromClips(currentProject, clips),
                                textOverlays
                            )
                            currentProject = synced
                            onSaveProject(synced)
                            scope.launch { snackbarHostState.showSnackbar("Proyek disimpan") }
                        },
                        modifier = Modifier.testTag("save_project_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Save,
                            contentDescription = "Simpan",
                            tint = CinematicTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Button(
                        onClick = {
                            val synced = TextOverlayEngine.syncProject(
                                TimelineEngine.syncProjectFromClips(currentProject, clips),
                                textOverlays
                            )
                            currentProject = synced
                            onSaveProject(synced)
                            onOpenExport()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("export_project_btn")
                    ) {
                        Text("Ekspor", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CinematicSurface)
            )
        },
        containerColor = CinematicDark
    ) { padding ->
        val previewCanvasSection: @Composable (Modifier) -> Unit = { boxModifier ->
            Box(
                modifier = boxModifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0A0A0F), Color(0xFF040407))
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                val frameBgBrush = when {
                    currentProject.colorTemperature > 6500 -> Brush.radialGradient(
                        colors = listOf(Color(0xFF332619), Color(0xFF17120D))
                    )
                    currentProject.colorTemperature < 4800 -> Brush.radialGradient(
                        colors = listOf(Color(0xFF182A3A), Color(0xFF0E161E))
                    )
                    else -> Brush.radialGradient(
                        colors = listOf(Color(0xFF222230), Color(0xFF12121A))
                    )
                }

                var canvasSize by remember { mutableStateOf(IntSize.Zero) }
                val hasAnyVideo = !currentProject.videoUri.isNullOrBlank() || clips.any { it.sourceUri.isNotBlank() }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (widthClass == AppWidthSizeClass.MEDIUM && !isCompactHeight) Modifier.widthIn(max = 760.dp) else Modifier)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF07080C))
                        .border(0.5.dp, CinematicBorder, RoundedCornerShape(10.dp))
                        .onSizeChanged { canvasSize = it }
                        .pointerInput(hasAnyVideo) {
                            if (hasAnyVideo) {
                                detectTransformGestures { _, _, zoom, _ ->
                                    if (kotlin.math.abs(zoom - 1f) > 0.005f) {
                                        liveZoomHudVisible = true
                                        val nextZoom = (currentProject.zoomScale * zoom).coerceIn(0.8f, 3.0f)
                                        currentProject = currentProject.copy(zoomScale = nextZoom)
                                        zoomPersistVersion++
                                    }
                                }
                            }
                        }
                        .pointerInput(hasAnyVideo) {
                            if (hasAnyVideo) {
                                detectTapGestures(
                                    onTap = {
                                        liveZoomHudVisible = false
                                        isPlaying = !isPlaying
                                    }
                                )
                            }
                        }
                ) {
                    when {
                        isImportingVideo -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = NeonCyan)
                                Text(
                                    text = "Memproses video & membaca metadata...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CinematicTextPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        videoPlaybackError != null -> {
                            Surface(
                                color = Color.Black.copy(alpha = 0.82f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 24.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = "Error video",
                                        tint = AccentRed,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = videoPlaybackError!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CinematicTextPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = {
                                            pickMainVideoLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                                    ) {
                                        Text("Pilih Video Lain", color = Color.Black, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        hasAnyVideo && !isFullScreenPreview -> {
                            ContentFrame(
                                player = exoPlayer,
                                surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                            CinematicTransitionOverlay(
                                transitionEffect = currentProject.transitionEffect,
                                clips = clips,
                                playheadMs = playheadMs
                            )
                        }
                        hasAnyVideo -> {
                            Box(modifier = Modifier.fillMaxSize().background(Color.Black))
                        }
                        else -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.75f)),
                                    modifier = Modifier
                                        .clickable {
                                            pickMainVideoLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                            )
                                        }
                                        .testTag("canvas_import_video_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VideoLibrary,
                                            contentDescription = "Masukkan video",
                                            tint = NeonCyan,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Masukkan Video dari Galeri",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = CinematicTextPrimary
                                        )
                                    }
                                }
                                Text(
                                    text = "Pilih file MP4 atau MOV untuk mulai mengedit",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CinematicTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    val overlayAlpha = currentProject.keyframeOpacity.coerceIn(0.15f, 1.0f)
                    val timelineProgress = (playheadMs.toFloat() / totalTimelineMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                    val easedTimelineFactor = EasingCurvePresets.evaluateByLabel(currentProject.keyframeInterpolation, timelineProgress)
                    if (currentProject.maskShape != "None" && currentProject.layerPiPVisible) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(
                                    x = (currentProject.keyframePositionX * 0.4f * easedTimelineFactor).dp,
                                    y = (currentProject.keyframePositionY * 0.4f * easedTimelineFactor).dp
                                )
                                .size(168.dp, 112.dp)
                                .border(
                                    BorderStroke(
                                        1.5.dp,
                                        if (currentProject.maskInverted) NeonPurple.copy(alpha = 0.85f * overlayAlpha)
                                        else NeonCyan.copy(alpha = 0.85f * overlayAlpha)
                                    ),
                                    shape = if (currentProject.maskShape == "Radial Vignette") CircleShape else RoundedCornerShape(6.dp)
                                )
                        )
                    }

                    val topBarHeight = when (currentProject.cinematicLetterboxBars) {
                        "2.39:1 CinemaScope" -> 22.dp
                        "1.85:1 VistaVision" -> 12.dp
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
                            if (currentProject.cinematicLetterboxBars == "2.39:1 CinemaScope") {
                                Text("2.39:1 CINEMASCOPE", color = Color.Gray.copy(alpha = 0.6f), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(topBarHeight)
                                .align(Alignment.BottomCenter)
                                .background(Color.Black)
                        )
                    } else if (currentProject.cinematicLetterboxBars == "4:3 Classic Academy") {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(26.dp)
                                .align(Alignment.CenterStart)
                                .background(Color.Black)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(26.dp)
                                .align(Alignment.CenterEnd)
                                .background(Color.Black)
                        )
                    }

                    if (hasAnyVideo && !isPlaying && !showQuickGuideBanner) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.62f),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .minimumInteractiveComponentSize()
                                .size(54.dp)
                                .clip(CircleShape)
                                .clickable { isPlaying = true }
                                .testTag("video_preview_play_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Putar",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    if (liveZoomHudVisible || kotlin.math.abs(currentProject.zoomScale - 1.0f) > 0.03f) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(0.75.dp, NeonCyan.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clickable {
                                    commitEdit(currentProject.copy(zoomScale = 1.0f), clips, true)
                                    liveZoomHudVisible = false
                                }
                        ) {
                            Text(
                                text = "Zoom ${String.format("%.2fx", currentProject.zoomScale)} (Ketuk Reset)",
                                style = MonoTimecodeStyle.copy(fontSize = 10.sp),
                                color = NeonCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Draggable & Timed Multi-Text Overlays directly on Preview Canvas
                    val activeTextOverlays = remember(textOverlays, playheadMs) {
                        TextOverlayEngine.activeOverlaysAt(textOverlays, playheadMs)
                    }
                    if (currentProject.layerTextVisible) {
                        activeTextOverlays.forEach { textItem ->
                            val isSelectedText = textItem.id == selectedTextOverlayId
                            val pxOffsetX = (textItem.posXFraction * canvasSize.width).roundToInt()
                            val pxOffsetY = (textItem.posYFraction * canvasSize.height).roundToInt()
                            val entranceProgress = ((playheadMs - textItem.startMs).toFloat() / 650f).coerceIn(0f, 1f)
                            val easedEntrance = EasingCurvePresets.evaluateByLabel(currentProject.keyframeInterpolation, entranceProgress)
                            val textEntranceScale = 0.82f + (0.18f * easedEntrance)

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
                                    .widthIn(max = 320.dp)
                                    .pointerInput(textItem.id, canvasSize) {
                                        detectDragGestures(
                                            onDragStart = { selectedTextOverlayId = textItem.id },
                                            onDragEnd = {
                                                commitEditFull(currentProject, clips, textOverlays, true)
                                            }
                                        ) { change, dragAmount ->
                                            change.consume()
                                            val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                            val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                            textOverlays = textOverlays.map { item ->
                                                if (item.id == textItem.id) {
                                                    item.copy(
                                                        posXFraction = (item.posXFraction + dragAmount.x / w).coerceIn(-0.42f, 0.42f),
                                                        posYFraction = (item.posYFraction + dragAmount.y / h).coerceIn(-0.42f, 0.42f)
                                                    )
                                                } else item
                                            }
                                        }
                                    }
                                    .clickable {
                                        selectedTextOverlayId = textItem.id
                                        overlayText = textItem.text
                                        showTextSheet = true
                                    }
                                    .testTag("canvas_text_overlay_${textItem.id}")
                            ) {
                                StylizedAnimatedCaptionContent(
                                    text = textItem.text,
                                    styleKey = textItem.style,
                                    progress = segmentProgress,
                                    overlayAlpha = overlayAlpha,
                                    isSelected = isSelectedText
                                )
                            }
                        }
                    }

                    // Quick Help Reopen Button OR First-Time Quick Guide Card
                    if (showQuickGuideBanner) {
                        Surface(
                            color = CinematicSurface.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .widthIn(max = 360.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Panduan Cepat Editor",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = NeonCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = {
                                            showQuickGuideBanner = false
                                            commitEdit(currentProject.copy(hasSeenQuickGuide = true), clips, false)
                                        }
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Tutup panduan", tint = CinematicTextSecondary, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text("1. Ketuk '+ Video' di timeline untuk menggabungkan beberapa video, dan pilih musik di Audio.", style = MaterialTheme.typography.bodySmall, color = CinematicTextPrimary)
                                Text("2. Seret teks langsung di layar video untuk pindah posisi, atau cubit (pinch) video untuk zoom.", style = MaterialTheme.typography.bodySmall, color = CinematicTextPrimary)
                                Text("3. Ketuk klip di timeline lalu geser sisi kiri/kanan klip untuk potong durasi (Trim) dengan cepat.", style = MaterialTheme.typography.bodySmall, color = CinematicTextPrimary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Button(
                                    onClick = {
                                        showQuickGuideBanner = false
                                        commitEdit(currentProject.copy(hasSeenQuickGuide = true), clips, false)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dismiss_quick_guide_btn")
                                ) {
                                    Text("Mengerti, Mulai Edit", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        IconButton(
                            onClick = { showQuickGuideBanner = true },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(2.dp)
                                .testTag("open_quick_guide_btn")
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.55f),
                                shape = CircleShape,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.HelpOutline,
                                        contentDescription = "Panduan cepat",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        if (hasAnyVideo) {
                            IconButton(
                                onClick = {
                                    liveZoomHudVisible = false
                                    isFullScreenPreview = true
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 2.dp, bottom = topBarHeight + 2.dp)
                                    .testTag("fullscreen_preview_btn")
                            ) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.62f),
                                    shape = CircleShape,
                                    border = BorderStroke(0.75.dp, NeonCyan.copy(alpha = 0.55f)),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Fullscreen,
                                            contentDescription = "Pratinjau layar penuh",
                                            tint = NeonCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (currentProject.videoScopesMode != "Off") {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 8.dp, bottom = topBarHeight + 8.dp)
                                .width(126.dp)
                                .height(74.dp)
                                .clickable {
                                    val nextMode = when (currentProject.videoScopesMode) {
                                        "RGB Waveform" -> "Vectorscope"
                                        "Vectorscope" -> "False Color"
                                        else -> "Off"
                                    }
                                    commitEdit(currentProject.copy(videoScopesMode = nextMode), clips, false)
                                },
                            color = Color.Black.copy(alpha = 0.86f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(5.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = currentProject.videoScopesMode,
                                        color = NeonCyan,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text("✕", color = Color.Gray, fontSize = 8.sp)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                when (currentProject.videoScopesMode) {
                                    "RGB Waveform" -> {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(46.dp),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            repeat(7) { idx ->
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Bottom,
                                                    modifier = Modifier.fillMaxHeight()
                                                ) {
                                                    Box(modifier = Modifier.width(3.dp).height((12 + idx * 4).dp).background(Color(0xFFFF5252)))
                                                    Spacer(modifier = Modifier.height(1.dp))
                                                    Box(modifier = Modifier.width(3.dp).height((16 + idx * 2).dp).background(Color(0xFF69F0AE)))
                                                    Spacer(modifier = Modifier.height(1.dp))
                                                    Box(modifier = Modifier.width(3.dp).height((14 + idx * 3).dp).background(Color(0xFF448AFF)))
                                                }
                                            }
                                        }
                                    }
                                    "Vectorscope" -> {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .align(Alignment.CenterHorizontally)
                                                .border(1.dp, Color.DarkGray, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("+", color = Color.Gray, fontSize = 10.sp)
                                            Box(
                                                modifier = Modifier
                                                    .width(22.dp)
                                                    .height(1.5.dp)
                                                    .offset(x = 5.dp, y = (-5).dp)
                                                    .background(Color(0xFFFFB74D))
                                            )
                                        }
                                    }
                                    else -> {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().height(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF8E24AA)))
                                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF1E88E5)))
                                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF43A047)))
                                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFFFDD835)))
                                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFFE53935)))
                                            }
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text("0% | 70% Skin | 100%", color = Color.LightGray, fontSize = 6.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val transportControlSection: @Composable () -> Unit = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CinematicSurface,
                border = BorderStroke(0.5.dp, CinematicBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Slider(
                        value = playheadMs.toFloat().coerceIn(0f, totalTimelineMs.toFloat()),
                        onValueChange = { seekPlayheadTo(it.toLong()) },
                        valueRange = 0f..totalTimelineMs.toFloat().coerceAtLeast(1000f),
                        colors = SliderDefaults.colors(
                            thumbColor = NeonCyan,
                            activeTrackColor = NeonCyan,
                            inactiveTrackColor = CinematicBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${formatTimecode(playheadMs)} / ${formatTimecode(totalTimelineMs)}",
                            style = MonoTimecodeStyle.copy(fontSize = 11.sp),
                            color = NeonCyan
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { seekPlayheadTo(playheadMs - 1000L) },
                                modifier = Modifier.testTag("nudge_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SkipPrevious,
                                    contentDescription = "Mundur 1 detik",
                                    tint = CinematicTextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { isPlaying = !isPlaying },
                                modifier = Modifier.testTag("transport_play_btn")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(NeonCyan, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                        contentDescription = if (isPlaying) "Jeda" else "Putar",
                                        tint = Color.Black,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { seekPlayheadTo(playheadMs + 1000L) },
                                modifier = Modifier.testTag("nudge_forward_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SkipNext,
                                    contentDescription = "Maju 1 detik",
                                    tint = CinematicTextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    isMuted = !isMuted
                                    val updated = currentProject.copy(isAudioMuted = isMuted)
                                    currentProject = updated
                                    onSaveProject(updated)
                                },
                                modifier = Modifier.testTag("master_mute_btn")
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
                                    contentDescription = if (isMuted) "Aktifkan suara" else "Bisukan",
                                    tint = if (isMuted) AccentRed else CinematicTextSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = performSplitAtPlayhead,
                                modifier = Modifier.testTag("split_clip_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCut,
                                    contentDescription = "Potong klip di playhead",
                                    tint = CinematicTextPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                enabled = !isImportingVideo,
                                onClick = {
                                    pickMainVideoLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                modifier = Modifier.testTag("replace_video_chip")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VideoLibrary,
                                    contentDescription = "Impor atau ganti video",
                                    tint = CinematicTextSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        val timelineTracksSection: @Composable (Modifier) -> Unit = { timelineModifier ->
            var timelineZoom by remember { mutableFloatStateOf(1f) }
            Surface(
                modifier = timelineModifier,
                color = Color(0xFF0A0B10)
            ) {
                val activeLayerCount = listOf(
                    true,
                    currentProject.layerTextVisible,
                    currentProject.layerVfxVisible,
                    currentProject.layerPiPVisible,
                    !(isMuted || currentProject.isAudioMuted)
                ).count { it }

                EnhancedTimelineContent(
                    project = currentProject,
                    clips = clips,
                    textOverlays = textOverlays,
                    selectedClipId = selectedClipId,
                    selectedTextOverlayId = selectedTextOverlayId,
                    playheadMs = playheadMs,
                    totalTimelineMs = totalTimelineMs,
                    sourceMediaDurationMs = sourceMediaDurationMs,
                    isMuted = isMuted,
                    isImportingVideo = isImportingVideo,
                    activeLayerCount = activeLayerCount,
                    timelineZoom = timelineZoom,
                    onTimelineZoomChange = { timelineZoom = it },
                    onSeekPlayhead = { seekPlayheadTo(it) },
                    onSelectClip = { selectedClipId = it },
                    onUpdateClipsLive = { updated -> clips = updated },
                    onCommitClips = { finalClips -> commitEdit(currentProject, finalClips, true) },
                    onImportMainVideo = {
                        pickMainVideoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    onAppendVideo = {
                        appendVideoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    onOpenLayers = { showKeyframeStudioSheet = true },
                    onOpenTransitions = { showTransitionSheet = true },
                    onToggleTextVisibility = {
                        commitEdit(
                            currentProject.copy(layerTextVisible = !currentProject.layerTextVisible),
                            clips,
                            true
                        )
                    },
                    onSelectTextOverlay = { item ->
                        selectedTextOverlayId = item?.id
                        overlayText = item?.text ?: currentProject.animatedCaptionText
                        showTextSheet = true
                    },
                    onToggleMute = {
                        isMuted = !isMuted
                        commitEdit(currentProject.copy(isAudioMuted = isMuted), clips, true)
                    },
                    onOpenAudio = { showAudioSheet = true },
                    onOpenFilters = { showFilterSheet = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }

        val addClipContextItems: (LazyGridScope) -> Unit = { grid ->
            selectedClip?.let { clip ->
                val clipIdx = clips.indexOfFirst { it.id == clip.id }
                grid.item { ToolbarButton(Icons.Outlined.ContentCut, "Split", "clip_action_split_btn") { performSplitAtPlayhead() } }
                grid.item { ToolbarButton(Icons.Outlined.MovieFilter, "Auto Split", "clip_action_scene_split_btn") { showSceneDetectSheet = true } }
                grid.item { ToolbarButton(Icons.Outlined.Tune, "Trim", "clip_action_trim_btn") { showClipTrimSheet = true } }
                grid.item {
                    val nextSpeed = when (clip.speed) {
                        1.0f -> 1.5f
                        1.5f -> 2.0f
                        2.0f -> 0.5f
                        0.5f -> 0.75f
                        else -> 1.0f
                    }
                    ToolbarButton(
                        icon = Icons.Outlined.SlowMotionVideo,
                        label = "Speed ${clip.speed}x",
                        testTag = "clip_action_speed_btn",
                        isActive = clip.speed != 1.0f
                    ) {
                        val updatedClips = TimelineEngine.updateClip(clips, clip.id) { it.copy(speed = nextSpeed) }
                        commitEdit(currentProject, updatedClips, true)
                    }
                }
                grid.item {
                    ToolbarButton(
                        icon = if (clip.isMuted) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                        label = if (clip.isMuted) "Suarakan" else "Bisukan",
                        testTag = "clip_action_mute_btn",
                        isActive = clip.isMuted
                    ) {
                        val updatedClips = TimelineEngine.updateClip(clips, clip.id) { it.copy(isMuted = !it.isMuted) }
                        commitEdit(currentProject, updatedClips, true)
                    }
                }
                grid.item {
                    ToolbarButton(Icons.Outlined.ContentCopy, "Duplikat", "clip_action_duplicate_btn") {
                        val updatedClips = TimelineEngine.duplicateClip(clips, clip.id)
                        commitEdit(currentProject, updatedClips, true)
                    }
                }
                if (clipIdx > 0) {
                    grid.item {
                        ToolbarButton(Icons.Outlined.ChevronLeft, "Geser Kiri", "clip_action_move_left_btn") {
                            commitEdit(currentProject, TimelineEngine.moveClip(clips, clip.id, -1), true)
                        }
                    }
                }
                if (clipIdx in 0 until clips.lastIndex) {
                    grid.item {
                        ToolbarButton(Icons.Outlined.ChevronRight, "Geser Kanan", "clip_action_move_right_btn") {
                            commitEdit(currentProject, TimelineEngine.moveClip(clips, clip.id, 1), true)
                        }
                    }
                }
                if (clips.size > 1) {
                    grid.item {
                        ToolbarButton(Icons.Outlined.Delete, "Hapus", "clip_action_delete_btn") {
                            val updatedClips = TimelineEngine.deleteClip(clips, clip.id)
                            selectedClipId = null
                            commitEdit(currentProject, updatedClips, true)
                            playheadMs = playheadMs.coerceIn(0L, TimelineEngine.totalDurationMs(updatedClips))
                        }
                    }
                }
            }
        }

        val addToolItemsToRow: androidx.compose.foundation.lazy.LazyListScope.() -> Unit = {
            if (selectedToolCategory == "Semua" || selectedToolCategory == "Dasar") {
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.LibraryAdd,
                        label = "Tambah Video",
                        testTag = "tool_append_video_btn",
                        onClick = {
                            appendVideoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.ContentCut,
                        label = "Split",
                        testTag = "tool_split_btn",
                        onClick = performSplitAtPlayhead
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.MovieFilter,
                        label = "Auto Split",
                        testTag = "tool_scene_detect_btn",
                        onClick = { showSceneDetectSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.RecordVoiceOver,
                        label = "AI Naskah",
                        testTag = "tool_voiceover_btn",
                        onClick = { showVoiceoverSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.TextFields,
                        label = "Teks",
                        testTag = "tool_text_btn",
                        isActive = textOverlays.isNotEmpty(),
                        onClick = { showTextSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.LibraryMusic,
                        label = "Musik & Vol",
                        testTag = "tool_audio_eq_btn",
                        isActive = !currentProject.audioTrackUri.isNullOrBlank(),
                        onClick = { showAudioSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.FilterAlt,
                        label = "Filter",
                        testTag = "tool_filters_btn",
                        isActive = currentProject.activeFilter != "Original" && currentProject.activeFilter != "Normal",
                        onClick = { showFilterSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.SlowMotionVideo,
                        label = "Kecepatan",
                        testTag = "tool_speed_btn",
                        isActive = currentProject.speedRamping != "Normal (1x)",
                        onClick = { showSpeedSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.Layers,
                        label = "Layer",
                        testTag = "tool_keyframe_layers_btn",
                        onClick = { showKeyframeStudioSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.Videocam,
                        label = "Crop & Zoom",
                        testTag = "tool_motion_btn",
                        isActive = kotlin.math.abs(currentProject.zoomScale - 1.0f) > 0.03f || kotlin.math.abs(currentProject.rotationAngle) > 0.5f,
                        onClick = { showMotionSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.VideoLibrary,
                        label = if (currentProject.videoUri == null) "Impor Video" else "Ganti Video",
                        testTag = "tool_import_video_btn",
                        onClick = {
                            pickMainVideoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                    )
                }
            }

            if (selectedToolCategory == "Semua" || selectedToolCategory == "Warna") {
                if (selectedToolCategory == "Warna") {
                    item {
                        ToolbarButton(
                            icon = Icons.Outlined.FilterAlt,
                            label = "Filter",
                            testTag = "tool_filters_btn",
                            isActive = currentProject.activeFilter != "Original" && currentProject.activeFilter != "Normal",
                            onClick = { showFilterSheet = true }
                        )
                    }
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.Tune,
                        label = "Sesuaikan",
                        testTag = "tool_color_btn",
                        onClick = { showColorGradeSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.Palette,
                        label = "Color Wheels",
                        testTag = "tool_color_wheels_btn",
                        onClick = { showColorWheelsScopesSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.BarChart,
                        label = "Scopes",
                        testTag = "tool_video_scopes_btn",
                        isActive = currentProject.videoScopesMode != "Off",
                        onClick = {
                            val nextMode = when (currentProject.videoScopesMode) {
                                "Off" -> "RGB Waveform"
                                "RGB Waveform" -> "Vectorscope"
                                "Vectorscope" -> "False Color"
                                else -> "Off"
                            }
                            commitEdit(currentProject.copy(videoScopesMode = nextMode), clips, false)
                        }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.AspectRatio,
                        label = "Framing",
                        testTag = "tool_anamorphic_btn",
                        isActive = currentProject.cinematicLetterboxBars != "Off",
                        onClick = { showAnamorphicFramingSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.Speed,
                        label = "Motion Blur",
                        testTag = "tool_shutter_blur_btn",
                        onClick = { showShutterMotionBlurSheet = true }
                    )
                }
            }

            if (selectedToolCategory == "Semua" || selectedToolCategory == "Audio") {
                if (selectedToolCategory == "Audio") {
                    item {
                        ToolbarButton(
                            icon = Icons.Outlined.LibraryMusic,
                            label = "Musik & Vol",
                            testTag = "tool_audio_eq_btn",
                            isActive = !currentProject.audioTrackUri.isNullOrBlank(),
                            onClick = { showAudioSheet = true }
                        )
                    }
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.Mic,
                        label = "AI Audio",
                        testTag = "tool_ai_audio_btn",
                        onClick = { showAiAudioStudioSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.GraphicEq,
                        label = "Efek Suara",
                        testTag = "tool_voice_btn",
                        onClick = { showVoiceSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.FlashOn,
                        label = "Auto Beat",
                        testTag = "tool_auto_beat_btn",
                        isActive = currentProject.autoBeatEnabled,
                        onClick = { showAutoBeatSheet = true }
                    )
                }
            }

            if (selectedToolCategory == "Semua" || selectedToolCategory == "Efek Pro") {
                if (selectedToolCategory == "Efek Pro") {
                    item {
                        ToolbarButton(
                            icon = Icons.Outlined.TextFields,
                            label = "Teks",
                            testTag = "tool_text_btn",
                            isActive = textOverlays.isNotEmpty(),
                            onClick = { showTextSheet = true }
                        )
                    }
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.SwapHoriz,
                        label = "Transisi",
                        testTag = "tool_transition_btn",
                        onClick = { showTransitionSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.Subtitles,
                        label = "Caption",
                        testTag = "tool_animated_caption_btn",
                        onClick = { showAnimatedCaptionSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.CropPortrait,
                        label = "Mask & Blend",
                        testTag = "tool_mask_blend_btn",
                        isActive = currentProject.maskShape != "None",
                        onClick = { showMaskBlendingSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.BlurOn,
                        label = "Chroma Key",
                        testTag = "tool_chroma_btn",
                        onClick = { showChromaKeySheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.WorkspacePremium,
                        label = "Aset LUT",
                        testTag = "tool_premium_assets_btn",
                        onClick = { showPremiumAssetStudioSheet = true }
                    )
                }
            }

            if (selectedToolCategory == "Semua" || selectedToolCategory == "AI Studio") {
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.Shield,
                        label = "Stabilizer",
                        testTag = "tool_stabilizer_btn",
                        onClick = { showStabilizerSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.Crop,
                        label = "Auto Reframe",
                        testTag = "tool_auto_reframe_btn",
                        onClick = { showAutoReframeSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.CenterFocusStrong,
                        label = "Tracking",
                        testTag = "tool_camera_tracking_btn",
                        onClick = { showCameraTrackingSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.WbSunny,
                        label = "Relight AI",
                        testTag = "tool_ai_relight_btn",
                        onClick = { showAiRelightSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.AutoFixHigh,
                        label = "Hapus BG",
                        testTag = "tool_ai_image_bg_btn",
                        onClick = { showAiImageBackgroundSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.Animation,
                        label = "AI Gerak",
                        testTag = "tool_ai_motion_btn",
                        onClick = { showAiMotionStudioSheet = true }
                    )
                }
                item {
                    ToolbarButton(
                        icon = Icons.Outlined.Face,
                        label = "Avatar AI",
                        testTag = "tool_ai_avatar_btn",
                        onClick = { showAiAvatarSheet = true }
                    )
                }
            }
        }

        val addToolItemsToGrid: LazyGridScope.() -> Unit = {
            if (selectedToolCategory == "Semua" || selectedToolCategory == "Dasar") {
                item { ToolbarButton(Icons.Outlined.LibraryAdd, "Tambah Video", "tool_append_video_btn") { appendVideoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) } }
                item { ToolbarButton(Icons.Outlined.ContentCut, "Split", "tool_split_btn") { performSplitAtPlayhead() } }
                item { ToolbarButton(Icons.Outlined.MovieFilter, "Auto Split", "tool_scene_detect_btn") { showSceneDetectSheet = true } }
                item { ToolbarButton(Icons.Outlined.TextFields, "Teks", "tool_text_btn", isActive = textOverlays.isNotEmpty()) { showTextSheet = true } }
                item { ToolbarButton(Icons.Outlined.LibraryMusic, "Musik & Vol", "tool_audio_eq_btn", isActive = !currentProject.audioTrackUri.isNullOrBlank()) { showAudioSheet = true } }
                item { ToolbarButton(Icons.Outlined.FilterAlt, "Filter", "tool_filters_btn", isActive = currentProject.activeFilter != "Original" && currentProject.activeFilter != "Normal") { showFilterSheet = true } }
                item { ToolbarButton(Icons.Outlined.SlowMotionVideo, "Kecepatan", "tool_speed_btn", isActive = currentProject.speedRamping != "Normal (1x)") { showSpeedSheet = true } }
                item { ToolbarButton(Icons.Outlined.Layers, "Layer", "tool_keyframe_layers_btn") { showKeyframeStudioSheet = true } }
                item { ToolbarButton(Icons.Outlined.Videocam, "Crop & Zoom", "tool_motion_btn", isActive = kotlin.math.abs(currentProject.zoomScale - 1.0f) > 0.03f || kotlin.math.abs(currentProject.rotationAngle) > 0.5f) { showMotionSheet = true } }
                item { ToolbarButton(Icons.Outlined.VideoLibrary, if (currentProject.videoUri == null) "Impor Video" else "Ganti Video", "tool_import_video_btn") { pickMainVideoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) } }
            }
            if (selectedToolCategory == "Semua" || selectedToolCategory == "Warna") {
                if (selectedToolCategory == "Warna") {
                    item { ToolbarButton(Icons.Outlined.FilterAlt, "Filter", "tool_filters_btn", isActive = currentProject.activeFilter != "Original" && currentProject.activeFilter != "Normal") { showFilterSheet = true } }
                }
                item { ToolbarButton(Icons.Outlined.Tune, "Sesuaikan", "tool_color_btn") { showColorGradeSheet = true } }
                item { ToolbarButton(Icons.Outlined.Palette, "Color Wheels", "tool_color_wheels_btn") { showColorWheelsScopesSheet = true } }
                item {
                    ToolbarButton(Icons.Outlined.BarChart, "Scopes", "tool_video_scopes_btn", isActive = currentProject.videoScopesMode != "Off") {
                        val nextMode = when (currentProject.videoScopesMode) {
                            "Off" -> "RGB Waveform"
                            "RGB Waveform" -> "Vectorscope"
                            "Vectorscope" -> "False Color"
                            else -> "Off"
                        }
                        commitEdit(currentProject.copy(videoScopesMode = nextMode), clips, false)
                    }
                }
                item { ToolbarButton(Icons.Outlined.AspectRatio, "Framing", "tool_anamorphic_btn", isActive = currentProject.cinematicLetterboxBars != "Off") { showAnamorphicFramingSheet = true } }
                item { ToolbarButton(Icons.Outlined.Speed, "Motion Blur", "tool_shutter_blur_btn") { showShutterMotionBlurSheet = true } }
            }
            if (selectedToolCategory == "Semua" || selectedToolCategory == "Audio") {
                if (selectedToolCategory == "Audio") {
                    item { ToolbarButton(Icons.Outlined.LibraryMusic, "Musik & Vol", "tool_audio_eq_btn", isActive = !currentProject.audioTrackUri.isNullOrBlank()) { showAudioSheet = true } }
                }
                item { ToolbarButton(Icons.Outlined.Mic, "AI Audio", "tool_ai_audio_btn") { showAiAudioStudioSheet = true } }
                item { ToolbarButton(Icons.Outlined.RecordVoiceOver, "AI Naskah", "tool_voiceover_btn_audio") { showVoiceoverSheet = true } }
                item { ToolbarButton(Icons.Outlined.GraphicEq, "Efek Suara", "tool_voice_btn") { showVoiceSheet = true } }
                item { ToolbarButton(Icons.Outlined.FlashOn, "Auto Beat", "tool_auto_beat_btn", isActive = currentProject.autoBeatEnabled) { showAutoBeatSheet = true } }
            }
            if (selectedToolCategory == "Semua" || selectedToolCategory == "Efek Pro") {
                if (selectedToolCategory == "Efek Pro") {
                    item { ToolbarButton(Icons.Outlined.TextFields, "Teks", "tool_text_btn", isActive = textOverlays.isNotEmpty()) { showTextSheet = true } }
                }
                item { ToolbarButton(Icons.Outlined.SwapHoriz, "Transisi", "tool_transition_btn") { showTransitionSheet = true } }
                item { ToolbarButton(Icons.Outlined.Subtitles, "Caption", "tool_animated_caption_btn") { showAnimatedCaptionSheet = true } }
                item { ToolbarButton(Icons.Outlined.CropPortrait, "Mask & Blend", "tool_mask_blend_btn", isActive = currentProject.maskShape != "None") { showMaskBlendingSheet = true } }
                item { ToolbarButton(Icons.Outlined.BlurOn, "Chroma Key", "tool_chroma_btn") { showChromaKeySheet = true } }
                item { ToolbarButton(Icons.Outlined.WorkspacePremium, "Aset LUT", "tool_premium_assets_btn") { showPremiumAssetStudioSheet = true } }
            }
            if (selectedToolCategory == "Semua" || selectedToolCategory == "AI Studio") {
                item { ToolbarButton(Icons.Outlined.RecordVoiceOver, "AI Naskah", "tool_voiceover_btn_ai") { showVoiceoverSheet = true } }
                item { ToolbarButton(Icons.Outlined.Shield, "Stabilizer", "tool_stabilizer_btn") { showStabilizerSheet = true } }
                item { ToolbarButton(Icons.Outlined.Crop, "Auto Reframe", "tool_auto_reframe_btn") { showAutoReframeSheet = true } }
                item { ToolbarButton(Icons.Outlined.CenterFocusStrong, "Tracking", "tool_camera_tracking_btn") { showCameraTrackingSheet = true } }
                item { ToolbarButton(Icons.Outlined.WbSunny, "Relight AI", "tool_ai_relight_btn") { showAiRelightSheet = true } }
                item { ToolbarButton(Icons.Outlined.AutoFixHigh, "Hapus BG", "tool_ai_image_bg_btn") { showAiImageBackgroundSheet = true } }
                item { ToolbarButton(Icons.Outlined.Animation, "AI Gerak", "tool_ai_motion_btn") { showAiMotionStudioSheet = true } }
                item { ToolbarButton(Icons.Outlined.Face, "Avatar AI", "tool_ai_avatar_btn") { showAiAvatarSheet = true } }
            }
        }

        val editingToolbarSection: @Composable (Modifier, Boolean) -> Unit = { toolbarModifier, gridMode ->
            Surface(
                modifier = toolbarModifier,
                color = CinematicCard,
                border = if (gridMode) BorderStroke(1.dp, CinematicBorder) else null
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    val activeClip = selectedClip
                    if (activeClip != null) {
                        // Context-Aware Clip Inspector Header (CapCut / Premiere Pro Style)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CinematicSurface)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Movie,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${activeClip.label} · ${formatTimecode(activeClip.effectiveDurationMs)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(
                                onClick = { selectedClipId = null },
                                modifier = Modifier.testTag("deselect_clip_btn")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Tutup", tint = CinematicTextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Selesai", color = CinematicTextSecondary, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        if (gridMode) {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 88.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                addClipContextItems(this)
                            }
                        } else {
                            val clipIdx = clips.indexOfFirst { it.id == activeClip.id }
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = if (isCompactHeight) 6.dp else 10.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                item { ToolbarButton(Icons.Outlined.ContentCut, "Split", "clip_action_split_btn") { performSplitAtPlayhead() } }
                                item { ToolbarButton(Icons.Outlined.MovieFilter, "Auto Split", "clip_action_scene_split_btn") { showSceneDetectSheet = true } }
                                item { ToolbarButton(Icons.Outlined.Tune, "Trim", "clip_action_trim_btn") { showClipTrimSheet = true } }
                                item {
                                    val nextSpeed = when (activeClip.speed) {
                                        1.0f -> 1.5f
                                        1.5f -> 2.0f
                                        2.0f -> 0.5f
                                        0.5f -> 0.75f
                                        else -> 1.0f
                                    }
                                    ToolbarButton(
                                        icon = Icons.Outlined.SlowMotionVideo,
                                        label = "Speed ${activeClip.speed}x",
                                        testTag = "clip_action_speed_btn",
                                        isActive = activeClip.speed != 1.0f
                                    ) {
                                        val updatedClips = TimelineEngine.updateClip(clips, activeClip.id) { it.copy(speed = nextSpeed) }
                                        commitEdit(currentProject, updatedClips, true)
                                    }
                                }
                                item {
                                    ToolbarButton(
                                        icon = if (activeClip.isMuted) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                                        label = if (activeClip.isMuted) "Suarakan" else "Bisukan",
                                        testTag = "clip_action_mute_btn",
                                        isActive = activeClip.isMuted
                                    ) {
                                        val updatedClips = TimelineEngine.updateClip(clips, activeClip.id) { it.copy(isMuted = !it.isMuted) }
                                        commitEdit(currentProject, updatedClips, true)
                                    }
                                }
                                item {
                                    ToolbarButton(Icons.Outlined.ContentCopy, "Duplikat", "clip_action_duplicate_btn") {
                                        commitEdit(currentProject, TimelineEngine.duplicateClip(clips, activeClip.id), true)
                                    }
                                }
                                if (clipIdx > 0) {
                                    item {
                                        ToolbarButton(Icons.Outlined.ChevronLeft, "Geser Kiri", "clip_action_move_left_btn") {
                                            commitEdit(currentProject, TimelineEngine.moveClip(clips, activeClip.id, -1), true)
                                        }
                                    }
                                }
                                if (clipIdx in 0 until clips.lastIndex) {
                                    item {
                                        ToolbarButton(Icons.Outlined.ChevronRight, "Geser Kanan", "clip_action_move_right_btn") {
                                            commitEdit(currentProject, TimelineEngine.moveClip(clips, activeClip.id, 1), true)
                                        }
                                    }
                                }
                                if (clips.size > 1) {
                                    item {
                                        ToolbarButton(Icons.Outlined.Delete, "Hapus", "clip_action_delete_btn") {
                                            val updatedClips = TimelineEngine.deleteClip(clips, activeClip.id)
                                            selectedClipId = null
                                            commitEdit(currentProject, updatedClips, true)
                                            playheadMs = playheadMs.coerceIn(0L, TimelineEngine.totalDurationMs(updatedClips))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        ScrollableTabRow(
                            selectedTabIndex = when (selectedToolCategory) {
                                "Dasar" -> 0
                                "Warna" -> 1
                                "Audio" -> 2
                                "Efek Pro" -> 3
                                "AI Studio" -> 4
                                else -> 5
                            },
                            containerColor = CinematicSurface,
                            contentColor = NeonCyan,
                            edgePadding = 8.dp,
                            divider = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                        ) {
                            val categories = listOf(
                                "Dasar" to "Dasar",
                                "Warna" to "Warna",
                                "Audio" to "Audio",
                                "Efek Pro" to "Efek Pro",
                                "AI Studio" to "AI Studio",
                                "Semua" to "Semua"
                            )
                            categories.forEach { (key, label) ->
                                Tab(
                                    selected = selectedToolCategory == key,
                                    onClick = { selectedToolCategory = key },
                                    text = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selectedToolCategory == key) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selectedToolCategory == key) NeonCyan else CinematicTextSecondary
                                        )
                                    }
                                )
                            }
                        }

                        if (gridMode) {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 88.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                addToolItemsToGrid()
                            }
                        } else {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = if (isCompactHeight) 6.dp else 10.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                addToolItemsToRow()
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                // 1. Foldable Tabletop Posture: video preview upright on top half, controls & timeline on bottom half
                isTabletop -> {
                    previewCanvasSection(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .navigationBarsPadding()
                    ) {
                        transportControlSection()
                        timelineTracksSection(
                            Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                        editingToolbarSection(Modifier.fillMaxWidth(), false)
                    }
                }
                // 2. Expanded Width (>= 840dp): Studio Desktop / Tablet Two-Pane Top (Preview + Docked Tool Rack) & Full-Width Timeline Bottom
                widthClass == AppWidthSizeClass.EXPANDED -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.62f)
                                .fillMaxHeight()
                        ) {
                            previewCanvasSection(
                                Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                            transportControlSection()
                        }
                        editingToolbarSection(
                            Modifier
                                .weight(0.38f)
                                .fillMaxHeight(),
                            true
                        )
                    }
                    timelineTracksSection(
                        Modifier
                            .fillMaxWidth()
                            .height(166.dp)
                            .navigationBarsPadding()
                    )
                }
                // 3. Compact Height (< 480dp, phone in landscape): Side-by-side Preview & Timeline + Compact Bottom Toolbar
                isCompactHeight -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        previewCanvasSection(
                            Modifier
                                .weight(0.45f)
                                .fillMaxHeight()
                        )
                        Column(
                            modifier = Modifier
                                .weight(0.55f)
                                .fillMaxHeight()
                        ) {
                            transportControlSection()
                            timelineTracksSection(
                                Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }
                    editingToolbarSection(
                        Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        false
                    )
                }
                // 4. Standard Portrait (Compact / Medium width & Medium/Expanded height)
                else -> {
                    previewCanvasSection(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                    transportControlSection()
                    timelineTracksSection(
                        Modifier
                            .fillMaxWidth()
                            .height(if (isExpandedHeight) 196.dp else 164.dp)
                    )
                    editingToolbarSection(
                        Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        false
                    )
                }
            }
        }

        // Pro 1. Studio Color Wheels (3-Way) & Video Scopes Sheet
        if (showColorWheelsScopesSheet) {
            var sheetBaseline by remember { mutableStateOf(currentProject) }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showColorWheelsScopesSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Palette, contentDescription = "Color Wheels", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("3-Way Color Wheels & Scopes", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("1. Monitor Video Scopes (Kalibrasi Siaran):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Off", "RGB Waveform", "Vectorscope", "False Color").forEach { mode ->
                            FilterChip(
                                selected = currentProject.videoScopesMode == mode,
                                onClick = { currentProject = currentProject.copy(videoScopesMode = mode) },
                                label = { Text(mode, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = Color.Black
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("2. Roda Warna Sinematik (Lift, Gamma, Gain):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))

                    // Shadows / Lift
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Shadows / Lift (Area Gelap): ${String.format("%.2f", currentProject.liftShadows)}", color = Color.White, fontSize = 12.sp)
                        Box(modifier = Modifier.size(16.dp).background(Color(0xFF212121), CircleShape).border(1.dp, NeonCyan, CircleShape))
                    }
                    Slider(
                        value = currentProject.liftShadows,
                        onValueChange = { currentProject = currentProject.copy(liftShadows = it) },
                        valueRange = -0.5f..0.5f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    // Midtones / Gamma
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Midtones / Gamma (Warna Kulit): ${String.format("%.2f", currentProject.gammaMidtones)}", color = Color.White, fontSize = 12.sp)
                        Box(modifier = Modifier.size(16.dp).background(Color(0xFF757575), CircleShape).border(1.dp, NeonPurple, CircleShape))
                    }
                    Slider(
                        value = currentProject.gammaMidtones,
                        onValueChange = { currentProject = currentProject.copy(gammaMidtones = it) },
                        valueRange = -0.5f..0.5f,
                        colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple)
                    )

                    // Highlights / Gain
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Highlights / Gain (Area Terang): ${String.format("%.2f", currentProject.gainHighlights)}", color = Color.White, fontSize = 12.sp)
                        Box(modifier = Modifier.size(16.dp).background(Color(0xFFFAFAFA), CircleShape).border(1.dp, Color.White, CircleShape))
                    }
                    Slider(
                        value = currentProject.gainHighlights,
                        onValueChange = { currentProject = currentProject.copy(gainHighlights = it) },
                        valueRange = -0.5f..0.5f,
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = NeonCyan)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("3. White Balance & Tint Pro:", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Temperature: ${currentProject.colorTemperature}K (2500K Hangat - 9500K Dingin)", color = Color.White, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                    Slider(
                        value = currentProject.colorTemperature.toFloat(),
                        onValueChange = { currentProject = currentProject.copy(colorTemperature = it.toInt()) },
                        valueRange = 2500f..9500f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFFFB74D), activeTrackColor = Color(0xFFFFB74D))
                    )

                    Text("Tint (Green - Magenta): ${String.format("%.1f", currentProject.colorTint)}", color = Color.White, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                    Slider(
                        value = currentProject.colorTint,
                        onValueChange = { currentProject = currentProject.copy(colorTint = it) },
                        valueRange = -30f..30f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFE040FB), activeTrackColor = Color(0xFFE040FB))
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                sheetBaseline = commitFromBaseline(
                                    sheetBaseline,
                                    currentProject.copy(
                                        liftShadows = 0f,
                                        gammaMidtones = 0f,
                                        gainHighlights = 0f,
                                        colorTemperature = 5600,
                                        colorTint = 0f
                                    ),
                                    clips,
                                    true
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset", color = Color.LightGray)
                        }
                        Button(
                            onClick = {
                                commitFromBaseline(sheetBaseline, currentProject, clips, true)
                                showColorWheelsScopesSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier.weight(2f)
                        ) {
                            Text("Terapkan Color Wheels", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // Pro 2. Studio Masking & Blending Modes Pro Sheet
        if (showMaskBlendingSheet) {
            val sheetBaseline = remember { currentProject }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showMaskBlendingSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CropPortrait, contentDescription = "Mask & Blend", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Studio Masking & Blending Modes", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("1. Bentuk Masking Presisi (Mask Shape):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    val shapes = listOf("None", "Linear Split", "Radial Vignette", "Box Rectangle")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        shapes.forEach { shape ->
                            FilterChip(
                                selected = currentProject.maskShape == shape,
                                onClick = { currentProject = currentProject.copy(maskShape = shape) },
                                label = { Text(shape, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = Color.Black
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Invert Mask (Balikkan Area)", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = currentProject.maskInverted,
                            onCheckedChange = { currentProject = currentProject.copy(maskInverted = it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonPurple, checkedTrackColor = NeonCyan)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Mask Feathering (Kelembutan Tepi): ${currentProject.maskFeather.toInt()} px", color = Color.White, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                    Slider(
                        value = currentProject.maskFeather,
                        onValueChange = { currentProject = currentProject.copy(maskFeather = it) },
                        valueRange = 0f..40f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("2. Composite Blending Modes (Mode Campuran Layer):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))

                    val blendModes = listOf(
                        "Normal" to "Komposisi standar tanpa efek campuran",
                        "Screen" to "Menerangi & menghilangkan warna hitam (cocok untuk api/cahaya)",
                        "Multiply" to "Menggelapkan & menyatukan bayangan secara alami",
                        "Overlay" to "Meningkatkan kontras sinematik antara dua layer",
                        "Color Dodge" to "Kilau cahaya intensif neon & eksposur tinggi",
                        "Soft Light" to "Pencahayaan difus lembut bergaya majalah"
                    )

                    blendModes.forEach { (mode, desc) ->
                        Button(
                            onClick = { currentProject = currentProject.copy(compositeBlendMode = mode) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.compositeBlendMode == mode) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(mode, color = if (currentProject.compositeBlendMode == mode) Color.Black else Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(desc, color = if (currentProject.compositeBlendMode == mode) Color.DarkGray else Color.LightGray, fontSize = 10.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showMaskBlendingSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Masking & Blending", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // Pro 3. Studio Shutter Angle & Motion Blur Sheet
        if (showShutterMotionBlurSheet) {
            val sheetBaseline = remember { currentProject }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showShutterMotionBlurSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Speed, contentDescription = "Shutter Blur", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Shutter Angle & Motion Blur Pro", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("1. Standar Sudut Shutter (Shutter Angle):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))

                    val angles = listOf(
                        "180° Cinema Standard" to "Aturan 180° sinema klasik dengan ritme natural mata manusia",
                        "90° Action Sports" to "Gerakan sangat tajam tanpa blur untuk adegan laga cepat",
                        "360° Dreamy Motion Trail" to "Motion blur penuh ekspresif untuk efek dreamy / transisi estetik"
                    )

                    angles.forEach { (angle, desc) ->
                        Button(
                            onClick = { currentProject = currentProject.copy(shutterAngle = angle) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.shutterAngle == angle) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(angle, color = if (currentProject.shutterAngle == angle) Color.Black else Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(desc, color = if (currentProject.shutterAngle == angle) Color.DarkGray else Color.LightGray, fontSize = 10.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("2. Kualitas Sampling Optical Motion Blur:", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(8 to "8 Samples", 16 to "16 Samples (Pro)", 32 to "32 Samples (Ultra)").forEach { (samples, label) ->
                            FilterChip(
                                selected = currentProject.motionBlurSamples == samples,
                                onClick = { currentProject = currentProject.copy(motionBlurSamples = samples) },
                                label = { Text(label, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonPurple,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showShutterMotionBlurSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Shutter & Blur", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // Pro 4. Studio Lensa Anamorphic & Framing Bioskop Sheet
        if (showAnamorphicFramingSheet) {
            val sheetBaseline = remember { currentProject }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showAnamorphicFramingSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AspectRatio, contentDescription = "Anamorphic", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Lensa Anamorphic & Framing Bioskop", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("1. Anamorphic Lens De-squeeze (Peregangan Lensa):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    val desqueezes = listOf(
                        "None (1.0x)",
                        "1.33x Anamorphic",
                        "1.5x Anamorphic",
                        "2.0x CinemaScope"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        desqueezes.forEach { dq ->
                            FilterChip(
                                selected = currentProject.anamorphicDesqueeze == dq,
                                onClick = { currentProject = currentProject.copy(anamorphicDesqueeze = dq) },
                                label = { Text(dq, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = Color.Black
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("2. Rasio Aspek Sinematik Letterbox (Overlay Pita Hitam):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))

                    val letterboxes = listOf(
                        "Off" to "Tanpa Letterbox (Layar Penuh Standar)",
                        "2.39:1 CinemaScope" to "Format Film Bioskop Hollywood Layar Sangat Lebar",
                        "1.85:1 VistaVision" to "Format Standar Teater Film Layar Lebar Klasik",
                        "4:3 Classic Academy" to "Format Kotak Vintage / Film Retro 35mm"
                    )

                    letterboxes.forEach { (lb, desc) ->
                        Button(
                            onClick = { currentProject = currentProject.copy(cinematicLetterboxBars = lb) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.cinematicLetterboxBars == lb) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(lb, color = if (currentProject.cinematicLetterboxBars == lb) Color.Black else Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(desc, color = if (currentProject.cinematicLetterboxBars == lb) Color.DarkGray else Color.LightGray, fontSize = 10.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showAnamorphicFramingSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Framing Anamorphic", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 1. Intuitive Layer Manager & Keyframe Animation Studio Sheet
        if (showKeyframeStudioSheet) {
            var sheetBaseline by remember { mutableStateOf(currentProject) }
            var layerSheetTab by remember { mutableIntStateOf(0) }
            val isTextSolo = currentProject.layerTextVisible && !currentProject.layerVfxVisible && !currentProject.layerPiPVisible
            val isVfxSolo = !currentProject.layerTextVisible && currentProject.layerVfxVisible && !currentProject.layerPiPVisible

            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    isMuted = sheetBaseline.isAudioMuted
                    showKeyframeStudioSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Layers, contentDescription = "Manajer Layer", tint = NeonCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Manajer Layer",
                                style = MaterialTheme.typography.titleLarge,
                                color = CinematicTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(
                            onClick = {
                                sheetBaseline = commitFromBaseline(
                                    sheetBaseline,
                                    currentProject.copy(
                                        layerTextVisible = true,
                                        layerVfxVisible = true,
                                        layerPiPVisible = true,
                                        isAudioMuted = false,
                                        keyframeOpacity = 1.0f
                                    ),
                                    clips,
                                    true
                                )
                                isMuted = false
                            },
                            modifier = Modifier.testTag("layer_show_all_btn")
                        ) {
                            Text("Tampilkan Semua", color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    // Clean 2-tab mode selector: Daftar Layer (default) | Animasi Keyframe
                    TabRow(
                        selectedTabIndex = layerSheetTab,
                        containerColor = CinematicCard,
                        contentColor = NeonCyan,
                        modifier = Modifier.clip(RoundedCornerShape(10.dp))
                    ) {
                        Tab(
                            selected = layerSheetTab == 0,
                            onClick = { layerSheetTab = 0 },
                            text = { Text("Daftar Layer (5)", style = MaterialTheme.typography.labelMedium) }
                        )
                        Tab(
                            selected = layerSheetTab == 1,
                            onClick = { layerSheetTab = 1 },
                            text = { Text("Gerakan & Keyframe", style = MaterialTheme.typography.labelMedium) }
                        )
                    }

                    if (layerSheetTab == 0) {
                        // Layer V4: Teks & Caption
                        LayerStackRowCard(
                            badge = "V4",
                            title = "Teks & Caption",
                            subtitle = if (currentProject.layerTextVisible) {
                                if (textOverlays.isEmpty()) "Belum ada teks"
                                else "${textOverlays.size} teks · ${textOverlays.first().text}"
                            } else "Tersembunyi dari layar",
                            isVisible = currentProject.layerTextVisible,
                            isSoloActive = isTextSolo,
                            accentColor = NeonPurple,
                            visibilityTestTag = "layer_toggle_text_btn",
                            onToggleVisibility = {
                                sheetBaseline = commitFromBaseline(
                                    sheetBaseline,
                                    currentProject.copy(layerTextVisible = !currentProject.layerTextVisible),
                                    clips,
                                    true
                                )
                            },
                            onToggleSolo = {
                                val nextProject = if (isTextSolo) {
                                    currentProject.copy(layerTextVisible = true, layerVfxVisible = true, layerPiPVisible = true)
                                } else {
                                    currentProject.copy(layerTextVisible = true, layerVfxVisible = false, layerPiPVisible = false)
                                }
                                sheetBaseline = commitFromBaseline(sheetBaseline, nextProject, clips, true)
                            },
                            actionLabel = "Ubah",
                            onActionClick = {
                                overlayText = textOverlays.firstOrNull()?.text.orEmpty()
                                commitFromBaseline(sheetBaseline, currentProject, clips, true)
                                showKeyframeStudioSheet = false
                                showTextSheet = true
                            }
                        )

                        // Layer V3: Warna, Filter & LUT
                        LayerStackRowCard(
                            badge = "V3",
                            title = "Warna & Filter (VFX)",
                            subtitle = if (currentProject.layerVfxVisible) "${currentProject.activeFilter} · ${currentProject.selectedLutFilter.substringBefore(" Pro")}" else "Asli (Filter & Warna Dinonaktifkan)",
                            isVisible = currentProject.layerVfxVisible,
                            isSoloActive = isVfxSolo,
                            accentColor = NeonCyan,
                            visibilityTestTag = "layer_toggle_vfx_btn",
                            onToggleVisibility = {
                                sheetBaseline = commitFromBaseline(
                                    sheetBaseline,
                                    currentProject.copy(layerVfxVisible = !currentProject.layerVfxVisible),
                                    clips,
                                    true
                                )
                            },
                            onToggleSolo = {
                                val nextProject = if (isVfxSolo) {
                                    currentProject.copy(layerTextVisible = true, layerVfxVisible = true, layerPiPVisible = true)
                                } else {
                                    currentProject.copy(layerTextVisible = false, layerVfxVisible = true, layerPiPVisible = false)
                                }
                                sheetBaseline = commitFromBaseline(sheetBaseline, nextProject, clips, true)
                            },
                            actionLabel = "Filter",
                            onActionClick = {
                                commitFromBaseline(sheetBaseline, currentProject, clips, true)
                                showKeyframeStudioSheet = false
                                showFilterSheet = true
                            }
                        )

                        // Layer V2: Overlay & Masking
                        LayerStackRowCard(
                            badge = "V2",
                            title = "Overlay & Masking",
                            subtitle = if (currentProject.layerPiPVisible) "Mask: ${currentProject.maskShape} · ${currentProject.compositeBlendMode}" else "Panduan & Overlay Disembunyikan",
                            isVisible = currentProject.layerPiPVisible,
                            isSoloActive = false,
                            accentColor = NeonPurple,
                            visibilityTestTag = "layer_toggle_pip_btn",
                            onToggleVisibility = {
                                sheetBaseline = commitFromBaseline(
                                    sheetBaseline,
                                    currentProject.copy(layerPiPVisible = !currentProject.layerPiPVisible),
                                    clips,
                                    true
                                )
                            },
                            onToggleSolo = null,
                            actionLabel = "Mask",
                            onActionClick = {
                                commitFromBaseline(sheetBaseline, currentProject, clips, true)
                                showKeyframeStudioSheet = false
                                showMaskBlendingSheet = true
                            }
                        )

                        // Layer V1: Video Utama
                        LayerStackRowCard(
                            badge = "V1",
                            title = "Video Utama",
                            subtitle = if (currentProject.videoUri.isNullOrBlank()) "Belum ada video dimasukkan" else "${clips.size} Klip · ${formatTimecode(totalTimelineMs)}",
                            isVisible = true,
                            isSoloActive = false,
                            accentColor = NeonCyan,
                            visibilityTestTag = "layer_main_video_row",
                            onToggleVisibility = null,
                            onToggleSolo = null,
                            actionLabel = if (currentProject.videoUri.isNullOrBlank()) "Impor" else "Ganti",
                            onActionClick = {
                                showKeyframeStudioSheet = false
                                pickMainVideoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            }
                        )

                        // Layer A1: Audio & Musik
                        val audioActive = !(isMuted || currentProject.isAudioMuted)
                        LayerStackRowCard(
                            badge = "A1",
                            title = "Audio & Musik",
                            subtitle = if (audioActive) "${currentProject.audioTrackName} · ${currentProject.audioEqualizer}" else "Audio Dibisukan",
                            isVisible = audioActive,
                            isSoloActive = false,
                            accentColor = if (audioActive) NeonCyan else AccentRed,
                            visibilityTestTag = "layer_toggle_audio_btn",
                            onToggleVisibility = {
                                isMuted = !isMuted
                                sheetBaseline = commitFromBaseline(
                                    sheetBaseline,
                                    currentProject.copy(isAudioMuted = isMuted),
                                    clips,
                                    true
                                )
                            },
                            onToggleSolo = null,
                            actionLabel = "Audio",
                            onActionClick = {
                                commitFromBaseline(sheetBaseline, currentProject, clips, true)
                                showKeyframeStudioSheet = false
                                showAudioSheet = true
                            }
                        )

                        // Overlay Opacity Quick Slider
                        Surface(
                            color = CinematicCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.5.dp, CinematicBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Opasitas Overlay & Teks", style = MaterialTheme.typography.labelMedium, color = CinematicTextPrimary)
                                    Text("${(currentProject.keyframeOpacity * 100).toInt()}%", style = MonoTimecodeStyle, color = NeonCyan)
                                }
                                Slider(
                                    value = currentProject.keyframeOpacity,
                                    onValueChange = { currentProject = currentProject.copy(keyframeOpacity = it) },
                                    valueRange = 0.15f..1.0f,
                                    colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                                )
                            }
                        }
                    } else {
                        // Tab 2: Preset Gerakan 1-Tap & Presisi Keyframe
                        Text("Preset Gerakan Cepat (1-Tap):", style = MaterialTheme.typography.labelMedium, color = CinematicTextSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val motionPresets = listOf(
                                Triple("Normal (Reset)", 1.0f, 0f to 0f),
                                Triple("Zoom In Halus", 1.25f, 0f to 0f),
                                Triple("Zoom Fokus", 1.45f, 0f to -8f),
                                Triple("Geser Kanan", 1.15f, 18f to 0f)
                            )
                            items(motionPresets.size) { idx ->
                                val (presetName, scaleVal, pos) = motionPresets[idx]
                                FilterChip(
                                    selected = kotlin.math.abs(currentProject.keyframeScale - scaleVal) < 0.03f &&
                                        kotlin.math.abs(currentProject.keyframePositionX - pos.first) < 1f,
                                    onClick = {
                                        sheetBaseline = commitFromBaseline(
                                            sheetBaseline,
                                            currentProject.copy(
                                                keyframeScale = scaleVal,
                                                keyframePositionX = pos.first,
                                                keyframePositionY = pos.second,
                                                keyframeRotation = 0f
                                            ),
                                            clips,
                                            true
                                        )
                                    },
                                    label = { Text(presetName, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonCyan,
                                        selectedLabelColor = Color.Black,
                                        labelColor = CinematicTextPrimary
                                    )
                                )
                            }
                        }

                        Text("Posisi X (Horisontal): ${currentProject.keyframePositionX.toInt()} dp", color = CinematicTextPrimary, fontSize = 12.sp)
                        Slider(
                            value = currentProject.keyframePositionX,
                            onValueChange = { currentProject = currentProject.copy(keyframePositionX = it) },
                            valueRange = -60f..60f,
                            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                        )

                        Text("Posisi Y (Vertikal): ${currentProject.keyframePositionY.toInt()} dp", color = CinematicTextPrimary, fontSize = 12.sp)
                        Slider(
                            value = currentProject.keyframePositionY,
                            onValueChange = { currentProject = currentProject.copy(keyframePositionY = it) },
                            valueRange = -40f..40f,
                            colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple)
                        )

                        Text("Skala Overlay: ${String.format("%.2fx", currentProject.keyframeScale)}", color = CinematicTextPrimary, fontSize = 12.sp)
                        Slider(
                            value = currentProject.keyframeScale,
                            onValueChange = { currentProject = currentProject.copy(keyframeScale = it) },
                            valueRange = 0.8f..2.5f,
                            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                        )

                        EasingCurveInspector(
                            selectedLabel = currentProject.keyframeInterpolation,
                            onSelectCurve = { preset ->
                                sheetBaseline = commitFromBaseline(
                                    sheetBaseline,
                                    currentProject.copy(keyframeInterpolation = preset.storageLabel),
                                    clips,
                                    true
                                )
                            }
                        )
                    }

                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showKeyframeStudioSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Selesai", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        // 2. Studio Aset, Efek & Template Premium Sheet
        if (showPremiumAssetStudioSheet) {
            val sheetBaseline = remember { currentProject }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showPremiumAssetStudioSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = "Premium Studio", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Aset, Efek & Template Premium", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = NeonPurple.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, NeonPurple)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = NeonCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Hak Lisensi Komersial Lengkap (100% Monetizable)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Semua aset di bawah bebas royalti untuk video YouTube yang dimonetisasi, kampanye iklan TikTok/Instagram, tayangan TV, maupun proyek komersial klien.",
                                color = Color.LightGray,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(currentProject.commercialCertId))
                                    scope.launch {
                                        snackbarHostState.showSnackbar("ID Lisensi disalin: ${currentProject.commercialCertId}")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Salin ID Lisensi", tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Salin ID Lisensi (${currentProject.commercialCertId})", color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("1. Transisi & Efek Kompleks (Glitch, Neon, 3D):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    val complexEffects = listOf(
                        "Glitch Cyberpunk 3D Hologram",
                        "Neon Glow & Prism Distortion",
                        "3D Parallax Spatial Depth Warp",
                        "Anamorphic Light Leak & Film Burn",
                        "VHS Retro Analog Tape Distortion"
                    )
                    complexEffects.forEach { effect ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(complexEffect = effect, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.complexEffect == effect) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(effect, color = if (currentProject.complexEffect == effect) Color.Black else Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("2. Filter Sinematik & 3D LUT Premium:", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    val luts = listOf(
                        "Hollywood Teal & Orange Pro 3D LUT",
                        "Kodak Portra 400 Film Stock LUT",
                        "Cyberpunk Neon Noir 2077 LUT",
                        "Fuji Eterna Cinema Grade LUT",
                        "Moody Dark Emerald Tone LUT"
                    )
                    luts.forEach { lut ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(selectedLutFilter = lut, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.selectedLutFilter == lut) NeonPurple else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(lut, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("3. Stiker & Animasi Grafis Premium:", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    val stickers = listOf(
                        "Cyberpunk HUD Reticle & Neon Sparks",
                        "Like & Subscribe Neon Pop Animation",
                        "Sparkles & Golden Dust Particles",
                        "Vintage Film 3-2-1 Countdown Leader",
                        "Futuristic Border Framelines"
                    )
                    stickers.forEach { st ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(premiumSticker = st, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.premiumSticker == st) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(st, color = if (currentProject.premiumSticker == st) Color.Black else Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("4. Musik & Sound Effects (SFX) Lisensi Komersial:", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    val sfxList = listOf(
                        "Cinematic Whoosh & Glitch Impact",
                        "Deep Sub-Bass Drop & Boom",
                        "Hi-Tech Hologram UI Blip & Click",
                        "Dramatic Riser & Action Swell"
                    )
                    sfxList.forEach { sfx ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(commercialSfx = sfx, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.commercialSfx == sfx) NeonPurple else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(sfx, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showPremiumAssetStudioSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Aset & Template Premium", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 3. AI Image & Background Studio Sheet
        if (showAiImageBackgroundSheet) {
            val sheetBaseline = remember { currentProject }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showAiImageBackgroundSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = "AI Image", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Gambar & Latar Belakang", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("1. Penghapusan Latar Belakang Presisi AI:", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    val bgModes = listOf(
                        "Hapus Latar Belakang Presisi AI (Smart Matting)",
                        "Latar Transparan (Alpha Cutout PNG)",
                        "Studio Cyberpunk Neon Tokyo",
                        "Sunset Golden Hour Cinematic",
                        "Matikan (Latar Asli)"
                    )
                    bgModes.forEach { mode ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(bgRemovalMode = mode, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.bgRemovalMode == mode) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(mode, color = if (currentProject.bgRemovalMode == mode) Color.Black else Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Kehalusan Tepi (Edge Feathering): ${(currentProject.bgFeathering * 100).toInt()}%", color = Color.White, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                    Slider(
                        value = currentProject.bgFeathering,
                        onValueChange = { currentProject = currentProject.copy(bgFeathering = it) },
                        valueRange = 0.0f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("2. Chroma Key Lanjutan & Penekanan Bocor Warna (Spill Suppression):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Green", "Blue", "Magenta").forEach { color ->
                            FilterChip(
                                selected = currentProject.chromaKeyColor == color,
                                onClick = { currentProject = currentProject.copy(chromaKeyColor = color) },
                                label = { Text(color) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonCyan, selectedLabelColor = Color.Black),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Spill Suppression (Hilangkan Pantulan Hijau/Biru): ${(currentProject.chromaSpillSuppression * 100).toInt()}%", color = Color.White, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                    Slider(
                        value = currentProject.chromaSpillSuppression,
                        onValueChange = { currentProject = currentProject.copy(chromaSpillSuppression = it) },
                        valueRange = 0.0f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pertahankan Bayangan Asli Subjek", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = currentProject.chromaShadowPreserve,
                            onCheckedChange = { currentProject = currentProject.copy(chromaShadowPreserve = it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan, checkedTrackColor = NeonPurple)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("3. Kurangi Kebisingan Gambar (AI Image Denoise): -${(currentProject.imageDenoiseLevel * 100).toInt()}%", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Text("Bersihkan grain dan bising pada video rekaman malam atau minim cahaya.", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = currentProject.imageDenoiseLevel,
                        onValueChange = { currentProject = currentProject.copy(imageDenoiseLevel = it) },
                        valueRange = 0.0f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("4. Peningkatan Kualitas Gambar AI (AI Super-Resolution):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    val enhancePresets = listOf(
                        "4K Super-Resolution AI",
                        "HDR Magic Dynamic Color Boost",
                        "Facial Detail Restoration (Pulihkan Wajah)",
                        "Standar Asli"
                    )
                    enhancePresets.forEach { preset ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(imageEnhanceMode = preset, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.imageEnhanceMode == preset) NeonPurple else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(preset, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showAiImageBackgroundSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Pengaturan AI Gambar & BG", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 4. AI Relight (Nyalakan Kembali) Sheet
        if (showAiRelightSheet) {
            val sheetBaseline = remember { currentProject }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showAiRelightSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WbSunny, contentDescription = "AI Relight", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Relight (Nyalakan Kembali)", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Ubah pencahayaan subjek video secara virtual 3D menggunakan kecerdasan buatan, layaknya menambahkan lampu studio profesional.",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val relightPresets = listOf(
                        "Golden Hour Sun (Matahari Sore Hangat)",
                        "Neon Cyber Glow (Sinar Neon Samping)",
                        "Studio Softbox Ring (Pencahayaan Potret)",
                        "Dramatic Rim Light (Lampu Tepi Sinematik)",
                        "Off (Pencahayaan Asli)"
                    )
                    relightPresets.forEach { preset ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(aiRelightPreset = preset, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.aiRelightPreset == preset) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(preset, color = if (currentProject.aiRelightPreset == preset) Color.Black else Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Intensitas Cahaya Virtual: ${(currentProject.aiRelightIntensity * 100).toInt()}%", color = Color.White, fontSize = 13.sp, modifier = Modifier.align(Alignment.Start))
                    Slider(
                        value = currentProject.aiRelightIntensity,
                        onValueChange = { currentProject = currentProject.copy(aiRelightIntensity = it) },
                        valueRange = 0.1f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showAiRelightSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Pencahayaan AI", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 5. AI Audio Studio Sheet
        if (showAiAudioStudioSheet) {
            val sheetBaseline = remember { currentProject }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showAiAudioStudioSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Mic, contentDescription = "AI Audio", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Audio Studio", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("1. Isolasi Vokal & Pemisahan Suara (Stem Separation):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(8.dp))
                    val vocalModes = listOf(
                        "Vokal Jernih (Vocal Only)",
                        "Musik Instrumental (Karaoke Mode)",
                        "Seimbang Otomatis (Auto Balance & Ducking)",
                        "Mix Asli (Original Mix)"
                    )
                    vocalModes.forEach { mode ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(vocalIsolationMode = mode, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.vocalIsolationMode == mode) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(mode, color = if (currentProject.vocalIsolationMode == mode) Color.Black else Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("2. Peningkatan Kualitas Suara AI (AI Voice Master):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(8.dp))
                    val enhancePresets = listOf(
                        "Studio Podcast Master",
                        "Crystal Voice Clarity (Jernih & Renyah)",
                        "Broadcast Pro Voice (Berat & Berwibawa)",
                        "Warm Presence EQ (Alami Sinematik)"
                    )
                    enhancePresets.forEach { preset ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(audioEnhancePreset = preset, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.audioEnhancePreset == preset) NeonPurple else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(preset, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("3. Pengurangan Noise Cerdas: -${(currentProject.smartNoiseReduction * 100).toInt()}%", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Text("Hilangkan desis angin, kebisingan jalanan, dan dengung AC tanpa merusak suara asli.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = currentProject.smartNoiseReduction,
                        onValueChange = { currentProject = currentProject.copy(smartNoiseReduction = it) },
                        valueRange = 0.0f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showAiAudioStudioSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Pengaturan AI Audio", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 6. Real AI Auto-Captioning & Stylized Animated Subtitles Sheet
        if (showAnimatedCaptionSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAnimatedCaptionSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = CinematicSurface,
                dragHandle = { BottomSheetDefaults.DragHandle(color = CinematicBorder) }
            ) {
                AutoCaptionSheetContent(
                    project = currentProject,
                    totalTimelineMs = totalTimelineMs,
                    captionViewModel = autoCaptionViewModel,
                    fallbackVideoUri = clips.firstOrNull { it.sourceUri.isNotBlank() }?.sourceUri,
                    onApplyCaptions = { newOverlays, replaceExisting, langStorage, styleStorage ->
                        val merged = if (replaceExisting) {
                            newOverlays
                        } else {
                            textOverlays + newOverlays
                        }
                        val updatedProject = currentProject.copy(
                            captionLanguage = langStorage,
                            captionAnimationStyle = styleStorage,
                            animatedCaptionText = newOverlays.firstOrNull()?.text ?: currentProject.animatedCaptionText,
                            layerTextVisible = true,
                            updatedAt = System.currentTimeMillis()
                        )
                        commitEditFull(updatedProject, clips, merged, true)
                        selectedTextOverlayId = newOverlays.firstOrNull()?.id
                        newOverlays.firstOrNull()?.let { first ->
                            seekPlayheadTo(first.startMs)
                        }
                        showAnimatedCaptionSheet = false
                        scope.launch {
                            snackbarHostState.showSnackbar("${newOverlays.size} caption animasi ditambahkan ke timeline")
                        }
                    },
                    onDismiss = { showAnimatedCaptionSheet = false }
                )
            }
        }

        // 6b. AI Scene Detection & Auto-Split Sheet
        if (showSceneDetectSheet) {
            val targetForScene = selectedClip ?: activeClipPos?.clip ?: clips.firstOrNull()
            val targetStartTimelineMs = targetForScene?.let {
                TimelineEngine.clipStartOnTimelineMs(clips, it.id)
            } ?: 0L
            ModalBottomSheet(
                onDismissRequest = { showSceneDetectSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = CinematicSurface,
                dragHandle = { BottomSheetDefaults.DragHandle(color = CinematicBorder) }
            ) {
                SceneDetectionSheetContent(
                    targetClip = targetForScene,
                    clipStartOnTimelineMs = targetStartTimelineMs,
                    sceneViewModel = sceneDetectionViewModel,
                    onApplySplits = { clipId, cutPoints ->
                        val splitClips = TimelineEngine.splitClipAtSourceTimestamps(clips, clipId, cutPoints)
                        if (splitClips != null) {
                            val createdCount = splitClips.size - clips.size + 1
                            commitEdit(currentProject, splitClips, true)
                            selectedClipId = null
                            showSceneDetectSheet = false
                            scope.launch {
                                snackbarHostState.showSnackbar("Klip dipotong otomatis menjadi $createdCount adegan")
                            }
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar("Titik cut terlalu dekat dengan tepi klip.")
                            }
                        }
                    },
                    onJumpToTimelineMs = { ms ->
                        seekPlayheadTo(ms)
                        showSceneDetectSheet = false
                    },
                    onDismiss = { showSceneDetectSheet = false }
                )
            }
        }

        // 6c. AI Voiceover & Narration Studio Sheet
        if (showVoiceoverSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    voiceoverViewModel.stopTts()
                    showVoiceoverSheet = false
                },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = CinematicSurface,
                dragHandle = { BottomSheetDefaults.DragHandle(color = CinematicBorder) }
            ) {
                VoiceoverStudioSheetContent(
                    project = currentProject,
                    totalTimelineMs = totalTimelineMs,
                    clipCount = clips.size,
                    voiceoverViewModel = voiceoverViewModel,
                    onApplyVoiceover = { cues, styleKey ->
                        val newOverlays = cues.map { cue ->
                            TextOverlayItem(
                                id = cue.id,
                                text = cue.text,
                                startMs = cue.startMs,
                                endMs = cue.endMs,
                                style = styleKey
                            )
                        }
                        val updated = currentProject.copy(
                            layerTextVisible = true,
                            animatedCaptionText = newOverlays.firstOrNull()?.text ?: currentProject.animatedCaptionText,
                            updatedAt = System.currentTimeMillis()
                        )
                        commitEditFull(updated, clips, textOverlays + newOverlays, true)
                        newOverlays.firstOrNull()?.let { first ->
                            seekPlayheadTo(first.startMs)
                        }
                        showVoiceoverSheet = false
                        scope.launch {
                            snackbarHostState.showSnackbar("${newOverlays.size} narasi voiceover ditambahkan ke timeline")
                        }
                    },
                    onDismiss = {
                        voiceoverViewModel.stopTts()
                        showVoiceoverSheet = false
                    }
                )
            }
        }

        // 7. Comprehensive AI Motion & Video Studio Sheet
        if (showAiMotionStudioSheet) {
            val sheetBaseline = remember { currentProject }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showAiMotionStudioSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Animation, contentDescription = "AI Motion", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Video & Gerak Studio", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Pilih Gaya Gerakan AI (AI Motion & Optical Flow):", color = Color.Gray, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    val motionStyles = listOf(
                        "Slow-Mo Optical Flow (120fps)",
                        "Cinematic Push-In (Dolly AI)",
                        "Dynamic Whip Pan",
                        "Drone Hyperlapse Sweep",
                        "Matrix Bullet-Time 3D"
                    )
                    motionStyles.forEach { style ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(aiMotionStyle = style, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.aiMotionStyle == style) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(style, color = if (currentProject.aiMotionStyle == style) Color.Black else Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Hapus Kedipan (AI Deflicker)", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Hilangkan kedipan cahaya 50Hz/60Hz dan lampu LED secara otomatis.", color = Color.Gray, fontSize = 12.sp)
                        }
                        Switch(
                            checked = currentProject.deflickerEnabled,
                            onCheckedChange = { currentProject = currentProject.copy(deflickerEnabled = it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan, checkedTrackColor = NeonPurple)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showAiMotionStudioSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Gerakan AI", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 8. Camera Tracking Sheet
        if (showCameraTrackingSheet) {
            ModalBottomSheet(
                onDismissRequest = { showCameraTrackingSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CenterFocusStrong, contentDescription = "Camera Tracking", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pelacakan Kamera AI", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Lacak subjek bergerak secara presisi untuk menstabilkan kamera, menempelkan teks/efek 3D, atau menjaga subjek tetap di titik fokus.",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val trackingModes = listOf(
                        "Subject Lock (Kunci Subjek Utama)",
                        "Face Tracking 360° (Pelacakan Wajah)",
                        "Horizon Lock (Kunci Garis Cakrawala)",
                        "Dynamic Point Tracking (Titik Gerak)",
                        "Off (Matikan Pelacakan)"
                    )
                    trackingModes.forEach { mode ->
                        Button(
                            onClick = {
                                commitEdit(
                                    currentProject.copy(cameraTrackingMode = mode, updatedAt = System.currentTimeMillis()),
                                    clips,
                                    true
                                )
                                showCameraTrackingSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.cameraTrackingMode == mode) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(mode, color = if (currentProject.cameraTrackingMode == mode) Color.Black else Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 9. Auto Reframe Sheet
        if (showAutoReframeSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAutoReframeSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Crop, contentDescription = "Auto Reframe", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Auto Reframe (Rangka Ulang Otomatis)", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Ubah rasio aspek video secara otomatis untuk berbagai platform sosial media dengan melacak aksi utama di layar.",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val reframePresets = listOf(
                        "Smart 9:16 Center (TikTok / Reels / Shorts)",
                        "Action Tracking 1:1 (Instagram Feed)",
                        "Cinematic 16:9 (YouTube Widescreen)",
                        "Dynamic Multi-Subject AI"
                    )
                    reframePresets.forEach { preset ->
                        Button(
                            onClick = {
                                val ratio = if ("9:16" in preset) "9:16" else if ("1:1" in preset) "1:1" else "16:9"
                                commitEdit(
                                    currentProject.copy(autoReframeMode = preset, aspectRatio = ratio, updatedAt = System.currentTimeMillis()),
                                    clips,
                                    true
                                )
                                showAutoReframeSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.autoReframeMode == preset) NeonPurple else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(preset, color = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 10. Stabilisasi Sheet
        if (showStabilizerSheet) {
            val sheetBaseline = remember { currentProject }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showStabilizerSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = "Stabilizer", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Stabilisasi Video & Hapus Kedipan", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Algoritma stabilisasi canggih bertenaga AI untuk menghilangkan getaran kamera dan flickering pencahayaan.",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val stabModes = listOf(
                        "Rock Steady Pro (Stabilisasi Ekstrem)",
                        "Gimbal Smooth Ultra (Mulus Alami)",
                        "Horizon Leveling (Level Horison Aktif)",
                        "Off (Nonaktif)"
                    )
                    stabModes.forEach { mode ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(aiStabilization = mode, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.aiStabilization == mode) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(mode, color = if (currentProject.aiStabilization == mode) Color.Black else Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showStabilizerSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Pengaturan", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 11. AI Avatar Sheet
        if (showAiAvatarSheet) {
            val sheetBaseline = remember { currentProject }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showAiAvatarSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Face, contentDescription = "AI Avatar", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Avatar & Konten Buatan AI", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Buat pembawa acara digital (avatar) fotorealistik dan konten AI generatif otomatis yang berbicara sesuai skrip video Anda.",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val avatars = listOf(
                        "Digital Presenter Pro (Host Studio)",
                        "Cyberpunk Neon Clone",
                        "Anime Stylized Hero",
                        "3D Photorealistic Spokesperson"
                    )
                    avatars.forEach { av ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(aiAvatarContent = av, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.aiAvatarContent == av) NeonPurple else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(av, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val labelText = "[Presenter: ${currentProject.aiAvatarContent}]"
                            val created = TextOverlayEngine.createOverlayAt(
                                playheadMs = playheadMs,
                                totalTimelineMs = totalTimelineMs.coerceAtLeast(1000L)
                            ).copy(text = labelText, style = "Cyberpunk")
                            val updatedOverlays = textOverlays + created
                            overlayText = labelText
                            selectedTextOverlayId = created.id
                            historyManager.recordBeforeMutation(EditorSnapshot(sheetBaseline, clips, textOverlays))
                            historyRevision++
                            commitEditFull(
                                currentProject.copy(layerTextVisible = true, updatedAt = System.currentTimeMillis()),
                                clips,
                                updatedOverlays,
                                false
                            )
                            showAiAvatarSheet = false
                            scope.launch {
                                snackbarHostState.showSnackbar("Label presenter ditambahkan ke timeline")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tambahkan Label Presenter ke Timeline", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showAiAvatarSheet = false
                            onOpenAiAssistant()
                        },
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Buka Asisten AI untuk Naskah", color = NeonCyan)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 12. Auto Beat Sync Sheet
        if (showAutoBeatSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAutoBeatSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FlashOn, contentDescription = "Beat", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Auto Beat Synchronization", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Deteksi transien audio secara otomatis dan kunci potongan video sesuai ritme musik latar Anda.",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Aktifkan Auto Beat Snap", color = Color.White, fontSize = 15.sp)
                        Switch(
                            checked = currentProject.autoBeatEnabled,
                            onCheckedChange = {
                                commitEdit(currentProject.copy(autoBeatEnabled = it), clips, true)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan, checkedTrackColor = NeonPurple)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Preset Irama Ketukan", color = Color.Gray, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    val presets = listOf("Drop Sync (128 BPM)", "Energetic Trap (140 BPM)", "Chill LoFi Beats (90 BPM)", "Cinematic Epic Build")
                    presets.forEach { preset ->
                        Button(
                            onClick = {
                                commitEdit(
                                    currentProject.copy(beatPreset = preset, autoBeatEnabled = true, updatedAt = System.currentTimeMillis()),
                                    clips,
                                    true
                                )
                                showAutoBeatSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.beatPreset == preset) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(preset, color = if (currentProject.beatPreset == preset) Color.Black else Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 13. Quick-Access Cinematic LUT & Color Grading Gallery Sheet
        if (showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = { showFilterSheet = false },
                containerColor = CinematicSurface
            ) {
                val activeLutPreset = remember(currentProject.activeFilter, currentProject.selectedLutFilter) {
                    CinematicLutPresets.findMatchingPreset(currentProject)
                }
                CinematicLutGallerySheetContent(
                    activePresetId = activeLutPreset?.id,
                    activeFilterLabel = currentProject.activeFilter,
                    onApplyPreset = { preset: CinematicLutPreset ->
                        commitEdit(preset.applyToProject(currentProject), clips, true)
                    },
                    onResetOriginal = {
                        val original = CinematicLutPresets.all.first()
                        commitEdit(original.applyToProject(currentProject), clips, true)
                    },
                    onDone = { showFilterSheet = false }
                )
            }
        }

        // 14. Color Grading Sheet with 1-Tap Reset
        if (showColorGradeSheet) {
            var sheetBaseline by remember { mutableStateOf(currentProject) }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showColorGradeSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sesuaikan Warna", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        TextButton(
                            onClick = {
                                sheetBaseline = commitFromBaseline(
                                    sheetBaseline,
                                    currentProject.copy(brightness = 1.0f, contrast = 1.0f, saturation = 1.0f),
                                    clips,
                                    true
                                )
                            },
                            modifier = Modifier.testTag("reset_color_btn")
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Reset warna", tint = NeonCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset", color = NeonCyan)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Kecerahan (Brightness): ${(currentProject.brightness * 100).toInt()}%", color = Color.Gray, fontSize = 13.sp)
                    Slider(
                        value = currentProject.brightness,
                        onValueChange = { currentProject = currentProject.copy(brightness = it) },
                        valueRange = 0.5f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Text("Kontras: ${(currentProject.contrast * 100).toInt()}%", color = Color.Gray, fontSize = 13.sp)
                    Slider(
                        value = currentProject.contrast,
                        onValueChange = { currentProject = currentProject.copy(contrast = it) },
                        valueRange = 0.5f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple)
                    )

                    Text("Saturasi Warna: ${(currentProject.saturation * 100).toInt()}%", color = Color.Gray, fontSize = 13.sp)
                    Slider(
                        value = currentProject.saturation,
                        onValueChange = { currentProject = currentProject.copy(saturation = it) },
                        valueRange = 0.0f..2.0f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showColorGradeSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Warna", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 15. Chroma Key Sheet
        if (showChromaKeySheet) {
            val sheetBaseline = remember { currentProject }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showChromaKeySheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Chroma Key (Green Screen) Studio", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Green", "Blue", "Magenta").forEach { color ->
                            FilterChip(
                                selected = currentProject.chromaKeyColor == color,
                                onClick = { currentProject = currentProject.copy(chromaKeyColor = color) },
                                label = { Text(color) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonCyan, selectedLabelColor = Color.Black),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Tolerance: ${(currentProject.chromaTolerance * 100).toInt()}%", color = Color.Gray, fontSize = 13.sp)
                    Slider(
                        value = currentProject.chromaTolerance,
                        onValueChange = { currentProject = currentProject.copy(chromaTolerance = it) },
                        valueRange = 0.1f..1.0f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showChromaKeySheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                    ) {
                        Text("Terapkan Chroma Key", color = Color.Black)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 16. Motion & Zoom Sheet with 1-Tap Reset
        if (showMotionSheet) {
            var sheetBaseline by remember { mutableStateOf(currentProject) }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = sheetBaseline
                    showMotionSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Crop, Zoom & Rotasi", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        TextButton(
                            onClick = {
                                sheetBaseline = commitFromBaseline(
                                    sheetBaseline,
                                    currentProject.copy(zoomScale = 1.0f, rotationAngle = 0f),
                                    clips,
                                    true
                                )
                                liveZoomHudVisible = false
                            },
                            modifier = Modifier.testTag("reset_motion_btn")
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Reset zoom", tint = NeonCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset", color = NeonCyan)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Zoom Scale: ${String.format("%.2fx", currentProject.zoomScale)}", color = Color.Gray, fontSize = 13.sp)
                    Slider(
                        value = currentProject.zoomScale,
                        onValueChange = { currentProject = currentProject.copy(zoomScale = it) },
                        valueRange = 0.8f..3.0f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Text("Sudut Putar: ${currentProject.rotationAngle.toInt()}°", color = Color.Gray, fontSize = 13.sp)
                    Slider(
                        value = currentProject.rotationAngle,
                        onValueChange = { currentProject = currentProject.copy(rotationAngle = it) },
                        valueRange = -180f..180f,
                        colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showMotionSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Zoom & Rotasi", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 16b. Playback Speed Sheet
        if (showSpeedSheet) {
            val targetClip = selectedClip ?: activeClipPos?.clip
            val currentSpeed = targetClip?.speed ?: TimelineEngine.parseSpeedMultiplier(currentProject.speedRamping)
            ModalBottomSheet(
                onDismissRequest = { showSpeedSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kecepatan Video", style = MaterialTheme.typography.titleLarge, color = CinematicTextPrimary, fontWeight = FontWeight.Bold)
                        TextButton(
                            onClick = {
                                val updatedClips = if (targetClip != null) {
                                    TimelineEngine.updateClip(clips, targetClip.id) { it.copy(speed = 1.0f) }
                                } else {
                                    clips.map { it.copy(speed = 1.0f) }
                                }
                                commitEdit(currentProject.copy(speedRamping = "Normal (1x)"), updatedClips, true)
                                showSpeedSheet = false
                            },
                            modifier = Modifier.testTag("reset_speed_btn")
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Reset kecepatan", tint = NeonCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset (1x)", color = NeonCyan)
                        }
                    }
                    Text(
                        text = if (targetClip != null) "Mengatur kecepatan untuk ${targetClip.label}" else "Mengatur kecepatan proyek",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinematicTextSecondary
                    )
                    val speedOptions = listOf(0.5f to "0.5x Lambat", 0.75f to "0.75x", 1.0f to "1.0x Normal", 1.25f to "1.25x", 1.5f to "1.5x Cepat", 2.0f to "2.0x Turbo")
                    speedOptions.chunked(3).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowItems.forEach { (speedVal, label) ->
                                val selected = kotlin.math.abs(currentSpeed - speedVal) < 0.05f
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        val updatedClips = if (targetClip != null) {
                                            TimelineEngine.updateClip(clips, targetClip.id) { it.copy(speed = speedVal) }
                                        } else {
                                            clips.map { it.copy(speed = speedVal) }
                                        }
                                        commitEdit(currentProject.copy(speedRamping = label), updatedClips, true)
                                        showSpeedSheet = false
                                    },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonCyan, selectedLabelColor = Color.Black),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        // 17. Transition FX Sheet
        if (showTransitionSheet) {
            val nearestSeam = run {
                var accum = 0L
                clips.dropLast(1).map {
                    accum += it.effectiveDurationMs
                    accum
                }.minByOrNull { kotlin.math.abs(playheadMs - it) }
            }

            ModalBottomSheet(
                onDismissRequest = { showTransitionSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.SwapHoriz, contentDescription = null, tint = NeonCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Studio Transisi Sinematik", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { showTransitionSheet = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup", tint = CinematicTextSecondary)
                        }
                    }

                    Text(
                        text = "Efek transisi visual otomatis yang aktif saat pemutaran melintasi sambungan antar klip di timeline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinematicTextSecondary
                    )

                    val transitionPresets = listOf(
                        Triple("Cross Dissolve", "Peleburan dua klip lembut & klasik bioskop", Icons.Outlined.SwapHoriz),
                        Triple("Glitch Cinematic", "Distorsi scanline digital & chromatic aberration", Icons.Default.FlashOn),
                        Triple("Light Leak Fade", "Kilau cahaya anamorphic & pendaran hangat", Icons.Default.WbSunny),
                        Triple("Zoom Blur Warp", "Dorongan lensa optik cepat & motion blur", Icons.Default.BlurOn),
                        Triple("Wipe Cinematic", "Pergeseran tirai horisontal modern", Icons.Outlined.MovieFilter),
                        Triple("Fade Black", "Pudar ke hitam (Dip to Black) dramatis", Icons.Outlined.BrightnessMedium),
                        Triple("Cut", "Potong langsung tanpa efek transisi", Icons.Outlined.ContentCut)
                    )

                    transitionPresets.forEach { (name, desc, icon) ->
                        val isSelected = currentProject.transitionEffect.equals(name, ignoreCase = true)
                        Surface(
                            color = if (isSelected) NeonCyan.copy(alpha = 0.16f) else CinematicCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 0.75.dp,
                                color = if (isSelected) NeonCyan else CinematicBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    commitEdit(
                                        currentProject.copy(transitionEffect = name, updatedAt = System.currentTimeMillis()),
                                        clips,
                                        true
                                    )
                                    if (nearestSeam != null) {
                                        seekPlayheadTo((nearestSeam - 250L).coerceAtLeast(0L))
                                    }
                                }
                                .testTag("transition_select_${name.replace(" ", "_")}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (isSelected) NeonCyan else CinematicSurface,
                                    shape = CircleShape,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isSelected) Color.Black else NeonCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) NeonCyan else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = CinematicTextSecondary
                                    )
                                }
                                if (isSelected) {
                                    Surface(
                                        color = NeonCyan,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "AKTIF",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = Color.Black,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showTransitionSheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Selesai", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // 18. Voice Changer Sheet
        if (showVoiceSheet) {
            ModalBottomSheet(
                onDismissRequest = { showVoiceSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Voice Changer & Audio FX", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    val voices = listOf("Normal", "Deep Cinematic Voice", "Monster", "Chipmunk", "Robot Sci-Fi", "Studio Reverb")
                    voices.forEach { voice ->
                        Button(
                            onClick = {
                                commitEdit(
                                    currentProject.copy(voiceEffect = voice, updatedAt = System.currentTimeMillis()),
                                    clips,
                                    true
                                )
                                showVoiceSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.voiceEffect == voice) NeonPurple else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(voice, color = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 19. Audio Mixer & Background Music Sheet
        if (showAudioSheet) {
            var sheetBaseline by remember { mutableStateOf(currentProject) }
            ModalBottomSheet(
                onDismissRequest = {
                    currentProject = currentProject.copy(
                        masterVolume = sheetBaseline.masterVolume,
                        musicVolume = sheetBaseline.musicVolume
                    )
                    showAudioSheet = false
                },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Musik & Mixer Audio", style = MaterialTheme.typography.titleLarge, color = CinematicTextPrimary, fontWeight = FontWeight.Bold)
                        TextButton(
                            onClick = {
                                isMuted = false
                                sheetBaseline = commitFromBaseline(
                                    sheetBaseline,
                                    currentProject.copy(
                                        masterVolume = 1.0f,
                                        musicVolume = 0.65f,
                                        isAudioMuted = false,
                                        audioEqualizer = "Cinematic EQ"
                                    ),
                                    clips,
                                    true
                                )
                            },
                            modifier = Modifier.testTag("reset_audio_btn")
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Reset audio", tint = NeonCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset", color = NeonCyan)
                        }
                    }

                    // Music File Picker Card
                    Surface(
                        color = CinematicCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (currentProject.audioTrackUri.isNullOrBlank()) CinematicBorder else NeonCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Musik Latar (Backsound)", style = MaterialTheme.typography.labelLarge, color = CinematicTextPrimary)
                                    Text(
                                        text = if (currentProject.audioTrackUri.isNullOrBlank()) "Belum ada file musik dari perangkat" else currentProject.audioTrackName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (currentProject.audioTrackUri.isNullOrBlank()) CinematicTextSecondary else NeonCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { pickAudioLauncher.launch(arrayOf("audio/*")) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pick_music_btn")
                                ) {
                                    Text(
                                        if (currentProject.audioTrackUri.isNullOrBlank()) "Pilih File Musik" else "Ganti Musik",
                                        color = Color.Black,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (!currentProject.audioTrackUri.isNullOrBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            sheetBaseline = commitFromBaseline(
                                                sheetBaseline,
                                                currentProject.copy(audioTrackUri = null, audioTrackName = "Tanpa Musik"),
                                                clips,
                                                true
                                            )
                                        }
                                    ) {
                                        Text("Hapus", color = AccentRed)
                                    }
                                }
                            }
                        }
                    }

                    // Separate Volume Sliders: Original Video vs Background Music
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Volume Suara Video Asli", style = MaterialTheme.typography.labelMedium, color = CinematicTextPrimary)
                        Text("${(currentProject.masterVolume * 100).toInt()}%", style = MonoTimecodeStyle, color = NeonCyan)
                    }
                    Slider(
                        value = currentProject.masterVolume,
                        onValueChange = { currentProject = currentProject.copy(masterVolume = it) },
                        valueRange = 0f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Volume Musik Latar", style = MaterialTheme.typography.labelMedium, color = CinematicTextPrimary)
                        Text("${(currentProject.musicVolume * 100).toInt()}%", style = MonoTimecodeStyle, color = NeonPurple)
                    }
                    Slider(
                        value = currentProject.musicVolume,
                        onValueChange = { currentProject = currentProject.copy(musicVolume = it) },
                        valueRange = 0f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple)
                    )

                    Text("Preset Equalizer Audio", style = MaterialTheme.typography.labelMedium, color = CinematicTextSecondary)
                    val eqs = listOf("Cinematic EQ", "Bass Boost Pro", "Vocal Clarity", "Concert Hall", "Studio Master")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(eqs.size) { idx ->
                            val eq = eqs[idx]
                            FilterChip(
                                selected = currentProject.audioEqualizer == eq,
                                onClick = {
                                    sheetBaseline = commitFromBaseline(
                                        sheetBaseline,
                                        currentProject.copy(audioEqualizer = eq),
                                        clips,
                                        true
                                    )
                                },
                                label = { Text(eq, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonCyan, selectedLabelColor = Color.Black)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            commitFromBaseline(sheetBaseline, currentProject, clips, true)
                            showAudioSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Selesai", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        // 20. Multi-Text Overlay & Timeline Timing Manager Sheet
        if (showTextSheet) {
            val activeEditItem = textOverlays.firstOrNull { it.id == selectedTextOverlayId } ?: textOverlays.firstOrNull()
            var draftText by remember(activeEditItem?.id) { mutableStateOf(activeEditItem?.text ?: overlayText) }
            var draftStyle by remember(activeEditItem?.id) { mutableStateOf(activeEditItem?.style ?: "Klasik") }
            var draftStartMs by remember(activeEditItem?.id) { mutableLongStateOf(activeEditItem?.startMs ?: 0L) }
            var draftEndMs by remember(activeEditItem?.id) { mutableLongStateOf(activeEditItem?.endMs ?: totalTimelineMs) }
            val maxTextTimelineMs = totalTimelineMs.coerceAtLeast(1000L)

            ModalBottomSheet(
                onDismissRequest = { showTextSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Manajer Teks (${textOverlays.size})", style = MaterialTheme.typography.titleLarge, color = CinematicTextPrimary, fontWeight = FontWeight.Bold)
                        TextButton(
                            onClick = {
                                val created = TextOverlayEngine.createOverlayAt(playheadMs, maxTextTimelineMs)
                                val updatedList = textOverlays + created
                                selectedTextOverlayId = created.id
                                draftText = created.text
                                draftStyle = created.style
                                draftStartMs = created.startMs
                                draftEndMs = created.endMs
                                commitEditFull(currentProject.copy(layerTextVisible = true), clips, updatedList, true)
                            },
                            modifier = Modifier.testTag("add_new_text_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah teks baru", tint = NeonCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tambah Teks", color = NeonCyan, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Selectable list of existing texts
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(textOverlays.size) { idx ->
                            val item = textOverlays[idx]
                            val isSelected = item.id == activeEditItem?.id
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedTextOverlayId = item.id
                                    draftText = item.text
                                    draftStyle = item.style
                                    draftStartMs = item.startMs
                                    draftEndMs = item.endMs
                                },
                                label = {
                                    Text(
                                        text = "#${idx + 1} ${item.text.take(14)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonPurple, selectedLabelColor = Color.White)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        label = { Text("Isi Teks") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Klasik", "Karaoke Pop", "Bounce", "Typewriter", "Cyberpunk", "Berita").forEach { styleName ->
                            FilterChip(
                                selected = draftStyle == styleName,
                                onClick = { draftStyle = styleName },
                                label = { Text(styleName, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonCyan, selectedLabelColor = Color.Black),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }

                    // Duration / Timing Range on Timeline
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Muncul", style = MaterialTheme.typography.labelSmall, color = CinematicTextSecondary)
                            Text(formatTimecode(draftStartMs), style = MonoTimecodeStyle, color = NeonCyan)
                        }
                        TextButton(
                            onClick = {
                                val s = playheadMs.coerceIn(0L, (maxTextTimelineMs - 500L).coerceAtLeast(0L))
                                draftStartMs = s
                                draftEndMs = if (draftEndMs <= s + 500L) {
                                    (s + 4000L).coerceIn(s + 500L, maxTextTimelineMs)
                                } else {
                                    draftEndMs.coerceAtMost(maxTextTimelineMs)
                                }
                            }
                        ) {
                            Text("Mulai di Playhead", color = NeonPurple, style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Hilang", style = MaterialTheme.typography.labelSmall, color = CinematicTextSecondary)
                            Text(formatTimecode(draftEndMs), style = MonoTimecodeStyle, color = NeonCyan)
                        }
                    }

                    RangeSlider(
                        value = draftStartMs.toFloat().coerceIn(0f, maxTextTimelineMs.toFloat())..
                            draftEndMs.toFloat().coerceIn(500f, maxTextTimelineMs.toFloat().coerceAtLeast(500f)),
                        onValueChange = { range ->
                            val newStart = range.start.toLong().coerceIn(0L, (maxTextTimelineMs - 500L).coerceAtLeast(0L))
                            val newEnd = range.endInclusive.toLong().coerceIn(newStart + 500L, maxTextTimelineMs)
                            draftStartMs = newStart
                            draftEndMs = newEnd
                        },
                        valueRange = 0f..maxTextTimelineMs.toFloat(),
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val targetId = activeEditItem?.id
                                if (targetId != null) {
                                    val updatedList = textOverlays.map {
                                        if (it.id == targetId) it.copy(posXFraction = 0f, posYFraction = 0.30f) else it
                                    }
                                    commitEditFull(currentProject, clips, updatedList, true)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset Posisi", color = CinematicTextSecondary, maxLines = 1)
                        }
                        if (activeEditItem != null) {
                            OutlinedButton(
                                onClick = {
                                    val updatedList = textOverlays.filterNot { it.id == activeEditItem.id }
                                    selectedTextOverlayId = updatedList.firstOrNull()?.id
                                    if (updatedList.isEmpty()) overlayText = ""
                                    commitEditFull(currentProject, clips, updatedList, true)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Hapus", color = AccentRed)
                            }
                        }
                        Button(
                            onClick = {
                                val safeText = draftText.trim().ifBlank { "Teks Video" }
                                val targetId = activeEditItem?.id
                                val updatedList = if (targetId != null) {
                                    textOverlays.map {
                                        if (it.id == targetId) {
                                            it.copy(text = safeText, style = draftStyle, startMs = draftStartMs, endMs = draftEndMs)
                                        } else it
                                    }
                                } else {
                                    listOf(
                                        TextOverlayItem(
                                            text = safeText,
                                            startMs = draftStartMs,
                                            endMs = draftEndMs,
                                            style = draftStyle
                                        )
                                    )
                                }
                                overlayText = safeText
                                commitEditFull(currentProject.copy(layerTextVisible = true), clips, updatedList, true)
                                showTextSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier.weight(1.6f)
                        ) {
                            Text("Simpan Teks", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        // 21. Pro Clip Trim In / Out Sheet
        if (showClipTrimSheet && selectedClip != null) {
            val clipToTrim = selectedClip
            val maxSourceMs = clipToTrim.resolvedMaxDurationMs(sourceMediaDurationMs)
            var draftStartMs by remember(clipToTrim.id) { mutableLongStateOf(clipToTrim.sourceStartMs) }
            var draftEndMs by remember(clipToTrim.id) {
                mutableLongStateOf(clipToTrim.sourceEndMs.coerceAtMost(maxSourceMs))
            }

            ModalBottomSheet(
                onDismissRequest = { showClipTrimSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Trim Klip: ${clipToTrim.label}",
                        style = MaterialTheme.typography.titleMedium,
                        color = CinematicTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Masuk (In)", style = MaterialTheme.typography.labelSmall, color = CinematicTextSecondary)
                            Text(formatTimecode(draftStartMs), style = MonoTimecodeStyle, color = NeonCyan)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Durasi Klip", style = MaterialTheme.typography.labelSmall, color = CinematicTextSecondary)
                            Text(formatTimecode((draftEndMs - draftStartMs).coerceAtLeast(500L)), style = MonoTimecodeStyle, color = CinematicTextPrimary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Keluar (Out)", style = MaterialTheme.typography.labelSmall, color = CinematicTextSecondary)
                            Text(formatTimecode(draftEndMs), style = MonoTimecodeStyle, color = NeonCyan)
                        }
                    }

                    RangeSlider(
                        value = draftStartMs.toFloat()..draftEndMs.toFloat(),
                        onValueChange = { range ->
                            val newStart = range.start.toLong().coerceIn(0L, maxSourceMs - 500L)
                            val newEnd = range.endInclusive.toLong().coerceIn(newStart + 500L, maxSourceMs)
                            draftStartMs = newStart
                            draftEndMs = newEnd
                        },
                        valueRange = 0f..maxSourceMs.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = NeonCyan,
                            activeTrackColor = NeonCyan,
                            inactiveTrackColor = CinematicBorder
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showClipTrimSheet = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Batal", color = CinematicTextSecondary)
                        }
                        Button(
                            onClick = {
                                val updatedClips = TimelineEngine.trimClip(
                                    clips = clips,
                                    clipId = clipToTrim.id,
                                    newStartMs = draftStartMs,
                                    newEndMs = draftEndMs,
                                    maxSourceDurationMs = maxSourceMs
                                )
                                commitEdit(currentProject, updatedClips, true)
                                seekPlayheadTo(TimelineEngine.clipStartOnTimelineMs(updatedClips, clipToTrim.id))
                                showClipTrimSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier.weight(2f)
                        ) {
                            Text("Terapkan Trim", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
        }

        if (isFullScreenPreview) {
            val hasAnyVideoForOverlay = !currentProject.videoUri.isNullOrBlank() || clips.any { it.sourceUri.isNotBlank() }
            FullscreenPreviewOverlay(
                project = currentProject,
                exoPlayer = exoPlayer,
                hasAnyVideo = hasAnyVideoForOverlay,
                clips = clips,
                textOverlays = textOverlays,
                playheadMs = playheadMs,
                totalTimelineMs = totalTimelineMs,
                activeClipIndex = (activeClipPos?.clipIndex ?: 0).coerceIn(0, (clips.size - 1).coerceAtLeast(0)),
                totalClipCount = clips.size,
                isPlaying = isPlaying,
                isMuted = isMuted,
                onTogglePlay = { isPlaying = !isPlaying },
                onToggleMute = {
                    isMuted = !isMuted
                    val updated = currentProject.copy(isAudioMuted = isMuted)
                    currentProject = updated
                    onSaveProject(updated)
                },
                onSeekTo = seekPlayheadTo,
                onZoomChange = { zoomDelta ->
                    val nextZoom = (currentProject.zoomScale * zoomDelta).coerceIn(0.8f, 3.0f)
                    currentProject = currentProject.copy(zoomScale = nextZoom)
                    zoomPersistVersion++
                },
                onResetZoom = {
                    commitEdit(currentProject.copy(zoomScale = 1.0f), clips, true)
                    liveZoomHudVisible = false
                },
                onExit = { isFullScreenPreview = false }
            )
        }
    }
}

@Composable
private fun LayerStackRowCard(
    badge: String,
    title: String,
    subtitle: String,
    isVisible: Boolean,
    isSoloActive: Boolean,
    accentColor: Color,
    visibilityTestTag: String,
    onToggleVisibility: (() -> Unit)?,
    onToggleSolo: (() -> Unit)?,
    actionLabel: String,
    onActionClick: () -> Unit
) {
    Surface(
        color = if (isVisible) CinematicCard else CinematicDark.copy(alpha = 0.65f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (isSoloActive) 1.5.dp else 0.75.dp,
            color = if (isSoloActive || isVisible) accentColor.copy(alpha = if (isSoloActive) 0.9f else 0.4f) else CinematicBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onToggleVisibility != null) {
                IconButton(
                    onClick = onToggleVisibility,
                    modifier = Modifier.testTag(visibilityTestTag)
                ) {
                    Icon(
                        imageVector = if (isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (isVisible) "Sembunyikan $title" else "Tampilkan $title",
                        tint = if (isVisible) accentColor else CinematicTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag(visibilityTestTag),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Movie,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                color = accentColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = badge,
                    style = MonoTimecodeStyle.copy(fontSize = 10.sp),
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isVisible) CinematicTextPrimary else CinematicTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CinematicTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onToggleSolo != null) {
                TextButton(
                    onClick = onToggleSolo,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = if (isSoloActive) "Batal Solo" else "Solo",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSoloActive) NeonCyan else CinematicTextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedButton(
                onClick = onActionClick,
                border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.55f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun ToolbarButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    testTag: String,
    isActive: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Surface(
            color = if (isActive) NeonCyan.copy(alpha = 0.14f) else CinematicSurface,
            shape = CircleShape,
            border = BorderStroke(
                width = 1.dp,
                color = if (isActive) NeonCyan.copy(alpha = 0.65f) else CinematicBorder.copy(alpha = 0.85f)
            ),
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isActive) NeonCyan else CinematicTextPrimary.copy(alpha = 0.86f),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isActive) NeonCyan else CinematicTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
