package com.mejorocadadia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mejorocadadia.data.db.SyncEvent
import com.mejorocadadia.data.db.SyncManager
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.usecase.confirmation.ConfirmGoalsUseCase
import com.mejorocadadia.domain.usecase.goal.GetGoalsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Estado de la UI de confirmación.
 */
data class ConfirmationUiState(
    val isLoading: Boolean = true,
    val unconfirmedGoals: List<Goal> = emptyList(),
    val isConfirming: Boolean = false,
    val confirmationSuccess: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel para la pantalla de confirmación de metas.
 * 
 * Esta pantalla es obligatoria antes de que las metas queden activas.
 * Al confirmar, se crea un snapshot inmutable de todas las metas.
 * 
 * SINCRONIZACIÓN CON WIDGET:
 * Este ViewModel escucha eventos de SyncManager.syncFlow para refrescar
 * automáticamente cuando hay cambios en metas desde cualquier origen.
 */
@HiltViewModel
class ConfirmationViewModel @Inject constructor(
    private val getGoalsUseCase: GetGoalsUseCase,
    private val confirmGoalsUseCase: ConfirmGoalsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConfirmationUiState())
    val uiState: StateFlow<ConfirmationUiState> = _uiState.asStateFlow()
    
    /**
     * Trigger para forzar recarga de datos cuando hay eventos de sync.
     */
    private val refreshTrigger = MutableStateFlow(0L)

    init {
        loadUnconfirmedGoals()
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
                    is SyncEvent.RefreshAll -> {
                        // Forzar refresh incrementando el trigger
                        refreshTrigger.value = System.currentTimeMillis()
                    }
                    // GoalsConfirmed y DailyRecordChanged no afectan esta pantalla
                    is SyncEvent.GoalsConfirmed,
                    is SyncEvent.DailyRecordChanged -> { }
                }
            }
        }
    }

    private fun loadUnconfirmedGoals() {
        viewModelScope.launch {
            combine(
                getGoalsUseCase.getUnconfirmedGoals(),
                refreshTrigger
            ) { goals, _ -> goals }
                .catch { e ->
                    emit(emptyList())
                    _uiState.update { it.copy(error = e.message) }
                }
                .collect { goals ->
                    _uiState.update { currentState ->
                        // No actualizar si ya se confirmó exitosamente (evita race condition)
                        if (currentState.confirmationSuccess) {
                            currentState
                        } else {
                            currentState.copy(
                                isLoading = false,
                                unconfirmedGoals = goals
                            )
                        }
                    }
                }
        }
    }

    /**
     * Confirma todas las metas pendientes.
     * 
     * La sincronización con el widget es automática a través de SyncManager
     * (el repositorio notifica el cambio y SyncManager actualiza el widget).
     */
    fun confirmAllGoals() {
        viewModelScope.launch {
            _uiState.update { it.copy(isConfirming = true) }
            
            try {
                confirmGoalsUseCase()
                // La sincronización ocurre automáticamente en el repositorio
                _uiState.update {
                    it.copy(
                        isConfirming = false,
                        confirmationSuccess = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isConfirming = false,
                        error = e.message ?: "Error al confirmar metas"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

