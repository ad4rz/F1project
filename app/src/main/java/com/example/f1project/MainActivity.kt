package com.example.f1project

import androidx.compose.ui.res.stringResource
import android.net.Uri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.consumeWindowInsets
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.f1project.ui.calendar.CalendarScreen
import com.example.f1project.ui.profile.ConstructorProfileScreen
import com.example.f1project.ui.profile.DriverProfileScreen
import com.example.f1project.ui.results.ResultsListScreen
import com.example.f1project.ui.results.ResultsScreen
import com.example.f1project.ui.season.SeasonViewModel
import com.example.f1project.ui.settings.SettingsScreen
import com.example.f1project.ui.standings.StandingsScreen
import com.example.f1project.ui.start.StartScreen
import com.example.f1project.ui.theme.F1ProjectTheme
import com.example.f1project.ui.theme.F1WindowSize
import com.example.f1project.ui.theme.ThemeViewModel
import com.example.f1project.ui.theme.rememberF1WindowSize
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize

sealed class Screen(val route: String) {
    object Start : Screen("start")
    object Standings : Screen("standings")
    object Calendar : Screen("calendar")
    object ResultsList : Screen("results_list")
    object Settings : Screen("settings")
    object ResultsDetail : Screen("results/{season}/{round}/{sessionType}?location={location}&date={date}")
    object DriverProfile : Screen("driver/{driverId}/{season}")
    object ConstructorProfile : Screen("constructor/{constructorId}/{season}")
}

data class BottomNavItem(val screen: Screen, val label: Int, val icon: ImageVector)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Start, R.string.nav_start, Icons.Default.Home),
    BottomNavItem(Screen.Standings, R.string.nav_standings, Icons.AutoMirrored.Filled.List),
    BottomNavItem(Screen.Calendar, R.string.nav_calendar, Icons.Default.DateRange),
    BottomNavItem(Screen.ResultsList, R.string.nav_results, Icons.Default.CheckCircle),
    BottomNavItem(Screen.Settings, R.string.nav_settings, Icons.Default.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    private val seasonViewModel: SeasonViewModel by viewModels()
    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by themeViewModel.isDarkTheme.collectAsStateWithLifecycle()

            F1ProjectTheme(isDarkTheme = isDarkTheme) {
                val navController = rememberNavController()
                val currentRoute = currentRoute(navController)
                val showNav = bottomNavItems.any { it.screen.route == currentRoute }
                // Na telefonie w pionie: pasek na dole. Na szerszych ekranach
                // (tablet, fold, telefon w poziomie): szyna boczna — nawigacja
                // dopasowuje się do proporcji ekranu zamiast zajmować dolną krawędź.
                val windowSize = rememberF1WindowSize()
                val useNavRail = windowSize != F1WindowSize.COMPACT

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
                        if (showNav && !useNavRail) {
                            F1BottomBar(currentRoute, ::navigate)
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    ) {
                        if (showNav && useNavRail) {
                            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                bottomNavItems.forEach { item ->
                                    NavigationRailItem(
                                        icon = { Icon(item.icon, contentDescription = null) },
                                        label = { Text(stringResource(item.label)) },
                                        selected = currentRoute == item.screen.route,
                                        onClick = { navigate(item.screen.route) },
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
                                    seasonViewModel = seasonViewModel,
                                    onDriverClick = { driverId ->
                                        navController.navigate(
                                            "driver/$driverId/${seasonViewModel.selectedSeason.value}"
                                        )
                                    },
                                    onConstructorClick = { constructorId ->
                                        navController.navigate(
                                            "constructor/$constructorId/${seasonViewModel.selectedSeason.value}"
                                        )
                                    }
                                )
                            }
                            composable(Screen.Calendar.route) {
                                CalendarScreen(seasonViewModel = seasonViewModel)
                            }
                            composable(Screen.ResultsList.route) {
                                ResultsListScreen(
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
                            composable(
                                route = Screen.DriverProfile.route,
                                arguments = listOf(
                                    navArgument("driverId") { type = NavType.StringType },
                                    navArgument("season") { type = NavType.StringType }
                                )
                            ) {
                                DriverProfileScreen(
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                            composable(
                                route = Screen.ConstructorProfile.route,
                                arguments = listOf(
                                    navArgument("constructorId") { type = NavType.StringType },
                                    navArgument("season") { type = NavType.StringType }
                                )
                            ) {
                                ConstructorProfileScreen(
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun F1BottomBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    val labelStyle = if (LocalConfiguration.current.screenWidthDp < 360) MaterialTheme.typography.labelSmall
        else MaterialTheme.typography.labelMedium
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        bottomNavItems.forEach { item ->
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

@Composable
fun currentRoute(navController: NavHostController): String? {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route
}
