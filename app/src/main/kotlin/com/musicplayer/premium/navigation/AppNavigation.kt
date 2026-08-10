package com.musicplayer.premium.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.musicplayer.premium.ui.screens.*

import androidx.navigation.toRoute

@Composable
fun AppNavigation(navController: NavHostController, onOpenPlayer: () -> Unit = {}) {
    NavHost(navController, startDestination = Home) {
        composable<Home> {
            HomeScreen(
                onNavigateToSearch = { navController.navigateSafe(Search) },
                onNavigateToPlayer = onOpenPlayer,
                onNavigateToLibrary = { filter -> 
                    navController.navigate(Library(filter)) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
        composable<Library> { backStackEntry ->
            val libraryArgs = backStackEntry.toRoute<Library>()
            LibraryScreen(
                initialFilter = libraryArgs.filter,
                onNavigateToPlayer = onOpenPlayer,
                onNavigateToPlaylistDetail = { id -> navController.navigateSafe(PlaylistDetail(id)) }
            )
        }
        composable<PlaylistDetail> { backStackEntry ->
            val args = backStackEntry.toRoute<PlaylistDetail>()
            PlaylistDetailScreen(
                playlistId = args.playlistId,
                onNavigateBack = { navController.popBackStackSafe() },
                onNavigateToPlayer = onOpenPlayer
            )
        }
        composable<Search> {
            SearchScreen(
                onNavigateToPlayer = onOpenPlayer
            )
        }
        composable<Tools> {
            ToolsScreen(
                onNavigateToPlayer = onOpenPlayer,
                onNavigateToEqualizer = { navController.navigateSafe(Equalizer) },
                onNavigateToTagEditor = { navController.navigateSafe(TagEditor) }
            )
        }
        composable<Settings> {
            SettingsScreen(
                onNavigateToTools = { navController.navigateSafe(Tools) }
            )
        }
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
