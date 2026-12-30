package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import com.example.ui.theme.AccentRed
import com.example.ui.theme.CinematicBorder
import com.example.ui.theme.CinematicCard
import com.example.ui.theme.CinematicDark
import com.example.ui.theme.CinematicSurface
import com.example.ui.theme.CinematicTextPrimary
import com.example.ui.theme.CinematicTextSecondary
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.util.AppWidthSizeClass
import com.example.ui.util.isCompactHeight
import com.example.ui.util.rememberStudioWindowSizeClass
import com.example.ui.util.toWidthSizeClass
import com.example.ui.viewmodel.AiAssistantViewModel
import com.example.ui.viewmodel.AiUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    viewModel: AiAssistantViewModel,
    onBack: () -> Unit,
    windowSizeClass: WindowSizeClass = rememberStudioWindowSizeClass()
) {
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val widthClass = windowSizeClass.toWidthSizeClass()
    val isCompactHeight = windowSizeClass.isCompactHeight
    val useTwoPane = widthClass == AppWidthSizeClass.EXPANDED || isCompactHeight

    var promptInput by remember { mutableStateOf("") }
    var lastSubmittedPrompt by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf<String?>(null) }
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    val submitQuickPrompt: (String) -> Unit = { p ->
        promptInput = p
        lastSubmittedPrompt = p
        inputError = null
        viewModel.generateAiContent(p)
    }

    val submitCustomPrompt: () -> Unit = {
        val trimmed = promptInput.trim()
        if (trimmed.isEmpty()) {
            inputError = "Tulis pertanyaan terlebih dahulu sebelum mengirim."
        } else {
            inputError = null
            lastSubmittedPrompt = trimmed
            viewModel.generateAiContent(trimmed)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI",
                            tint = NeonCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Asisten AI Studio",
                                style = MaterialTheme.typography.titleLarge,
                                color = CinematicTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Naskah, caption & arahan sinematik",
                                style = MaterialTheme.typography.labelSmall,
                                color = CinematicTextSecondary
                            )
                        }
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
                .imePadding()
                .padding(horizontal = if (widthClass == AppWidthSizeClass.COMPACT) 16.dp else 24.dp, vertical = if (isCompactHeight) 10.dp else 14.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            if (useTwoPane) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Prompt Cepat",
                            style = MaterialTheme.typography.titleSmall,
                            color = CinematicTextPrimary
                        )
                        QuickPromptChip(
                            label = "Naskah Vlog Cyberpunk",
                            accentColor = NeonCyan,
                            testTag = "prompt_chip_vlog",
                            fillWidth = true,
                            onClick = {
                                submitQuickPrompt("Buatkan naskah vlog sinematik 4 adegan tentang menjelajahi kota malam bergaya cyberpunk.")
                            }
                        )
                        QuickPromptChip(
                            label = "Caption Viral",
                            accentColor = NeonPurple,
                            testTag = "prompt_chip_captions",
                            fillWidth = true,
                            onClick = {
                                submitQuickPrompt("Buatkan caption media sosial viral dan 10 hashtag terbaik untuk reel perjalanan sinematik.")
                            }
                        )
                        QuickPromptChip(
                            label = "Tips Color Grading",
                            accentColor = NeonCyan,
                            testTag = "prompt_chip_color",
                            fillWidth = true,
                            onClick = {
                                submitQuickPrompt("Berikan tips color grading sinematik teal and orange untuk video malam hari.")
                            }
                        )
                        Spacer(modifier = Modifier.weight(1f, fill = false))
                        AiPromptComposer(
                            promptInput = promptInput,
                            onPromptChange = {
                                promptInput = it
                                if (it.isNotBlank()) inputError = null
                            },
                            inputError = inputError,
                            isLoading = uiState is AiUiState.Loading,
                            onSend = submitCustomPrompt
                        )
                    }

                    AiResponsePanel(
                        uiState = uiState,
                        scrollState = scrollState,
                        lastSubmittedPrompt = lastSubmittedPrompt,
                        onRetry = { viewModel.generateAiContent(lastSubmittedPrompt) },
                        onCopy = { text ->
                            clipboardManager.setText(AnnotatedString(text))
                            scope.launch {
                                snackbarHostState.showSnackbar("Teks berhasil disalin")
                            }
                        },
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Prompt Cepat",
                            style = MaterialTheme.typography.titleSmall,
                            color = CinematicTextPrimary
                        )
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                QuickPromptChip(
                                    label = "Naskah Vlog Cyberpunk",
                                    accentColor = NeonCyan,
                                    testTag = "prompt_chip_vlog",
                                    onClick = {
                                        submitQuickPrompt("Buatkan naskah vlog sinematik 4 adegan tentang menjelajahi kota malam bergaya cyberpunk.")
                                    }
                                )
                            }
                            item {
                                QuickPromptChip(
                                    label = "Caption Viral",
                                    accentColor = NeonPurple,
                                    testTag = "prompt_chip_captions",
                                    onClick = {
                                        submitQuickPrompt("Buatkan caption media sosial viral dan 10 hashtag terbaik untuk reel perjalanan sinematik.")
                                    }
                                )
                            }
                            item {
                                QuickPromptChip(
                                    label = "Tips Color Grading",
                                    accentColor = NeonCyan,
                                    testTag = "prompt_chip_color",
                                    onClick = {
                                        submitQuickPrompt("Berikan tips color grading sinematik teal and orange untuk video malam hari.")
                                    }
                                )
                            }
                        }
                    }

                    AiResponsePanel(
                        uiState = uiState,
                        scrollState = scrollState,
                        lastSubmittedPrompt = lastSubmittedPrompt,
                        onRetry = { viewModel.generateAiContent(lastSubmittedPrompt) },
                        onCopy = { text ->
                            clipboardManager.setText(AnnotatedString(text))
                            scope.launch {
                                snackbarHostState.showSnackbar("Teks berhasil disalin")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )

                    AiPromptComposer(
                        promptInput = promptInput,
                        onPromptChange = {
                            promptInput = it
                            if (it.isNotBlank()) inputError = null
                        },
                        inputError = inputError,
                        isLoading = uiState is AiUiState.Loading,
                        onSend = submitCustomPrompt
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickPromptChip(
    label: String,
    accentColor: Color,
    testTag: String,
    fillWidth: Boolean = false,
    onClick: () -> Unit
) {
    SuggestionChip(
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        colors = SuggestionChipDefaults.suggestionChipColors(
            containerColor = CinematicCard,
            labelColor = if (accentColor == NeonCyan) NeonCyan else CinematicTextPrimary
        ),
        modifier = Modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .testTag(testTag)
    )
}

@Composable
private fun AiResponsePanel(
    uiState: AiUiState,
    scrollState: androidx.compose.foundation.ScrollState,
    lastSubmittedPrompt: String,
    onRetry: () -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.testTag("ai_response_card"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CinematicBorder),
        colors = CardDefaults.cardColors(containerColor = CinematicCard)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
        ) {
            when (val state = uiState) {
                is AiUiState.Idle -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(NeonCyan.copy(alpha = 0.25f), NeonPurple.copy(alpha = 0.1f))
                                    )
                                )
                                .border(1.dp, NeonCyan.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Siap membantu",
                                tint = NeonCyan,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = "Siap Membantu Produksi Video",
                            style = MaterialTheme.typography.titleMedium,
                            color = CinematicTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Pilih salah satu prompt cepat atau tulis pertanyaan tentang naskah, caption, dan teknik editing.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinematicTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is AiUiState.Loading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = NeonCyan)
                        Text(
                            text = "Menyusun ide kreatif dengan AI...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CinematicTextSecondary
                        )
                    }
                }
                is AiUiState.Streaming -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Menulis jawaban...",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                        Text(
                            text = state.text + " ▌",
                            style = MaterialTheme.typography.bodyLarge,
                            color = CinematicTextPrimary
                        )
                    }
                }
                is AiUiState.Success -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hasil Asisten AI",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyan
                            )
                            TextButton(
                                onClick = { onCopy(state.text) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Salin",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Salin", color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        HorizontalDivider(color = CinematicBorder)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = state.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = CinematicTextPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(scrollState)
                        )
                    }
                }
                is AiUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Error",
                            tint = AccentRed,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Gagal Memuat Respon AI",
                            style = MaterialTheme.typography.titleMedium,
                            color = CinematicTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentRed,
                            textAlign = TextAlign.Center
                        )
                        if (lastSubmittedPrompt.isNotBlank()) {
                            OutlinedButton(
                                onClick = onRetry,
                                border = BorderStroke(1.dp, NeonCyan),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiPromptComposer(
    promptInput: String,
    onPromptChange: (String) -> Unit,
    inputError: String?,
    isLoading: Boolean,
    onSend: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = promptInput,
                onValueChange = onPromptChange,
                placeholder = {
                    Text(
                        "Tulis ide naskah, caption, atau tips editing...",
                        color = CinematicTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                isError = inputError != null,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = CinematicBorder,
                    focusedTextColor = CinematicTextPrimary,
                    unfocusedTextColor = CinematicTextPrimary,
                    errorBorderColor = AccentRed
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_prompt_input")
            )
            Button(
                onClick = onSend,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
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
        if (inputError != null) {
            Text(
                text = inputError,
                style = MaterialTheme.typography.bodySmall,
                color = AccentRed,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}
