package com.mejorocadadia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mejorocadadia.data.db.SyncEvent
import com.mejorocadadia.data.db.SyncManager
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.models.GoalType
import com.mejorocadadia.domain.models.Priority
import com.mejorocadadia.domain.usecase.goal.CreateGoalUseCase
import com.mejorocadadia.domain.usecase.goal.DeleteGoalUseCase
import com.mejorocadadia.domain.usecase.goal.GetGoalsUseCase
import com.mejorocadadia.domain.usecase.goal.UpdateGoalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * Estado de la UI para gestión de metas.
 */
data class GoalsUiState(
    val isLoading: Boolean = true,
    val dailyGoals: List<Goal> = emptyList(),
    val annualGoals: List<Goal> = emptyList(),
    val selectedGoal: Goal? = null,
    val isEditing: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

/**
 * Estado del formulario de creación/edición de meta.
 */
data class GoalFormState(
    val title: String = "",
    val description: String = "",
    val type: GoalType = GoalType.DAILY,
    val priority: Priority = Priority.MEDIUM,
    val endDate: LocalDate? = null,
    val targetDate: LocalDate? = null
) {
    val isValid: Boolean get() = title.isNotBlank()
}

/**
 * ViewModel para la pantalla de gestión de metas.
 * 
 * SINCRONIZACIÓN CON WIDGET:
 * Este ViewModel escucha eventos de SyncManager.syncFlow para refrescar
 * automáticamente cuando el widget u otra parte de la app modifica datos.
 */
@HiltViewModel
class GoalsViewModel @Inject constructor(
    private val getGoalsUseCase: GetGoalsUseCase,
    private val createGoalUseCase: CreateGoalUseCase,
    private val updateGoalUseCase: UpdateGoalUseCase,
    private val deleteGoalUseCase: DeleteGoalUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalsUiState())
    val uiState: StateFlow<GoalsUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(GoalFormState())
    val formState: StateFlow<GoalFormState> = _formState.asStateFlow()
    
    /**
     * Trigger para forzar recarga de datos cuando hay eventos de sync.
     */
    private val refreshTrigger = MutableStateFlow(0L)

    init {
        loadGoals()
        observeSyncEvents()
    }
    
    /**
     * Escucha eventos de sincronización del widget y otras partes de la app.
     * Cuando hay cambios en metas, fuerza un refresh de la lista.
     */
    private fun observeSyncEvents() {
        viewModelScope.launch {
            SyncManager.syncFlow.collect { event ->
                when (event) {
                    is SyncEvent.GoalChanged,
                    is SyncEvent.GoalsConfirmed,
                    is SyncEvent.RefreshAll -> {
                        // Forzar refresh incrementando el trigger
                        refreshTrigger.value = System.currentTimeMillis()
                    }
                    // DailyRecordChanged no afecta la lista de metas
                    is SyncEvent.DailyRecordChanged -> { }
                }
            }
        }
    }

    private fun loadGoals() {
        viewModelScope.launch {
            combine(
                getGoalsUseCase.getGoalsByType(GoalType.DAILY),
                getGoalsUseCase.getGoalsByType(GoalType.ANNUAL),
                refreshTrigger
            ) { daily, annual, _ ->
                GoalsUiState(
                    isLoading = false,
                    dailyGoals = daily,
                    annualGoals = annual
                )
            }.catch { e ->
                emit(
                    GoalsUiState(
                        isLoading = false,
                        error = e.message
                    )
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    // === Form methods ===
    
    fun updateTitle(title: String) {
        _formState.update { it.copy(title = title) }
    }

    fun updateDescription(description: String) {
        _formState.update { it.copy(description = description) }
    }

    fun updateType(type: GoalType) {
        _formState.update { it.copy(type = type) }
    }

    fun updatePriority(priority: Priority) {
        _formState.update { it.copy(priority = priority) }
    }

    fun updateEndDate(date: LocalDate?) {
        _formState.update { it.copy(endDate = date) }
    }

    fun updateTargetDate(date: LocalDate?) {
        _formState.update { it.copy(targetDate = date) }
    }

    fun resetForm() {
        _formState.value = GoalFormState()
        _uiState.update { it.copy(selectedGoal = null, isEditing = false) }
    }

    fun selectGoalForEdit(goal: Goal) {
        _uiState.update { it.copy(selectedGoal = goal, isEditing = true) }
        _formState.value = GoalFormState(
            title = goal.title,
            description = goal.description ?: "",
            type = goal.type,
            priority = goal.priority,
            endDate = goal.endDate,
            targetDate = goal.targetDate
        )
    }

    // === CRUD operations ===

    fun createGoal() {
        val form = _formState.value
        if (!form.isValid) return

        viewModelScope.launch {
            try {
                when (form.type) {
                    GoalType.DAILY -> createGoalUseCase.createDailyGoal(
                        title = form.title,
                        description = form.description.takeIf { it.isNotBlank() },
                        priority = form.priority,
                        endDate = form.endDate
                    )
                    GoalType.ANNUAL -> createGoalUseCase.createAnnualGoal(
                        title = form.title,
                        description = form.description.takeIf { it.isNotBlank() },
                        priority = form.priority,
                        targetDate = form.targetDate
                    )
                }
                resetForm()
                _uiState.update { it.copy(successMessage = "Meta creada") }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al crear meta") }
            }
        }
    }

    fun updateGoal() {
        val goal = _uiState.value.selectedGoal ?: return
        val form = _formState.value
        if (!form.isValid) return

        viewModelScope.launch {
            try {
                updateGoalUseCase.updateGoal(
                    goalId = goal.id,
                    title = form.title,
                    description = form.description.takeIf { it.isNotBlank() },
                    priority = form.priority,
                    endDate = form.endDate,
                    targetDate = form.targetDate
                )
                resetForm()
                _uiState.update { it.copy(successMessage = "Meta actualizada") }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al actualizar meta") }
            }
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            try {
                deleteGoalUseCase(goalId)
                _uiState.update { it.copy(successMessage = "Meta eliminada") }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al eliminar meta") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}

