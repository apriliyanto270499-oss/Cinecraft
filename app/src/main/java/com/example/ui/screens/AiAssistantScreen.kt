package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CinematicCard
import com.example.ui.theme.CinematicDark
import com.example.ui.theme.CinematicSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.viewmodel.AiAssistantViewModel
import com.example.ui.viewmodel.AiUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    viewModel: AiAssistantViewModel,
    onBack: () -> Unit
) {
    var promptInput by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI",
                            tint = NeonCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Asisten AI Studio",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("ai_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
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
                .navigationBarsPadding()
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Prompt Cepat", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    SuggestionChip(
                        onClick = {
                            val p = "Buatkan naskah vlog sinematik 4 adegan tentang menjelajahi kota malam bergaya cyberpunk."
                            promptInput = p
                            viewModel.generateAiContent(p)
                        },
                        label = { Text("Naskah Vlog Cyberpunk") },
                        colors = SuggestionChipDefaults.suggestionChipColors(containerColor = CinematicCard, labelColor = NeonCyan),
                        modifier = Modifier.testTag("prompt_chip_vlog")
                    )
                }
                item {
                    SuggestionChip(
                        onClick = {
                            val p = "Buatkan caption media sosial viral dan 10 hashtag terbaik untuk reel perjalanan sinematik."
                            promptInput = p
                            viewModel.generateAiContent(p)
                        },
                        label = { Text("Caption Viral") },
                        colors = SuggestionChipDefaults.suggestionChipColors(containerColor = CinematicCard, labelColor = NeonPurple),
                        modifier = Modifier.testTag("prompt_chip_captions")
                    )
                }
                item {
                    SuggestionChip(
                        onClick = {
                            val p = "Berikan tips color grading sinematik teal and orange untuk video malam hari."
                            promptInput = p
                            viewModel.generateAiContent(p)
                        },
                        label = { Text("Tips Color Grading") },
                        colors = SuggestionChipDefaults.suggestionChipColors(containerColor = CinematicCard, labelColor = NeonCyan),
                        modifier = Modifier.testTag("prompt_chip_color")
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("ai_response_card"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CinematicCard)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(scrollState)
                ) {
                    when (val state = uiState) {
                        is AiUiState.Idle -> {
                            Text(
                                "Ide naskah, caption, dan saran editing video akan muncul di sini.",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                        is AiUiState.Loading -> {
                            CircularProgressIndicator(
                                color = NeonCyan,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        is AiUiState.Streaming -> {
                            Text(
                                text = state.text + " ▌",
                                color = Color.White,
                                fontSize = 15.sp
                            )
                        }
                        is AiUiState.Success -> {
                            Text(
                                text = state.text,
                                color = Color.White,
                                fontSize = 15.sp
                            )
                        }
                        is AiUiState.Error -> {
                            Text(
                                text = "Error: ${state.message}",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = promptInput,
                    onValueChange = { promptInput = it },
                    placeholder = { Text("Tanya ide naskah, caption, atau tips editing...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )
                Button(
                    onClick = {
                        if (promptInput.isNotBlank()) {
                            viewModel.generateAiContent(promptInput.trim())
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    modifier = Modifier
                        .height(56.dp)
                        .testTag("ai_send_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Kirim",
                        tint = Color.Black
                    )
                }
            }
        }
    }
}
