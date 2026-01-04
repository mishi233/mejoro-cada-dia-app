package com.mejorocadadia.domain.models

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Modelo de dominio para un registro diario de incumplimiento.
 * 
 * IMPORTANTE: Solo existen registros cuando hay incumplimiento.
 * La existencia de este registro indica que la meta NO fue cumplida.
 */
data class DailyRecord(
    val id: String,
    val goalId: String,
    val date: LocalDate,
    val fulfilled: Boolean = false, // Siempre false cuando existe
    val createdAt: LocalDateTime
)

