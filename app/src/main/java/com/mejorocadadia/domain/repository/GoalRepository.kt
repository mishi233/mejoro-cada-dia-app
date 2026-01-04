package com.mejorocadadia.domain.repository

import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.models.GoalType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Interfaz del repositorio de metas.
 * Define el contrato para operaciones con metas.
 */
interface GoalRepository {

    /**
     * Obtiene todas las metas.
     */
    fun getAllGoals(): Flow<List<Goal>>

    /**
     * Obtiene metas por tipo.
     */
    fun getGoalsByType(type: GoalType): Flow<List<Goal>>

    /**
     * Obtiene las metas diarias activas (confirmadas).
     */
    fun getActiveDailyGoals(): Flow<List<Goal>>

    /**
     * Obtiene las metas anuales activas (confirmadas).
     */
    fun getActiveAnnualGoals(): Flow<List<Goal>>

    /**
     * Obtiene las metas no confirmadas.
     */
    fun getUnconfirmedGoals(): Flow<List<Goal>>

    /**
     * Obtiene las metas confirmadas.
     */
    fun getConfirmedGoals(): Flow<List<Goal>>

    /**
     * Obtiene una meta por ID.
     */
    suspend fun getGoalById(goalId: String): Goal?

    /**
     * Obtiene una meta por ID como Flow.
     */
    fun getGoalByIdFlow(goalId: String): Flow<Goal?>

    /**
     * Obtiene las metas diarias activas para una fecha específica.
     */
    fun getActiveDailyGoalsForDate(date: LocalDate): Flow<List<Goal>>

    /**
     * Obtiene las metas diarias activas para una fecha (sync).
     */
    suspend fun getActiveDailyGoalsForDateSync(date: LocalDate): List<Goal>

    /**
     * Cuenta las metas no confirmadas.
     */
    fun countUnconfirmedGoals(): Flow<Int>

    /**
     * Crea una nueva meta.
     */
    suspend fun createGoal(goal: Goal)

    /**
     * Actualiza una meta existente.
     */
    suspend fun updateGoal(goal: Goal)

    /**
     * Elimina una meta.
     */
    suspend fun deleteGoal(goalId: String)

    /**
     * Confirma todas las metas pendientes.
     */
    suspend fun confirmAllGoals()

    /**
     * Actualiza el estado de una meta anual.
     */
    suspend fun updateAnnualGoalState(goalId: String, state: com.mejorocadadia.domain.models.AnnualGoalState)
}

