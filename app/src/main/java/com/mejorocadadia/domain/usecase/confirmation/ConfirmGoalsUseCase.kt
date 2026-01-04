package com.mejorocadadia.domain.usecase.confirmation

import com.mejorocadadia.domain.models.ConfirmationLog
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.repository.ConfirmationRepository
import com.mejorocadadia.domain.repository.GoalRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject

/**
 * Caso de uso para confirmar metas.
 * 
 * Este es un paso obligatorio antes de que las metas queden activas.
 * Al confirmar, se crea un snapshot inmutable de todas las metas.
 */
class ConfirmGoalsUseCase @Inject constructor(
    private val goalRepository: GoalRepository,
    private val confirmationRepository: ConfirmationRepository
) {
    /**
     * Confirma todas las metas pendientes de confirmación.
     * 
     * 1. Obtiene las metas no confirmadas
     * 2. Crea un snapshot inmutable
     * 3. Marca todas las metas como confirmadas
     * 
     * @return El log de confirmación creado
     */
    suspend operator fun invoke(): ConfirmationLog {
        // Obtener metas no confirmadas
        val unconfirmedGoals = goalRepository.getUnconfirmedGoals().first()
        
        if (unconfirmedGoals.isEmpty()) {
            throw IllegalStateException("No hay metas pendientes de confirmación")
        }
        
        val now = LocalDateTime.now()
        
        // Crear log de confirmación con snapshot
        val confirmationLog = ConfirmationLog(
            id = UUID.randomUUID().toString(),
            goals = unconfirmedGoals,
            confirmedAt = now
        )
        
        // Guardar el log
        confirmationRepository.createConfirmationLog(confirmationLog)
        
        // Confirmar todas las metas
        goalRepository.confirmAllGoals()
        
        return confirmationLog
    }

    /**
     * Verifica si hay metas pendientes de confirmación.
     */
    suspend fun hasUnconfirmedGoals(): Boolean {
        return goalRepository.countUnconfirmedGoals().first() > 0
    }

    /**
     * Obtiene el último log de confirmación.
     */
    suspend fun getLatestConfirmation(): ConfirmationLog? {
        return confirmationRepository.getLatestLog()
    }
}

