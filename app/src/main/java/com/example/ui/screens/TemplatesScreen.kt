package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import coil.compose.AsyncImage
import com.example.editor.ProjectTemplate
import com.example.editor.ProjectTemplates
import com.example.editor.TemplateCategory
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
import com.example.ui.util.rememberStudioWindowSizeClass
import com.example.ui.util.toWidthSizeClass
import com.example.util.ImportedVideoInfo
import com.example.util.VideoImportResult
import com.example.util.importVideoFromUri
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(
    onUseTemplate: (
        template: ProjectTemplate,
        customTitle: String,
        videoUri: String?,
        videoFileName: String?,
        videoResolution: String?,
        videoDurationSec: Int?
    ) -> Unit,
    windowSizeClass: WindowSizeClass = rememberStudioWindowSizeClass()
) {
    val widthClass = windowSizeClass.toWidthSizeClass()
    val columns = when (widthClass) {
        AppWidthSizeClass.EXPANDED -> 3
        AppWidthSizeClass.MEDIUM -> 2
        else -> 1
    }

    var selectedCategory by remember { mutableStateOf(TemplateCategory.ALL) }
    var inspectedTemplate by remember { mutableStateOf<ProjectTemplate?>(null) }

    val filteredTemplates = remember(selectedCategory) {
        ProjectTemplates.filterByCategory(selectedCategory)
    }
    val featuredTemplate = ProjectTemplates.featured
    val gridTemplates = remember(selectedCategory, filteredTemplates) {
        if (selectedCategory == TemplateCategory.ALL) {
            filteredTemplates.filterNot { it.id == featuredTemplate.id }
        } else {
            filteredTemplates
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(NeonCyan.copy(alpha = 0.22f), NeonPurple.copy(alpha = 0.28f))
                                    )
                                )
                                .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MovieFilter,
                                contentDescription = "Template Proyek",
                                tint = NeonCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Template Proyek",
                                style = MaterialTheme.typography.titleLarge,
                                color = CinematicTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Intro sinema, vlog, & trailer siap edit",
                                style = MaterialTheme.typography.labelSmall,
                                color = CinematicTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CinematicSurface)
            )
        },
        containerColor = CinematicDark
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = if (widthClass == AppWidthSizeClass.COMPACT) 16.dp else 22.dp,
                end = if (widthClass == AppWidthSizeClass.COMPACT) 16.dp else 22.dp,
                top = 14.dp,
                bottom = 96.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(span = { GridItemSpan(columns) }) {
                TemplateCategoryBar(
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = it }
                )
            }

            if (selectedCategory == TemplateCategory.ALL) {
                item(span = { GridItemSpan(columns) }) {
                    FeaturedTemplateBanner(
                        template = featuredTemplate,
                        onOpenPreview = { inspectedTemplate = featuredTemplate }
                    )
                }
            }

            item(span = { GridItemSpan(columns) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedCategory == TemplateCategory.ALL) {
                            "Koleksi Template Lainnya"
                        } else {
                            "Template ${selectedCategory.label}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = CinematicTextPrimary
                    )
                    Surface(
                        color = CinematicCard,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.5.dp, CinematicBorder)
                    ) {
                        Text(
                            text = "${gridTemplates.size} preset",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            items(gridTemplates, key = { it.id }) { template ->
                TemplateCard(
                    template = template,
                    onClick = { inspectedTemplate = template }
                )
            }
        }
    }

    inspectedTemplate?.let { template ->
        TemplatePreviewSheet(
            template = template,
            onDismiss = { inspectedTemplate = null },
            onConfirmUse = { customTitle, videoInfo ->
                inspectedTemplate = null
                onUseTemplate(
                    template,
                    customTitle,
                    videoInfo?.persistedUri,
                    videoInfo?.displayName,
                    videoInfo?.resolution,
                    videoInfo?.durationSec
                )
            }
        )
    }
}

@Composable
private fun TemplateCategoryBar(
    selectedCategory: TemplateCategory,
    onSelectCategory: (TemplateCategory) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TemplateCategory.entries.forEach { category ->
            val selected = category == selectedCategory
            val icon = when (category) {
                TemplateCategory.ALL -> Icons.Outlined.MovieFilter
                TemplateCategory.INTRO -> Icons.Outlined.PlayArrow
                TemplateCategory.VLOG -> Icons.Outlined.Videocam
                TemplateCategory.TRAILER -> Icons.Outlined.Animation
            }
            FilterChip(
                selected = selected,
                onClick = { onSelectCategory(category) },
                leadingIcon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = CinematicSurface,
                    labelColor = CinematicTextSecondary,
                    iconColor = CinematicTextSecondary,
                    selectedContainerColor = NeonCyan,
                    selectedLabelColor = Color.Black,
                    selectedLeadingIconColor = Color.Black
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = CinematicBorder,
                    selectedBorderColor = NeonCyan
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("template_category_${category.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun FeaturedTemplateBanner(
    template: ProjectTemplate,
    onOpenPreview: () -> Unit
) {
    val accent = Color(template.accentHex)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(template.previewRes)
    } else {
        null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenPreview)
            .testTag("featured_template_card"),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        colors = CardDefaults.cardColors(containerColor = CinematicSurface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            AsyncImage(
                model = template.previewRes,
                contentDescription = template.title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Letterbox hint bars for CinemaScope feel
            if (template.letterboxBars.contains("2.39")) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .align(Alignment.TopCenter)
                        .background(Color.Black.copy(alpha = 0.72f))
                )
            }

            // Atmospheric gradient scrim for crisp legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.15f),
                            0.42f to Color.Black.copy(alpha = 0.25f),
                            1f to Color(0xFF0A0B10).copy(alpha = 0.94f)
                        )
                    )
            )

            // Top badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accent,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "UNGGULAN · ${template.category.label.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = "${template.aspectRatio} · ${template.durationSec}s",
                        style = MonoTimecodeStyle.copy(fontSize = 11.sp),
                        color = CinematicTextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Bottom title & CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CinematicTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = template.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CinematicTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LutSwatchDots(template)
                        Text(
                            text = "${template.lutPreset.name} · ${template.textBeats.size} teks",
                            style = MaterialTheme.typography.labelSmall,
                            color = CinematicTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenPreview)
                            .testTag("featured_template_use_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Pakai",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateCard(
    template: ProjectTemplate,
    onClick: () -> Unit
) {
    val accent = Color(template.accentHex)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(template.previewRes)
    } else {
        null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .animateContentSize(spring())
            .testTag("template_card_${template.id}"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CinematicBorder),
        colors = CardDefaults.cardColors(containerColor = CinematicCard)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                AsyncImage(
                    model = template.previewRes,
                    contentDescription = template.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (template.letterboxBars.contains("2.39")) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .align(Alignment.TopCenter)
                            .background(Color.Black.copy(alpha = 0.7f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .align(Alignment.BottomCenter)
                            .background(Color.Black.copy(alpha = 0.7f))
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.58f to Color.Black.copy(alpha = 0.1f),
                                1f to Color.Black.copy(alpha = 0.72f)
                            )
                        )
                )

                Surface(
                    color = Color.Black.copy(alpha = 0.68f),
                    shape = RoundedCornerShape(7.dp),
                    border = BorderStroke(0.5.dp, accent.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = template.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(7.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${template.aspectRatio} · ${template.durationSec}s",
                        style = MonoTimecodeStyle.copy(fontSize = 10.sp),
                        color = CinematicTextPrimary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    LutSwatchDots(template)
                    Text(
                        text = template.lutPreset.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = CinematicTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = CinematicTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = template.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CinematicTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetaPill(
                        text = "${template.textBeats.size} teks",
                        accent = accent
                    )
                    MetaPill(
                        text = template.easingPreset.name,
                        accent = CinematicTextSecondary
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "Pratinjau",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun LutSwatchDots(template: ProjectTemplate) {
    val swatches = template.lutPreset.swatchColorsArgb
    Row(horizontalArrangement = Arrangement.spacedBy((-4).dp)) {
        swatches.take(3).forEach { colorArgb ->
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(Color(colorArgb))
                    .border(1.dp, Color.Black.copy(alpha = 0.6f), CircleShape)
            )
        }
    }
}

@Composable
private fun MetaPill(text: String, accent: Color) {
    Surface(
        color = accent.copy(alpha = 0.12f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TemplatePreviewSheet(
    template: ProjectTemplate,
    onDismiss: () -> Unit,
    onConfirmUse: (customTitle: String, videoInfo: ImportedVideoInfo?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = Color(template.accentHex)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var projectTitle by remember(template.id) { mutableStateOf(template.title) }
    var titleError by remember(template.id) { mutableStateOf<String?>(null) }
    var selectedVideo by remember(template.id) { mutableStateOf<ImportedVideoInfo?>(null) }
    var isImporting by remember { mutableStateOf(false) }
    var importError by remember { mutableStateOf<String?>(null) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(template.previewRes)
    } else {
        null
    }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isImporting = true
            importError = null
            scope.launch {
                when (val result = importVideoFromUri(context, uri)) {
                    is VideoImportResult.Success -> {
                        selectedVideo = result.info
                    }
                    is VideoImportResult.Error -> {
                        importError = result.message
                    }
                }
                isImporting = false
            }
        }
    }

    val effectiveDurationSec = selectedVideo?.durationSec ?: template.durationSec
    val effectiveTotalMs = effectiveDurationSec.coerceAtLeast(3) * 1000L

    ModalBottomSheet(
        onDismissRequest = { if (!isImporting) onDismiss() },
        sheetState = sheetState,
        containerColor = CinematicSurface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = CinematicBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = template.category.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = CinematicTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    enabled = !isImporting,
                    modifier = Modifier.testTag("close_template_sheet_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Tutup pratinjau",
                        tint = CinematicTextSecondary
                    )
                }
            }

            // Hero preview artwork
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, CinematicBorder, RoundedCornerShape(14.dp))
            ) {
                AsyncImage(
                    model = template.previewRes,
                    contentDescription = template.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (template.letterboxBars.contains("2.39")) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .align(Alignment.TopCenter)
                            .background(Color.Black.copy(alpha = 0.8f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .align(Alignment.BottomCenter)
                            .background(Color.Black.copy(alpha = 0.8f))
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = template.recommendedUse,
                        style = MaterialTheme.typography.labelSmall,
                        color = CinematicTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            // Specs grid (2x2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TemplateSpecTile(
                        icon = Icons.Outlined.AspectRatio,
                        label = "Rasio & Frame",
                        value = "${template.aspectRatio} · ${if (template.letterboxBars == "Off") "Penuh" else template.letterboxBars.substringBefore(" ")}",
                        modifier = Modifier.weight(1f)
                    )
                    TemplateSpecTile(
                        icon = Icons.Outlined.Schedule,
                        label = "Durasi",
                        value = "$effectiveDurationSec detik",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TemplateSpecTile(
                        icon = Icons.Outlined.Palette,
                        label = "LUT Warna",
                        value = template.lutPreset.name,
                        modifier = Modifier.weight(1f)
                    )
                    TemplateSpecTile(
                        icon = Icons.Outlined.Animation,
                        label = "Kurva & Transisi",
                        value = "${template.easingPreset.name} · ${template.transitionEffect}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Storyboard text beats preview
            Surface(
                color = CinematicCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(0.5.dp, CinematicBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Subtitles,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Urutan Teks Siap Pakai (${template.textBeats.size} Beat)",
                            style = MaterialTheme.typography.titleSmall,
                            color = CinematicTextPrimary
                        )
                    }
                    template.textBeats.forEach { beat ->
                        val startMs = (effectiveTotalMs * beat.startFraction).toLong()
                        val endMs = (effectiveTotalMs * beat.endFraction).toLong()
                            .coerceAtLeast(startMs + 800L)
                            .coerceAtMost(effectiveTotalMs)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = accent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${formatTimecode(startMs).substringBefore(".")}–${formatTimecode(endMs).substringBefore(".")}",
                                    style = MonoTimecodeStyle.copy(fontSize = 10.sp),
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = beat.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = CinematicTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = beat.style,
                                style = MaterialTheme.typography.labelSmall,
                                color = CinematicTextSecondary
                            )
                        }
                    }
                }
            }

            // Custom project title
            OutlinedTextField(
                value = projectTitle,
                onValueChange = {
                    projectTitle = it
                    if (it.isNotBlank()) titleError = null
                },
                label = { Text("Judul Proyek") },
                isError = titleError != null,
                supportingText = titleError?.let { msg -> { Text(msg, color = AccentRed) } },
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
                    .testTag("template_project_title_input")
            )

            // Optional instant video picker
            Surface(
                color = if (selectedVideo != null) NeonCyan.copy(alpha = 0.12f) else CinematicCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    when {
                        importError != null -> AccentRed
                        selectedVideo != null -> NeonCyan
                        else -> CinematicBorder
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = !isImporting) {
                        pickVideoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    }
                    .testTag("template_pick_video_btn")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isImporting) {
                        CircularProgressIndicator(
                            color = NeonCyan,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (selectedVideo != null) {
                                Icons.Outlined.CheckCircle
                            } else {
                                Icons.Outlined.VideoLibrary
                            },
                            contentDescription = "Pilih video",
                            tint = NeonCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                isImporting -> "Memproses video..."
                                selectedVideo != null -> selectedVideo!!.displayName
                                else -> "Pasang Video dari Galeri (Opsional)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = CinematicTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                isImporting -> "Menyesuaikan waktu teks template..."
                                selectedVideo != null -> "${selectedVideo!!.durationSec}s · ${selectedVideo!!.resolution} · Beat teks otomatis disesuaikan"
                                else -> "Bisa juga ditambahkan nanti di ruang edit"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CinematicTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.SwapHoriz,
                        contentDescription = null,
                        tint = CinematicTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (importError != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = AccentRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = importError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentRed
                    )
                }
            }

            // Launch CTA
            Button(
                onClick = {
                    if (projectTitle.isBlank()) {
                        titleError = "Judul proyek tidak boleh kosong."
                        return@Button
                    }
                    onConfirmUse(projectTitle.trim(), selectedVideo)
                },
                enabled = !isImporting,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("use_template_confirm_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.PlayArrow,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Gunakan Template & Buka Editor",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    }
}

@Composable
private fun TemplateSpecTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CinematicCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.5.dp, CinematicBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(16.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = CinematicTextSecondary,
                    maxLines = 1
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    color = CinematicTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
