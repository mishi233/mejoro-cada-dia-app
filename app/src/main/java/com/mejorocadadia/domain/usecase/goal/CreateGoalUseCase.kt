package com.mejorocadadia.domain.usecase.goal

import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.models.GoalType
import com.mejorocadadia.domain.models.Priority
import com.mejorocadadia.domain.repository.GoalRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject

/**
 * Caso de uso para crear una nueva meta.
 */
class CreateGoalUseCase @Inject constructor(
    private val goalRepository: GoalRepository
) {
    /**
     * Crea una nueva meta diaria.
     * Por defecto, la fecha de fin es el 31 de diciembre del año actual.
     */
    suspend fun createDailyGoal(
        title: String,
        description: String? = null,
        priority: Priority = Priority.MEDIUM,
        startDate: LocalDate = LocalDate.now(),
        endDate: LocalDate? = null
    ): Goal {
        val now = LocalDateTime.now()
        val actualEndDate = endDate ?: LocalDate.of(LocalDate.now().year, 12, 31)
        
        val goal = Goal(
            id = UUID.randomUUID().toString(),
            title = title,
            description = description,
            type = GoalType.DAILY,
            startDate = startDate,
            endDate = actualEndDate,
            priority = priority,
            expectedFulfilled = true,
            confirmed = false,
            createdAt = now,
            updatedAt = now
        )
        
        goalRepository.createGoal(goal)
        return goal
    }

    /**
     * Crea una nueva meta anual.
     */
    suspend fun createAnnualGoal(
        title: String,
        description: String? = null,
        priority: Priority = Priority.MEDIUM,
        targetDate: LocalDate? = null
    ): Goal {
        val now = LocalDateTime.now()
        
        val goal = Goal(
            id = UUID.randomUUID().toString(),
            title = title,
            description = description,
            type = GoalType.ANNUAL,
            startDate = LocalDate.now(),
            endDate = null,
            priority = priority,
            expectedFulfilled = true,
            confirmed = false,
            targetDate = targetDate,
            createdAt = now,
            updatedAt = now
        )
        
        goalRepository.createGoal(goal)
        return goal
    }
}

