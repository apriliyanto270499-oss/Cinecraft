package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VideoProjectEntity
import com.example.editor.VoiceoverCue
import com.example.editor.VoiceoverTone
import com.example.editor.VoiceoverUiState
import com.example.editor.VoiceoverViewModel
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

@Composable
fun VoiceoverStudioSheetContent(
    project: VideoProjectEntity,
    totalTimelineMs: Long,
    clipCount: Int,
    voiceoverViewModel: VoiceoverViewModel,
    onApplyVoiceover: (List<VoiceoverCue>, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val uiState by voiceoverViewModel.uiState.collectAsState()
    val isTtsPlaying by voiceoverViewModel.isTtsPlaying.collectAsState()

    var selectedTone by remember { mutableStateOf(VoiceoverTone.CINEMATIC_POETIC) }
    var topicDescription by remember { mutableStateOf("") }
    var ttsSpeed by remember { mutableFloatStateOf(1.0f) }
    var ttsPitch by remember { mutableFloatStateOf(1.0f) }

    LaunchedEffect(Unit) {
        voiceoverViewModel.initializeTts(context)
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceoverViewModel.stopTts()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = NeonPurple.copy(alpha = 0.2f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, NeonPurple)
                ) {
                    Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.RecordVoiceOver,
                            contentDescription = "AI Voiceover",
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "AI Naskah & Voiceover",
                        style = MaterialTheme.typography.titleMedium,
                        color = CinematicTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Generator narasi suara sinkron durasi video",
                        style = MaterialTheme.typography.bodySmall,
                        color = CinematicTextSecondary
                    )
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("voiceover_close_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Tutup",
                    tint = CinematicTextSecondary
                )
            }
        }

        // Project Info Badge
        Surface(
            color = CinematicCard,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(0.75.dp, CinematicBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = CinematicTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Durasi: ${formatTimecode(totalTimelineMs)} · $clipCount Klip",
                    style = MonoTimecodeStyle.copy(fontSize = 11.sp),
                    color = NeonCyan
                )
            }
        }

        // Tone Selector
        Text(
            text = "1. Pilih Gaya & Karakter Suara:",
            style = MaterialTheme.typography.labelMedium,
            color = CinematicTextPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VoiceoverTone.entries.forEach { tone ->
                val isSelected = tone == selectedTone
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTone = tone },
                    label = {
                        Text(
                            text = tone.title,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan,
                        selectedLabelColor = Color.Black,
                        labelColor = CinematicTextPrimary
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        // Context / Topic Input
        OutlinedTextField(
            value = topicDescription,
            onValueChange = { topicDescription = it },
            label = { Text("Topik / Konteks Tambahan (Opsional)") },
            placeholder = { Text("Misal: Video sinematik keindahan alam pegunungan saat fajar...") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = CinematicBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedLabelColor = NeonCyan,
                unfocusedLabelColor = CinematicTextSecondary
            ),
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
        )

        // Action Trigger Button
        if (uiState !is VoiceoverUiState.Generating) {
            Button(
                onClick = {
                    voiceoverViewModel.generateVoiceover(
                        projectTitle = project.title,
                        totalTimelineMs = totalTimelineMs,
                        clipCount = clipCount,
                        tone = selectedTone,
                        userTopicDescription = topicDescription
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("generate_voiceover_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (uiState is VoiceoverUiState.Success) "Buat Ulang Naskah Suara" else "Buat Naskah Voiceover AI",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Generating Progress State
        if (uiState is VoiceoverUiState.Generating) {
            val genState = uiState as VoiceoverUiState.Generating
            Surface(
                color = CinematicCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(32.dp))
                    Text(
                        text = genState.progressMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinematicTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(
                        onClick = { voiceoverViewModel.reset() },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Batal", color = CinematicTextSecondary)
                    }
                }
            }
        }

        // Error State
        if (uiState is VoiceoverUiState.Error) {
            val errState = uiState as VoiceoverUiState.Error
            Surface(
                color = AccentRed.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = "Error",
                            tint = AccentRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gagal Membuat Naskah",
                            style = MaterialTheme.typography.labelLarge,
                            color = AccentRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = errState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = CinematicTextPrimary
                    )
                }
            }
        }

        // Success State
        if (uiState is VoiceoverUiState.Success) {
            val success = uiState as VoiceoverUiState.Success
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Full Script Card
                Surface(
                    color = CinematicCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Naskah Narasi Lengkap (${success.tone.title})",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(success.fullScript))
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Salin naskah",
                                    tint = CinematicTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = success.fullScript,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinematicTextPrimary
                        )
                    }
                }

                // Audio Playback / TTS Preview Controls
                Surface(
                    color = CinematicSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.8.dp, CinematicBorder),
                    modifier = Modifier.fillMaxWidth()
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.GraphicEq,
                                    contentDescription = null,
                                    tint = NeonPurple,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Pratinjau Suara Narator",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CinematicTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = {
                                    if (isTtsPlaying) {
                                        voiceoverViewModel.stopTts()
                                    } else {
                                        voiceoverViewModel.playTts(
                                            text = success.fullScript,
                                            speedRate = ttsSpeed,
                                            pitch = ttsPitch
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isTtsPlaying) AccentRed else NeonPurple
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("voiceover_tts_play_btn")
                            ) {
                                Icon(
                                    imageVector = if (isTtsPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isTtsPlaying) "Hentikan Suara" else "Dengarkan Suara",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Speed and Pitch Tuning Sliders
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Kecepatan: ${String.format("%.1fx", ttsSpeed)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinematicTextSecondary
                                )
                                Slider(
                                    value = ttsSpeed,
                                    onValueChange = { ttsSpeed = it },
                                    valueRange = 0.75f..1.35f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = NeonCyan,
                                        activeTrackColor = NeonCyan
                                    )
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Nada Suara: ${String.format("%.1fx", ttsPitch)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CinematicTextSecondary
                                )
                                Slider(
                                    value = ttsPitch,
                                    onValueChange = { ttsPitch = it },
                                    valueRange = 0.8f..1.25f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = NeonPurple,
                                        activeTrackColor = NeonPurple
                                    )
                                )
                            }
                        }
                    }
                }

                // Cues List
                Text(
                    text = "Daftar Segmen Waktu (${success.cues.size} Cue):",
                    style = MaterialTheme.typography.labelMedium,
                    color = CinematicTextSecondary,
                    fontWeight = FontWeight.SemiBold
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    success.cues.forEachIndexed { idx, cue ->
                        Surface(
                            color = CinematicCard,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.5.dp, CinematicBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cue.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CinematicTextPrimary
                                    )
                                    Text(
                                        text = "Intonasi: ${cue.emotion}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CinematicTextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = NeonCyan.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "${formatTimecode(cue.startMs)} - ${formatTimecode(cue.endMs)}",
                                        style = MonoTimecodeStyle.copy(fontSize = 10.sp),
                                        color = NeonCyan,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Apply to Timeline Button
                Button(
                    onClick = {
                        onApplyVoiceover(success.cues, success.tone.recommendedStyle)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("apply_voiceover_to_timeline_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RecordVoiceOver,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Terapkan ke Timeline sebagai Subtitle & Cue",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
    }
}
