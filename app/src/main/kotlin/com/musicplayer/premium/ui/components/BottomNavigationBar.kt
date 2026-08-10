package com.musicplayer.premium.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.musicplayer.premium.navigation.*
import com.musicplayer.premium.core.ui.theme.*

data class NavItem(val route: Any, val label: String, val icon: ImageVector)

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        NavItem(Home, "Início", Icons.Default.Home),
        NavItem(Library(), "Biblioteca", Icons.Default.LibraryMusic),
        NavItem(Search, "Buscar", Icons.Default.Search),
        NavItem(Settings, "Ajustes", Icons.Default.Settings)
    )

    Surface(
        modifier = Modifier
            .border(
                width = 0.5.dp,
                color = PulseTheme.colors.primaryAccent.copy(alpha = 0.3f), // Sem equivalente exato para borda no color palette superior, fallback nativo baseado em primary
                shape = RoundedCornerShape(topStart = PulseSpacing.L, topEnd = PulseSpacing.L)
            ),
        color = PulseTheme.colors.cardBackground,
        tonalElevation = 12.dp
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            modifier = Modifier.height(68.dp)
        ) {
            val navBackStackEntry = navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry.value?.destination

            items.forEach { item ->
                val selected = currentDestination?.hasRoute(item.route::class) == true

                NavigationBarItem(
                    selected = selected,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PulseTheme.colors.primaryAccent,
                        selectedTextColor = PulseTheme.colors.primaryAccent,
                        unselectedIconColor = PulseTheme.colors.textSecondary,
                        unselectedTextColor = PulseTheme.colors.textSecondary,
                        indicatorColor = PulseTheme.colors.primaryAccent.copy(alpha = 0.15f)
                    ),
                    label = {
                        Text(
                            text = item.label,
                            style = PulseTypography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label
                        )
                    }
                )
            }
        }
    }
}

