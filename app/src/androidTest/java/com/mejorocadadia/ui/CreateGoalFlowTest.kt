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
 * Tests de instrumentación para el flujo de creación de metas.
 */
@HiltAndroidTest
class CreateGoalFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun createGoalFlow_navigatesToCreateScreen() {
        // Navegar a Metas
        composeTestRule.onNodeWithText("Metas").performClick()
        
        // Click en FAB de crear
        composeTestRule.onNodeWithContentDescription("Crear meta").performClick()
        
        // Verificar que estamos en la pantalla de crear
        composeTestRule.onNodeWithText("Nueva Meta").assertIsDisplayed()
    }

    @Test
    fun createGoalFlow_showsFormFields() {
        // Navegar a crear meta
        composeTestRule.onNodeWithText("Metas").performClick()
        composeTestRule.onNodeWithContentDescription("Crear meta").performClick()
        
        // Verificar que los campos del formulario están presentes
        composeTestRule.onNodeWithText("Título").assertIsDisplayed()
        composeTestRule.onNodeWithText("Descripción (opcional)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tipo de Meta").assertIsDisplayed()
        composeTestRule.onNodeWithText("Prioridad").assertIsDisplayed()
    }

    @Test
    fun createGoalFlow_canSelectGoalType() {
        // Navegar a crear meta
        composeTestRule.onNodeWithText("Metas").performClick()
        composeTestRule.onNodeWithContentDescription("Crear meta").performClick()
        
        // Seleccionar tipo Anual
        composeTestRule.onNodeWithText("Anual").performClick()
        
        // Verificar que está seleccionado (el chip debe estar en estado selected)
        composeTestRule.onNodeWithText("Anual").assertIsSelected()
    }

    @Test
    fun createGoalFlow_canSelectPriority() {
        // Navegar a crear meta
        composeTestRule.onNodeWithText("Metas").performClick()
        composeTestRule.onNodeWithContentDescription("Crear meta").performClick()
        
        // Seleccionar prioridad Alta
        composeTestRule.onNodeWithText("Alta").performClick()
        
        // Verificar que está seleccionado
        composeTestRule.onNodeWithText("Alta").assertIsSelected()
    }

    @Test
    fun createGoalFlow_createButtonDisabledWithoutTitle() {
        // Navegar a crear meta
        composeTestRule.onNodeWithText("Metas").performClick()
        composeTestRule.onNodeWithContentDescription("Crear meta").performClick()
        
        // El botón de crear debe estar deshabilitado sin título
        composeTestRule.onNodeWithText("Crear Meta").assertIsNotEnabled()
    }

    @Test
    fun createGoalFlow_createButtonEnabledWithTitle() {
        // Navegar a crear meta
        composeTestRule.onNodeWithText("Metas").performClick()
        composeTestRule.onNodeWithContentDescription("Crear meta").performClick()
        
        // Escribir título
        composeTestRule.onNodeWithText("Título").performTextInput("Mi nueva meta")
        
        // El botón de crear debe estar habilitado
        composeTestRule.onNodeWithText("Crear Meta").assertIsEnabled()
    }
}

