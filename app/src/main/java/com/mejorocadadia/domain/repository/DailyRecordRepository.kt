package com.mejorocadadia.domain.repository

import com.mejorocadadia.domain.models.DailyRecord
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Interfaz del repositorio de registros diarios.
 * Maneja los registros de incumplimiento de metas.
 */
interface DailyRecordRepository {

    /**
     * Obtiene los registros de una meta específica.
     */
    fun getRecordsByGoal(goalId: String): Flow<List<DailyRecord>>

    /**
     * Obtiene los registros de una fecha específica.
     */
    fun getRecordsForDate(date: LocalDate): Flow<List<DailyRecord>>

    /**
     * Obtiene los registros de una fecha (sync).
     */
    suspend fun getRecordsForDateSync(date: LocalDate): List<DailyRecord>

    /**
     * Obtiene un registro específico.
     */
    suspend fun getRecord(goalId: String, date: LocalDate): DailyRecord?

    /**
     * Obtiene un registro como Flow.
     */
    fun getRecordFlow(goalId: String, date: LocalDate): Flow<DailyRecord?>

    /**
     * Obtiene los registros en un rango de fechas.
     */
    fun getRecordsInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<DailyRecord>>

    /**
     * Obtiene los registros en un rango (sync).
     */
    suspend fun getRecordsInRangeSync(startDate: LocalDate, endDate: LocalDate): List<DailyRecord>

    /**
     * Cuenta los incumplimientos de una meta en un rango.
     */
    suspend fun countFailuresForGoal(goalId: String, startDate: LocalDate, endDate: LocalDate): Int

    /**
     * Cuenta el total de incumplimientos en un rango.
     */
    suspend fun countTotalFailures(startDate: LocalDate, endDate: LocalDate): Int

    /**
     * Obtiene las fechas de incumplimiento de una meta.
     */
    suspend fun getFailureDatesForGoal(goalId: String, startDate: LocalDate, endDate: LocalDate): List<LocalDate>

    /**
     * Obtiene el conteo de incumplimientos por fecha (para heatmap).
     */
    suspend fun getFailureCountsByDate(startDate: LocalDate, endDate: LocalDate): Map<LocalDate, Int>

    /**
     * Obtiene las metas más incumplidas.
     */
    suspend fun getMostFailedGoalIds(startDate: LocalDate, endDate: LocalDate, limit: Int = 5): Map<String, Int>

    /**
     * Marca una meta como incumplida para una fecha.
     * Esta es la operación principal de la app.
     * 
     * @return true si se creó un nuevo registro, false si ya existía (idempotente)
     */
    suspend fun markAsFailed(goalId: String, date: LocalDate): Boolean

    /**
     * Revierte un incumplimiento (marca como cumplida).
     * Solo disponible desde la app, no desde el widget.
     */
    suspend fun markAsFulfilled(goalId: String, date: LocalDate)

    /**
     * Verifica si una meta fue cumplida en una fecha.
     * true = no hay registro de incumplimiento
     */
    suspend fun isFulfilled(goalId: String, date: LocalDate): Boolean
}

