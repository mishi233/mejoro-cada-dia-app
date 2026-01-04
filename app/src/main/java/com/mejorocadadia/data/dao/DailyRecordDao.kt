package com.mejorocadadia.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mejorocadadia.data.db.entities.DailyRecordEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones con registros diarios de incumplimiento.
 * 
 * RECORDATORIO: Solo existen registros cuando hay incumplimiento.
 * La ausencia de un registro para una fecha = meta cumplida.
 */
@Dao
interface DailyRecordDao {

    // === QUERIES DE LECTURA ===

    @Query("SELECT * FROM daily_records WHERE goalId = :goalId ORDER BY date DESC")
    fun getRecordsByGoal(goalId: String): Flow<List<DailyRecordEntity>>

    @Query("SELECT * FROM daily_records WHERE date = :date")
    fun getRecordsForDate(date: String): Flow<List<DailyRecordEntity>>

    @Query("SELECT * FROM daily_records WHERE date = :date")
    suspend fun getRecordsForDateSync(date: String): List<DailyRecordEntity>

    @Query("SELECT * FROM daily_records WHERE goalId = :goalId AND date = :date LIMIT 1")
    suspend fun getRecord(goalId: String, date: String): DailyRecordEntity?

    @Query("SELECT * FROM daily_records WHERE goalId = :goalId AND date = :date LIMIT 1")
    fun getRecordFlow(goalId: String, date: String): Flow<DailyRecordEntity?>

    /**
     * Obtiene todos los incumplimientos para un rango de fechas.
     * Útil para calcular estadísticas anuales o mensuales.
     */
    @Query("""
        SELECT * FROM daily_records 
        WHERE date >= :startDate AND date <= :endDate
        ORDER BY date ASC
    """)
    fun getRecordsInRange(startDate: String, endDate: String): Flow<List<DailyRecordEntity>>

    @Query("""
        SELECT * FROM daily_records 
        WHERE date >= :startDate AND date <= :endDate
        ORDER BY date ASC
    """)
    suspend fun getRecordsInRangeSync(startDate: String, endDate: String): List<DailyRecordEntity>

    /**
     * Cuenta los incumplimientos para una meta específica en un rango de fechas.
     */
    @Query("""
        SELECT COUNT(*) FROM daily_records 
        WHERE goalId = :goalId AND date >= :startDate AND date <= :endDate
    """)
    suspend fun countFailuresForGoal(goalId: String, startDate: String, endDate: String): Int

    /**
     * Cuenta el total de incumplimientos en un rango de fechas.
     */
    @Query("""
        SELECT COUNT(*) FROM daily_records 
        WHERE date >= :startDate AND date <= :endDate
    """)
    suspend fun countTotalFailures(startDate: String, endDate: String): Int

    /**
     * Obtiene las fechas con incumplimientos ordenadas (para cálculo de streaks).
     */
    @Query("""
        SELECT DISTINCT date FROM daily_records 
        WHERE goalId = :goalId AND date >= :startDate AND date <= :endDate
        ORDER BY date DESC
    """)
    suspend fun getFailureDatesForGoal(goalId: String, startDate: String, endDate: String): List<String>

    /**
     * Obtiene el conteo de incumplimientos por fecha (para heatmap).
     */
    @Query("""
        SELECT date, COUNT(*) as count FROM daily_records 
        WHERE date >= :startDate AND date <= :endDate
        GROUP BY date
        ORDER BY date ASC
    """)
    suspend fun getFailureCountsByDate(startDate: String, endDate: String): List<DateFailureCount>

    /**
     * Obtiene las metas más incumplidas.
     */
    @Query("""
        SELECT goalId, COUNT(*) as count FROM daily_records 
        WHERE date >= :startDate AND date <= :endDate
        GROUP BY goalId
        ORDER BY count DESC
        LIMIT :limit
    """)
    suspend fun getMostFailedGoals(startDate: String, endDate: String, limit: Int = 5): List<GoalFailureCount>

    // === OPERACIONES DE ESCRITURA ===

    /**
     * Inserta un registro de incumplimiento.
     * IGNORE para idempotencia: si ya existe, no hace nada.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRecord(record: DailyRecordEntity): Long

    /**
     * Elimina un registro de incumplimiento (revertir incumplimiento).
     * Esto efectivamente marca la meta como cumplida para ese día.
     */
    @Query("DELETE FROM daily_records WHERE goalId = :goalId AND date = :date")
    suspend fun deleteRecord(goalId: String, date: String)

    @Query("DELETE FROM daily_records WHERE goalId = :goalId")
    suspend fun deleteAllRecordsForGoal(goalId: String)
}

/**
 * Data class para el conteo de fallos por fecha (usado en heatmap).
 */
data class DateFailureCount(
    val date: String,
    val count: Int
)

/**
 * Data class para el conteo de fallos por meta.
 */
data class GoalFailureCount(
    val goalId: String,
    val count: Int
)

