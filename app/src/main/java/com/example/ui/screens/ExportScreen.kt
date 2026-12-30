package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import androidx.window.core.layout.WindowSizeClass
import com.example.data.VideoProjectEntity
import com.example.editor.ExportPlatformCategory
import com.example.editor.ExportPlatformPreset
import com.example.editor.ExportPlatformPresets
import com.example.editor.TimelineEngine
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
import com.example.ui.theme.WarningAmber
import com.example.ui.util.AppWidthSizeClass
import com.example.ui.util.isCompactHeight
import com.example.ui.util.rememberStudioWindowSizeClass
import com.example.ui.util.toWidthSizeClass
import com.example.util.LocalSaveResult
import com.example.util.Media3VideoProcessor
import com.example.util.VideoExportOutcome
import com.example.util.copyExportedVideoToUri
import com.example.util.saveExportedVideoToGallery
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, UnstableApi::class)
@Composable
fun ExportScreen(
    project: VideoProjectEntity,
    onBack: () -> Unit,
    onUpdateProject: (VideoProjectEntity) -> Unit = {},
    windowSizeClass: WindowSizeClass = rememberStudioWindowSizeClass()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val widthClass = windowSizeClass.toWidthSizeClass()
    val isCompactHeight = windowSizeClass.isCompactHeight
    val useTwoPane = widthClass == AppWidthSizeClass.EXPANDED || isCompactHeight

    var currentProject by remember(project.id) { mutableStateOf(project) }
    LaunchedEffect(project) {
        currentProject = project
    }

    val clips = remember(currentProject) { TimelineEngine.loadClips(currentProject) }
    val hasExportableVideo = remember(currentProject.videoUri, clips) {
        !currentProject.videoUri.isNullOrBlank() || clips.any { it.sourceUri.isNotBlank() }
    }
    val totalDurationMs = remember(clips) { TimelineEngine.totalDurationMs(clips) }

    val previewUri = remember(currentProject.videoUri, clips) {
        clips.firstOrNull { it.sourceUri.isNotBlank() }?.sourceUri ?: currentProject.videoUri
    }
    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ALL
        }
    }
    var isPreviewPlaying by remember { mutableStateOf(false) }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    LaunchedEffect(previewUri) {
        if (!previewUri.isNullOrBlank()) {
            try {
                exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(previewUri)))
                exoPlayer.prepare()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(isPreviewPlaying) {
        exoPlayer.playWhenReady = isPreviewPlaying
    }

    var selectedResolution by remember { mutableStateOf("1080p Full HD") }
    var selectedFps by remember { mutableStateOf("60fps Pro") }
    var selectedCodec by remember { mutableStateOf(project.proResCodec) }
    var selectedColorSpace by remember { mutableStateOf(project.colorSpaceProfile) }
    var selectedBitrate by remember { mutableFloatStateOf(project.exportBitrateMbps.toFloat()) }
    var selectedPlatformCategory by remember { mutableStateOf(ExportPlatformCategory.ALL) }
    var selectedPlatformId by remember {
        mutableStateOf(
            ExportPlatformPresets.findMatchingPreset(
                resolutionLabel = "1080p Full HD",
                fpsLabel = "60fps Pro",
                codecLabel = project.proResCodec,
                colorSpaceLabel = project.colorSpaceProfile,
                bitrateMbps = project.exportBitrateMbps.toFloat()
            )?.id
        )
    }
    var targetAspectCrop by remember { mutableStateOf<String?>(null) }

    val matchedPlatformPreset by remember(
        selectedPlatformId,
        selectedResolution,
        selectedFps,
        selectedCodec,
        selectedColorSpace,
        selectedBitrate
    ) {
        derivedStateOf {
            val explicitlyChosen = ExportPlatformPresets.all.firstOrNull { it.id == selectedPlatformId }
            if (explicitlyChosen != null &&
                explicitlyChosen.resolutionLabel == selectedResolution &&
                explicitlyChosen.fpsLabel == selectedFps &&
                explicitlyChosen.codecLabel == selectedCodec &&
                explicitlyChosen.colorSpaceLabel == selectedColorSpace &&
                kotlin.math.abs(explicitlyChosen.bitrateMbps - selectedBitrate) < 1.5f
            ) {
                explicitlyChosen
            } else {
                ExportPlatformPresets.findMatchingPreset(
                    resolutionLabel = selectedResolution,
                    fpsLabel = selectedFps,
                    codecLabel = selectedCodec,
                    colorSpaceLabel = selectedColorSpace,
                    bitrateMbps = selectedBitrate
                )
            }
        }
    }

    val applyPlatformPreset: (ExportPlatformPreset) -> Unit = { preset ->
        selectedPlatformId = preset.id
        selectedResolution = preset.resolutionLabel
        selectedFps = preset.fpsLabel
        selectedCodec = preset.codecLabel
        selectedColorSpace = preset.colorSpaceLabel
        selectedBitrate = preset.bitrateMbps
        targetAspectCrop = if (currentProject.aspectRatio != preset.recommendedAspectRatio) null else preset.recommendedAspectRatio
        val updated = currentProject.copy(
            proResCodec = preset.codecLabel,
            colorSpaceProfile = preset.colorSpaceLabel,
            exportBitrateMbps = preset.bitrateMbps.toInt(),
            updatedAt = System.currentTimeMillis()
        )
        currentProject = updated
        onUpdateProject(updated)
    }

    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableFloatStateOf(0f) }
    var isExportComplete by remember { mutableStateOf(false) }
    var exportError by remember { mutableStateOf<String?>(null) }
    var exportedShareUri by remember { mutableStateOf<Uri?>(null) }
    var exportedFilePath by remember { mutableStateOf<String?>(null) }
    var exportedFileSizeMb by remember { mutableFloatStateOf(0f) }
    var isSavingLocal by remember { mutableStateOf(false) }
    var savedLocationLabel by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val performSaveToGallery: (String) -> Unit = { filePath ->
        scope.launch {
            isSavingLocal = true
            when (val res = saveExportedVideoToGallery(context, filePath, currentProject.title)) {
                is LocalSaveResult.Success -> {
                    savedLocationLabel = res.locationLabel
                    exportedShareUri = res.uri
                    snackbarHostState.showSnackbar("Video tersimpan di ${res.locationLabel}")
                }
                is LocalSaveResult.Error -> {
                    snackbarHostState.showSnackbar(res.message)
                }
            }
            isSavingLocal = false
        }
    }

    val legacyWritePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val path = exportedFilePath
        if (granted && !path.isNullOrBlank()) {
            performSaveToGallery(path)
        } else if (!granted) {
            scope.launch {
                snackbarHostState.showSnackbar("Izin penyimpanan ditolak. Gunakan 'Simpan ke Folder Lain' untuk menyimpan manual.")
            }
        }
    }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("video/mp4")
    ) { destUri ->
        val path = exportedFilePath
        if (destUri != null && !path.isNullOrBlank()) {
            scope.launch {
                isSavingLocal = true
                when (val res = copyExportedVideoToUri(context, path, destUri)) {
                    is LocalSaveResult.Success -> {
                        savedLocationLabel = res.locationLabel
                        snackbarHostState.showSnackbar("Video disalin ke folder pilihan Anda")
                    }
                    is LocalSaveResult.Error -> {
                        snackbarHostState.showSnackbar(res.message)
                    }
                }
                isSavingLocal = false
            }
        }
    }

    val saveToGalleryAction: () -> Unit = {
        val path = exportedFilePath
        if (path.isNullOrBlank()) {
            scope.launch {
                snackbarHostState.showSnackbar("Belum ada file video hasil render untuk disimpan.")
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            performSaveToGallery(path)
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                performSaveToGallery(path)
            } else {
                legacyWritePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    val saveToCustomFolderAction: () -> Unit = {
        val path = exportedFilePath
        if (path.isNullOrBlank()) {
            scope.launch {
                snackbarHostState.showSnackbar("Belum ada file video hasil render untuk disimpan.")
            }
        } else {
            val safeName = currentProject.title
                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                .take(30)
                .ifBlank { "CineCraft_Video" }
            createDocumentLauncher.launch("${safeName}.mp4")
        }
    }

    val startRenderAction: () -> Unit = {
        isExporting = true
        isExportComplete = false
        exportError = null
        savedLocationLabel = null
        exportedFilePath = null
        exportProgress = 0f
        val updatedBeforeExport = currentProject.copy(
            proResCodec = selectedCodec,
            colorSpaceProfile = selectedColorSpace,
            exportBitrateMbps = selectedBitrate.toInt(),
            updatedAt = System.currentTimeMillis()
        )
        currentProject = updatedBeforeExport
        onUpdateProject(updatedBeforeExport)
        scope.launch {
            if (hasExportableVideo) {
                when (
                    val outcome = Media3VideoProcessor.exportProject(
                        context = context,
                        project = currentProject,
                        clips = clips,
                        resolutionLabel = selectedResolution,
                        codecLabel = selectedCodec,
                        targetAspectRatio = targetAspectCrop,
                        onProgress = { p -> exportProgress = p }
                    )
                ) {
                    is VideoExportOutcome.Success -> {
                        exportedShareUri = outcome.contentUri
                        exportedFilePath = outcome.filePath
                        exportedFileSizeMb = outcome.fileSizeMb
                        exportProgress = 1f
                        isExporting = false
                        isExportComplete = true

                        // Auto-save to Gallery on API 29+ (zero permissions) or API 24-28 if permission granted.
                        val canAutoSave = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ||
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE
                            ) == PackageManager.PERMISSION_GRANTED
                        if (canAutoSave) {
                            performSaveToGallery(outcome.filePath)
                        }
                    }
                    is VideoExportOutcome.Error -> {
                        exportError = outcome.message
                        isExporting = false
                        snackbarHostState.showSnackbar(outcome.message)
                    }
                }
            } else {
                for (i in 1..10) {
                    delay(140L)
                    exportProgress = i / 10f
                }
                isExporting = false
                isExportComplete = true
            }
        }
    }

    val shareVideoAction: () -> Unit = {
        val shareUri = exportedShareUri ?: project.videoUri?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) }
        if (shareUri != null) {
            try {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "video/mp4"
                    putExtra(Intent.EXTRA_STREAM, shareUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Bagikan Video"))
            } catch (_: Exception) {
                scope.launch {
                    snackbarHostState.showSnackbar("Tidak dapat membuka menu bagikan di perangkat ini.")
                }
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Masukkan video asli terlebih dahulu agar bisa dibagikan.")
            }
        }
    }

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
                    Text(
                        "Ekspor Video",
                        style = MaterialTheme.typography.titleLarge,
                        color = CinematicTextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("export_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali",
                            tint = CinematicTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CinematicSurface)
            )
        },
        containerColor = CinematicDark
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .padding(
                    horizontal = if (widthClass == AppWidthSizeClass.COMPACT) 20.dp else 28.dp,
                    vertical = if (isCompactHeight) 12.dp else 18.dp
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            if (useTwoPane) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1120.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LiveRenderPreviewCard(
                            project = currentProject,
                            exoPlayer = exoPlayer,
                            hasVideo = hasExportableVideo,
                            aspectRatio = targetAspectCrop ?: currentProject.aspectRatio,
                            totalDurationMs = totalDurationMs,
                            selectedBitrate = selectedBitrate,
                            selectedResolution = selectedResolution,
                            selectedFps = selectedFps,
                            isPlaying = isPreviewPlaying,
                            onTogglePlay = { isPreviewPlaying = !isPreviewPlaying }
                        )

                        if (!hasExportableVideo && !isExporting && !isExportComplete) {
                            ExportNoVideoWarningCard()
                        }
                        if (exportError != null && !isExporting) {
                            ExportErrorCard(message = exportError!!)
                        }

                        Surface(
                            color = CinematicSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CinematicBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "RINGKASAN OUTPUT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                                ExportSummaryLine(
                                    "Target Platform",
                                    matchedPlatformPreset?.name ?: "Kustom (Manual)"
                                )
                                ExportSummaryLine(
                                    "Rasio Output",
                                    targetAspectCrop ?: currentProject.aspectRatio
                                )
                                ExportSummaryLine("Resolusi", selectedResolution)
                                ExportSummaryLine("Frame Rate", selectedFps)
                                ExportSummaryLine("Profil Warna", selectedColorSpace)
                                ExportSummaryLine("Timeline", "${clips.size} Klip · ${formatTimecode(totalDurationMs)}")
                                ExportSummaryLine("Estimasi Ukuran", String.format("~%.1f MB", (totalDurationMs / 1000f * (selectedBitrate + 0.192f) / 8f)))
                                val estSec = (totalDurationMs / 1000f * (if (selectedResolution.contains("4K")) 1.4f else if (selectedResolution.contains("1080p")) 0.7f else 0.45f)).toInt().coerceAtLeast(3)
                                ExportSummaryLine("Estimasi Waktu", "~$estSec detik")
                            }
                        }

                        when {
                            isExporting -> {
                                ExportProgressContent(
                                    exportProgress = exportProgress,
                                    selectedResolution = selectedResolution,
                                    selectedFps = selectedFps,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            isExportComplete -> {
                                ExportCompleteContent(
                                    selectedResolution = selectedResolution,
                                    selectedFps = selectedFps,
                                    selectedColorSpace = selectedColorSpace,
                                    exportedSizeMb = exportedFileSizeMb,
                                    hasRenderedFile = !exportedFilePath.isNullOrBlank(),
                                    isSavingLocal = isSavingLocal,
                                    savedLocationLabel = savedLocationLabel,
                                    onSaveToGallery = saveToGalleryAction,
                                    onSaveToFolder = saveToCustomFolderAction,
                                    onShare = shareVideoAction,
                                    onBack = onBack,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            else -> {
                                ExportPrimaryButton(onClick = startRenderAction)
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PlatformExportRecommendationsSection(
                            currentAspectRatio = currentProject.aspectRatio,
                            selectedCategory = selectedPlatformCategory,
                            onSelectCategory = { selectedPlatformCategory = it },
                            activePreset = matchedPlatformPreset,
                            targetAspectCrop = targetAspectCrop,
                            enabled = !isExporting,
                            onSelectPreset = applyPlatformPreset,
                            onMatchAspectRatio = { ratio ->
                                targetAspectCrop = ratio
                                val updated = currentProject.copy(
                                    aspectRatio = ratio,
                                    updatedAt = System.currentTimeMillis()
                                )
                                currentProject = updated
                                onUpdateProject(updated)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Rasio proyek & ekspor disesuaikan ke $ratio")
                                }
                            }
                        )

                        ExportEncodingControls(
                            project = currentProject,
                            durationMs = totalDurationMs,
                            selectedResolution = selectedResolution,
                            onSelectResolution = {
                                selectedPlatformId = null
                                selectedResolution = it
                            },
                            selectedFps = selectedFps,
                            onSelectFps = {
                                selectedPlatformId = null
                                selectedFps = it
                            },
                            selectedCodec = selectedCodec,
                            onSelectCodec = {
                                selectedPlatformId = null
                                selectedCodec = it
                            },
                            selectedColorSpace = selectedColorSpace,
                            onSelectColorSpace = {
                                selectedPlatformId = null
                                selectedColorSpace = it
                            },
                            selectedBitrate = selectedBitrate,
                            onBitrateChange = {
                                selectedPlatformId = null
                                selectedBitrate = it
                            },
                            useTwoColumnCodecs = true,
                            enabled = !isExporting
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .let { if (!isExporting && !isExportComplete) it.verticalScroll(rememberScrollState()) else it },
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LiveRenderPreviewCard(
                        project = currentProject,
                        exoPlayer = exoPlayer,
                        hasVideo = hasExportableVideo,
                        aspectRatio = targetAspectCrop ?: currentProject.aspectRatio,
                        totalDurationMs = totalDurationMs,
                        selectedBitrate = selectedBitrate,
                        selectedResolution = selectedResolution,
                        selectedFps = selectedFps,
                        isPlaying = isPreviewPlaying,
                        onTogglePlay = { isPreviewPlaying = !isPreviewPlaying }
                    )

                    if (!hasExportableVideo && !isExporting && !isExportComplete) {
                        ExportNoVideoWarningCard()
                    }
                    if (exportError != null && !isExporting) {
                        ExportErrorCard(message = exportError!!)
                    }

                    when {
                        !isExporting && !isExportComplete -> {
                            PlatformExportRecommendationsSection(
                                currentAspectRatio = currentProject.aspectRatio,
                                selectedCategory = selectedPlatformCategory,
                                onSelectCategory = { selectedPlatformCategory = it },
                                activePreset = matchedPlatformPreset,
                                targetAspectCrop = targetAspectCrop,
                                enabled = true,
                                onSelectPreset = applyPlatformPreset,
                                onMatchAspectRatio = { ratio ->
                                    targetAspectCrop = ratio
                                    val updated = currentProject.copy(
                                        aspectRatio = ratio,
                                        updatedAt = System.currentTimeMillis()
                                    )
                                    currentProject = updated
                                    onUpdateProject(updated)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Rasio proyek & ekspor disesuaikan ke $ratio")
                                    }
                                }
                            )
                            ExportEncodingControls(
                                project = currentProject,
                                durationMs = totalDurationMs,
                                selectedResolution = selectedResolution,
                                onSelectResolution = {
                                    selectedPlatformId = null
                                    selectedResolution = it
                                },
                                selectedFps = selectedFps,
                                onSelectFps = {
                                    selectedPlatformId = null
                                    selectedFps = it
                                },
                                selectedCodec = selectedCodec,
                                onSelectCodec = {
                                    selectedPlatformId = null
                                    selectedCodec = it
                                },
                                selectedColorSpace = selectedColorSpace,
                                onSelectColorSpace = {
                                    selectedPlatformId = null
                                    selectedColorSpace = it
                                },
                                selectedBitrate = selectedBitrate,
                                onBitrateChange = {
                                    selectedPlatformId = null
                                    selectedBitrate = it
                                },
                                useTwoColumnCodecs = widthClass == AppWidthSizeClass.MEDIUM,
                                enabled = true
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            ExportPrimaryButton(onClick = startRenderAction)
                        }
                        isExporting -> {
                            ExportProgressContent(
                                exportProgress = exportProgress,
                                selectedResolution = selectedResolution,
                                selectedFps = selectedFps,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                        else -> {
                            ExportCompleteContent(
                                selectedResolution = selectedResolution,
                                selectedFps = selectedFps,
                                selectedColorSpace = selectedColorSpace,
                                exportedSizeMb = exportedFileSizeMb,
                                hasRenderedFile = !exportedFilePath.isNullOrBlank(),
                                isSavingLocal = isSavingLocal,
                                savedLocationLabel = savedLocationLabel,
                                onSaveToGallery = saveToGalleryAction,
                                onSaveToFolder = saveToCustomFolderAction,
                                onShare = shareVideoAction,
                                onBack = onBack,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveRenderPreviewCard(
    project: VideoProjectEntity,
    exoPlayer: ExoPlayer,
    hasVideo: Boolean,
    aspectRatio: String,
    totalDurationMs: Long,
    selectedBitrate: Float,
    selectedResolution: String,
    selectedFps: String,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit
) {
    val estimatedMb = (totalDurationMs / 1000f) * ((selectedBitrate + 0.192f) / 8f)
    val estimatedRenderSec = (totalDurationMs / 1000f * (if (selectedResolution.contains("4K")) 1.4f else if (selectedResolution.contains("1080p")) 0.7f else 0.45f)).toInt().coerceAtLeast(3)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CinematicBorder),
        colors = CardDefaults.cardColors(containerColor = CinematicCard)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SmartDisplay,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = project.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = CinematicTextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = NeonPurple.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(0.5.dp, NeonPurple)
                ) {
                    Text(
                        text = aspectRatio,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = NeonPurple,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Preview Surface / Frame with aspect ratio and play button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black)
                    .border(0.5.dp, CinematicBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (hasVideo) {
                    ContentFrame(
                        player = exoPlayer,
                        surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Aspect ratio letterbox simulation if crop active
                    if (aspectRatio == "9:16") {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(modifier = Modifier.weight(0.28f).fillMaxHeight().background(Color.Black.copy(alpha = 0.82f)))
                            Spacer(modifier = Modifier.weight(0.44f))
                            Box(modifier = Modifier.weight(0.28f).fillMaxHeight().background(Color.Black.copy(alpha = 0.82f)))
                        }
                    } else if (aspectRatio == "1:1") {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(modifier = Modifier.weight(0.18f).fillMaxHeight().background(Color.Black.copy(alpha = 0.82f)))
                            Spacer(modifier = Modifier.weight(0.64f))
                            Box(modifier = Modifier.weight(0.18f).fillMaxHeight().background(Color.Black.copy(alpha = 0.82f)))
                        }
                    }

                    // Play/Pause button
                    IconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(48.dp)
                            .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                            .border(1.dp, NeonCyan, CircleShape)
                            .testTag("export_preview_play_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayCircle,
                            contentDescription = if (isPlaying) "Jeda" else "Putar pratinjau",
                            tint = NeonCyan,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MovieFilter,
                            contentDescription = null,
                            tint = CinematicTextSecondary,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Pratinjau Simulasi (Tanpa Media)",
                            style = MaterialTheme.typography.bodySmall,
                            color = CinematicTextSecondary
                        )
                    }
                }

                // Filter & LUT Badge overlay
                Surface(
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "${project.activeFilter} · ${project.selectedLutFilter.substringBefore(" Pro")}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Accurate Estimator Stats Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = CinematicSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(0.5.dp, CinematicBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Estimasi Ukuran",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CinematicTextSecondary
                        )
                        Text(
                            text = String.format("%.1f MB", estimatedMb),
                            style = MonoTimecodeStyle.copy(fontSize = 13.sp),
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    color = CinematicSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(0.5.dp, CinematicBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Waktu Render",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CinematicTextSecondary
                        )
                        Text(
                            text = "~$estimatedRenderSec dtk",
                            style = MonoTimecodeStyle.copy(fontSize = 13.sp),
                            color = NeonPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    color = CinematicSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(0.5.dp, CinematicBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Bitrate Target",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CinematicTextSecondary
                        )
                        Text(
                            text = "${selectedBitrate.toInt()} Mbps",
                            style = MonoTimecodeStyle.copy(fontSize = 13.sp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportProjectSummaryCard(
    project: VideoProjectEntity,
    selectedCodec: String,
    clipCount: Int,
    durationLabel: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CinematicBorder),
        colors = CardDefaults.cardColors(containerColor = CinematicCard)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = CinematicTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = NeonPurple,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        "$clipCount KLIP",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = "${project.aspectRatio} · $durationLabel · $selectedCodec",
                style = MaterialTheme.typography.bodySmall,
                color = CinematicTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExportNoVideoWarningCard() {
    Surface(
        color = WarningAmber.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Info",
                tint = WarningAmber,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Belum ada video terpasang pada proyek ini. Hasil ekspor akan menggunakan pratinjau simulasi.",
                style = MaterialTheme.typography.bodySmall,
                color = CinematicTextPrimary
            )
        }
    }
}

@Composable
private fun ExportErrorCard(message: String) {
    Surface(
        color = AccentRed.copy(alpha = 0.14f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Error",
                tint = AccentRed,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = CinematicTextPrimary
            )
        }
    }
}

@Composable
private fun ExportSummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = CinematicTextSecondary)
        Text(
            value,
            style = MaterialTheme.typography.labelMedium,
            color = CinematicTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PlatformExportRecommendationsSection(
    currentAspectRatio: String,
    selectedCategory: ExportPlatformCategory,
    onSelectCategory: (ExportPlatformCategory) -> Unit,
    activePreset: ExportPlatformPreset?,
    targetAspectCrop: String?,
    enabled: Boolean,
    onSelectPreset: (ExportPlatformPreset) -> Unit,
    onMatchAspectRatio: (String) -> Unit
) {
    val visiblePresets = remember(selectedCategory, currentAspectRatio) {
        val base = if (selectedCategory == ExportPlatformCategory.ALL) {
            ExportPlatformPresets.all
        } else {
            ExportPlatformPresets.all.filter { it.category == selectedCategory }
        }
        // Surface aspect-matching presets first while preserving relative order
        base.sortedByDescending { it.recommendedAspectRatio == currentAspectRatio }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Rekomendasi Platform",
                    style = MaterialTheme.typography.titleSmall,
                    color = CinematicTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Pilih platform untuk atur resolusi, FPS, codec & bitrate otomatis",
                    style = MaterialTheme.typography.bodySmall,
                    color = CinematicTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = if (activePreset != null) NeonCyan.copy(alpha = 0.16f) else CinematicCard,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    if (activePreset != null) NeonCyan.copy(alpha = 0.65f) else CinematicBorder
                )
            ) {
                Text(
                    text = activePreset?.name ?: "Kustom",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (activePreset != null) NeonCyan else CinematicTextSecondary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ExportPlatformCategory.entries) { category ->
                val isSelected = selectedCategory == category
                FilterChip(
                    selected = isSelected,
                    onClick = { if (enabled) onSelectCategory(category) },
                    label = {
                        Text(
                            category.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonPurple,
                        selectedLabelColor = Color.White,
                        labelColor = CinematicTextSecondary
                    ),
                    modifier = Modifier.testTag("platform_category_${category.name}")
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(visiblePresets, key = { it.id }) { preset ->
                val isSelected = activePreset?.id == preset.id
                val isRatioMatched = preset.recommendedAspectRatio == currentAspectRatio
                Surface(
                    color = if (isSelected) NeonCyan.copy(alpha = 0.13f) else CinematicCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = when {
                            isSelected -> NeonCyan
                            isRatioMatched -> NeonPurple.copy(alpha = 0.6f)
                            else -> CinematicBorder
                        }
                    ),
                    modifier = Modifier
                        .width(172.dp)
                        .minimumInteractiveComponentSize()
                        .clickable(enabled = enabled) { onSelectPreset(preset) }
                        .testTag("platform_preset_card_${preset.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = platformPresetIcon(preset.id),
                                contentDescription = preset.name,
                                tint = if (isSelected) NeonCyan else CinematicTextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                            Surface(
                                color = when {
                                    isRatioMatched -> NeonCyan.copy(alpha = 0.16f)
                                    else -> CinematicSurface
                                },
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(
                                    0.75.dp,
                                    if (isRatioMatched) NeonCyan.copy(alpha = 0.55f) else CinematicBorder
                                )
                            ) {
                                Text(
                                    text = if (isRatioMatched) "COCOK ${preset.recommendedAspectRatio}" else preset.recommendedAspectRatio,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (isRatioMatched) NeonCyan else CinematicTextSecondary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSelected) NeonCyan else CinematicTextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = preset.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = CinematicTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${preset.shortResolution} · ${preset.shortFps} · ${preset.bitrateMbps.toInt()} Mbps",
                            style = MonoTimecodeStyle.copy(fontSize = 10.sp),
                            color = if (isSelected) CinematicTextPrimary else CinematicTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = activePreset != null) {
            activePreset?.let { preset ->
                val aspectAligned = currentAspectRatio == preset.recommendedAspectRatio ||
                    targetAspectCrop == preset.recommendedAspectRatio
                Surface(
                    color = CinematicSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Tips Optimal ${preset.name}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = preset.maxDurationBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = CinematicTextSecondary
                            )
                        }

                        Text(
                            text = preset.recommendationTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = CinematicTextPrimary
                        )

                        if (aspectAligned) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = "Rasio sesuai",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Rasio ${preset.recommendedAspectRatio} sudah sesuai untuk ${preset.name}.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Rasio proyek $currentAspectRatio, disarankan ${preset.recommendedAspectRatio}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarningAmber,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = { if (enabled) onMatchAspectRatio(preset.recommendedAspectRatio) },
                                    border = BorderStroke(1.dp, NeonCyan),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("match_platform_ratio_btn")
                                ) {
                                    Text(
                                        text = "Ubah ke ${preset.recommendedAspectRatio}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun platformPresetIcon(presetId: String): ImageVector = when (presetId) {
    "tiktok" -> Icons.Outlined.MusicNote
    "ig_reels" -> Icons.Outlined.SlowMotionVideo
    "ig_feed" -> Icons.Outlined.CropSquare
    "yt_shorts" -> Icons.Outlined.PlayCircle
    "yt_4k" -> Icons.Outlined.HighQuality
    "yt_1080" -> Icons.Outlined.SmartDisplay
    "whatsapp" -> Icons.Outlined.Send
    else -> Icons.Outlined.MovieFilter
}

@Composable
private fun ExportEncodingControls(
    project: VideoProjectEntity,
    durationMs: Long,
    selectedResolution: String,
    onSelectResolution: (String) -> Unit,
    selectedFps: String,
    onSelectFps: (String) -> Unit,
    selectedCodec: String,
    onSelectCodec: (String) -> Unit,
    selectedColorSpace: String,
    onSelectColorSpace: (String) -> Unit,
    selectedBitrate: Float,
    onBitrateChange: (Float) -> Unit,
    useTwoColumnCodecs: Boolean,
    enabled: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "1. Resolusi Video",
                style = MaterialTheme.typography.titleSmall,
                color = CinematicTextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("720p" to "720p", "1080p Full HD" to "1080p", "4K Ultra HD" to "4K UHD").forEach { (res, label) ->
                    FilterChip(
                        selected = selectedResolution == res,
                        onClick = { if (enabled) onSelectResolution(res) },
                        label = {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan,
                            selectedLabelColor = Color.Black,
                            labelColor = CinematicTextSecondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("resolution_chip_$res")
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "2. Frame Rate",
                style = MaterialTheme.typography.titleSmall,
                color = CinematicTextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("24fps Cinema" to "24fps", "30fps" to "30fps", "60fps Pro" to "60fps").forEach { (fps, label) ->
                    FilterChip(
                        selected = selectedFps == fps,
                        onClick = { if (enabled) onSelectFps(fps) },
                        label = {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple,
                            selectedLabelColor = Color.White,
                            labelColor = CinematicTextSecondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fps_chip_$fps")
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "3. Codec Video",
                style = MaterialTheme.typography.titleSmall,
                color = CinematicTextPrimary
            )
            val codecs = listOf("Apple ProRes 422 HQ", "H.265 / HEVC 10-bit", "H.264 High Profile", "AV1 Cinema Master")
            if (useTwoColumnCodecs) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    codecs.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { codec ->
                                val selected = selectedCodec == codec
                                OutlinedButton(
                                    onClick = { if (enabled) onSelectCodec(codec) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (selected) NeonCyan else CinematicBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selected) NeonCyan else CinematicCard
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text(
                                        codec,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.Black else CinematicTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    codecs.forEach { codec ->
                        val selected = selectedCodec == codec
                        OutlinedButton(
                            onClick = { if (enabled) onSelectCodec(codec) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) NeonCyan else CinematicBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                codec,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.Black else CinematicTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "4. Profil Warna (HDR / SDR)",
                style = MaterialTheme.typography.titleSmall,
                color = CinematicTextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("DCI-P3 10-Bit HDR" to "DCI-P3", "Rec.709 Standard" to "Rec.709", "Rec.2020 HLG" to "Rec.2020").forEach { (cs, label) ->
                    FilterChip(
                        selected = selectedColorSpace == cs,
                        onClick = { if (enabled) onSelectColorSpace(cs) },
                        label = {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan,
                            selectedLabelColor = Color.Black,
                            labelColor = CinematicTextSecondary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "5. Bitrate Master",
                    style = MaterialTheme.typography.titleSmall,
                    color = CinematicTextPrimary
                )
                Text(
                    "${selectedBitrate.toInt()} Mbps (~${(durationMs / 1000f * selectedBitrate / 8f).toInt().coerceAtLeast(1)} MB)",
                    style = MonoTimecodeStyle,
                    color = NeonCyan
                )
            }
            Slider(
                value = selectedBitrate,
                onValueChange = { if (enabled) onBitrateChange(it) },
                valueRange = 15f..150f,
                colors = SliderDefaults.colors(
                    thumbColor = NeonCyan,
                    activeTrackColor = NeonCyan,
                    inactiveTrackColor = CinematicBorder
                )
            )
        }

        Surface(
            color = CinematicSurface,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, CinematicBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Audio Master:",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "24-bit 48kHz LPCM · ${project.vocalIsolationMode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CinematicTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ExportPrimaryButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("start_export_btn")
    ) {
        Icon(Icons.Outlined.FileDownload, contentDescription = "Ekspor", tint = Color.Black, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            "Render & Ekspor Pro",
            style = MaterialTheme.typography.labelLarge,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ExportProgressContent(
    exportProgress: Float,
    selectedResolution: String,
    selectedFps: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            progress = { exportProgress },
            color = NeonCyan,
            trackColor = CinematicCard,
            strokeWidth = 6.dp,
            modifier = Modifier.size(96.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            "Merender Video Sinematik... ${(exportProgress * 100).toInt()}%",
            style = MaterialTheme.typography.titleMedium,
            color = CinematicTextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Menerapkan color grade, mixing audio, dan encoding $selectedResolution ($selectedFps).",
            style = MaterialTheme.typography.bodyMedium,
            color = CinematicTextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = { exportProgress },
            color = NeonCyan,
            trackColor = CinematicCard,
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(6.dp)
        )
    }
}

@Composable
private fun ExportCompleteContent(
    selectedResolution: String,
    selectedFps: String,
    selectedColorSpace: String,
    exportedSizeMb: Float,
    hasRenderedFile: Boolean,
    isSavingLocal: Boolean,
    savedLocationLabel: String?,
    onSaveToGallery: () -> Unit,
    onSaveToFolder: () -> Unit,
    onShare: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = "Berhasil",
            tint = NeonCyan,
            modifier = Modifier.size(76.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Ekspor Berhasil!",
            style = MaterialTheme.typography.headlineSmall,
            color = CinematicTextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        val sizeSuffix = if (exportedSizeMb > 0f) " · Ukuran ${String.format("%.1f", exportedSizeMb)} MB" else ""
        Text(
            "Video berhasil dirender pada $selectedResolution ($selectedFps) dengan profil $selectedColorSpace$sizeSuffix.",
            style = MaterialTheme.typography.bodyMedium,
            color = CinematicTextSecondary,
            textAlign = TextAlign.Center
        )
        if (!savedLocationLabel.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = NeonCyan.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "Tersimpan di $savedLocationLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        if (hasRenderedFile) {
            Button(
                onClick = onSaveToGallery,
                enabled = !isSavingLocal,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_to_gallery_btn")
            ) {
                if (isSavingLocal) {
                    CircularProgressIndicator(
                        color = Color.Black,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(Icons.Outlined.FileDownload, contentDescription = "Simpan ke Galeri", tint = Color.Black, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (savedLocationLabel != null) "Simpan Salinan ke Galeri" else "Simpan ke Galeri",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSaveToFolder,
                enabled = !isSavingLocal,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CinematicBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_to_folder_btn")
            ) {
                Icon(Icons.Outlined.FolderOpen, contentDescription = "Simpan ke Folder Lain", tint = CinematicTextPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simpan ke Folder Lain", style = MaterialTheme.typography.labelLarge, color = CinematicTextPrimary)
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        Button(
            onClick = onShare,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("share_video_btn")
        ) {
            Icon(Icons.Outlined.Share, contentDescription = "Bagikan", tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Bagikan Video", style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(
            onClick = onBack,
            modifier = Modifier.testTag("back_to_dashboard_btn")
        ) {
            Text("Kembali ke Editor", color = NeonCyan, style = MaterialTheme.typography.labelLarge)
        }
    }
}
