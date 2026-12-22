package com.example.f1project

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.f1project.ui.calendar.CalendarScreen
import com.example.f1project.ui.profile.ProfileScreen
import com.example.f1project.ui.profile.ProfileViewModel
import com.example.f1project.ui.results.ResultsListScreen
import com.example.f1project.ui.results.ResultsScreen
import com.example.f1project.ui.season.ScheduleViewModel
import com.example.f1project.ui.season.SeasonViewModel
import com.example.f1project.ui.settings.SettingsScreen
import com.example.f1project.ui.standings.StandingsScreen
import com.example.f1project.ui.standings.StandingsViewModel
import com.example.f1project.ui.start.StartScreen
import com.example.f1project.ui.theme.F1ProjectTheme
import com.example.f1project.ui.theme.F1WindowSize
import com.example.f1project.ui.theme.LocalF1WindowSize
import com.example.f1project.ui.theme.ThemeViewModel
import com.example.f1project.ui.theme.windowWidth

private enum class Screen(val route: String) {
    Start("start"),
    Standings("standings"),
    Calendar("calendar"),
    ResultsList("results_list"),
    Settings("settings"),
    ResultsDetail("results/{season}/{round}/{sessionType}?location={location}&date={date}"),
    DriverProfile("driver/{driverId}/{season}"),
    ConstructorProfile("constructor/{constructorId}/{season}"),
}

private data class NavItem(val screen: Screen, val label: Int, val icon: ImageVector)

private val navItems = listOf(
    NavItem(Screen.Start, R.string.nav_start, Icons.Default.Home),
    NavItem(Screen.Standings, R.string.nav_standings, Icons.AutoMirrored.Filled.List),
    NavItem(Screen.Calendar, R.string.nav_calendar, Icons.Default.DateRange),
    NavItem(Screen.ResultsList, R.string.nav_results, Icons.Default.CheckCircle),
    NavItem(Screen.Settings, R.string.nav_settings, Icons.Default.Settings)
)

class MainActivity : ComponentActivity() {

    private val seasonViewModel: SeasonViewModel by viewModels()
    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as F1App
        setContent {
            val isDarkTheme by themeViewModel.isDarkTheme.collectAsStateWithLifecycle()

            F1ProjectTheme(isDarkTheme = isDarkTheme) {
                F1Navigation(app, seasonViewModel, themeViewModel)
            }
        }
    }
}

@Composable
private fun F1Navigation(app: F1App, seasonViewModel: SeasonViewModel, themeViewModel: ThemeViewModel) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    val showNav = navItems.any { it.screen.route == currentRoute }
    val useRail = LocalF1WindowSize.current != F1WindowSize.COMPACT

    fun navigate(route: String) {
        if (navController.currentDestination?.route == route) return
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            // Po popUpTo Start jest już na wierzchu stosu.
            restoreState = route != Screen.Start.route
        }
    }

    Scaffold(
        bottomBar = {
            if (showNav && !useRail) F1BottomBar(currentRoute, ::navigate)
        }
    ) { padding ->
        Row(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            if (showNav && useRail) F1NavRail(currentRoute, ::navigate)
            F1NavHost(navController, app, seasonViewModel, themeViewModel)
        }
    }
}

@Composable
private fun F1NavHost(
    navController: NavHostController,
    app: F1App,
    seasonViewModel: SeasonViewModel,
    themeViewModel: ThemeViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Start.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Screen.Start.route) {
            StartScreen()
        }
        composable(Screen.Standings.route) {
            StandingsScreen(
                viewModel = viewModel { StandingsViewModel(app.repository) },
                seasonViewModel = seasonViewModel,
                onDriverClick = { driverId ->
                    navController.navigate(
                        "driver/${Uri.encode(driverId)}/${seasonViewModel.selectedSeason.value}"
                    )
                },
                onConstructorClick = { constructorId ->
                    navController.navigate(
                        "constructor/${Uri.encode(constructorId)}/${seasonViewModel.selectedSeason.value}"
                    )
                }
            )
        }
        composable(Screen.Calendar.route) {
            CalendarScreen(
                seasonViewModel = seasonViewModel,
                viewModel = viewModel { ScheduleViewModel(app.repository) }
            )
        }
        composable(Screen.ResultsList.route) {
            ResultsListScreen(
                viewModel = viewModel { ScheduleViewModel(app.repository, resultsOnly = true) },
                seasonViewModel = seasonViewModel,
                onSessionClick = { season, round, sessionType, location, date ->
                    navController.navigate(
                        "results/$season/$round/$sessionType?location=${Uri.encode(location)}" +
                            (date?.let { "&date=${Uri.encode(it)}" } ?: "")
                    )
                }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(themeViewModel = themeViewModel)
        }
        composable(
            route = Screen.ResultsDetail.route,
            arguments = listOf(
                navArgument("season") { type = NavType.StringType },
                navArgument("round") { type = NavType.StringType },
                navArgument("sessionType") { type = NavType.StringType },
                navArgument("location") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("date") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            ResultsScreen(onNavigateBack = { navController.popBackStack() })
        }
        listOf(Screen.DriverProfile, Screen.ConstructorProfile).forEach { screen ->
            composable(screen.route) {
                ProfileScreen(
                    viewModel = viewModel {
                        ProfileViewModel(app.repository, app.openF1Repository, createSavedStateHandle())
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun F1NavRail(currentRoute: String?, onNavigate: (String) -> Unit) {
    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
        navItems.forEach { item ->
            NavigationRailItem(
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(stringResource(item.label)) },
                selected = currentRoute == item.screen.route,
                onClick = { onNavigate(item.screen.route) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

@Composable
private fun F1BottomBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    val labelStyle = if (windowWidth() < 360.dp) MaterialTheme.typography.labelSmall
        else MaterialTheme.typography.labelMedium
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        navItems.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = null) },
                label = {
                    Text(stringResource(item.label), style = labelStyle, textAlign = TextAlign.Center)
                },
                selected = currentRoute == item.screen.route,
                onClick = { onNavigate(item.screen.route) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}
