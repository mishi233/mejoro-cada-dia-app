package com.mejorocadadia.domain.usecase.goal

import com.mejorocadadia.domain.repository.GoalRepository
import javax.inject.Inject

/**
 * Caso de uso para eliminar metas.
 */
class DeleteGoalUseCase @Inject constructor(
    private val goalRepository: GoalRepository
) {
    /**
     * Elimina una meta por ID.
     * Los registros diarios asociados se eliminan automáticamente (CASCADE).
     */
    suspend operator fun invoke(goalId: String) {
        goalRepository.deleteGoal(goalId)
    }
}

