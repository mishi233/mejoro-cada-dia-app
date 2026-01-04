package com.mejorocadadia.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mejorocadadia.ui.screens.*
import com.mejorocadadia.ui.theme.*

/**
 * Items de la barra de navegación inferior.
 * 
 * Usa íconos outline para no seleccionados y rounded para seleccionados.
 */
sealed class BottomNavItem(
    val route: String,
    val iconOutlined: ImageVector,
    val iconFilled: ImageVector,
    val label: String
) {
    data object Dashboard : BottomNavItem(
        NavRoutes.Dashboard.route,
        Icons.Outlined.Home,
        Icons.Rounded.Home,
        "Inicio"
    )
    data object Goals : BottomNavItem(
        NavRoutes.Goals.route,
        Icons.Outlined.CheckCircle,
        Icons.Rounded.CheckCircle,
        "Metas"
    )
    data object Statistics : BottomNavItem(
        NavRoutes.Statistics.route,
        Icons.Outlined.BarChart,
        Icons.Rounded.BarChart,
        "Stats"
    )
    data object Settings : BottomNavItem(
        NavRoutes.Settings.route,
        Icons.Outlined.Settings,
        Icons.Rounded.Settings,
        "Ajustes"
    )
}

private val bottomNavItems = listOf(
    BottomNavItem.Dashboard,
    BottomNavItem.Goals,
    BottomNavItem.Statistics,
    BottomNavItem.Settings
)

/**
 * NavHost principal de la aplicación.
 * 
 * Navegación moderna con:
 * - Bottom bar con íconos dinámicos
 * - Transiciones animadas entre pantallas
 * - Diseño limpio y minimalista
 */
@Composable
fun MejoroNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Determinar si mostrar bottom bar
    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    modifier = Modifier
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                            ambientColor = Shadow,
                            spotColor = Shadow
                        ),
                    containerColor = NavBarBackground,
                    tonalElevation = 0.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.iconFilled else item.iconOutlined,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Primary,
                                selectedTextColor = Primary,
                                unselectedIconColor = NavItemInactive,
                                unselectedTextColor = NavItemInactive,
                                indicatorColor = PrimaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.Dashboard.route,
            modifier = Modifier.padding(paddingValues),
            enterTransition = {
                fadeIn(animationSpec = tween(MejoroAnimations.DURATION_SHORT)) +
                    slideInVertically(
                        animationSpec = tween(MejoroAnimations.DURATION_SHORT),
                        initialOffsetY = { it / 20 }
                    )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(MejoroAnimations.DURATION_SHORT))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(MejoroAnimations.DURATION_SHORT))
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(MejoroAnimations.DURATION_SHORT)) +
                    slideOutVertically(
                        animationSpec = tween(MejoroAnimations.DURATION_SHORT),
                        targetOffsetY = { it / 20 }
                    )
            }
        ) {
            composable(NavRoutes.Dashboard.route) {
                DashboardScreen(
                    onNavigateToConfirmation = {
                        navController.navigate(NavRoutes.Confirmation.route)
                    }
                )
            }

            composable(NavRoutes.Goals.route) {
                GoalsScreen(
                    onNavigateToCreateGoal = {
                        navController.navigate(NavRoutes.CreateGoal.route)
                    }
                )
            }

            composable(
                route = NavRoutes.CreateGoal.route,
                enterTransition = {
                    fadeIn(animationSpec = tween(MejoroAnimations.DURATION_MEDIUM)) +
                        slideInVertically(
                            animationSpec = tween(MejoroAnimations.DURATION_MEDIUM),
                            initialOffsetY = { it / 4 }
                        )
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(MejoroAnimations.DURATION_SHORT))
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(MejoroAnimations.DURATION_MEDIUM)) +
                        slideOutVertically(
                            animationSpec = tween(MejoroAnimations.DURATION_MEDIUM),
                            targetOffsetY = { it / 4 }
                        )
                }
            ) {
                CreateGoalScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = NavRoutes.Confirmation.route,
                enterTransition = {
                    fadeIn(animationSpec = tween(MejoroAnimations.DURATION_MEDIUM)) +
                        slideInVertically(
                            animationSpec = tween(MejoroAnimations.DURATION_MEDIUM),
                            initialOffsetY = { it / 4 }
                        )
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(MejoroAnimations.DURATION_MEDIUM)) +
                        slideOutVertically(
                            animationSpec = tween(MejoroAnimations.DURATION_MEDIUM),
                            targetOffsetY = { it / 4 }
                        )
                }
            ) {
                ConfirmationScreen(
                    onConfirmationComplete = {
                        navController.popBackStack(NavRoutes.Dashboard.route, inclusive = false)
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.Statistics.route) {
                StatisticsScreen()
            }

            composable(NavRoutes.Settings.route) {
                SettingsScreen()
            }
        }
    }
}
