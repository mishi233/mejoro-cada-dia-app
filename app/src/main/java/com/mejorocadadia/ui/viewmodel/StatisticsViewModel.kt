package com.mejorocadadia.ui.viewmodel

import android.content.Context
import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mejorocadadia.data.db.SyncEvent
import com.mejorocadadia.data.db.SyncManager
import com.mejorocadadia.domain.models.YearStatistics
import com.mejorocadadia.domain.usecase.statistics.CalculateStatisticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/**
 * Estado de la UI de estadísticas.
 */
data class StatisticsUiState(
    val isLoading: Boolean = true,
    val selectedYear: Int = LocalDate.now().year,
    val statistics: YearStatistics? = null,
    val error: String? = null,
    val exportSuccess: String? = null
)

/**
 * ViewModel para la pantalla de estadísticas.
 * 
 * Todos los cálculos se hacen on-the-fly, no se almacenan resultados.
 * 
 * SINCRONIZACIÓN CON WIDGET:
 * Este ViewModel escucha eventos de SyncManager.syncFlow para refrescar
 * automáticamente cuando hay cambios en los datos desde cualquier origen.
 */
@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val calculateStatisticsUseCase: CalculateStatisticsUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        loadStatistics()
        observeSyncEvents()
    }
    
    /**
     * Escucha eventos de sincronización del widget y otras partes de la app.
     * Cuando hay cambios en datos, recarga las estadísticas.
     */
    private fun observeSyncEvents() {
        viewModelScope.launch {
            SyncManager.syncFlow.collect { event ->
                when (event) {
                    is SyncEvent.DailyRecordChanged,
                    is SyncEvent.GoalChanged,
                    is SyncEvent.GoalsConfirmed,
                    is SyncEvent.RefreshAll -> {
                        // Recargar estadísticas cuando hay cambios
                        loadStatistics()
                    }
                }
            }
        }
    }

    private fun loadStatistics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                val stats = calculateStatisticsUseCase.calculateYearStatistics(
                    _uiState.value.selectedYear
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        statistics = stats
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error al calcular estadísticas"
                    )
                }
            }
        }
    }

    fun selectYear(year: Int) {
        _uiState.update { it.copy(selectedYear = year) }
        loadStatistics()
    }

    /**
     * Exporta las estadísticas a CSV.
     */
    fun exportToCsv() {
        viewModelScope.launch {
            val stats = _uiState.value.statistics ?: return@launch
            
            try {
                val fileName = "mejoro_cada_dia_${stats.year}_${
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                }.csv"
                
                val csvContent = buildString {
                    // Header
                    appendLine("Resumen del Año ${stats.year}")
                    appendLine()
                    
                    // General stats
                    appendLine("Estadísticas Generales")
                    appendLine("Métrica,Valor")
                    appendLine("Cumplimiento Total,${String.format("%.1f", stats.totalFulfillmentPercentage)}%")
                    appendLine("Días Esperados,${stats.totalExpectedDays}")
                    appendLine("Incumplimientos,${stats.totalFailures}")
                    appendLine("Racha Actual,${stats.currentStreak} días")
                    appendLine("Mejor Racha,${stats.bestStreak} días")
                    appendLine()
                    
                    // Per-goal stats
                    appendLine("Estadísticas por Meta")
                    appendLine("Meta,Cumplimiento,Días,Incumplimientos,Racha Actual,Mejor Racha")
                    stats.goalStatistics.forEach { goalStats ->
                        appendLine("\"${goalStats.goal.title}\",${String.format("%.1f", goalStats.fulfillmentPercentage)}%,${goalStats.totalDays},${goalStats.failures},${goalStats.currentStreak},${goalStats.bestStreak}")
                    }
                    appendLine()
                    
                    // Monthly comparison
                    appendLine("Comparación Mensual")
                    appendLine("Mes,Cumplimiento,Incumplimientos")
                    stats.monthlyComparison.forEach { monthly ->
                        appendLine("${monthly.month},${String.format("%.1f", monthly.fulfillmentPercentage)}%,${monthly.failures}")
                    }
                    appendLine()
                    
                    // Most failed goals
                    appendLine("Metas Más Incumplidas")
                    appendLine("Meta,Incumplimientos")
                    stats.mostFailedGoals.forEach { failed ->
                        appendLine("\"${failed.goal.title}\",${failed.failureCount}")
                    }
                }
                
                // Guardar archivo en Downloads
                withContext(Dispatchers.IO) {
                    val downloadsDir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS
                    )
                    val file = File(downloadsDir, fileName)
                    FileWriter(file).use { writer ->
                        writer.write(csvContent)
                    }
                }
                
                _uiState.update {
                    it.copy(exportSuccess = "Archivo exportado: $fileName")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Error al exportar: ${e.message}")
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, exportSuccess = null) }
    }
}

