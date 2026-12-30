package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.data.CineCraftDatabase
import com.example.data.VideoProjectEntity
import com.example.data.VideoRepository
import com.example.editor.ProjectTemplate
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.AccentRed
import com.example.ui.theme.CineCraftTheme
import com.example.ui.theme.CinematicDark
import com.example.ui.theme.CinematicSurface
import com.example.ui.theme.CinematicTextPrimary
import com.example.ui.theme.CinematicTextSecondary
import com.example.ui.theme.NeonCyan
import com.example.ui.viewmodel.AiAssistantViewModel
import com.example.util.configureAppCheck
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Dashboard : Screen
    data object Templates : Screen
    data class Editor(val projectId: Long) : Screen
    data object AiAssistant : Screen
    data class Export(val projectId: Long) : Screen
}

enum class TopLevelDestination(val label: String, val icon: ImageVector) {
    PROJECTS("Proyek", Icons.Outlined.Movie),
    TEMPLATES("Template", Icons.Outlined.MovieFilter),
    AI_ASSISTANT("Asisten AI", Icons.Outlined.AutoAwesome)
}

class MainViewModel(private val repository: VideoRepository) : ViewModel() {
    val projects: StateFlow<List<VideoProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createProject(
        title: String,
        aspectRatio: String,
        videoUri: String? = null,
        videoFileName: String? = null,
        videoResolution: String? = null,
        durationSec: Int = 30,
        onCreated: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val newProj = VideoProjectEntity(
                title = title,
                aspectRatio = aspectRatio,
                durationSec = durationSec,
                videoUri = videoUri,
                videoFileName = videoFileName,
                videoResolution = videoResolution,
                clipsSummary = videoFileName?.let { "$it (${durationSec}s)" } ?: "Belum ada video",
                activeFilter = "Cinematic"
            )
            val id = repository.insertProject(newProj)
            onCreated(id)
        }
    }

    fun createProjectFromTemplate(
        template: ProjectTemplate,
        customTitle: String,
        videoUri: String? = null,
        videoFileName: String? = null,
        videoResolution: String? = null,
        videoDurationSec: Int? = null,
        onCreated: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val newProj = template.buildProject(
                customTitle = customTitle,
                videoUri = videoUri,
                videoFileName = videoFileName,
                videoResolution = videoResolution,
                videoDurationSec = videoDurationSec
            )
            val id = repository.insertProject(newProj)
            onCreated(id)
        }
    }

    fun updateProject(project: VideoProjectEntity) {
        viewModelScope.launch {
            repository.updateProject(project)
        }
    }

    fun deleteProject(project: VideoProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project)
        }
    }

    suspend fun getProject(id: Long): VideoProjectEntity? {
        return repository.getProjectById(id)
    }
}

class MainActivity : ComponentActivity() {
    private val database by lazy { CineCraftDatabase.getDatabase(application) }
    private val repository by lazy { VideoRepository(database.videoProjectDao()) }
    private val mainViewModel by lazy {
        ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(repository) as T
            }
        })[MainViewModel::class.java]
    }
    private val aiAssistantViewModel by lazy { AiAssistantViewModel() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Mandatory App Check configuration
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            CineCraftTheme {
                val adaptiveInfo = currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true)
                val windowSizeClass = adaptiveInfo.windowSizeClass
                val isTabletop = adaptiveInfo.windowPosture.isTabletop

                var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }
                val projects by mainViewModel.projects.collectAsStateWithLifecycle()

                val isTopLevelScreen = currentScreen is Screen.Dashboard ||
                    currentScreen is Screen.Templates ||
                    currentScreen is Screen.AiAssistant
                val navSuiteState = rememberNavigationSuiteScaffoldState()

                LaunchedEffect(isTopLevelScreen) {
                    if (isTopLevelScreen) {
                        navSuiteState.show()
                    } else {
                        navSuiteState.hide()
                    }
                }

                val navItemColors = NavigationSuiteDefaults.itemColors(
                    navigationBarItemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = NeonCyan,
                        indicatorColor = NeonCyan,
                        unselectedIconColor = CinematicTextSecondary,
                        unselectedTextColor = CinematicTextSecondary
                    ),
                    navigationRailItemColors = NavigationRailItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = NeonCyan,
                        indicatorColor = NeonCyan,
                        unselectedIconColor = CinematicTextSecondary,
                        unselectedTextColor = CinematicTextSecondary
                    ),
                    navigationDrawerItemColors = NavigationDrawerItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = NeonCyan,
                        selectedContainerColor = NeonCyan,
                        unselectedIconColor = CinematicTextSecondary,
                        unselectedTextColor = CinematicTextSecondary
                    )
                )

                NavigationSuiteScaffold(
                    navigationSuiteItems = {
                        TopLevelDestination.entries.forEach { destination ->
                            val selected = when (destination) {
                                TopLevelDestination.PROJECTS -> currentScreen is Screen.Dashboard
                                TopLevelDestination.TEMPLATES -> currentScreen is Screen.Templates
                                TopLevelDestination.AI_ASSISTANT -> currentScreen is Screen.AiAssistant
                            }
                            item(
                                icon = {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = destination.label
                                    )
                                },
                                label = { Text(destination.label) },
                                selected = selected,
                                onClick = {
                                    currentScreen = when (destination) {
                                        TopLevelDestination.PROJECTS -> Screen.Dashboard
                                        TopLevelDestination.TEMPLATES -> Screen.Templates
                                        TopLevelDestination.AI_ASSISTANT -> Screen.AiAssistant
                                    }
                                },
                                colors = navItemColors
                            )
                        }
                    },
                    state = navSuiteState,
                    navigationSuiteColors = NavigationSuiteDefaults.colors(
                        navigationBarContainerColor = CinematicSurface,
                        navigationBarContentColor = CinematicTextPrimary,
                        navigationRailContainerColor = CinematicSurface,
                        navigationRailContentColor = CinematicTextPrimary,
                        navigationDrawerContainerColor = CinematicSurface,
                        navigationDrawerContentColor = CinematicTextPrimary
                    ),
                    containerColor = CinematicDark,
                    contentColor = CinematicTextPrimary
                ) {
                    Surface(modifier = Modifier.fillMaxSize(), color = CinematicDark) {
                        when (val screen = currentScreen) {
                            is Screen.Dashboard -> {
                                DashboardScreen(
                                    projects = projects,
                                    onOpenProject = { id -> currentScreen = Screen.Editor(id) },
                                    onCreateProject = { title, ratio, videoUri, videoName, videoRes, duration ->
                                        mainViewModel.createProject(
                                            title = title,
                                            aspectRatio = ratio,
                                            videoUri = videoUri,
                                            videoFileName = videoName,
                                            videoResolution = videoRes,
                                            durationSec = duration
                                        ) { newId ->
                                            currentScreen = Screen.Editor(newId)
                                        }
                                    },
                                    onDeleteProject = { proj -> mainViewModel.deleteProject(proj) },
                                    onOpenTemplates = { currentScreen = Screen.Templates },
                                    onOpenAiAssistant = { currentScreen = Screen.AiAssistant },
                                    windowSizeClass = windowSizeClass
                                )
                            }
                            is Screen.Templates -> {
                                BackHandler { currentScreen = Screen.Dashboard }
                                TemplatesScreen(
                                    onUseTemplate = { template, customTitle, videoUri, videoName, videoRes, videoDur ->
                                        mainViewModel.createProjectFromTemplate(
                                            template = template,
                                            customTitle = customTitle,
                                            videoUri = videoUri,
                                            videoFileName = videoName,
                                            videoResolution = videoRes,
                                            videoDurationSec = videoDur
                                        ) { newId ->
                                            currentScreen = Screen.Editor(newId)
                                        }
                                    },
                                    windowSizeClass = windowSizeClass
                                )
                            }
                            is Screen.Editor -> {
                                BackHandler { currentScreen = Screen.Dashboard }
                                var projectState by remember(screen.projectId) { mutableStateOf<VideoProjectEntity?>(null) }
                                var isLoading by remember(screen.projectId) { mutableStateOf(true) }

                                LaunchedEffect(screen.projectId) {
                                    isLoading = true
                                    projectState = mainViewModel.getProject(screen.projectId)
                                    isLoading = false
                                }

                                when {
                                    isLoading -> {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                CircularProgressIndicator(color = NeonCyan)
                                                Text(
                                                    "Memuat ruang edit...",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = CinematicTextSecondary
                                                )
                                            }
                                        }
                                    }
                                    projectState == null -> {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Text(
                                                    "Proyek tidak ditemukan atau sudah dihapus.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = AccentRed
                                                )
                                                Button(onClick = { currentScreen = Screen.Dashboard }) {
                                                    Text("Kembali ke Beranda")
                                                }
                                            }
                                        }
                                    }
                                    else -> {
                                        EditorScreen(
                                            project = projectState!!,
                                            onBack = { currentScreen = Screen.Dashboard },
                                            onSaveProject = { updated -> mainViewModel.updateProject(updated) },
                                            onOpenExport = { currentScreen = Screen.Export(screen.projectId) },
                                            onOpenAiAssistant = { currentScreen = Screen.AiAssistant },
                                            windowSizeClass = windowSizeClass,
                                            isTabletop = isTabletop
                                        )
                                    }
                                }
                            }
                            is Screen.AiAssistant -> {
                                BackHandler { currentScreen = Screen.Dashboard }
                                AiAssistantScreen(
                                    viewModel = aiAssistantViewModel,
                                    onBack = { currentScreen = Screen.Dashboard },
                                    windowSizeClass = windowSizeClass
                                )
                            }
                            is Screen.Export -> {
                                BackHandler { currentScreen = Screen.Editor(screen.projectId) }
                                var projectState by remember(screen.projectId) { mutableStateOf<VideoProjectEntity?>(null) }
                                var isLoadingExport by remember(screen.projectId) { mutableStateOf(true) }
                                LaunchedEffect(screen.projectId) {
                                    isLoadingExport = true
                                    projectState = mainViewModel.getProject(screen.projectId)
                                    isLoadingExport = false
                                }
                                when {
                                    isLoadingExport -> {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                CircularProgressIndicator(color = NeonCyan)
                                                Text(
                                                    "Menyiapkan halaman ekspor...",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = CinematicTextSecondary
                                                )
                                            }
                                        }
                                    }
                                    projectState == null -> {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Text(
                                                    "Data proyek gagal dimuat.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = AccentRed
                                                )
                                                Button(onClick = { currentScreen = Screen.Dashboard }) {
                                                    Text("Kembali ke Beranda")
                                                }
                                            }
                                        }
                                    }
                                    else -> {
                                        ExportScreen(
                                            project = projectState!!,
                                            onBack = { currentScreen = Screen.Editor(screen.projectId) },
                                            onUpdateProject = { updated ->
                                                projectState = updated
                                                mainViewModel.updateProject(updated)
                                            },
                                            windowSizeClass = windowSizeClass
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }
}
