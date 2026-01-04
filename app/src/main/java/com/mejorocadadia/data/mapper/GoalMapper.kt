package com.mejorocadadia.data.mapper

import com.mejorocadadia.data.db.entities.AnnualGoalState as EntityAnnualGoalState
import com.mejorocadadia.data.db.entities.GoalEntity
import com.mejorocadadia.data.db.entities.GoalType as EntityGoalType
import com.mejorocadadia.data.db.entities.Priority as EntityPriority
import com.mejorocadadia.domain.models.AnnualGoalState
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.models.GoalType
import com.mejorocadadia.domain.models.Priority
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Mapper para convertir entre entidades Room y modelos de dominio de Goal.
 */
object GoalMapper {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    fun toDomain(entity: GoalEntity): Goal {
        return Goal(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            type = entity.type.toDomain(),
            startDate = LocalDate.parse(entity.startDate, dateFormatter),
            endDate = entity.endDate?.let { LocalDate.parse(it, dateFormatter) },
            priority = entity.priority.toDomain(),
            expectedFulfilled = entity.expectedFulfilled,
            confirmed = entity.confirmed,
            state = entity.state.toDomain(),
            targetDate = entity.targetDate?.let { LocalDate.parse(it, dateFormatter) },
            createdAt = LocalDateTime.parse(entity.createdAt, dateTimeFormatter),
            updatedAt = LocalDateTime.parse(entity.updatedAt, dateTimeFormatter)
        )
    }

    fun toEntity(goal: Goal): GoalEntity {
        return GoalEntity(
            id = goal.id,
            title = goal.title,
            description = goal.description,
            type = goal.type.toEntity(),
            startDate = goal.startDate.format(dateFormatter),
            endDate = goal.endDate?.format(dateFormatter),
            priority = goal.priority.toEntity(),
            expectedFulfilled = goal.expectedFulfilled,
            confirmed = goal.confirmed,
            state = goal.state.toEntity(),
            targetDate = goal.targetDate?.format(dateFormatter),
            createdAt = goal.createdAt.format(dateTimeFormatter),
            updatedAt = goal.updatedAt.format(dateTimeFormatter)
        )
    }

    // Extension functions para conversión de enums
    private fun EntityGoalType.toDomain(): GoalType = when (this) {
        EntityGoalType.DAILY -> GoalType.DAILY
        EntityGoalType.ANNUAL -> GoalType.ANNUAL
    }

    private fun GoalType.toEntity(): EntityGoalType = when (this) {
        GoalType.DAILY -> EntityGoalType.DAILY
        GoalType.ANNUAL -> EntityGoalType.ANNUAL
    }

    private fun EntityPriority.toDomain(): Priority = when (this) {
        EntityPriority.LOW -> Priority.LOW
        EntityPriority.MEDIUM -> Priority.MEDIUM
        EntityPriority.HIGH -> Priority.HIGH
    }

    private fun Priority.toEntity(): EntityPriority = when (this) {
        Priority.LOW -> EntityPriority.LOW
        Priority.MEDIUM -> EntityPriority.MEDIUM
        Priority.HIGH -> EntityPriority.HIGH
    }

    private fun EntityAnnualGoalState.toDomain(): AnnualGoalState = when (this) {
        EntityAnnualGoalState.PENDING -> AnnualGoalState.PENDING
        EntityAnnualGoalState.COMPLETED -> AnnualGoalState.COMPLETED
        EntityAnnualGoalState.ABANDONED -> AnnualGoalState.ABANDONED
    }

    private fun AnnualGoalState.toEntity(): EntityAnnualGoalState = when (this) {
        AnnualGoalState.PENDING -> EntityAnnualGoalState.PENDING
        AnnualGoalState.COMPLETED -> EntityAnnualGoalState.COMPLETED
        AnnualGoalState.ABANDONED -> EntityAnnualGoalState.ABANDONED
    }
}

