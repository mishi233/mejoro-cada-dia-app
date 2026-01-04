package com.mejorocadadia.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad Room que almacena un snapshot inmutable de las metas
 * en el momento de la confirmación.
 * 
 * Este registro proporciona un historial inmutable de los compromisos
 * que el usuario ha confirmado, útil para auditoría y reflexión.
 * 
 * @property id UUID único del log de confirmación
 * @property snapshotJson JSON serializado con todas las metas confirmadas
 * @property confirmedAt Timestamp ISO del momento de confirmación
 */
@Entity(tableName = "confirmation_logs")
data class ConfirmationLogEntity(
    @PrimaryKey
    val id: String,
    val snapshotJson: String,
    val confirmedAt: String
)

