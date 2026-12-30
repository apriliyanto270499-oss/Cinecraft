package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.CropPortrait
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VideoProjectEntity
import com.example.ui.theme.CinematicCard
import com.example.ui.theme.CinematicDark
import com.example.ui.theme.CinematicSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    project: VideoProjectEntity,
    onBack: () -> Unit,
    onSaveProject: (VideoProjectEntity) -> Unit,
    onOpenExport: () -> Unit,
    onOpenAiAssistant: () -> Unit
) {
    var currentProject by remember { mutableStateOf(project) }
    var isPlaying by remember { mutableStateOf(false) }
    var selectedToolCategory by remember { mutableStateOf("Semua") }
    var currentPlaybackSec by remember { mutableFloatStateOf(0f) }
    var isMuted by remember { mutableStateOf(false) }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(200L)
            currentPlaybackSec = (currentPlaybackSec + 0.2f)
            if (currentPlaybackSec >= currentProject.durationSec) {
                currentPlaybackSec = 0f
            }
        }
    }

    // Dialog & Sheet states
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

    var overlayText by remember { mutableStateOf("CineCraft Master Studio") }
    var isGeneratingAvatar by remember { mutableStateOf(false) }
    var isGeneratingCaption by remember { mutableStateOf(false) }
    var downloadedLicense by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = currentProject.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = NeonCyan.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(0.5.dp, NeonCyan.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    "PRO",
                                    color = NeonCyan,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "${currentProject.aspectRatio} · ${currentProject.durationSec}s · ${currentProject.activeFilter}",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onSaveProject(currentProject)
                            onBack()
                        },
                        modifier = Modifier.testTag("editor_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onSaveProject(currentProject) },
                        modifier = Modifier.testTag("save_project_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = "Simpan",
                            tint = Color.White
                        )
                    }
                    Button(
                        onClick = {
                            onSaveProject(currentProject)
                            onOpenExport()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("export_project_btn")
                    ) {
                        Text("Export", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CinematicSurface)
            )
        },
        containerColor = CinematicDark
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Video Preview Player Canvas — Clean Monitor Layout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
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

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(frameBgBrush)
                        .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                ) {
                    // Subtle center subject grid reticle (only shifted visually inside clipped frame)
                    if (currentProject.maskShape != "None") {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(
                                    x = (currentProject.keyframePositionX * 0.4f).dp,
                                    y = (currentProject.keyframePositionY * 0.4f).dp
                                )
                                .size(168.dp, 112.dp)
                                .border(
                                    BorderStroke(
                                        1.5.dp,
                                        if (currentProject.maskInverted) NeonPurple.copy(alpha = 0.85f) else NeonCyan.copy(alpha = 0.85f)
                                    ),
                                    shape = if (currentProject.maskShape == "Radial Vignette") CircleShape else RoundedCornerShape(6.dp)
                                )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(
                                    x = (currentProject.keyframePositionX * 0.3f).dp,
                                    y = (currentProject.keyframePositionY * 0.3f).dp
                                )
                                .size(136.dp, 88.dp)
                                .border(1.dp, NeonPurple.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                .background(NeonPurple.copy(alpha = 0.04f))
                        )
                    }

                    // Anamorphic Letterbox Bars (Cinematic Framing)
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

                    // Top-Left HUD: Keyframe & Zoom indicator
                    Surface(
                        color = Color.Black.copy(alpha = 0.62f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.5.dp, NeonCyan.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = topBarHeight + 8.dp, start = 8.dp)
                    ) {
                        Text(
                            text = "KF ${currentProject.currentKeyframeIndex}/${currentProject.keyframeCount} · ${String.format("%.2fx", currentProject.keyframeScale)}",
                            color = NeonCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }

                    // Top-Right HUD: Commercial License verified badge (V3 layer)
                    if (currentProject.layerVfxVisible) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.62f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.5.dp, NeonPurple.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = topBarHeight + 8.dp, end = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Lisensi terverifikasi",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = currentProject.commercialCertId,
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Center Play/Pause overlay button
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.48f),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .minimumInteractiveComponentSize()
                            .size(52.dp)
                            .clip(CircleShape)
                            .clickable { isPlaying = !isPlaying }
                            .testTag("video_preview_play_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Jeda" else "Putar",
                                tint = NeonCyan,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Bottom-Center HUD: Animated Caption Box (V4 Layer)
                    if (currentProject.layerTextVisible) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(
                                    start = 12.dp,
                                    end = 12.dp,
                                    bottom = topBarHeight + 10.dp
                                )
                                .widthIn(max = 360.dp),
                            color = when {
                                "Cyberpunk" in currentProject.captionAnimationStyle -> Color.Black.copy(alpha = 0.85f)
                                "Berita" in currentProject.captionAnimationStyle -> Color(0xFFFBC02D)
                                else -> Color.Black.copy(alpha = 0.72f)
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if ("Cyberpunk" in currentProject.captionAnimationStyle) NeonCyan.copy(alpha = 0.8f)
                                else NeonPurple.copy(alpha = 0.65f)
                            )
                        ) {
                            Text(
                                text = currentProject.animatedCaptionText,
                                color = if ("Berita" in currentProject.captionAnimationStyle) Color.Black else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Live Video Scopes Monitor HUD Floating Overlay (Bottom-Left)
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
                                    currentProject = currentProject.copy(videoScopesMode = nextMode)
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

            // Compact Active Settings Pill Strip (keeps preview clean!)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0B0B10))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Surface(
                        color = CinematicSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.5.dp, Color.DarkGray)
                    ) {
                        Text(
                            text = "LUT: ${currentProject.selectedLutFilter.substringBefore(" Pro").substringBefore(" 3D")}",
                            color = Color.LightGray,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                item {
                    Surface(
                        color = CinematicSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.5.dp, Color.DarkGray)
                    ) {
                        Text(
                            text = "FX: ${currentProject.complexEffect.substringBefore(" 3D")}",
                            color = Color.LightGray,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                item {
                    Surface(
                        color = CinematicSurface,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.5.dp, Color.DarkGray)
                    ) {
                        Text(
                            text = "Shutter: ${currentProject.shutterAngle.substringBefore(" ")}",
                            color = NeonCyan,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (currentProject.anamorphicDesqueeze != "None (1.0x)") {
                    item {
                        Surface(
                            color = CinematicSurface,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.5.dp, NeonCyan.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = currentProject.anamorphicDesqueeze,
                                color = NeonCyan,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                if (currentProject.maskShape != "None") {
                    item {
                        Surface(
                            color = CinematicSurface,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.5.dp, NeonPurple.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "Mask: ${currentProject.maskShape} (${currentProject.compositeBlendMode})",
                                color = NeonPurple,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Sleek Playback Controller & Timecode Scrubber Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CinematicCard,
                border = BorderStroke(0.5.dp, Color.DarkGray.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { isPlaying = !isPlaying }) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(NeonCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Jeda" else "Putar",
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    val curMin = (currentPlaybackSec.toInt() / 60)
                    val curSec = (currentPlaybackSec.toInt() % 60)
                    val totMin = (currentProject.durationSec / 60)
                    val totSec = (currentProject.durationSec % 60)
                    Text(
                        text = String.format("%02d:%02d / %02d:%02d", curMin, curSec, totMin, totSec),
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Slider(
                        value = currentPlaybackSec,
                        onValueChange = { currentPlaybackSec = it },
                        valueRange = 0f..currentProject.durationSec.toFloat().coerceAtLeast(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = NeonCyan,
                            activeTrackColor = NeonCyan,
                            inactiveTrackColor = Color.DarkGray
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                    )

                    IconButton(onClick = { isMuted = !isMuted }) {
                        Icon(
                            imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = if (isMuted) "Aktifkan suara" else "Bisukan",
                            tint = if (isMuted) Color.Gray else NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            currentProject = currentProject.copy(
                                clipsSummary = "Split @${currentPlaybackSec.toInt()}s"
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCut,
                            contentDescription = "Bagi klip",
                            tint = NeonPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Interactive Keyframe Navigation & Quick Action Strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CinematicSurface,
                border = BorderStroke(0.5.dp, Color.DarkGray.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (currentProject.currentKeyframeIndex > 1) {
                                    currentProject = currentProject.copy(
                                        currentKeyframeIndex = currentProject.currentKeyframeIndex - 1,
                                        keyframeScale = (currentProject.keyframeScale - 0.05f).coerceAtLeast(1.0f)
                                    )
                                }
                            }
                        ) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Keyframe sebelumnya", tint = NeonCyan, modifier = Modifier.size(20.dp))
                        }

                        Surface(
                            color = NeonPurple.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.5.dp, NeonPurple.copy(alpha = 0.8f))
                        ) {
                            Text(
                                text = "⬥ KF ${currentProject.currentKeyframeIndex}/${currentProject.keyframeCount}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (currentProject.currentKeyframeIndex < currentProject.keyframeCount) {
                                    currentProject = currentProject.copy(
                                        currentKeyframeIndex = currentProject.currentKeyframeIndex + 1,
                                        keyframeScale = currentProject.keyframeScale + 0.05f
                                    )
                                }
                            }
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Keyframe berikutnya", tint = NeonCyan, modifier = Modifier.size(20.dp))
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(
                                    keyframeCount = currentProject.keyframeCount + 1,
                                    currentKeyframeIndex = currentProject.keyframeCount + 1
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(34.dp)
                        ) {
                            Text("+ KF", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showKeyframeStudioSheet = true },
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(34.dp)
                        ) {
                            Icon(Icons.Default.Layers, contentDescription = "Layer", tint = NeonCyan, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Layer", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Expanded Multi-layer Timeline Tracks Section
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp),
                color = CinematicDark,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("TIMELINE", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = NeonPurple.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(3.dp)
                            ) {
                                Text("5 Layer", color = Color.White, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                            }
                        }
                        Text("${String.format("%.1f", currentPlaybackSec)}s / ${currentProject.durationSec}s", color = Color.Gray, fontSize = 10.sp)
                    }
                    Spacer(modifier = Modifier.height(3.dp))

                    // Timecode Ruler & Keyframe Diamond Markers Line
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val duration = currentProject.durationSec
                        listOf(0, duration / 5, (duration * 2) / 5, (duration * 3) / 5, (duration * 4) / 5, duration).forEach { t ->
                            Text(
                                text = "⬥ ${t}s",
                                color = if (t <= currentPlaybackSec) NeonCyan else Color.Gray.copy(alpha = 0.55f),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        val playheadOffset = (maxWidth - 2.dp) * (currentPlaybackSec / currentProject.durationSec.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            // Layer V4: Teks & Subtitle
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (currentProject.layerTextVisible) NeonPurple.copy(alpha = 0.28f) else Color.DarkGray.copy(alpha = 0.22f))
                                    .clickable { currentProject = currentProject.copy(layerTextVisible = !currentProject.layerTextVisible) }
                                    .padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (currentProject.layerTextVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Tampilkan teks",
                                    tint = if (currentProject.layerTextVisible) Color.White else Color.Gray,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "V4 · ${currentProject.animatedCaptionText}",
                                    color = if (currentProject.layerTextVisible) Color.White else Color.Gray,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Layer V3: VFX & Stiker Grafis
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (currentProject.layerVfxVisible) NeonCyan.copy(alpha = 0.18f) else Color.DarkGray.copy(alpha = 0.22f))
                                    .clickable { currentProject = currentProject.copy(layerVfxVisible = !currentProject.layerVfxVisible) }
                                    .padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (currentProject.layerVfxVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Tampilkan VFX",
                                    tint = if (currentProject.layerVfxVisible) NeonCyan else Color.Gray,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "V3 · ${currentProject.selectedLutFilter.substringBefore(" Pro")} · ${currentProject.complexEffect}",
                                    color = if (currentProject.layerVfxVisible) NeonCyan else Color.Gray,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Layer V2: PiP (Picture-in-Picture / B-Roll)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (currentProject.layerPiPVisible) NeonPurple.copy(alpha = 0.16f) else Color.DarkGray.copy(alpha = 0.22f))
                                    .clickable { currentProject = currentProject.copy(layerPiPVisible = !currentProject.layerPiPVisible) }
                                    .padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (currentProject.layerPiPVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Tampilkan PiP",
                                    tint = if (currentProject.layerPiPVisible) Color.LightGray else Color.Gray,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "V2 · B-Roll · ${currentProject.aiMotionStyle}",
                                    color = if (currentProject.layerPiPVisible) Color.LightGray else Color.Gray,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Layer V1: Video Track Utama with Clips & Keyframes
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CinematicCard),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(4) { idx ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(NeonPurple.copy(alpha = 0.42f))
                                            .border(0.5.dp, NeonPurple.copy(alpha = 0.9f), RoundedCornerShape(3.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = "Terkunci",
                                                tint = Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.size(9.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Klip ${idx + 1}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Layer A1: Audio & SFX Track
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(NeonCyan.copy(alpha = 0.14f))
                                    .padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.MusicNote, contentDescription = "Audio", tint = NeonCyan, modifier = Modifier.size(11.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "A1 · ${currentProject.audioTrackName} · ${currentProject.commercialSfx}",
                                    color = NeonCyan,
                                    fontSize = 8.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Playhead Vertical Line Indicator with top dot handle
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxHeight()
                                .offset(x = (playheadOffset - 3.dp).coerceAtLeast(0.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(NeonCyan, CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .weight(1f)
                                    .background(NeonCyan)
                            )
                        }
                    }
                }
            }

            // Bottom Professional Editing Toolbar with Logical Category Tabs
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = CinematicCard
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Category Filter Tabs Strip
                    ScrollableTabRow(
                        selectedTabIndex = when (selectedToolCategory) {
                            "Timeline" -> 1
                            "Warna" -> 2
                            "AI Video" -> 3
                            "Audio" -> 4
                            "FX/Layer" -> 5
                            else -> 0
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
                            "Semua" to "Semua",
                            "Timeline" to "Timeline",
                            "Warna" to "Warna",
                            "AI Video" to "AI Video",
                            "Audio" to "Audio",
                            "FX/Layer" to "FX & Layer"
                        )
                        categories.forEach { (key, label) ->
                            Tab(
                                selected = selectedToolCategory == key,
                                onClick = { selectedToolCategory = key },
                                text = {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (selectedToolCategory == key) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selectedToolCategory == key) NeonCyan else Color.LightGray
                                    )
                                }
                            )
                        }
                    }

                    // Filtered Toolbar Action Buttons
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Category: Timeline
                        if (selectedToolCategory == "Semua" || selectedToolCategory == "Timeline") {
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Layers,
                                    label = "Keyframe/Layer",
                                    testTag = "tool_keyframe_layers_btn",
                                    onClick = { showKeyframeStudioSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Videocam,
                                    label = "Motion/Zoom",
                                    testTag = "tool_motion_btn",
                                    onClick = { showMotionSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.SlowMotionVideo,
                                    label = "Speed Ramp",
                                    testTag = "tool_speed_btn",
                                    onClick = { showSpeedSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.SwapHoriz,
                                    label = "Transitions",
                                    testTag = "tool_transition_btn",
                                    onClick = { showTransitionSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.TextFormat,
                                    label = "Text",
                                    testTag = "tool_text_btn",
                                    onClick = { showTextSheet = true }
                                )
                            }
                        }

                        // Category: Warna & Kamera
                        if (selectedToolCategory == "Semua" || selectedToolCategory == "Warna") {
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Palette,
                                    label = "Color Wheels",
                                    testTag = "tool_color_wheels_btn",
                                    onClick = { showColorWheelsScopesSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.BarChart,
                                    label = "Scopes",
                                    testTag = "tool_video_scopes_btn",
                                    onClick = {
                                        val nextMode = when (currentProject.videoScopesMode) {
                                            "Off" -> "RGB Waveform"
                                            "RGB Waveform" -> "Vectorscope"
                                            "Vectorscope" -> "False Color"
                                            else -> "Off"
                                        }
                                        currentProject = currentProject.copy(videoScopesMode = nextMode)
                                    }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Tune,
                                    label = "Color Grade",
                                    testTag = "tool_color_btn",
                                    onClick = { showColorGradeSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.FilterAlt,
                                    label = "Filters",
                                    testTag = "tool_filters_btn",
                                    onClick = { showFilterSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Speed,
                                    label = "Shutter Blur",
                                    testTag = "tool_shutter_blur_btn",
                                    onClick = { showShutterMotionBlurSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.AspectRatio,
                                    label = "Anamorphic",
                                    testTag = "tool_anamorphic_btn",
                                    onClick = { showAnamorphicFramingSheet = true }
                                )
                            }
                        }

                        // Category: AI Video & Motion
                        if (selectedToolCategory == "Semua" || selectedToolCategory == "AI Video") {
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Animation,
                                    label = "AI Gerak",
                                    testTag = "tool_ai_motion_btn",
                                    onClick = { showAiMotionStudioSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.CenterFocusStrong,
                                    label = "Pelacakan",
                                    testTag = "tool_camera_tracking_btn",
                                    onClick = { showCameraTrackingSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Crop,
                                    label = "Reframe",
                                    testTag = "tool_auto_reframe_btn",
                                    onClick = { showAutoReframeSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Shield,
                                    label = "Stabilizer",
                                    testTag = "tool_stabilizer_btn",
                                    onClick = { showStabilizerSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Face,
                                    label = "Avatar AI",
                                    testTag = "tool_ai_avatar_btn",
                                    onClick = { showAiAvatarSheet = true }
                                )
                            }
                        }

                        // Category: Audio & Teks
                        if (selectedToolCategory == "Semua" || selectedToolCategory == "Audio") {
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Mic,
                                    label = "AI Audio",
                                    testTag = "tool_ai_audio_btn",
                                    onClick = { showAiAudioStudioSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Subtitles,
                                    label = "Caption ID",
                                    testTag = "tool_animated_caption_btn",
                                    onClick = { showAnimatedCaptionSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.FlashOn,
                                    label = "Auto Beat",
                                    testTag = "tool_auto_beat_btn",
                                    onClick = { showAutoBeatSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.GraphicEq,
                                    label = "Voice FX",
                                    testTag = "tool_voice_btn",
                                    onClick = { showVoiceSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.Equalizer,
                                    label = "Audio EQ",
                                    testTag = "tool_audio_eq_btn",
                                    onClick = { showAudioSheet = true }
                                )
                            }
                        }

                        // Category: FX & Layer
                        if (selectedToolCategory == "Semua" || selectedToolCategory == "FX/Layer") {
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.CropPortrait,
                                    label = "Mask/Blend",
                                    testTag = "tool_mask_blend_btn",
                                    onClick = { showMaskBlendingSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.BlurOn,
                                    label = "Chroma Key",
                                    testTag = "tool_chroma_btn",
                                    onClick = { showChromaKeySheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.WorkspacePremium,
                                    label = "Aset Premium",
                                    testTag = "tool_premium_assets_btn",
                                    onClick = { showPremiumAssetStudioSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.WbSunny,
                                    label = "Relight AI",
                                    testTag = "tool_ai_relight_btn",
                                    onClick = { showAiRelightSheet = true }
                                )
                            }
                            item {
                                ToolbarButton(
                                    icon = Icons.Default.AutoFixHigh,
                                    label = "AI Gambar/BG",
                                    testTag = "tool_ai_image_bg_btn",
                                    onClick = { showAiImageBackgroundSheet = true }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pro 1. Studio Color Wheels (3-Way) & Video Scopes Sheet
        if (showColorWheelsScopesSheet) {
            ModalBottomSheet(
                onDismissRequest = { showColorWheelsScopesSheet = false },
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
                                currentProject = currentProject.copy(
                                    liftShadows = 0f,
                                    gammaMidtones = 0f,
                                    gainHighlights = 0f,
                                    colorTemperature = 5600,
                                    colorTint = 0f
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset", color = Color.LightGray)
                        }
                        Button(
                            onClick = { showColorWheelsScopesSheet = false },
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
            ModalBottomSheet(
                onDismissRequest = { showMaskBlendingSheet = false },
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
                        onClick = { showMaskBlendingSheet = false },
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
            ModalBottomSheet(
                onDismissRequest = { showShutterMotionBlurSheet = false },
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
                        onClick = { showShutterMotionBlurSheet = false },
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
            ModalBottomSheet(
                onDismissRequest = { showAnamorphicFramingSheet = false },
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
                        onClick = { showAnamorphicFramingSheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Framing Anamorphic", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 1. Keyframe Animation & Multi-layer Timeline Studio Sheet
        if (showKeyframeStudioSheet) {
            ModalBottomSheet(
                onDismissRequest = { showKeyframeStudioSheet = false },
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
                        Icon(Icons.Default.Layers, contentDescription = "Keyframe Studio", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Studio Keyframe & Multi-Layer", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    // A. Keyframe Parameter Precision Controls
                    Text("1. Pengaturan Keyframe #${currentProject.currentKeyframeIndex}:", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Posisi X (Pan Horisontal): ${currentProject.keyframePositionX.toInt()} dp", color = Color.White, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                    Slider(
                        value = currentProject.keyframePositionX,
                        onValueChange = { currentProject = currentProject.copy(keyframePositionX = it) },
                        valueRange = -60f..60f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Text("Posisi Y (Pan Vertikal): ${currentProject.keyframePositionY.toInt()} dp", color = Color.White, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                    Slider(
                        value = currentProject.keyframePositionY,
                        onValueChange = { currentProject = currentProject.copy(keyframePositionY = it) },
                        valueRange = -40f..40f,
                        colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple)
                    )

                    Text("Skala / Zoom: ${String.format("%.2fx", currentProject.keyframeScale)}", color = Color.White, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                    Slider(
                        value = currentProject.keyframeScale,
                        onValueChange = { currentProject = currentProject.copy(keyframeScale = it) },
                        valueRange = 0.8f..2.5f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Text("Rotasi Sudut: ${currentProject.keyframeRotation.toInt()}°", color = Color.White, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))
                    Slider(
                        value = currentProject.keyframeRotation,
                        onValueChange = { currentProject = currentProject.copy(keyframeRotation = it) },
                        valueRange = -45f..45f,
                        colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Kurva Interpolasi Animasi (Easing Curves):", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(4.dp))
                    val curves = listOf(
                        "Smooth Bezier S-Curve (Halus Alami)",
                        "Ease-In-Out (Percepatan & Perlambatan)",
                        "Linear Precision (Kecepatan Konstan)",
                        "Elastic Dynamic Bounce"
                    )
                    curves.forEach { curve ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(keyframeInterpolation = curve, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.keyframeInterpolation == curve) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(curve, color = if (currentProject.keyframeInterpolation == curve) Color.Black else Color.White, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(14.dp))

                    // B. Multi-Layer Stacking Manager (Manajer Tumpukan Layer)
                    Text("2. Manajer Tumpukan Multi-Layer (5 Tracks):", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))

                    // Toggle V4 Teks
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Layer V4 (Teks & Caption Dinamis)", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = currentProject.layerTextVisible,
                            onCheckedChange = { currentProject = currentProject.copy(layerTextVisible = it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan, checkedTrackColor = NeonPurple)
                        )
                    }

                    // Toggle V3 VFX
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Layer V3 (VFX 3D & Stiker Animasi)", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = currentProject.layerVfxVisible,
                            onCheckedChange = { currentProject = currentProject.copy(layerVfxVisible = it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan, checkedTrackColor = NeonPurple)
                        )
                    }

                    // Toggle V2 PiP
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Layer V2 (PiP / B-Roll Overlay)", color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = currentProject.layerPiPVisible,
                            onCheckedChange = { currentProject = currentProject.copy(layerPiPVisible = it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan, checkedTrackColor = NeonPurple)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { showKeyframeStudioSheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Keyframe & Multi-Layer", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 2. Studio Aset, Efek & Template Premium Sheet
        if (showPremiumAssetStudioSheet) {
            ModalBottomSheet(
                onDismissRequest = { showPremiumAssetStudioSheet = false },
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
                                onClick = { downloadedLicense = true },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Download, contentDescription = "Download", tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (downloadedLicense) "Sertifikat Lisensi Terunduh (${currentProject.commercialCertId})" else "Unduh Sertifikat Lisensi PDF", color = Color.White, fontSize = 11.sp)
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
                        onClick = { showPremiumAssetStudioSheet = false },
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
            ModalBottomSheet(
                onDismissRequest = { showAiImageBackgroundSheet = false },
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
                        onClick = { showAiImageBackgroundSheet = false },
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
            ModalBottomSheet(
                onDismissRequest = { showAiRelightSheet = false },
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
                        onClick = { showAiRelightSheet = false },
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
            ModalBottomSheet(
                onDismissRequest = { showAiAudioStudioSheet = false },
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
                        onClick = { showAiAudioStudioSheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Terapkan Pengaturan AI Audio", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 6. Auto Caption & Animated Indonesian Subtitles Sheet
        if (showAnimatedCaptionSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAnimatedCaptionSheet = false },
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
                        Icon(Icons.Default.Subtitles, contentDescription = "Captions", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Auto Caption & Teks Animasi AI", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Transkripsikan suara menjadi teks otomatis dengan dukungan penuh Bahasa Indonesia serta animasi kata dinamis bergaya viral (TikTok, Reels, YouTube Shorts).",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Pilih Bahasa Transkripsi:", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    val languages = listOf(
                        "Bahasa Indonesia (Santai & Gaul)",
                        "Bahasa Indonesia (Formal Berita)",
                        "Bahasa Indonesia (Baku Sinematik)",
                        "English (United States)"
                    )
                    languages.forEach { lang ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(captionLanguage = lang, updatedAt = System.currentTimeMillis())
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.captionLanguage == lang) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text(lang, color = if (currentProject.captionLanguage == lang) Color.Black else Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Pilih Gaya Animasi Teks:", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(6.dp))
                    val animStyles = listOf(
                        "Karaoke Pop (Neon Highlight)" to "Kata aktif menyala neon bergantian sesuai suara",
                        "Bounce Dynamic (Lompatan Kata)" to "Efek melompat dinamis cocok untuk video viral",
                        "Typewriter Sinematik" to "Mengetik kata per kata dengan kursor sinematik",
                        "Glowing Cyberpunk" to "Teks neon tebal dengan bingkai futuristik",
                        "Subtitle Berita TV" to "Pita kuning & hitam penyiaran resmi"
                    )
                    animStyles.forEach { (style, desc) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (currentProject.captionAnimationStyle == style) NeonPurple.copy(alpha = 0.35f) else CinematicCard)
                                .border(1.dp, if (currentProject.captionAnimationStyle == style) NeonPurple else Color.Transparent, RoundedCornerShape(8.dp))
                                .clickable {
                                    currentProject = currentProject.copy(captionAnimationStyle = style, updatedAt = System.currentTimeMillis())
                                }
                                .padding(10.dp)
                        ) {
                            Text(style, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(desc, color = Color.Gray, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (isGeneratingCaption) {
                        CircularProgressIndicator(color = NeonCyan)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Mentranskripsikan Audio Bahasa Indonesia...", color = Color.Gray, fontSize = 12.sp)
                    } else {
                        Button(
                            onClick = {
                                isGeneratingCaption = true
                                val indonesianPhrases = listOf(
                                    "Halo teman-teman! Selamat datang di CineCraft AI Studio ✨",
                                    "Yuk tonton video sinematik ini sampai habis ya! 🔥",
                                    "Kualitas audio jernih dan visual memukau berkat teknologi AI! 🚀",
                                    "Jangan lupa like, komen, dan bagikan karya ini ke teman-temanmu! 🎬"
                                )
                                currentProject = currentProject.copy(
                                    animatedCaptionText = indonesianPhrases.random(),
                                    updatedAt = System.currentTimeMillis()
                                )
                                isGeneratingCaption = false
                                showAnimatedCaptionSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Hasilkan Teks Otomatis Bahasa Indonesia", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 7. Comprehensive AI Motion & Video Studio Sheet
        if (showAiMotionStudioSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAiMotionStudioSheet = false },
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
                        onClick = { showAiMotionStudioSheet = false },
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
                                currentProject = currentProject.copy(cameraTrackingMode = mode, updatedAt = System.currentTimeMillis())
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
                                currentProject = currentProject.copy(autoReframeMode = preset, aspectRatio = ratio, updatedAt = System.currentTimeMillis())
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
            ModalBottomSheet(
                onDismissRequest = { showStabilizerSheet = false },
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
                        onClick = { showStabilizerSheet = false },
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
            ModalBottomSheet(
                onDismissRequest = { showAiAvatarSheet = false },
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

                    if (isGeneratingAvatar) {
                        CircularProgressIndicator(color = NeonCyan)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Sedang Merender Avatar AI...", color = Color.Gray, fontSize = 12.sp)
                    } else {
                        Button(
                            onClick = {
                                isGeneratingAvatar = true
                                overlayText = "🎙️ [Avatar AI Aktif] ${currentProject.aiAvatarContent}"
                                isGeneratingAvatar = false
                                showAiAvatarSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Hasilkan Video Avatar AI", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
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
                            onCheckedChange = { currentProject = currentProject.copy(autoBeatEnabled = it) },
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
                                currentProject = currentProject.copy(beatPreset = preset, autoBeatEnabled = true, updatedAt = System.currentTimeMillis())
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

        // 13. Filter Sheet
        if (showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = { showFilterSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Pro Cinematic Filters", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    val filters = listOf("Cinematic", "Cyberpunk", "Vintage Vibe", "Teal & Orange", "Noir B&W", "Vibrant HDR", "Anamorphic Blue", "Hollywood Blockbuster")
                    filters.forEach { filterName ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(activeFilter = filterName, updatedAt = System.currentTimeMillis())
                                showFilterSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.activeFilter == filterName) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(filterName, color = if (currentProject.activeFilter == filterName) Color.Black else Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 14. Color Grading Sheet
        if (showColorGradeSheet) {
            ModalBottomSheet(
                onDismissRequest = { showColorGradeSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Professional Color Grading", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Brightness: ${(currentProject.brightness * 100).toInt()}%", color = Color.Gray, fontSize = 13.sp)
                    Slider(
                        value = currentProject.brightness,
                        onValueChange = { currentProject = currentProject.copy(brightness = it) },
                        valueRange = 0.5f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Text("Contrast: ${(currentProject.contrast * 100).toInt()}%", color = Color.Gray, fontSize = 13.sp)
                    Slider(
                        value = currentProject.contrast,
                        onValueChange = { currentProject = currentProject.copy(contrast = it) },
                        valueRange = 0.5f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple)
                    )

                    Text("Saturation: ${(currentProject.saturation * 100).toInt()}%", color = Color.Gray, fontSize = 13.sp)
                    Slider(
                        value = currentProject.saturation,
                        onValueChange = { currentProject = currentProject.copy(saturation = it) },
                        valueRange = 0.0f..2.0f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showColorGradeSheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                    ) {
                        Text("Terapkan Color Grade", color = Color.Black)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 15. Chroma Key Sheet
        if (showChromaKeySheet) {
            ModalBottomSheet(
                onDismissRequest = { showChromaKeySheet = false },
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
                        onClick = { showChromaKeySheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                    ) {
                        Text("Terapkan Chroma Key", color = Color.Black)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 16. Motion & Zoom Sheet
        if (showMotionSheet) {
            ModalBottomSheet(
                onDismissRequest = { showMotionSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Keyframe Motion & Zoom", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Zoom Scale: ${String.format("%.2fx", currentProject.zoomScale)}", color = Color.Gray, fontSize = 13.sp)
                    Slider(
                        value = currentProject.zoomScale,
                        onValueChange = { currentProject = currentProject.copy(zoomScale = it) },
                        valueRange = 1.0f..3.0f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                    )

                    Text("Rotation Angle: ${currentProject.rotationAngle.toInt()}°", color = Color.Gray, fontSize = 13.sp)
                    Slider(
                        value = currentProject.rotationAngle,
                        onValueChange = { currentProject = currentProject.copy(rotationAngle = it) },
                        valueRange = -180f..180f,
                        colors = SliderDefaults.colors(thumbColor = NeonPurple, activeTrackColor = NeonPurple)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showMotionSheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                    ) {
                        Text("Terapkan Gerakan", color = Color.Black)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 17. Transition FX Sheet
        if (showTransitionSheet) {
            ModalBottomSheet(
                onDismissRequest = { showTransitionSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Transition Effects Studio", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    val transitions = listOf("Cross Dissolve", "Glitch Cinematic", "Light Leak Fade", "Zoom Blur Warp", "Wipe Cinematic")
                    transitions.forEach { trans ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(transitionEffect = trans, updatedAt = System.currentTimeMillis())
                                showTransitionSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.transitionEffect == trans) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(trans, color = if (currentProject.transitionEffect == trans) Color.Black else Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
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
                                currentProject = currentProject.copy(voiceEffect = voice, updatedAt = System.currentTimeMillis())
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

        // 19. Audio Equalizer Sheet
        if (showAudioSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAudioSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Pro Audio Equalizer & Noise Reduction", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    val eqs = listOf("Cinematic EQ", "Bass Boost Pro", "Vocal Clarity", "Concert Hall", "Studio Master")
                    eqs.forEach { eq ->
                        Button(
                            onClick = {
                                currentProject = currentProject.copy(audioEqualizer = eq, updatedAt = System.currentTimeMillis())
                                showAudioSheet = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentProject.audioEqualizer == eq) NeonCyan else CinematicCard
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Text(eq, color = if (currentProject.audioEqualizer == eq) Color.Black else Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // 20. Text Overlay Sheet
        if (showTextSheet) {
            ModalBottomSheet(
                onDismissRequest = { showTextSheet = false },
                containerColor = CinematicSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Edit Title Overlay", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = overlayText,
                        onValueChange = { overlayText = it },
                        label = { Text("Overlay Text") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showTextSheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                    ) {
                        Text("Terapkan Overlay", color = Color.Black)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun ToolbarButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Surface(
            color = CinematicSurface,
            shape = CircleShape,
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.LightGray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
