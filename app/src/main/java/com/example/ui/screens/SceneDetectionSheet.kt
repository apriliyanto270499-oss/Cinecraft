package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.editor.DetectedSceneCut
import com.example.editor.SceneDetectionUiState
import com.example.editor.SceneDetectionViewModel
import com.example.editor.SceneSensitivity
import com.example.editor.TimelineClip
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
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun SceneDetectionSheetContent(
    targetClip: TimelineClip?,
    clipStartOnTimelineMs: Long,
    sceneViewModel: SceneDetectionViewModel,
    onApplySplits: (clipId: String, cutPoints: List<Pair<Long, String?>>) -> Unit,
    onJumpToTimelineMs: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val uiState by sceneViewModel.uiState.collectAsStateWithLifecycle()
    var sensitivity by remember { mutableStateOf(SceneSensitivity.MEDIUM) }

    val isBusy = uiState is SceneDetectionUiState.ScanningFrames ||
        uiState is SceneDetectionUiState.AnalyzingWithAi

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
                        imageVector = Icons.Outlined.MovieFilter,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "AI Deteksi Adegan & Auto-Split",
                        style = MaterialTheme.typography.titleLarge,
                        color = CinematicTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Temukan perpindahan shot & potong klip otomatis",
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
                modifier = Modifier.testTag("close_scene_detect_sheet_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Tutup",
                    tint = CinematicTextSecondary
                )
            }
        }

        // Target clip summary card
        if (targetClip == null || targetClip.sourceUri.isBlank()) {
            Surface(
                color = WarningAmber.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = WarningAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Impor video terlebih dahulu agar AI dapat memindai perubahan adegan pada klip.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarningAmber
                    )
                }
            }
            return@Column
        }

        Surface(
            color = CinematicCard,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CinematicBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Klip Target",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinematicTextSecondary
                    )
                    Text(
                        text = targetClip.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = CinematicTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = NeonCyan.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Text(
                        text = "${formatTimecode(targetClip.sourceStartMs).substringBefore(".")}–${formatTimecode(targetClip.sourceEndMs).substringBefore(".")}",
                        style = MonoTimecodeStyle.copy(fontSize = 11.sp),
                        color = NeonCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Sensitivity selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Sensitivitas Deteksi",
                style = MaterialTheme.typography.labelLarge,
                color = CinematicTextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SceneSensitivity.entries.forEach { level ->
                    val selected = level == sensitivity
                    FilterChip(
                        selected = selected,
                        onClick = { sensitivity = level },
                        enabled = !isBusy,
                        label = {
                            Text(
                                text = level.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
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
                            selected = selected,
                            borderColor = CinematicBorder,
                            selectedBorderColor = NeonCyan
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("scene_sensitivity_${level.name.lowercase()}")
                    )
                }
            }
            Text(
                text = sensitivity.hint,
                style = MaterialTheme.typography.bodySmall,
                color = CinematicTextSecondary
            )
        }

        // State Body
        when (val state = uiState) {
            is SceneDetectionUiState.Idle -> {
                Button(
                    onClick = {
                        sceneViewModel.analyzeClipScenes(
                            context = context,
                            clip = targetClip,
                            clipStartOnTimelineMs = clipStartOnTimelineMs,
                            sensitivity = sensitivity
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("start_scene_detect_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pindai Batas Adegan AI",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            is SceneDetectionUiState.ScanningFrames -> {
                Surface(
                    color = NeonCyan.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.titleSmall,
                                color = CinematicTextPrimary
                            )
                            Text(
                                text = "${(state.progress * 100).toInt()}%",
                                style = MonoTimecodeStyle,
                                color = NeonCyan
                            )
                        }
                        LinearProgressIndicator(
                            progress = { state.progress.coerceIn(0f, 1f) },
                            color = NeonCyan,
                            trackColor = CinematicBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            is SceneDetectionUiState.AnalyzingWithAi -> {
                Surface(
                    color = NeonPurple.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.55f)),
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
                                text = "Memverifikasi ${state.candidateCount} kandidat cut dengan AI...",
                                style = MaterialTheme.typography.titleSmall,
                                color = CinematicTextPrimary
                            )
                            Text(
                                text = "Membedakan perpindahan adegan asli vs guncangan kamera",
                                style = MaterialTheme.typography.bodySmall,
                                color = CinematicTextSecondary
                            )
                        }
                    }
                }
            }

            is SceneDetectionUiState.Error -> {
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
                                sceneViewModel.analyzeClipScenes(
                                    context = context,
                                    clip = targetClip,
                                    clipStartOnTimelineMs = clipStartOnTimelineMs,
                                    sensitivity = sensitivity
                                )
                            },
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
                            Text("Pindai Ulang", color = AccentRed)
                        }
                    }
                }
            }

            is SceneDetectionUiState.Results -> {
                val selectedCuts = remember(state.cuts) {
                    state.cuts.filter { it.isSelected }.sortedBy { it.sourceTimeMs }
                }

                // Summary banner
                Surface(
                    color = CinematicDark,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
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
                            Text(
                                text = "${selectedCuts.size}/${state.cuts.size} titik cut dipilih",
                                style = MaterialTheme.typography.titleSmall,
                                color = SuccessGreen
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { sceneViewModel.selectOnlyAiVerified() }) {
                                    Text("Filter AI", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                }
                                TextButton(onClick = { sceneViewModel.selectAllCuts() }) {
                                    Text("Semua", style = MaterialTheme.typography.labelSmall, color = CinematicTextSecondary)
                                }
                            }
                        }
                        state.aiSummary?.let { summary ->
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = CinematicTextSecondary
                            )
                        }
                    }
                }

                // Candidate cut rows with real Before -> After frames
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.cuts.forEach { cut ->
                        val cutTimelineMs = state.targetClipStartOnTimelineMs +
                            (((cut.sourceTimeMs - state.targetClipSourceStartMs).coerceAtLeast(0L)) /
                                state.targetClipSpeed.coerceIn(0.25f, 4.0f)).toLong()
                        SceneCutCandidateRow(
                            cut = cut,
                            onToggle = { sceneViewModel.toggleCutSelection(cut.id) },
                            onPreview = { onJumpToTimelineMs(cutTimelineMs) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { sceneViewModel.reset() },
                        border = BorderStroke(1.dp, CinematicBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(0.38f)
                            .height(50.dp)
                    ) {
                        Text("Ulangi", color = CinematicTextSecondary)
                    }

                    Button(
                        onClick = {
                            if (selectedCuts.isNotEmpty()) {
                                val cutPoints = selectedCuts.map { it.sourceTimeMs to it.label }
                                onApplySplits(state.targetClipId, cutPoints)
                                sceneViewModel.reset()
                            }
                        },
                        enabled = selectedCuts.isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier
                            .weight(0.62f)
                            .height(50.dp)
                            .testTag("apply_scene_splits_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCut,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedCuts.isEmpty()) "Pilih Titik Cut"
                            else "Split Jadi ${selectedCuts.size + 1} Klip",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SceneCutCandidateRow(
    cut: DetectedSceneCut,
    onToggle: () -> Unit,
    onPreview: () -> Unit
) {
    val isMotionOnly = cut.cutType.contains("Motion", ignoreCase = true)
    val badgeColor = when {
        isMotionOnly -> WarningAmber
        cut.cutType.contains("Hard", ignoreCase = true) -> NeonCyan
        cut.cutType.contains("Angle", ignoreCase = true) -> NeonPurple
        else -> SuccessGreen
    }

    Surface(
        color = if (cut.isSelected) CinematicCard else CinematicDark,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (cut.isSelected) 1.dp else 0.5.dp,
            color = if (cut.isSelected) NeonCyan.copy(alpha = 0.65f) else CinematicBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .testTag("scene_cut_item_${cut.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Side-by-side real Before | After frames with cut line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    cut.beforeFrame?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Sebelum cut",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(
                        text = "SEBELUM",
                        style = MonoTimecodeStyle.copy(fontSize = 8.sp),
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .background(if (cut.isSelected) NeonCyan else CinematicBorder)
                )
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    cut.afterFrame?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Sesudah cut",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(
                        text = "SESUDAH",
                        style = MonoTimecodeStyle.copy(fontSize = 8.sp),
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = cut.isSelected,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = NeonCyan,
                        checkmarkColor = Color.Black,
                        uncheckedColor = CinematicTextSecondary
                    )
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = formatTimecode(cut.sourceTimeMs),
                            style = MonoTimecodeStyle.copy(fontSize = 11.sp),
                            color = NeonCyan
                        )
                        Surface(
                            color = badgeColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = cut.cutType,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = "${cut.label} · ${cut.confidence}% yakin",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinematicTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onPreview,
                    modifier = Modifier.testTag("scene_preview_${cut.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = "Lihat posisi cut",
                        tint = NeonCyan
                    )
                }
            }
        }
    }
}
