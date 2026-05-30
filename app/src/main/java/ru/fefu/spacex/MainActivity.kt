package ru.fefu.spacex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import ru.fefu.spacex.ui.collections.*
import ru.fefu.spacex.ui.detail.LaunchDetailScreen
import ru.fefu.spacex.ui.favorite.FavoriteLaunchesScreen
import ru.fefu.spacex.ui.history.HistoryScreen
import ru.fefu.spacex.ui.list.LaunchListScreen
import ru.fefu.spacex.ui.navigation.NavigationItem
import ru.fefu.spacex.ui.notes.NotesScreen
import ru.fefu.spacex.ui.settings.SettingsScreen
import ru.fefu.spacex.ui.settings.SettingsViewModel
import ru.fefu.spacex.ui.theme.SpaceXTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val isDarkTheme by settingsViewModel.isDarkTheme.collectAsState()

            SpaceXTheme(darkTheme = isDarkTheme) {
                SpaceXAdvancedApp()
            }
        }
    }
}

@Composable
fun SpaceXAdvancedApp() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val menuItems = listOf(
        NavigationItem.Launches,
        NavigationItem.Favorites,
        NavigationItem.History,
        NavigationItem.Notes,
        NavigationItem.Collections,
        NavigationItem.Settings
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "SpaceX",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge
                )
                HorizontalDivider()
                menuItems.forEach { item ->
                    NavigationDrawerItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = currentRoute == item.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        NavHost(navController = navController, startDestination = NavigationItem.Launches.route) {
            composable(NavigationItem.Launches.route) {
                LaunchListScreen(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onLaunchClick = { id -> navController.navigate("detail/$id") }
                )
            }
            composable(NavigationItem.Favorites.route) {
                FavoriteLaunchesScreen(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onLaunchClick = { id -> navController.navigate("detail/$id") }
                )
            }
            composable(NavigationItem.History.route) {
                HistoryScreen(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onLaunchClick = { id -> navController.navigate("detail/$id") }
                )
            }
            composable(NavigationItem.Notes.route) {
                NotesScreen(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onLaunchClick = { id -> navController.navigate("detail/$id") }
                )
            }
            composable(NavigationItem.Collections.route) {
                CollectionsScreen(
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onCollectionClick = { id -> navController.navigate("collection_detail/$id") }
                )
            }
            composable(NavigationItem.Settings.route) {
                SettingsScreen(
                    onMenuClick = { scope.launch { drawerState.open() } }
                )
            }
            composable(
                route = "detail/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id").orEmpty()
                LaunchDetailScreen(id = id, onBackClick = { navController.popBackStack() })
            }
            composable(
                route = "collection_detail/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id").orEmpty()
                CollectionDetailScreen(
                    collectionId = id,
                    onBackClick = { navController.popBackStack() },
                    onLaunchClick = { launchId -> navController.navigate("detail/$launchId") }
                )
            }
        }
    }
}