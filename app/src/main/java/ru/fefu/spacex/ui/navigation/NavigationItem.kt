package ru.fefu.spacex.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavigationItem(val route: String, val title: String, val icon: ImageVector) {
    data object Launches : NavigationItem("list", "Запуски", Icons.Default.RocketLaunch)
    data object Favorites : NavigationItem("favorites", "Избранное", Icons.Default.Star)
    data object History : NavigationItem("history", "История", Icons.Default.History)
    data object Notes : NavigationItem("notes", "Заметки", Icons.Default.Description)
    data object Collections : NavigationItem("collections", "Коллекции", Icons.Default.Folder)
    data object Settings : NavigationItem("settings", "Настройки", Icons.Default.Settings)
}