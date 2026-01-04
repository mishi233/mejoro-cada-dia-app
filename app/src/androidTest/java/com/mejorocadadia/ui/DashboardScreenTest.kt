package com.mejorocadadia.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.mejorocadadia.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Tests de instrumentación para DashboardScreen.
 * 
 * Estos tests verifican la UI y las interacciones del usuario.
 */
@HiltAndroidTest
class DashboardScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun dashboardScreen_displaysTitle() {
        composeTestRule.onNodeWithText("Hoy").assertIsDisplayed()
    }

    @Test
    fun dashboardScreen_displaysEmptyStateWhenNoGoals() {
        // Cuando no hay metas, debe mostrar mensaje vacío
        composeTestRule.onNodeWithText("No hay metas diarias activas para hoy.", substring = true)
            .assertExists()
    }

    @Test
    fun dashboardScreen_navigatesToGoalsTab() {
        // Click en la pestaña de Metas
        composeTestRule.onNodeWithText("Metas").performClick()
        
        // Verificar que estamos en la pantalla de Metas
        composeTestRule.onNodeWithText("Diarias").assertIsDisplayed()
    }

    @Test
    fun dashboardScreen_navigatesToStatisticsTab() {
        // Click en la pestaña de Stats
        composeTestRule.onNodeWithText("Stats").performClick()
        
        // Verificar que estamos en la pantalla de Estadísticas
        composeTestRule.onNodeWithText("Estadísticas", substring = true).assertIsDisplayed()
    }
}

