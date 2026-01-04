package com.mejorocadadia.domain.repository

import com.mejorocadadia.domain.models.ConfirmationLog
import kotlinx.coroutines.flow.Flow

/**
 * Interfaz del repositorio de logs de confirmación.
 */
interface ConfirmationRepository {

    /**
     * Obtiene todos los logs de confirmación.
     */
    fun getAllLogs(): Flow<List<ConfirmationLog>>

    /**
     * Obtiene el último log de confirmación.
     */
    suspend fun getLatestLog(): ConfirmationLog?

    /**
     * Obtiene el último log como Flow.
     */
    fun getLatestLogFlow(): Flow<ConfirmationLog?>

    /**
     * Obtiene un log por ID.
     */
    suspend fun getLogById(logId: String): ConfirmationLog?

    /**
     * Cuenta el número de confirmaciones realizadas.
     */
    suspend fun countLogs(): Int

    /**
     * Crea un nuevo log de confirmación.
     * Se llama automáticamente cuando el usuario confirma sus metas.
     */
    suspend fun createConfirmationLog(log: ConfirmationLog)
}

