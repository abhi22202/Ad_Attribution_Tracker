package com.example.eventtracker.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.eventtracker.data.repository.EventRepository
import com.example.eventtracker.ui.queue.QueueScreen
import com.example.eventtracker.ui.queue.QueueViewModel
import com.example.eventtracker.ui.queue.QueueViewModelFactory
import com.example.eventtracker.ui.stats.StatsScreen
import com.example.eventtracker.ui.stats.StatsViewModel
import com.example.eventtracker.ui.stats.StatsViewModelFactory
import com.example.eventtracker.ui.theme.BrandPurple
import com.example.eventtracker.ui.theme.ScreenBackground
import com.example.eventtracker.ui.theme.TextPrimary
import com.example.eventtracker.ui.theme.TextSecondary

private sealed class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Queue : AppDestination("queue", "Queue", Icons.Outlined.FormatListBulleted)
    data object Statistics : AppDestination("statistics", "Statistics", Icons.Outlined.BarChart)
}

private val destinations = listOf(AppDestination.Queue, AppDestination.Statistics)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventTrackerAppShell(
    repository: EventRepository,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val queueViewModel: QueueViewModel = viewModel(factory = QueueViewModelFactory(repository))
    val statsViewModel: StatsViewModel = viewModel(factory = StatsViewModelFactory(repository))

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = ScreenBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Ad Attribution Tracker",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ScreenBackground,
                    titleContentColor = TextPrimary,
                ),
                windowInsets = TopAppBarDefaults.windowInsets,
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                windowInsets = NavigationBarDefaults.windowInsets,
            ) {
                destinations.forEach { dest ->
                    val selected =
                        currentDestination?.hierarchy?.any { it.route == dest.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrandPurple,
                            selectedTextColor = BrandPurple,
                            indicatorColor = BrandPurple.copy(alpha = 0.12f),
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Queue.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            composable(AppDestination.Queue.route) {
                QueueScreen(viewModel = queueViewModel)
            }
            composable(AppDestination.Statistics.route) {
                StatsScreen(viewModel = statsViewModel)
            }
        }
    }
}
