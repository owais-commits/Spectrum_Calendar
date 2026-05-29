package com.owais.minimalcalendar.presentation.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.owais.minimalcalendar.presentation.calendar.CalendarScreen
import com.owais.minimalcalendar.presentation.calendar.CalendarViewModel
import com.owais.minimalcalendar.presentation.events.EventEditorScreen
import com.owais.minimalcalendar.presentation.events.EventEditorViewModel
import com.owais.minimalcalendar.presentation.home.HomeScreen
import com.owais.minimalcalendar.presentation.home.HomeViewModel
import com.owais.minimalcalendar.presentation.settings.SettingsScreen
import com.owais.minimalcalendar.presentation.settings.SettingsViewModel
import com.owais.minimalcalendar.presentation.spaces.SpaceDetailScreen
import com.owais.minimalcalendar.presentation.spaces.SpaceDetailViewModel
import com.owais.minimalcalendar.presentation.spaces.SpacesScreen
import com.owais.minimalcalendar.presentation.spaces.SpacesViewModel
import com.owais.minimalcalendar.presentation.todos.TodoEditorScreen
import com.owais.minimalcalendar.presentation.todos.TodoEditorViewModel

private data class BottomDestination(val route: AppRoute, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun MinimalCalendarApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val bottomDestinations = listOf(
        BottomDestination(AppRoute.Home, "Today", Icons.Outlined.Home),
        BottomDestination(AppRoute.Calendar, "Calendar", Icons.Outlined.CalendarToday),
        BottomDestination(AppRoute.Spaces, "Spaces", Icons.Outlined.CheckCircle),
        BottomDestination(AppRoute.Settings, "Settings", Icons.Outlined.Settings)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                bottomDestinations.forEach { destination ->
                    val selected = currentDestination?.hierarchy?.any { it.route == destination.route.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                restoreState = true
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(AppRoute.Home.route) {
                val viewModel: HomeViewModel = hiltViewModel()
                HomeScreen(
                    viewModel = viewModel,
                    onAddEvent = { navController.navigate(AppRoute.EventEditor.create()) },
                    onAddTodo = { navController.navigate(AppRoute.TodoEditor.create()) }
                )
            }
            composable(AppRoute.Calendar.route) {
                val viewModel: CalendarViewModel = hiltViewModel()
                CalendarScreen(
                    viewModel = viewModel,
                    onAddEvent = { navController.navigate(AppRoute.EventEditor.create()) }
                )
            }
            composable(
                route = AppRoute.EventEditor.route,
                arguments = listOf(navArgument("eventId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) {
                val viewModel: EventEditorViewModel = hiltViewModel()
                EventEditorScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = AppRoute.TodoEditor.route,
                arguments = listOf(navArgument("todoId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) {
                val viewModel: TodoEditorViewModel = hiltViewModel()
                TodoEditorScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(AppRoute.Spaces.route) {
                val viewModel: SpacesViewModel = hiltViewModel()
                SpacesScreen(
                    viewModel = viewModel,
                    onSpaceClick = { navController.navigate(AppRoute.SpaceDetail.create(it)) }
                )
            }
            composable(
                route = AppRoute.SpaceDetail.route,
                arguments = listOf(navArgument("spaceId") { type = NavType.LongType })
            ) {
                val viewModel: SpaceDetailViewModel = hiltViewModel()
                SpaceDetailScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onAddTodo = { navController.navigate(AppRoute.TodoEditor.create()) }
                )
            }
            composable(AppRoute.Settings.route) {
                val viewModel: SettingsViewModel = hiltViewModel()
                SettingsScreen(viewModel = viewModel)
            }
        }
    }
}
