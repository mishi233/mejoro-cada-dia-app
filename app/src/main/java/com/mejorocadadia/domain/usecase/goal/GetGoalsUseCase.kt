package com.mejorocadadia.domain.usecase.goal

import com.mejorocadadia.domain.models.DailyGoalStatus
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.models.GoalType
import com.mejorocadadia.domain.repository.DailyRecordRepository
import com.mejorocadadia.domain.repository.GoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

/**
 * Caso de uso para obtener metas.
 */
class GetGoalsUseCase @Inject constructor(
    private val goalRepository: GoalRepository,
    private val dailyRecordRepository: DailyRecordRepository
) {
    /**
     * Obtiene todas las metas.
     */
    fun getAllGoals(): Flow<List<Goal>> = goalRepository.getAllGoals()

    /**
     * Obtiene las metas diarias activas.
     */
    fun getActiveDailyGoals(): Flow<List<Goal>> = goalRepository.getActiveDailyGoals()

    /**
     * Obtiene las metas anuales activas.
     */
    fun getActiveAnnualGoals(): Flow<List<Goal>> = goalRepository.getActiveAnnualGoals()

    /**
     * Obtiene las metas pendientes de confirmación.
     */
    fun getUnconfirmedGoals(): Flow<List<Goal>> = goalRepository.getUnconfirmedGoals()

    /**
     * Obtiene las metas confirmadas.
     */
    fun getConfirmedGoals(): Flow<List<Goal>> = goalRepository.getConfirmedGoals()

    /**
     * Obtiene una meta por ID.
     */
    suspend fun getGoalById(goalId: String): Goal? = goalRepository.getGoalById(goalId)

    /**
     * Cuenta las metas pendientes de confirmación.
     */
    fun countUnconfirmedGoals(): Flow<Int> = goalRepository.countUnconfirmedGoals()

    /**
     * Obtiene las metas diarias activas para hoy con su estado de cumplimiento.
     */
    fun getDailyGoalsStatusForToday(): Flow<List<DailyGoalStatus>> {
        val today = LocalDate.now()
        return getDailyGoalsStatusForDate(today)
    }

    /**
     * Obtiene las metas diarias activas para una fecha con su estado de cumplimiento.
     */
    fun getDailyGoalsStatusForDate(date: LocalDate): Flow<List<DailyGoalStatus>> {
        val goalsFlow = goalRepository.getActiveDailyGoalsForDate(date)
        val recordsFlow = dailyRecordRepository.getRecordsForDate(date)

        return combine(goalsFlow, recordsFlow) { goals, records ->
            val failedGoalIds = records.map { it.goalId }.toSet()
            
            goals.map { goal ->
                DailyGoalStatus(
                    goal = goal,
                    date = date,
                    fulfilled = goal.id !in failedGoalIds
                )
            }
        }
    }

    /**
     * Obtiene metas por tipo.
     */
    fun getGoalsByType(type: GoalType): Flow<List<Goal>> = goalRepository.getGoalsByType(type)
}

