package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.GrandGtRepository
import com.example.data.NotificationHelper
import com.example.data.TargetSection
import com.example.data.UserPreferencesRepository
import com.example.data.localizedCopy
import com.example.ui.navigation.Routes
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.GamingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GrandGtTheme
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.MainViewModel
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannels(applicationContext)
        NotificationHelper.subscribeToDefaultTopic()
        setContent {
            GrandGtTheme {
                GrandGtApp()
            }
        }
    }
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun GrandGtApp() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val mainViewModel: MainViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                MainViewModel(
                    repository = GrandGtRepository(db),
                    prefsRepository = UserPreferencesRepository(app)
                )
            }
        }
    )

    val userPrefs by mainViewModel.userPreferences.collectAsStateWithLifecycle()
    val copy = localizedCopy(userPrefs.language)
    val appConfigState by mainViewModel.appConfigState.collectAsStateWithLifecycle()
    val categoriesState by mainViewModel.categoriesState.collectAsStateWithLifecycle()
    val gamingFilesState by mainViewModel.gamingFilesState.collectAsStateWithLifecycle()
    val studyMaterialsState by mainViewModel.studyMaterialsState.collectAsStateWithLifecycle()
    val updatesState by mainViewModel.updatesState.collectAsStateWithLifecycle()
    val notificationsState by mainViewModel.notificationsState.collectAsStateWithLifecycle()

    val gamingSearch by mainViewModel.gamingSearchQuery.collectAsStateWithLifecycle()
    val selectedGamingType by mainViewModel.selectedGamingType.collectAsStateWithLifecycle()
    val selectedGamingCategory by mainViewModel.selectedGamingCategory.collectAsStateWithLifecycle()

    val studySearch by mainViewModel.studySearchQuery.collectAsStateWithLifecycle()
    val selectedStudyClass by mainViewModel.selectedStudyClass.collectAsStateWithLifecycle()
    val selectedStudySubject by mainViewModel.selectedStudySubject.collectAsStateWithLifecycle()
    val selectedStudyChapter by mainViewModel.selectedStudyChapter.collectAsStateWithLifecycle()
    val selectedStudyType by mainViewModel.selectedStudyMaterialType.collectAsStateWithLifecycle()

    val selectedUpdateCategory by mainViewModel.selectedUpdateCategory.collectAsStateWithLifecycle()

    val adminAuthState by mainViewModel.adminAuthState.collectAsStateWithLifecycle()
    val adminActionState by mainViewModel.adminActionState.collectAsStateWithLifecycle()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomItems = listOf(
        BottomNavItem(Routes.HOME, copy.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        BottomNavItem(Routes.GAMING, copy.navGaming, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_gaming"),
        BottomNavItem(Routes.STUDY, copy.navStudy, Icons.Filled.School, Icons.Outlined.School, "nav_study"),
        BottomNavItem(Routes.UPDATES, copy.navUpdates, Icons.Filled.Campaign, Icons.Outlined.Campaign, "nav_updates"),
        BottomNavItem(Routes.SETTINGS, copy.navSettings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
    )

    val showBottomBar = currentRoute in bottomItems.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ObsidianVoid,
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = ObsidianSurface,
                    tonalElevation = 4.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    bottomItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(item.route) },
                            modifier = Modifier.testTag(item.testTag),
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricCyan,
                                selectedTextColor = ElectricCyan,
                                indicatorColor = ObsidianElevated,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.HOME) {
                HomeScreen(
                    copy = copy,
                    appConfigState = appConfigState,
                    gamingFilesState = gamingFilesState,
                    studyMaterialsState = studyMaterialsState,
                    updatesState = updatesState,
                    notificationsState = notificationsState,
                    seenNotificationCount = userPrefs.seenNotificationCount,
                    onOpenGaming = { navigateTopLevel(Routes.GAMING) },
                    onOpenStudy = { navigateTopLevel(Routes.STUDY) },
                    onOpenUpdates = { navigateTopLevel(Routes.UPDATES) },
                    onOpenSettings = { navigateTopLevel(Routes.SETTINGS) },
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) }
                )
            }
            composable(Routes.GAMING) {
                GamingScreen(
                    copy = copy,
                    appConfigState = appConfigState,
                    categoriesState = categoriesState,
                    gamingFilesState = gamingFilesState,
                    updatesState = updatesState,
                    searchQuery = gamingSearch,
                    selectedType = selectedGamingType,
                    selectedCategory = selectedGamingCategory,
                    onSearchChange = mainViewModel::setGamingSearchQuery,
                    onSelectType = mainViewModel::setSelectedGamingType,
                    onSelectCategory = mainViewModel::setSelectedGamingCategory
                )
            }
            composable(Routes.STUDY) {
                StudyScreen(
                    copy = copy,
                    studyMaterialsState = studyMaterialsState,
                    updatesState = updatesState,
                    searchQuery = studySearch,
                    selectedClass = selectedStudyClass,
                    selectedSubject = selectedStudySubject,
                    selectedChapter = selectedStudyChapter,
                    selectedMaterialType = selectedStudyType,
                    onSearchChange = mainViewModel::setStudySearchQuery,
                    onSelectClass = mainViewModel::selectStudyClass,
                    onSelectSubject = mainViewModel::selectStudySubject,
                    onSelectChapter = mainViewModel::selectStudyChapter,
                    onSelectMaterialType = mainViewModel::setSelectedStudyMaterialType
                )
            }
            composable(Routes.UPDATES) {
                UpdatesScreen(
                    updatesState = updatesState,
                    selectedCategory = selectedUpdateCategory,
                    onSelectCategory = mainViewModel::setSelectedUpdateCategory,
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) }
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    copy = copy,
                    appConfigState = appConfigState,
                    userPreferences = userPrefs,
                    onLanguageSelected = mainViewModel::setLanguage,
                    onToggleNotifications = mainViewModel::setNotificationsEnabled,
                    onOpenAdminPortal = { navController.navigate(Routes.ADMIN) }
                )
            }
            composable(Routes.NOTIFICATIONS) {
                NotificationsScreen(
                    notificationsState = notificationsState,
                    onBack = { navController.popBackStack() },
                    onMarkSeen = mainViewModel::markNotificationsSeen,
                    onNavigateTarget = { target ->
                        navController.popBackStack()
                        when (target) {
                            TargetSection.HOME -> navigateTopLevel(Routes.HOME)
                            TargetSection.GAMING -> navigateTopLevel(Routes.GAMING)
                            TargetSection.STUDY -> navigateTopLevel(Routes.STUDY)
                            TargetSection.UPDATES -> navigateTopLevel(Routes.UPDATES)
                        }
                    }
                )
            }
            composable(Routes.ADMIN) {
                AdminScreen(
                    adminAuthState = adminAuthState,
                    adminActionState = adminActionState,
                    appConfigState = appConfigState,
                    categoriesState = categoriesState,
                    gamingFilesState = gamingFilesState,
                    studyMaterialsState = studyMaterialsState,
                    updatesState = updatesState,
                    notificationsState = notificationsState,
                    onBack = { navController.popBackStack() },
                    onSignInAdmin = { mainViewModel.signInAdmin(context) },
                    onSignOutAdmin = { mainViewModel.signOutAdmin(context) },
                    onClearActionState = mainViewModel::clearAdminActionState,
                    onSaveConfig = mainViewModel::saveAppConfig,
                    onSaveGamingFile = mainViewModel::uploadAndSaveGamingFile,
                    onDeleteGamingFile = mainViewModel::deleteGamingFile,
                    onSaveStudyMaterial = mainViewModel::uploadAndSaveStudyMaterial,
                    onDeleteStudyMaterial = mainViewModel::deleteStudyMaterial,
                    onSaveUpdate = mainViewModel::upsertUpdate,
                    onDeleteUpdate = mainViewModel::deleteUpdate,
                    onSaveCategory = mainViewModel::upsertCategory,
                    onDeleteCategory = mainViewModel::deleteCategory,
                    onPublishNotification = { note -> mainViewModel.publishNotification(context, note) },
                    onDeleteNotification = mainViewModel::deleteNotification
                )
            }
        }
    }
}
