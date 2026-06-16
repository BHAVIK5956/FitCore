package com.aurix.fitcore.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aurix.fitcore.data.local.ThemeMode
import com.aurix.fitcore.data.local.ThemePreferenceManager
import com.aurix.fitcore.data.repository.UserProfileRepository
import com.aurix.fitcore.ui.screens.onboarding.OnboardingScreen
import com.aurix.fitcore.ui.screens.dashboard.DashboardScreen
import com.aurix.fitcore.ui.screens.healthanalysis.HealthAnalysisScreen
import com.aurix.fitcore.ui.screens.progress.ProgressScreen
import com.aurix.fitcore.ui.screens.settings.SettingsScreen
import com.aurix.fitcore.presentation.viewmodel.OnboardingViewModel
import com.aurix.fitcore.ui.theme.FitCoreTheme
import dagger.hilt.EntryPoint
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NavGraphEntryPoint {
    fun themePreferenceManager(): ThemePreferenceManager
    fun userProfileRepository(): UserProfileRepository
}

@Composable
fun NavGraph() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val entryPoint = EntryPointAccessors.fromApplication(
        context.applicationContext,
        NavGraphEntryPoint::class.java
    )
    val themeManager = entryPoint.themePreferenceManager()
    val themeMode = runBlocking { themeManager.observeThemeMode().first() }

    // Startup gate: reactively collect the profile from Room (no main-thread blocking).
    // We can't tell "not loaded yet" from "loaded but null" using the value alone, so we
    // track a separate loaded flag that flips true on the first emission.
    val profileRepo = entryPoint.userProfileRepository()
    val profile by profileRepo.getProfile().collectAsStateWithLifecycle(initialValue = null)
    var profileLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        profileRepo.getProfile().collect {
            profileLoaded = true
        }
    }

    FitCoreTheme(themeMode = themeMode) {
        // Wait for Room to emit before deciding where to send the user.
        if (!profileLoaded) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@FitCoreTheme
        }
        val startRoute = if (profile != null && profile!!.name.isNotBlank()) {
            Screen.Dashboard.route
        } else {
            Screen.Onboarding.route
        }
        val navController = rememberNavController()
        val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

        Scaffold(
            bottomBar = {
                val showBottomBar = currentRoute in listOf(
                    Screen.Dashboard.route,
                    Screen.HealthAnalysis.route,
                    Screen.Progress.route,
                    Screen.Settings.route
                )
                if (showBottomBar) {
                    NavigationBar {
                        bottomNavItems.forEach { item ->
                            val selected = currentRoute == item.screen.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startRoute,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Onboarding.route) {
                    OnboardingScreen(
                        onComplete = {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Dashboard.route) {
                    DashboardScreen()
                }
                composable(Screen.HealthAnalysis.route) {
                    HealthAnalysisScreen()
                }
                composable(Screen.Progress.route) {
                    ProgressScreen()
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        onNavigateToOnboarding = {
                            navController.navigate(Screen.Onboarding.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}
