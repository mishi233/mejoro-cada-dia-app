package com.mejorocadadia.domain.usecase.goal

import com.mejorocadadia.domain.models.AnnualGoalState
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.models.Priority
import com.mejorocadadia.domain.repository.GoalRepository
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * Caso de uso para actualizar metas.
 */
class UpdateGoalUseCase @Inject constructor(
    private val goalRepository: GoalRepository
) {
    /**
     * Actualiza una meta existente.
     */
    suspend fun updateGoal(
        goalId: String,
        title: String? = null,
        description: String? = null,
        priority: Priority? = null,
        endDate: LocalDate? = null,
        targetDate: LocalDate? = null
    ): Goal? {
        val existingGoal = goalRepository.getGoalById(goalId) ?: return null
        
        val updatedGoal = existingGoal.copy(
            title = title ?: existingGoal.title,
            description = description ?: existingGoal.description,
            priority = priority ?: existingGoal.priority,
            endDate = endDate ?: existingGoal.endDate,
            targetDate = targetDate ?: existingGoal.targetDate,
            updatedAt = LocalDateTime.now()
        )
        
        goalRepository.updateGoal(updatedGoal)
        return updatedGoal
    }

    /**
     * Actualiza el estado de una meta anual.
     */
    suspend fun updateAnnualGoalState(goalId: String, state: AnnualGoalState) {
        goalRepository.updateAnnualGoalState(goalId, state)
    }
}

