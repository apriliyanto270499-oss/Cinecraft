package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.data.CineCraftDatabase
import com.example.data.VideoProjectEntity
import com.example.data.VideoRepository
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.ExportScreen
import com.example.ui.theme.CineCraftTheme
import com.example.ui.viewmodel.AiAssistantViewModel
import com.example.util.configureAppCheck
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Dashboard : Screen
    data class Editor(val projectId: Long) : Screen
    data object AiAssistant : Screen
    data class Export(val projectId: Long) : Screen
}

class MainViewModel(private val repository: VideoRepository) : ViewModel() {
    val projects: StateFlow<List<VideoProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createProject(title: String, aspectRatio: String, onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val newProj = VideoProjectEntity(
                title = title,
                aspectRatio = aspectRatio,
                durationSec = 30,
                activeFilter = "Cinematic"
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
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }
                val projects by mainViewModel.projects.collectAsStateWithLifecycle()

                Surface(modifier = Modifier.fillMaxSize()) {
                    when (val screen = currentScreen) {
                        is Screen.Dashboard -> {
                            DashboardScreen(
                                projects = projects,
                                onOpenProject = { id -> currentScreen = Screen.Editor(id) },
                                onCreateProject = { title, ratio ->
                                    mainViewModel.createProject(title, ratio) { newId ->
                                        currentScreen = Screen.Editor(newId)
                                    }
                                },
                                onDeleteProject = { proj -> mainViewModel.deleteProject(proj) },
                                onOpenAiAssistant = { currentScreen = Screen.AiAssistant }
                            )
                        }
                        is Screen.Editor -> {
                            BackHandler { currentScreen = Screen.Dashboard }
                            var projectState by remember(screen.projectId) { mutableStateOf<VideoProjectEntity?>(null) }
                            var isLoading by remember { mutableStateOf(true) }

                            LaunchedEffect(screen.projectId) {
                                projectState = mainViewModel.getProject(screen.projectId)
                                isLoading = false
                            }

                            if (isLoading || projectState == null) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            } else {
                                EditorScreen(
                                    project = projectState!!,
                                    onBack = { currentScreen = Screen.Dashboard },
                                    onSaveProject = { updated -> mainViewModel.updateProject(updated) },
                                    onOpenExport = { currentScreen = Screen.Export(screen.projectId) },
                                    onOpenAiAssistant = { currentScreen = Screen.AiAssistant }
                                )
                            }
                        }
                        is Screen.AiAssistant -> {
                            BackHandler { currentScreen = Screen.Dashboard }
                            AiAssistantScreen(
                                viewModel = aiAssistantViewModel,
                                onBack = { currentScreen = Screen.Dashboard }
                            )
                        }
                        is Screen.Export -> {
                            BackHandler { currentScreen = Screen.Editor(screen.projectId) }
                            var projectState by remember(screen.projectId) { mutableStateOf<VideoProjectEntity?>(null) }
                            LaunchedEffect(screen.projectId) {
                                projectState = mainViewModel.getProject(screen.projectId)
                            }
                            if (projectState != null) {
                                ExportScreen(
                                    project = projectState!!,
                                    onBack = { currentScreen = Screen.Editor(screen.projectId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
