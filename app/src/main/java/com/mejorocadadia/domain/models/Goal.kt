package com.mejorocadadia.domain.models

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Modelo de dominio para una meta.
 * Representa tanto metas diarias como anuales.
 */
data class Goal(
    val id: String,
    val title: String,
    val description: String? = null,
    val type: GoalType,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val priority: Priority = Priority.MEDIUM,
    val expectedFulfilled: Boolean = true,
    val confirmed: Boolean = false,
    val state: AnnualGoalState = AnnualGoalState.PENDING,
    val targetDate: LocalDate? = null,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    /**
     * Verifica si la meta está activa para una fecha dada.
     */
    fun isActiveOn(date: LocalDate): Boolean {
        if (!confirmed) return false
        if (date.isBefore(startDate)) return false
        return endDate == null || !date.isAfter(endDate)
    }

    /**
     * Verifica si es una meta diaria.
     */
    val isDaily: Boolean get() = type == GoalType.DAILY

    /**
     * Verifica si es una meta anual.
     */
    val isAnnual: Boolean get() = type == GoalType.ANNUAL
}

/**
 * Tipo de meta.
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
 */
enum class AnnualGoalState {
    PENDING,
    COMPLETED,
    ABANDONED
}

/**
 * Estado de cumplimiento de una meta diaria para una fecha específica.
 */
data class DailyGoalStatus(
    val goal: Goal,
    val date: LocalDate,
    val fulfilled: Boolean // true si no hay registro de incumplimiento
)

