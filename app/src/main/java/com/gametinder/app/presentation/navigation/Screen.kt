package com.gametinder.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Discover : Screen("discover", "Свайпы", Icons.Rounded.LocalFireDepartment)
    data object Library : Screen("library", "Профиль", Icons.Rounded.Person)
    data object Settings : Screen("settings", "Настройки", Icons.Rounded.Settings)

    companion object {
        val bottomNavItems = listOf(Discover, Library, Settings)
    }
}
