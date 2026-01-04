package com.mejorocadadia.ui.navigation

/**
 * Rutas de navegación de la aplicación.
 */
sealed class NavRoutes(val route: String) {
    data object Onboarding : NavRoutes("onboarding")
    data object Dashboard : NavRoutes("dashboard")
    data object Goals : NavRoutes("goals")
    data object CreateGoal : NavRoutes("create_goal")
    data object EditGoal : NavRoutes("edit_goal/{goalId}") {
        fun createRoute(goalId: String) = "edit_goal/$goalId"
    }
    data object Confirmation : NavRoutes("confirmation")
    data object Statistics : NavRoutes("statistics")
    data object Settings : NavRoutes("settings")
}

