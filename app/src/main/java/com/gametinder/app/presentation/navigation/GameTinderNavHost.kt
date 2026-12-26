package com.gametinder.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gametinder.app.presentation.discover.DiscoverScreen
import com.gametinder.app.presentation.discover.DiscoverViewModel
import com.gametinder.app.presentation.library.LibraryScreen
import com.gametinder.app.presentation.library.LibraryViewModel
import com.gametinder.app.presentation.settings.SettingsScreen
import com.gametinder.app.presentation.settings.SettingsViewModel
import com.gametinder.app.presentation.theme.GameTinderColors
import org.koin.androidx.compose.koinViewModel

@Composable
fun GameTinderNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val navigateToSettings: () -> Unit = {
        navController.navigate(Screen.Settings.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = GameTinderColors.Background,
        bottomBar = {
            NavigationBar(
                containerColor = GameTinderColors.Surface,
                contentColor = GameTinderColors.TextPrimary
            ) {
                Screen.bottomNavItems.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GameTinderColors.FlameCoral,
                            selectedTextColor = GameTinderColors.FlameCoral,
                            indicatorColor = GameTinderColors.FlameCoral.copy(alpha = 0.16f),
                            unselectedIconColor = GameTinderColors.TextMuted,
                            unselectedTextColor = GameTinderColors.TextMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Discover.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Discover.route) {
                val vm: DiscoverViewModel = koinViewModel()
                DiscoverScreen(
                    viewModel = vm,
                    onNavigateToSettings = navigateToSettings
                )
            }
            composable(Screen.Library.route) {
                val vm: LibraryViewModel = koinViewModel()
                LibraryScreen(
                    viewModel = vm,
                    onNavigateToSettings = navigateToSettings
                )
            }
            composable(Screen.Settings.route) {
                val vm: SettingsViewModel = koinViewModel()
                SettingsScreen(viewModel = vm)
            }
        }
    }
}
