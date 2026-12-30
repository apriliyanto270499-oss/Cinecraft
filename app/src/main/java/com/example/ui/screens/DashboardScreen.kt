package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.MovieFilter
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import com.example.data.VideoProjectEntity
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
import com.example.ui.util.AppWidthSizeClass
import com.example.ui.util.rememberStudioWindowSizeClass
import com.example.ui.util.toWidthSizeClass
import com.example.util.ImportedVideoInfo
import com.example.util.VideoImportResult
import com.example.util.importVideoFromUri
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    projects: List<VideoProjectEntity>,
    onOpenProject: (Long) -> Unit,
    onCreateProject: (title: String, aspectRatio: String, videoUri: String?, videoFileName: String?, videoResolution: String?, durationSec: Int) -> Unit,
    onDeleteProject: (VideoProjectEntity) -> Unit,
    onOpenTemplates: () -> Unit = {},
    onOpenAiAssistant: () -> Unit,
    windowSizeClass: WindowSizeClass = rememberStudioWindowSizeClass()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val widthClass = windowSizeClass.toWidthSizeClass()

    var showCreateDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("Proyek Video Baru") }
    var titleError by remember { mutableStateOf<String?>(null) }
    var selectedAspectRatio by remember { mutableStateOf("16:9") }
    var selectedVideoInfo by remember { mutableStateOf<ImportedVideoInfo?>(null) }
    var isImportingVideo by remember { mutableStateOf(false) }
    var importError by remember { mutableStateOf<String?>(null) }
    var projectToDelete by remember { mutableStateOf<VideoProjectEntity?>(null) }
    var inspectedProjectId by remember(projects) { mutableStateOf(projects.firstOrNull()?.id) }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isImportingVideo = true
            importError = null
            scope.launch {
                when (val result = importVideoFromUri(context, uri)) {
                    is VideoImportResult.Success -> {
                        val info = result.info
                        selectedVideoInfo = info
                        if (newTitle == "Proyek Video Baru" || newTitle.isBlank()) {
                            newTitle = info.displayName.substringBeforeLast(".").take(28).ifBlank { "Proyek Video Baru" }
                            titleError = null
                        }
                        selectedAspectRatio = info.detectedAspectRatio
                    }
                    is VideoImportResult.Error -> {
                        importError = result.message
                    }
                }
                isImportingVideo = false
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NeonCyan, NeonPurple))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = "Logo",
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "CineCraft Studio",
                                style = MaterialTheme.typography.titleLarge,
                                color = CinematicTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Editor Video Pro & AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = CinematicTextSecondary
                            )
                        }
                    }
                },
                actions = {
                    FilledTonalIconButton(
                        onClick = onOpenAiAssistant,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = NeonCyan.copy(alpha = 0.14f),
                            contentColor = NeonCyan
                        ),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .testTag("ai_assistant_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Asisten AI"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CinematicSurface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = NeonCyan,
                contentColor = Color.Black,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Proyek Baru"
                    )
                },
                text = {
                    Text(
                        "Proyek Baru",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier.testTag("new_project_fab")
            )
        },
        containerColor = CinematicDark
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (projects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = CinematicSurface,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, CinematicBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(NeonPurple.copy(alpha = 0.35f), NeonCyan.copy(alpha = 0.12f))
                                        )
                                    )
                                    .border(1.dp, NeonPurple.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = "Belum ada proyek",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Text(
                                text = "Belum Ada Proyek Video",
                                style = MaterialTheme.typography.headlineSmall,
                                color = CinematicTextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Mulai proyek baru dan impor video dari galeri, atau buka Asisten AI untuk menyusun ide naskah.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CinematicTextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = { showCreateDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("create_first_project_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Buat Proyek Pertama", color = Color.Black, style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = onOpenTemplates,
                                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("empty_browse_templates_btn")
                            ) {
                                Icon(
                                    Icons.Outlined.MovieFilter,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Mulai dari Template", color = NeonCyan, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                when (widthClass) {
                    AppWidthSizeClass.EXPANDED -> {
                        val inspected = projects.firstOrNull { it.id == inspectedProjectId } ?: projects.first()
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(0.56f)
                                    .fillMaxHeight(),
                                contentPadding = PaddingValues(bottom = 84.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item { TemplatesQuickBanner(onClick = onOpenTemplates) }
                                item { ProjectsSectionHeader(projects.size) }
                                items(projects, key = { it.id }) { project ->
                                    ProjectItemCard(
                                        project = project,
                                        isSelected = project.id == inspected.id,
                                        onInspect = { inspectedProjectId = project.id },
                                        onClick = { onOpenProject(project.id) },
                                        onDelete = { projectToDelete = project }
                                    )
                                }
                            }
                            StudioInspectorSupportingPane(
                                projects = projects,
                                inspectedProject = inspected,
                                onOpenProject = { onOpenProject(inspected.id) },
                                onCreateNew = { showCreateDialog = true },
                                onOpenAiAssistant = onOpenAiAssistant,
                                modifier = Modifier
                                    .weight(0.44f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                    AppWidthSizeClass.MEDIUM -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 96.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item(span = { GridItemSpan(2) }) {
                                TemplatesQuickBanner(onClick = onOpenTemplates)
                            }
                            item(span = { GridItemSpan(2) }) {
                                ProjectsSectionHeader(projects.size)
                            }
                            gridItems(projects, key = { it.id }) { project ->
                                ProjectItemCard(
                                    project = project,
                                    onClick = { onOpenProject(project.id) },
                                    onDelete = { projectToDelete = project }
                                )
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item { TemplatesQuickBanner(onClick = onOpenTemplates) }
                            item { ProjectsSectionHeader(projects.size) }
                            items(projects, key = { it.id }) { project ->
                                ProjectItemCard(
                                    project = project,
                                    onClick = { onOpenProject(project.id) },
                                    onDelete = { projectToDelete = project }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showCreateDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!isImportingVideo) {
                        showCreateDialog = false
                        selectedVideoInfo = null
                        importError = null
                        titleError = null
                        newTitle = "Proyek Video Baru"
                    }
                },
                containerColor = CinematicSurface,
                title = {
                    Text(
                        "Buat Proyek Video Baru",
                        style = MaterialTheme.typography.titleLarge,
                        color = CinematicTextPrimary
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = {
                                newTitle = it
                                if (it.isNotBlank()) titleError = null
                            },
                            label = { Text("Judul Proyek") },
                            isError = titleError != null,
                            supportingText = titleError?.let { msg ->
                                { Text(msg, color = AccentRed) }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = CinematicBorder,
                                focusedLabelColor = NeonCyan,
                                unfocusedLabelColor = CinematicTextSecondary,
                                focusedTextColor = CinematicTextPrimary,
                                unfocusedTextColor = CinematicTextPrimary,
                                errorBorderColor = AccentRed
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("project_title_input")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Sumber Video",
                                style = MaterialTheme.typography.titleSmall,
                                color = CinematicTextPrimary
                            )
                            Surface(
                                color = if (selectedVideoInfo != null) NeonCyan.copy(alpha = 0.12f) else CinematicCard,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        importError != null -> AccentRed
                                        selectedVideoInfo != null -> NeonCyan
                                        else -> CinematicBorder
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isImportingVideo) {
                                        pickVideoLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                        )
                                    }
                                    .testTag("pick_video_create_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isImportingVideo) {
                                        CircularProgressIndicator(
                                            color = NeonCyan,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (selectedVideoInfo != null) Icons.Default.CheckCircle else Icons.Default.VideoLibrary,
                                            contentDescription = "Pilih video",
                                            tint = NeonCyan,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when {
                                                isImportingVideo -> "Memproses video..."
                                                selectedVideoInfo != null -> selectedVideoInfo!!.displayName
                                                else -> "Pilih Video dari Galeri"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = CinematicTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = when {
                                                isImportingVideo -> "Membaca durasi & resolusi..."
                                                selectedVideoInfo != null -> "${selectedVideoInfo!!.durationSec} detik · ${selectedVideoInfo!!.resolution} · Ketuk untuk ganti"
                                                else -> "Opsional — bisa dimasukkan nanti di editor"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CinematicTextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (importError != null) {
                                Surface(
                                    color = AccentRed.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.5.dp, AccentRed.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = "Error",
                                            tint = AccentRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = importError!!,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AccentRed
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Rasio Aspek",
                                style = MaterialTheme.typography.titleSmall,
                                color = CinematicTextPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("16:9", "9:16", "1:1").forEach { ratio ->
                                    FilterChip(
                                        selected = selectedAspectRatio == ratio,
                                        onClick = { selectedAspectRatio = ratio },
                                        label = {
                                            Text(
                                                ratio,
                                                style = MaterialTheme.typography.labelMedium,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NeonCyan,
                                            selectedLabelColor = Color.Black,
                                            labelColor = CinematicTextSecondary
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ratio_chip_$ratio")
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newTitle.isBlank()) {
                                titleError = "Judul proyek tidak boleh kosong."
                                return@Button
                            }
                            if (!isImportingVideo) {
                                val info = selectedVideoInfo
                                onCreateProject(
                                    newTitle.trim(),
                                    selectedAspectRatio,
                                    info?.persistedUri,
                                    info?.displayName,
                                    info?.resolution,
                                    info?.durationSec ?: 30
                                )
                                showCreateDialog = false
                                selectedVideoInfo = null
                                importError = null
                                titleError = null
                                newTitle = "Proyek Video Baru"
                            }
                        },
                        enabled = !isImportingVideo,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.testTag("confirm_create_project_btn")
                    ) {
                        Text("Mulai Edit", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showCreateDialog = false
                            selectedVideoInfo = null
                            importError = null
                            titleError = null
                            newTitle = "Proyek Video Baru"
                        },
                        enabled = !isImportingVideo,
                        modifier = Modifier.testTag("cancel_create_project_btn")
                    ) {
                        Text("Batal", color = CinematicTextSecondary)
                    }
                }
            )
        }

        if (projectToDelete != null) {
            AlertDialog(
                onDismissRequest = { projectToDelete = null },
                containerColor = CinematicSurface,
                title = {
                    Text(
                        "Hapus Proyek?",
                        style = MaterialTheme.typography.titleLarge,
                        color = CinematicTextPrimary
                    )
                },
                text = {
                    Text(
                        "Proyek \"${projectToDelete!!.title}\" akan dihapus permanen dari daftar proyek kamu.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinematicTextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val deleted = projectToDelete!!
                            onDeleteProject(deleted)
                            projectToDelete = null
                            scope.launch {
                                snackbarHostState.showSnackbar("Proyek \"${deleted.title}\" dihapus")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentRed)
                    ) {
                        Text("Hapus", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { projectToDelete = null }) {
                        Text("Batal", color = CinematicTextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun TemplatesQuickBanner(onClick: () -> Unit) {
    Surface(
        color = CinematicSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("dashboard_templates_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            NeonCyan.copy(alpha = 0.12f),
                            NeonPurple.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NeonCyan.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.MovieFilter,
                    contentDescription = "Template",
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Template Intro, Vlog & Trailer",
                    style = MaterialTheme.typography.titleSmall,
                    color = CinematicTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "6 preset lengkap dengan LUT, teks & easing siap pakai",
                    style = MaterialTheme.typography.bodySmall,
                    color = CinematicTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = "Buka Template",
                tint = NeonCyan,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ProjectsSectionHeader(projectCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Daftar Proyek",
            style = MaterialTheme.typography.titleMedium,
            color = CinematicTextPrimary
        )
        Surface(
            color = CinematicCard,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(0.5.dp, CinematicBorder)
        ) {
            Text(
                text = "$projectCount proyek",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun StudioInspectorSupportingPane(
    projects: List<VideoProjectEntity>,
    inspectedProject: VideoProjectEntity,
    onOpenProject: () -> Unit,
    onCreateNew: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    modifier: Modifier = Modifier
) {
    val withVideoCount = remember(projects) { projects.count { !it.videoUri.isNullOrBlank() } }
    Surface(
        color = CinematicSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CinematicBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Ringkasan Studio",
                    tint = NeonCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Ringkasan & Inspektor",
                    style = MaterialTheme.typography.titleMedium,
                    color = CinematicTextPrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = CinematicCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, CinematicBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Proyek", style = MaterialTheme.typography.labelSmall, color = CinematicTextSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${projects.size}", style = MaterialTheme.typography.headlineSmall, color = NeonCyan)
                    }
                }
                Surface(
                    color = CinematicCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, CinematicBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Video Siap", style = MaterialTheme.typography.labelSmall, color = CinematicTextSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$withVideoCount", style = MaterialTheme.typography.headlineSmall, color = SuccessGreen)
                    }
                }
            }

            HorizontalDivider(color = CinematicBorder)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PROYEK TERPILIH",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan
                )
                Text(
                    text = inspectedProject.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = CinematicTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = inspectedProject.videoFileName ?: "Belum ada video terpasang",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (inspectedProject.videoUri != null) CinematicTextSecondary else WarningAmber
                )
            }

            Surface(
                color = CinematicCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CinematicBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InspectorSpecRow("Aspek Rasio", inspectedProject.aspectRatio)
                    InspectorSpecRow("Durasi", "${inspectedProject.durationSec} detik")
                    InspectorSpecRow("Resolusi", inspectedProject.videoResolution ?: "Otomatis")
                    InspectorSpecRow("Profil LUT", inspectedProject.selectedLutFilter.substringBefore(" Pro"))
                    InspectorSpecRow("Codec Master", inspectedProject.proResCodec)
                }
            }

            Button(
                onClick = onOpenProject,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Buka di Editor", color = Color.Black, style = MaterialTheme.typography.labelLarge)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCreateNew,
                    border = BorderStroke(1.dp, CinematicBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Buat Baru", color = CinematicTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenAiAssistant,
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Tanya AI", color = NeonCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun InspectorSpecRow(label: String, value: String) {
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
fun ProjectItemCard(
    project: VideoProjectEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    isSelected: Boolean = false,
    onInspect: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("project_card_${project.id}"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) NeonCyan else CinematicBorder
        ),
        colors = CardDefaults.cardColors(containerColor = CinematicCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1A2838), Color(0xFF281B3A))
                        )
                    )
                    .border(
                        1.dp,
                        if (project.videoUri != null) NeonCyan.copy(alpha = 0.6f) else CinematicBorder,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (project.videoUri != null) Icons.Default.PlayArrow else Icons.Default.VideoLibrary,
                    contentDescription = "Thumbnail",
                    tint = if (project.videoUri != null) NeonCyan else CinematicTextSecondary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = CinematicTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = project.videoFileName ?: "Belum ada video terpasang",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (project.videoUri != null) CinematicTextSecondary else WarningAmber,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = NeonCyan.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = project.aspectRatio,
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = NeonPurple.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${project.durationSec}s",
                            style = MonoTimecodeStyle.copy(fontSize = 10.sp),
                            color = CinematicTextPrimary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = if (project.videoUri != null) {
                            project.videoResolution ?: project.activeFilter
                        } else {
                            project.activeFilter
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CinematicTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (onInspect != null) {
                    IconButton(onClick = onInspect) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Lihat detail proyek",
                            tint = if (isSelected) NeonCyan else CinematicTextSecondary
                        )
                    }
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_project_${project.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus proyek",
                        tint = CinematicTextSecondary
                    )
                }
            }
        }
    }
}
