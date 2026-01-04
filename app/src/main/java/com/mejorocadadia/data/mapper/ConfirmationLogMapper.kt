package com.mejorocadadia.data.mapper

import com.mejorocadadia.data.db.entities.ConfirmationLogEntity
import com.mejorocadadia.domain.models.ConfirmationLog
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.models.GoalSnapshot
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Mapper para convertir entre entidades Room y modelos de dominio de ConfirmationLog.
 */
object ConfirmationLogMapper {

    private val dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    private val json = Json { ignoreUnknownKeys = true }

    fun toDomain(entity: ConfirmationLogEntity, goals: List<Goal>): ConfirmationLog {
        return ConfirmationLog(
            id = entity.id,
            goals = goals,
            confirmedAt = LocalDateTime.parse(entity.confirmedAt, dateTimeFormatter)
        )
    }

    fun toEntity(log: ConfirmationLog): ConfirmationLogEntity {
        val snapshots = log.goals.map { goal ->
            GoalSnapshot(
                id = goal.id,
                title = goal.title,
                description = goal.description,
                type = goal.type.name,
                startDate = goal.startDate.toString(),
                endDate = goal.endDate?.toString(),
                priority = goal.priority.name,
                state = if (goal.isAnnual) goal.state.name else null,
                targetDate = goal.targetDate?.toString()
            )
        }
        
        return ConfirmationLogEntity(
            id = log.id,
            snapshotJson = json.encodeToString(snapshots),
            confirmedAt = log.confirmedAt.format(dateTimeFormatter)
        )
    }
}

