package com.mejorocadadia.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad Room que representa un registro diario de incumplimiento.
 * 
 * LÓGICA CLAVE: Esta tabla solo contiene registros de INCUMPLIMIENTOS.
 * La ausencia de un registro para una fecha específica significa que
 * la meta fue cumplida ese día.
 * 
 * Este diseño minimalista reduce el almacenamiento y simplifica las consultas,
 * ya que solo se crean registros cuando hay algo que registrar (un fallo).
 * 
 * @property id UUID único del registro
 * @property goalId ID de la meta asociada
 * @property date Fecha del registro (YYYY-MM-DD)
 * @property fulfilled Siempre será false cuando existe un registro (incumplimiento)
 * @property createdAt Timestamp ISO de creación
 */
@Entity(
    tableName = "daily_records",
    foreignKeys = [
        ForeignKey(
            entity = GoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["goalId", "date"], unique = true),
        Index(value = ["date"]),
        Index(value = ["goalId"])
    ]
)
data class DailyRecordEntity(
    @PrimaryKey
    val id: String,
    val goalId: String,
    val date: String, // YYYY-MM-DD
    val fulfilled: Boolean = false, // Siempre false cuando existe el registro
    val createdAt: String
)

