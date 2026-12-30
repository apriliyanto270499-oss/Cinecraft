package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.VideoProjectEntity
import com.example.editor.AutoCaptionUiState
import com.example.editor.AutoCaptionViewModel
import com.example.editor.CaptionAnimationPreset
import com.example.editor.CaptionLanguageOption
import com.example.editor.TextOverlayItem
import com.example.editor.formatTimecode
import com.example.editor.toTextOverlays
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
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun AutoCaptionSheetContent(
    project: VideoProjectEntity,
    totalTimelineMs: Long,
    captionViewModel: AutoCaptionViewModel,
    fallbackVideoUri: String? = null,
    onApplyCaptions: (
        overlays: List<TextOverlayItem>,
        replaceExisting: Boolean,
        languageStorage: String,
        styleStorage: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val uiState by captionViewModel.uiState.collectAsStateWithLifecycle()

    var selectedLanguage by remember(project.id) {
        mutableStateOf(CaptionLanguageOption.fromStorage(project.captionLanguage))
    }
    var selectedStyle by remember(project.id) {
        mutableStateOf(CaptionAnimationPreset.fromStorage(project.captionAnimationStyle))
    }
    var replaceExisting by remember(project.id) { mutableStateOf(true) }
    var positionPreset by remember(project.id) { mutableStateOf("Bawah") } // Bawah, Tengah, Atas

    val resolvedVideoUri = project.videoUri?.takeIf { it.isNotBlank() } ?: fallbackVideoUri?.takeIf { it.isNotBlank() }
    val hasVideoUri = !resolvedVideoUri.isNullOrBlank()
    val hasCustomAudioUri = !project.audioTrackUri.isNullOrBlank()
    var useCustomAudio by remember(project.id, hasVideoUri, hasCustomAudioUri) {
        mutableStateOf(!hasVideoUri && hasCustomAudioUri)
    }

    val activeSourceUri = if (useCustomAudio && hasCustomAudioUri) project.audioTrackUri else resolvedVideoUri
    val activeSourceLabel = if (useCustomAudio && hasCustomAudioUri) {
        project.audioTrackName
    } else {
        project.videoFileName ?: "Video Utama"
    }

    val previewTransition = rememberInfiniteTransition(label = "caption_preview")
    val previewProgress by previewTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "caption_progress"
    )

    val isBusy = uiState is AutoCaptionUiState.ExtractingAudio || uiState is AutoCaptionUiState.Transcribing

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeonCyan.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Subtitles,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Auto Caption AI",
                        style = MaterialTheme.typography.titleLarge,
                        color = CinematicTextPrimary
                    )
                    Text(
                        text = "Transkripsi ucapan langsung ke overlay animasi",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinematicTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onDismiss,
                enabled = !isBusy,
                modifier = Modifier.testTag("close_caption_sheet_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Tutup",
                    tint = CinematicTextSecondary
                )
            }
        }

        // Animated Live Preview Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF101724), Color(0xFF1B142C), Color(0xFF0E1B22))
                    )
                )
                .border(1.dp, CinematicBorder, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "PREVIEW",
                style = MonoTimecodeStyle.copy(fontSize = 9.sp),
                color = CinematicTextSecondary.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            )
            StylizedAnimatedCaptionContent(
                text = "Halo semuanya selamat datang di video ini",
                styleKey = selectedStyle.overlayStyleKey,
                progress = previewProgress,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Audio Source Selection
        Surface(
            color = CinematicCard,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                1.dp,
                if (activeSourceUri.isNullOrBlank()) WarningAmber.copy(alpha = 0.6f) else CinematicBorder
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Sumber Audio Transkripsi",
                    style = MaterialTheme.typography.labelMedium,
                    color = CinematicTextSecondary
                )
                if (!hasVideoUri && !hasCustomAudioUri) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Tambahkan video atau file audio terlebih dahulu di editor agar AI dapat mentranskripsikan suara.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningAmber
                        )
                    }
                } else {
                    if (hasVideoUri && hasCustomAudioUri) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !useCustomAudio,
                                onClick = { useCustomAudio = false },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text("Audio Video") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = Color.Black,
                                    selectedLeadingIconColor = Color.Black
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = useCustomAudio,
                                onClick = { useCustomAudio = true },
                                leadingIcon = {
                                    Icon(Icons.Outlined.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text("Track Audio") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = Color.Black,
                                    selectedLeadingIconColor = Color.Black
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (useCustomAudio) Icons.Outlined.AudioFile else Icons.Outlined.Videocam,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = activeSourceLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = CinematicTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatTimecode(totalTimelineMs).substringBefore("."),
                            style = MonoTimecodeStyle.copy(fontSize = 11.sp),
                            color = NeonCyan
                        )
                    }
                }
            }
        }

        // Language selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Bahasa Ucapan",
                style = MaterialTheme.typography.labelLarge,
                color = CinematicTextPrimary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CaptionLanguageOption.entries.forEach { option ->
                    val isSelected = option == selectedLanguage
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedLanguage = option },
                        enabled = !isBusy,
                        label = {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CinematicCard,
                            labelColor = CinematicTextSecondary,
                            selectedContainerColor = NeonCyan,
                            selectedLabelColor = Color.Black
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = !isBusy,
                            selected = isSelected,
                            borderColor = CinematicBorder,
                            selectedBorderColor = NeonCyan
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("caption_lang_${option.name.lowercase()}")
                    )
                }
            }
        }

        // Animated Style selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Gaya Animasi Teks",
                style = MaterialTheme.typography.labelLarge,
                color = CinematicTextPrimary
            )
            CaptionAnimationPreset.entries.forEach { preset ->
                val isSelected = preset == selectedStyle
                Surface(
                    color = if (isSelected) NeonPurple.copy(alpha = 0.22f) else CinematicCard,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) NeonCyan else CinematicBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !isBusy) { selectedStyle = preset }
                        .testTag("caption_style_${preset.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) NeonCyan else CinematicTextPrimary
                            )
                            Text(
                                text = preset.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = CinematicTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = "Dipilih",
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Position & Replace options
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("Atas", "Tengah", "Bawah").forEach { pos ->
                val selected = pos == positionPreset
                FilterChip(
                    selected = selected,
                    onClick = { positionPreset = pos },
                    enabled = !isBusy,
                    label = { Text(pos, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CinematicCard,
                        labelColor = CinematicTextSecondary,
                        selectedContainerColor = NeonPurple,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Ganti caption/teks lama di timeline",
                style = MaterialTheme.typography.bodySmall,
                color = CinematicTextSecondary
            )
            Switch(
                checked = replaceExisting,
                onCheckedChange = { replaceExisting = it },
                enabled = !isBusy,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Black,
                    checkedTrackColor = NeonCyan
                )
            )
        }

        // Dynamic Transcription State Area
        when (val state = uiState) {
            is AutoCaptionUiState.Idle -> {
                Button(
                    onClick = {
                        val uri = activeSourceUri ?: return@Button
                        captionViewModel.transcribeMediaTrack(
                            context = context,
                            mediaUriString = uri,
                            isStandaloneAudio = useCustomAudio && hasCustomAudioUri,
                            languageOption = selectedLanguage,
                            timelineDurationMs = totalTimelineMs
                        )
                    },
                    enabled = !activeSourceUri.isNullOrBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("start_auto_caption_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Transkripsi Ucapan dengan AI",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            is AutoCaptionUiState.ExtractingAudio,
            is AutoCaptionUiState.Transcribing -> {
                val statusLabel = when (state) {
                    is AutoCaptionUiState.ExtractingAudio -> "Mengekstrak track audio dari video..."
                    is AutoCaptionUiState.Transcribing -> state.detail
                }
                Surface(
                    color = NeonCyan.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = NeonCyan,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = CinematicTextPrimary
                            )
                            Text(
                                text = "Mohon tunggu sebentar...",
                                style = MaterialTheme.typography.bodySmall,
                                color = CinematicTextSecondary
                            )
                        }
                    }
                }
            }

            is AutoCaptionUiState.Error -> {
                Surface(
                    color = AccentRed.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = AccentRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = CinematicTextPrimary
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val uri = activeSourceUri ?: return@OutlinedButton
                                captionViewModel.transcribeMediaTrack(
                                    context = context,
                                    mediaUriString = uri,
                                    isStandaloneAudio = useCustomAudio && hasCustomAudioUri,
                                    languageOption = selectedLanguage,
                                    timelineDurationMs = totalTimelineMs
                                )
                            },
                            enabled = !activeSourceUri.isNullOrBlank(),
                            border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = AccentRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Coba Lagi", color = AccentRed)
                        }
                    }
                }
            }

            is AutoCaptionUiState.Review -> {
                Surface(
                    color = CinematicDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f)),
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
                            Text(
                                text = "Hasil Transkripsi (${state.segments.size} segmen)",
                                style = MaterialTheme.typography.titleSmall,
                                color = SuccessGreen
                            )
                            TextButton(onClick = { captionViewModel.reset() }) {
                                Text("Ulangi", color = CinematicTextSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        state.notice?.let { note ->
                            Text(
                                text = note,
                                style = MaterialTheme.typography.labelSmall,
                                color = CinematicTextSecondary
                            )
                        }
                        state.segments.forEach { seg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CinematicSurface)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = formatTimecode(seg.startMs).substringBefore("."),
                                    style = MonoTimecodeStyle.copy(fontSize = 10.sp),
                                    color = NeonCyan
                                )
                                OutlinedTextField(
                                    value = seg.text,
                                    onValueChange = { captionViewModel.updateSegmentText(seg.id, it) },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodySmall.copy(color = CinematicTextPrimary),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = NeonCyan,
                                        unfocusedBorderColor = CinematicBorder
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { captionViewModel.removeSegment(seg.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "Hapus segmen",
                                        tint = CinematicTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val posY = when (positionPreset) {
                            "Atas" -> -0.28f
                            "Tengah" -> 0.0f
                            else -> 0.28f
                        }
                        val overlays = state.segments.toTextOverlays(
                            stylePreset = selectedStyle,
                            totalTimelineMs = totalTimelineMs,
                            posYFraction = posY
                        )
                        if (overlays.isNotEmpty()) {
                            onApplyCaptions(
                                overlays,
                                replaceExisting,
                                selectedLanguage.storageName,
                                selectedStyle.storageName
                            )
                            captionViewModel.reset()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("apply_auto_captions_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Terapkan ${state.segments.size} Caption ke Timeline",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
