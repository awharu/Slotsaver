package nz.co.slotsaver.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import nz.co.slotsaver.ui.screens.GameScreen
import nz.co.slotsaver.ui.screens.GoalsScreen
import nz.co.slotsaver.ui.screens.HistoryScreen
import nz.co.slotsaver.ui.screens.SettingsScreen
import nz.co.slotsaver.ui.theme.GoldDeep
import nz.co.slotsaver.ui.theme.GoldHighlight
import nz.co.slotsaver.ui.theme.GoldPrimary
import nz.co.slotsaver.ui.theme.GoldShadow
import nz.co.slotsaver.ui.theme.OnPrimary
import nz.co.slotsaver.ui.theme.OnSurface
import nz.co.slotsaver.ui.theme.OnSurfaceDim
import nz.co.slotsaver.ui.theme.OnSurfaceMuted
import nz.co.slotsaver.ui.theme.Surface
import nz.co.slotsaver.ui.theme.SurfaceHigh
import nz.co.slotsaver.ui.theme.SurfaceVariant

sealed class SlotSaverDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Game : SlotSaverDestination("game", "Play", Icons.Filled.Casino)
    data object Goals : SlotSaverDestination("goals", "Goals", Icons.Filled.Star)
    data object History : SlotSaverDestination("history", "History", Icons.Filled.History)
    data object Settings : SlotSaverDestination("settings", "Settings", Icons.Filled.Settings)

    companion object {
        val all: List<SlotSaverDestination> = listOf(Game, Goals, History, Settings)
    }
}

@Composable
fun SlotSaverNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Box(modifier = modifier.background(Color.Black)) {
        NavHost(
            navController = navController,
            startDestination = SlotSaverDestination.Game.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(SlotSaverDestination.Game.route) { GameScreen() }
            composable(SlotSaverDestination.Goals.route) { GoalsScreen() }
            composable(SlotSaverDestination.History.route) { HistoryScreen() }
            composable(SlotSaverDestination.Settings.route) { SettingsScreen() }
        }

        // Bottom navigation bar
        BottomNavBar(
            currentRoute = currentRoute,
            onNavigate = { dest ->
                navController.navigate(dest.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (SlotSaverDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(SurfaceVariant, Surface, Color(0xFF0A0508))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(GoldShadow, GoldPrimary, GoldHighlight)
                )
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SlotSaverDestination.all.forEach { dest ->
                NavItem(
                    destination = dest,
                    selected = currentRoute == dest.route,
                    onClick = { onNavigate(dest) }
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    destination: SlotSaverDestination,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = if (selected) GoldHighlight else OnSurfaceMuted
    val bg = if (selected)
        Brush.verticalGradient(
            colors = listOf(GoldDeep.copy(alpha = 0.4f), Color.Transparent)
        )
    else Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color.Transparent)
    )
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = destination.label,
            tint = color
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = destination.label,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}
