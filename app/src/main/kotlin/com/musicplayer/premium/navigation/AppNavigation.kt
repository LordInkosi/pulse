package com.musicplayer.premium.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.musicplayer.premium.ui.screens.*

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(navController, startDestination = Home) {
        composable<Home> {
            HomeScreen(
                onNavigateToSearch = { navController.navigateSafe(Search) },
                onNavigateToPlayer = { navController.navigateSafe(Player) },
                onNavigateToLibrary = { navController.navigateSafe(Library) }
            )
        }
        composable<Library> {
            LibraryScreen(
                onNavigateToPlayer = { navController.navigateSafe(Player) }
            )
        }
        composable<Search> {
            SearchScreen(
                onNavigateToPlayer = { navController.navigateSafe(Player) }
            )
        }
        composable<Tools> {
            ToolsScreen(
                onNavigateToPlayer = { navController.navigateSafe(Player) },
                onNavigateToEqualizer = { navController.navigateSafe(Equalizer) },
                onNavigateToTagEditor = { navController.navigateSafe(TagEditor) }
            )
        }
        composable<Settings> {
            SettingsScreen(
                onNavigateToBackup = { }, 
                onNavigateToTools = { navController.navigateSafe(Tools) }
            )
        }
        composable<Player> {
            PlayerScreen(
                onBackClick = { navController.popBackStackSafe() },
                onNavigateToEqualizer = { navController.navigateSafe(Equalizer) }
            )
        }
        // BackupScreen removida
        composable<Equalizer> {
            EqualizerScreen(
                onBackClick = { navController.popBackStackSafe() }
            )
        }
        composable<TagEditor> {
            TagEditorScreen(
                onBackClick = { navController.popBackStackSafe() }
            )
        }
    }
}

private fun NavHostController.navigateSafe(route: Any) {
    try {
        navigate(route)
    } catch (_: Exception) {
    }
}

private fun NavHostController.popBackStackSafe() {
    try {
        popBackStack()
    } catch (_: Exception) {
    }
}
