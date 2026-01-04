package com.mejorocadadia.domain.models

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

/**
 * Modelo de dominio para un log de confirmación.
 * Contiene un snapshot inmutable de las metas confirmadas.
 */
data class ConfirmationLog(
    val id: String,
    val goals: List<Goal>,
    val confirmedAt: LocalDateTime
)

/**
 * Snapshot serializable de las metas para almacenar en JSON.
 */
@Serializable
data class GoalSnapshot(
    val id: String,
    val title: String,
    val description: String?,
    val type: String,
    val startDate: String,
    val endDate: String?,
    val priority: String,
    val state: String?,
    val targetDate: String?
)

