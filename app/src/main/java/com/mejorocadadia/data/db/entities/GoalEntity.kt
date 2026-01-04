package com.mejorocadadia.data.db.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad Room que representa una meta (diaria o anual).
 * 
 * Filosofía de la app: las metas se consideran cumplidas por defecto.
 * Solo se registra cuando el usuario marca un incumplimiento.
 * 
 * @property id UUID único de la meta
 * @property title Título de la meta
 * @property description Descripción opcional
 * @property type Tipo de meta (DAILY o ANNUAL)
 * @property startDate Fecha de inicio (YYYY-MM-DD)
 * @property endDate Fecha de fin opcional (por defecto 31-dic del año actual para DAILY)
 * @property priority Prioridad de la meta
 * @property expectedFulfilled Si se espera cumplir por defecto (siempre true para esta app)
 * @property confirmed Si la meta ha sido confirmada por el usuario
 * @property state Estado de la meta anual (solo aplica para type=ANNUAL)
 * @property targetDate Fecha objetivo para metas anuales
 * @property createdAt Timestamp ISO de creación
 * @property updatedAt Timestamp ISO de última actualización
 */
@Entity(
    tableName = "goals",
    indices = [
        Index(value = ["type"]),
        Index(value = ["confirmed"]),
        Index(value = ["startDate", "endDate"])
    ]
)
data class GoalEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String? = null,
    val type: GoalType,
    val startDate: String,
    val endDate: String? = null,
    val priority: Priority = Priority.MEDIUM,
    val expectedFulfilled: Boolean = true,
    val confirmed: Boolean = false,
    val state: AnnualGoalState = AnnualGoalState.PENDING,
    val targetDate: String? = null,
    val createdAt: String,
    val updatedAt: String
)

/**
 * Tipo de meta.
 * DAILY: Meta que se repite todos los días
 * ANNUAL: Meta de largo plazo con estado final
 */
enum class GoalType {
    DAILY,
    ANNUAL
}

/**
 * Prioridad de la meta.
 */
enum class Priority {
    LOW,
    MEDIUM,
    HIGH
}

/**
 * Estado de una meta anual.
 * PENDING: En progreso
 * COMPLETED: Completada exitosamente
 * ABANDONED: Abandonada
 */
enum class AnnualGoalState {
    PENDING,
    COMPLETED,
    ABANDONED
}

