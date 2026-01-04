package com.mejorocadadia.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mejorocadadia.data.db.SyncEvent
import com.mejorocadadia.data.db.SyncManager
import com.mejorocadadia.domain.models.AnnualGoalState
import com.mejorocadadia.domain.models.DailyGoalStatus
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.usecase.goal.GetGoalsUseCase
import com.mejorocadadia.domain.usecase.goal.UpdateGoalUseCase
import com.mejorocadadia.domain.usecase.record.MarkGoalFailedUseCase
import com.mejorocadadia.domain.usecase.record.MarkGoalFulfilledUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Fecha límite del reto: 31 de diciembre de 2026.
 * Al alcanzar esta fecha, se debe felicitar al usuario.
 */
private val CHALLENGE_END_DATE = LocalDate.of(2026, 12, 31)

/**
 * Información del tiempo restante hasta el fin del reto.
 */
data class ChallengeCountdown(
    val daysRemaining: Long = 0,
    val totalDays: Long = 0,
    val percentageCompleted: Float = 0f,
    val weeksRemaining: Long = 0,
    val monthsRemaining: Long = 0
)

/**
 * Estado de la UI del Dashboard.
 */
data class DashboardUiState(
    val isLoading: Boolean = true,
    val dailyGoals: List<DailyGoalStatus> = emptyList(),
    val annualGoals: List<Goal> = emptyList(),
    val hasUnconfirmedGoals: Boolean = false,
    val todayDate: LocalDate = LocalDate.now(),
    val error: String? = null,
    // Estado para diálogo de confirmación de meta anual
    val annualGoalToConfirm: Goal? = null,
    // Mensaje de éxito al completar una meta anual
    val successMessage: String? = null,
    // Si el reto ha finalizado (31 dic 2026)
    val isChallengeCompleted: Boolean = false,
    // Información del countdown hasta el fin del reto
    val challengeCountdown: ChallengeCountdown = ChallengeCountdown()
)

/**
 * ViewModel para la pantalla principal (Dashboard).
 * 
 * SINCRONIZACIÓN CON WIDGET:
 * Este ViewModel escucha eventos de SyncManager.syncFlow para refrescar
 * automáticamente cuando el widget u otra parte de la app modifica datos.
 * 
 * ESTRATEGIA:
 * 1. Los Flows de Room se actualizan automáticamente cuando hay cambios
 *    (porque usamos la misma instancia de BD via DatabaseProvider)
 * 2. Adicionalmente, escuchamos SyncManager.syncFlow para forzar refresh
 * 3. El widget se actualiza automáticamente a través de SyncManager
 *    (ya no necesitamos llamar a WidgetUpdater manualmente)
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getGoalsUseCase: GetGoalsUseCase,
    private val markGoalFailedUseCase: MarkGoalFailedUseCase,
    private val markGoalFulfilledUseCase: MarkGoalFulfilledUseCase,
    private val updateGoalUseCase: UpdateGoalUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    /**
     * Trigger para forzar recarga de datos.
     * Se combina con los flows de datos para garantizar refresco.
     */
    private val refreshTrigger = MutableStateFlow(0L)

    init {
        loadDashboard()
        observeSyncEvents()
        checkChallengeStatus()
        calculateChallengeCountdown()
    }
    
    /**
     * Verifica si el reto ha terminado (31 de diciembre de 2026).
     */
    private fun checkChallengeStatus() {
        val today = LocalDate.now()
        if (!today.isBefore(CHALLENGE_END_DATE)) {
            _uiState.update { it.copy(isChallengeCompleted = true) }
        }
    }
    
    /**
     * Calcula el tiempo restante hasta el fin del reto (31 dic 2026).
     * Incluye días, semanas, meses restantes y porcentaje completado del año 2026.
     */
    private fun calculateChallengeCountdown() {
        val today = LocalDate.now()
        val startOfYear2026 = LocalDate.of(2026, 1, 1)
        
        // Días restantes hasta el fin del reto
        val daysRemaining = ChronoUnit.DAYS.between(today, CHALLENGE_END_DATE).coerceAtLeast(0)
        
        // Días totales del año 2026
        val totalDays2026 = ChronoUnit.DAYS.between(startOfYear2026, CHALLENGE_END_DATE)
        
        // Días transcurridos del año 2026 (desde el 1 de enero hasta hoy)
        val daysPassed = if (today.isBefore(startOfYear2026)) {
            0L
        } else {
            ChronoUnit.DAYS.between(startOfYear2026, today).coerceAtMost(totalDays2026)
        }
        
        // Porcentaje del año 2026 completado
        val percentageCompleted = if (totalDays2026 > 0) {
            (daysPassed.toFloat() / totalDays2026.toFloat() * 100f).coerceIn(0f, 100f)
        } else {
            0f
        }
        
        // Semanas y meses restantes
        val weeksRemaining = daysRemaining / 7
        val monthsRemaining = ChronoUnit.MONTHS.between(today, CHALLENGE_END_DATE).coerceAtLeast(0)
        
        _uiState.update { 
            it.copy(
                challengeCountdown = ChallengeCountdown(
                    daysRemaining = daysRemaining,
                    totalDays = totalDays2026,
                    percentageCompleted = percentageCompleted,
                    weeksRemaining = weeksRemaining,
                    monthsRemaining = monthsRemaining
                )
            ) 
        }
    }
    
    /**
     * Escucha eventos de sincronización del widget y otras partes de la app.
     * Cuando hay cambios en datos, fuerza un refresh del dashboard.
     */
    private fun observeSyncEvents() {
        viewModelScope.launch {
            SyncManager.syncFlow.collect { event ->
                when (event) {
                    is SyncEvent.DailyRecordChanged,
                    is SyncEvent.GoalChanged,
                    is SyncEvent.GoalsConfirmed,
                    is SyncEvent.RefreshAll -> {
                        // Forzar refresh incrementando el trigger
                        refreshTrigger.value = System.currentTimeMillis()
                    }
                }
            }
        }
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            // Combinar flujos de datos con el trigger de refresh
            // El refreshTrigger garantiza recarga cuando hay eventos de sync
            combine(
                getGoalsUseCase.getDailyGoalsStatusForToday(),
                getGoalsUseCase.getActiveAnnualGoals(),
                getGoalsUseCase.countUnconfirmedGoals(),
                refreshTrigger
            ) { dailyGoals, annualGoals, unconfirmedCount, _ ->
                DashboardUiState(
                    isLoading = false,
                    dailyGoals = dailyGoals,
                    annualGoals = annualGoals,
                    hasUnconfirmedGoals = unconfirmedCount > 0,
                    todayDate = LocalDate.now()
                )
            }.catch { e ->
                emit(
                    DashboardUiState(
                        isLoading = false,
                        error = e.message ?: "Error al cargar datos"
                    )
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    /**
     * Marca una meta como incumplida para hoy.
     * 
     * La sincronización con el widget es automática a través de SyncManager
     * (el repositorio notifica el cambio y SyncManager actualiza el widget).
     */
    fun markGoalFailed(goalId: String) {
        viewModelScope.launch {
            try {
                markGoalFailedUseCase(goalId)
                // La sincronización ocurre automáticamente en el repositorio
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al marcar meta") }
            }
        }
    }

    /**
     * Revierte un incumplimiento (marca como cumplida).
     * 
     * La sincronización con el widget es automática a través de SyncManager
     * (el repositorio notifica el cambio y SyncManager actualiza el widget).
     */
    fun markGoalFulfilled(goalId: String) {
        viewModelScope.launch {
            try {
                markGoalFulfilledUseCase(goalId)
                // La sincronización ocurre automáticamente en el repositorio
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Error al revertir") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
    
    /**
     * Limpia el mensaje de éxito.
     */
    fun clearSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }
    
    // ============================================
    // METAS ANUALES
    // ============================================
    
    /**
     * Muestra el diálogo de confirmación para marcar una meta anual como cumplida.
     * Las metas anuales requieren confirmación porque solo se pueden cumplir UNA VEZ.
     */
    fun requestAnnualGoalCompletion(goal: Goal) {
        // Solo permitir si la meta está pendiente
        if (goal.state != AnnualGoalState.PENDING) return
        _uiState.update { it.copy(annualGoalToConfirm = goal) }
    }
    
    /**
     * Cancela el diálogo de confirmación de meta anual.
     */
    fun cancelAnnualGoalConfirmation() {
        _uiState.update { it.copy(annualGoalToConfirm = null) }
    }
    
    /**
     * Confirma y marca la meta anual como cumplida.
     * Esta acción es IRREVERSIBLE - las metas anuales solo se cumplen una vez.
     */
    fun confirmAnnualGoalCompletion() {
        val goal = _uiState.value.annualGoalToConfirm ?: return
        
        viewModelScope.launch {
            try {
                // Marcar la meta como completada
                updateGoalUseCase.updateAnnualGoalState(goal.id, AnnualGoalState.COMPLETED)
                
                _uiState.update { 
                    it.copy(
                        annualGoalToConfirm = null,
                        successMessage = "¡Felicidades! Has cumplido: ${goal.title}"
                    ) 
                }
                
                // La sincronización ocurre automáticamente en el repositorio
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        annualGoalToConfirm = null,
                        error = "Error al marcar meta como cumplida"
                    ) 
                }
            }
        }
    }
    
    /**
     * Cierra el diálogo de felicitación por completar el reto.
     */
    fun dismissChallengeCompleted() {
        _uiState.update { it.copy(isChallengeCompleted = false) }
    }
}

