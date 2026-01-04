package com.mejorocadadia.data.mapper

import com.mejorocadadia.data.db.entities.DailyRecordEntity
import com.mejorocadadia.domain.models.DailyRecord
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Mapper para convertir entre entidades Room y modelos de dominio de DailyRecord.
 */
object DailyRecordMapper {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    fun toDomain(entity: DailyRecordEntity): DailyRecord {
        return DailyRecord(
            id = entity.id,
            goalId = entity.goalId,
            date = LocalDate.parse(entity.date, dateFormatter),
            fulfilled = entity.fulfilled,
            createdAt = LocalDateTime.parse(entity.createdAt, dateTimeFormatter)
        )
    }

    fun toEntity(record: DailyRecord): DailyRecordEntity {
        return DailyRecordEntity(
            id = record.id,
            goalId = record.goalId,
            date = record.date.format(dateFormatter),
            fulfilled = record.fulfilled,
            createdAt = record.createdAt.format(dateTimeFormatter)
        )
    }
}

