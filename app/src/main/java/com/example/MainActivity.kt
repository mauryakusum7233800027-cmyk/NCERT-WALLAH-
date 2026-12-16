package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AppLanguage
import com.example.ui.HubViewModel
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.ChapterDetailScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.GlobalMcqPracticeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImportantQuestionsBankScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.NcertNotesHubTheme

object HubRoutes {
    const val HOME = "home"
    const val EXPLORE = "explore/{grade}"
    const val SEARCH = "search"
    const val DASHBOARD = "dashboard"
    const val CHAPTER = "chapter/{chapterId}/{tab}"
    const val MCQ_PRACTICE = "mcq_practice"
    const val QUESTIONS_BANK = "questions_bank"
    const val ADMIN = "admin"

    fun explore(grade: Int = 10) = "explore/$grade"
    fun chapter(chapterId: Long, tab: Int = 0) = "chapter/$chapterId/$tab"
}

private data class BottomTab(
    val key: String,
    val labelEn: String,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: String,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: HubViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            NcertNotesHubTheme(
                themeMode = state.prefs.themeMode,
                language = state.prefs.language,
            ) {
                NcertNotesHubApp(vm = vm)
            }
        }
    }
}

@Composable
private fun NcertNotesHubApp(vm: HubViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val query by vm.searchQuery.collectAsStateWithLifecycle()
    val filter by vm.searchFilter.collectAsStateWithLifecycle()
    val searchResults by vm.searchResults.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val isHi = state.prefs.language == AppLanguage.HI

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    val tabs = remember {
        listOf(
            BottomTab("home", "Home", "होम", Icons.Filled.Home, Icons.Outlined.Home, HubRoutes.HOME),
            BottomTab("explore", "Classes", "कक्षाएँ", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, HubRoutes.explore(10)),
            BottomTab("search", "Search", "खोज", Icons.Filled.Search, Icons.Outlined.Search, HubRoutes.SEARCH),
            BottomTab("dashboard", "Dashboard", "डैशबोर्ड", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, HubRoutes.DASHBOARD),
        )
    }

    val showBottomBar = currentRoute in setOf(
        HubRoutes.HOME,
        HubRoutes.EXPLORE,
        HubRoutes.SEARCH,
        HubRoutes.DASHBOARD,
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    tabs.forEach { tab ->
                        val selected = when (tab.key) {
                            "home" -> currentRoute == HubRoutes.HOME
                            "explore" -> currentRoute == HubRoutes.EXPLORE
                            "search" -> currentRoute == HubRoutes.SEARCH
                            else -> currentRoute == HubRoutes.DASHBOARD
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(HubRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.labelEn,
                                )
                            },
                            label = {
                                Text(
                                    text = if (isHi) tab.labelHi else tab.labelEn,
                                    maxLines = 1,
                                )
                            },
                            modifier = Modifier.testTag("nav_${tab.key}"),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        if (!state.isReady) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        NavHost(
            navController = navController,
            startDestination = HubRoutes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            composable(HubRoutes.HOME) {
                HomeScreen(
                    state = state,
                    onToggleLanguage = vm::toggleLanguage,
                    onCycleTheme = vm::cycleThemeMode,
                    onOpenSearch = {
                        navController.navigate(HubRoutes.SEARCH) {
                            launchSingleTop = true
                        }
                    },
                    onSelectClass = { grade ->
                        navController.navigate(HubRoutes.explore(grade))
                    },
                    onOpenChapter = { id, tab ->
                        navController.navigate(HubRoutes.chapter(id, tab))
                    },
                    onToggleBookmark = vm::toggleBookmark,
                    onOpenMcqPractice = { navController.navigate(HubRoutes.MCQ_PRACTICE) },
                    onOpenQuestionsBank = { navController.navigate(HubRoutes.QUESTIONS_BANK) },
                    onOpenExplore = { navController.navigate(HubRoutes.explore(10)) },
                )
            }

            composable(
                route = HubRoutes.EXPLORE,
                arguments = listOf(navArgument("grade") { type = NavType.IntType; defaultValue = 10 }),
            ) { entry ->
                val grade = entry.arguments?.getInt("grade") ?: 10
                ExploreScreen(
                    state = state,
                    initialGrade = grade,
                    onOpenChapter = { id, tab ->
                        navController.navigate(HubRoutes.chapter(id, tab))
                    },
                    onToggleBookmark = vm::toggleBookmark,
                )
            }

            composable(HubRoutes.SEARCH) {
                SearchScreen(
                    state = state,
                    query = query,
                    filter = filter,
                    results = searchResults,
                    onQueryChange = { vm.searchQuery.value = it },
                    onFilterChange = { vm.searchFilter.value = it },
                    onCommitQuery = vm::commitSearchQuery,
                    onClearRecentSearches = vm::clearRecentSearches,
                    onOpenResult = { id, tab ->
                        navController.navigate(HubRoutes.chapter(id, tab))
                    },
                )
            }

            composable(HubRoutes.DASHBOARD) {
                DashboardScreen(
                    state = state,
                    onOpenChapter = { id, tab ->
                        navController.navigate(HubRoutes.chapter(id, tab))
                    },
                    onToggleBookmark = vm::toggleBookmark,
                    onClearRecentViews = vm::clearRecentViews,
                    onSetLanguage = vm::setLanguage,
                    onSetThemeMode = vm::setThemeMode,
                    onSetDailyGoal = vm::setDailyGoal,
                    onOpenAdminPanel = { navController.navigate(HubRoutes.ADMIN) },
                )
            }

            composable(
                route = HubRoutes.CHAPTER,
                arguments = listOf(
                    navArgument("chapterId") { type = NavType.LongType },
                    navArgument("tab") { type = NavType.IntType; defaultValue = 0 },
                ),
            ) { entry ->
                val chapterId = entry.arguments?.getLong("chapterId") ?: 0L
                val initialTab = entry.arguments?.getInt("tab") ?: 0
                val overview = state.snapshot.chapters.firstOrNull { it.chapter.id == chapterId }
                val questions by vm.repository.observeQuestionsForChapter(chapterId).collectAsStateWithLifecycle(emptyList())
                val mcqs by vm.repository.observeMcqsForChapter(chapterId).collectAsStateWithLifecycle(emptyList())

                if (overview != null) {
                    ChapterDetailScreen(
                        overview = overview,
                        questions = questions,
                        mcqs = mcqs,
                        language = state.prefs.language,
                        initialTab = initialTab,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = vm::toggleLanguage,
                        onToggleBookmark = { vm.toggleBookmark(overview) },
                        onToggleCompleted = { vm.toggleCompleted(overview) },
                        onRecordView = { vm.recordChapterView(chapterId) },
                        onSaveQuizAttempt = { score, total ->
                            vm.recordQuizAttempt(
                                chapterId = chapterId,
                                titleEn = overview.chapter.titleEn,
                                titleHi = overview.chapter.titleHi,
                                score = score,
                                total = total,
                            )
                        },
                        onGeneratePdf = { onReady ->
                            vm.generatePdf(overview, questions, mcqs, onReady)
                        },
                        onPostMessage = vm::postMessage,
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(if (isHi) "अध्याय नहीं मिला" else "Chapter not found")
                    }
                }
            }

            composable(HubRoutes.MCQ_PRACTICE) {
                GlobalMcqPracticeScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onSaveAttempt = { score, total ->
                        vm.recordQuizAttempt(
                            chapterId = null,
                            titleEn = "Mixed MCQ Practice",
                            titleHi = "मिश्रित MCQ अभ्यास",
                            score = score,
                            total = total,
                        )
                    },
                )
            }

            composable(HubRoutes.QUESTIONS_BANK) {
                ImportantQuestionsBankScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onOpenChapter = { id, tab -> navController.navigate(HubRoutes.chapter(id, tab)) },
                )
            }

            composable(HubRoutes.ADMIN) {
                AdminPanelScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onUnlock = vm::unlockAdmin,
                    onLock = vm::lockAdmin,
                    onUpdatePin = vm::updateAdminPin,
                    onSaveChapter = vm::saveChapter,
                    onDeleteChapter = vm::deleteChapter,
                    onSaveQuestion = vm::saveQuestion,
                    onDeleteQuestion = vm::deleteQuestion,
                    onSaveMcq = vm::saveMcq,
                    onDeleteMcq = vm::deleteMcq,
                    onSaveSubject = vm::saveSubject,
                    onDeleteSubject = vm::deleteSubject,
                    onAttachPdf = vm::copyPickedPdf,
                )
            }
        }
    }
}
