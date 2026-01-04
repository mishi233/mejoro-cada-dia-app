package com.mejorocadadia.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mejorocadadia.data.db.entities.GoalEntity
import com.mejorocadadia.data.db.entities.GoalType
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones CRUD de metas.
 */
@Dao
interface GoalDao {

    // === QUERIES DE LECTURA ===

    @Query("SELECT * FROM goals ORDER BY priority DESC, createdAt DESC")
    fun getAllGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE type = :type ORDER BY priority DESC, createdAt DESC")
    fun getGoalsByType(type: GoalType): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE type = 'DAILY' AND confirmed = 1 ORDER BY priority DESC")
    fun getActiveDailyGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE type = 'ANNUAL' AND confirmed = 1 ORDER BY priority DESC")
    fun getActiveAnnualGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE confirmed = 0 ORDER BY type, priority DESC")
    fun getUnconfirmedGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE confirmed = 1 ORDER BY type, priority DESC")
    fun getConfirmedGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE id = :goalId")
    suspend fun getGoalById(goalId: String): GoalEntity?

    @Query("SELECT * FROM goals WHERE id = :goalId")
    fun getGoalByIdFlow(goalId: String): Flow<GoalEntity?>

    /**
     * Obtiene las metas diarias activas para una fecha específica.
     * Una meta está activa si la fecha está entre startDate y endDate.
     */
    @Query("""
        SELECT * FROM goals 
        WHERE type = 'DAILY' 
        AND confirmed = 1 
        AND startDate <= :date 
        AND (endDate IS NULL OR endDate >= :date)
        ORDER BY priority DESC
    """)
    fun getActiveDailyGoalsForDate(date: String): Flow<List<GoalEntity>>

    @Query("""
        SELECT * FROM goals 
        WHERE type = 'DAILY' 
        AND confirmed = 1 
        AND startDate <= :date 
        AND (endDate IS NULL OR endDate >= :date)
        ORDER BY priority DESC
    """)
    suspend fun getActiveDailyGoalsForDateSync(date: String): List<GoalEntity>

    @Query("SELECT COUNT(*) FROM goals WHERE confirmed = 0")
    fun countUnconfirmedGoals(): Flow<Int>

    @Query("SELECT COUNT(*) FROM goals WHERE type = 'DAILY' AND confirmed = 1")
    suspend fun countActiveDailyGoals(): Int

    // === OPERACIONES DE ESCRITURA ===

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<GoalEntity>)

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("DELETE FROM goals WHERE id = :goalId")
    suspend fun deleteGoalById(goalId: String)

    /**
     * Confirma todas las metas pendientes de confirmación.
     */
    @Query("UPDATE goals SET confirmed = 1, updatedAt = :timestamp WHERE confirmed = 0")
    suspend fun confirmAllGoals(timestamp: String)

    /**
     * Actualiza el estado de una meta anual.
     */
    @Query("UPDATE goals SET state = :state, updatedAt = :timestamp WHERE id = :goalId AND type = 'ANNUAL'")
    suspend fun updateAnnualGoalState(goalId: String, state: String, timestamp: String)
}

