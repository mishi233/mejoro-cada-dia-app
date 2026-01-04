package com.mejorocadadia.data.repository

import com.mejorocadadia.data.dao.ConfirmationLogDao
import com.mejorocadadia.data.dao.GoalDao
import com.mejorocadadia.data.mapper.ConfirmationLogMapper
import com.mejorocadadia.data.mapper.GoalMapper
import com.mejorocadadia.domain.models.ConfirmationLog
import com.mejorocadadia.domain.repository.ConfirmationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación del repositorio de logs de confirmación.
 */
@Singleton
class ConfirmationRepositoryImpl @Inject constructor(
    private val confirmationLogDao: ConfirmationLogDao,
    private val goalDao: GoalDao
) : ConfirmationRepository {

    override fun getAllLogs(): Flow<List<ConfirmationLog>> {
        return confirmationLogDao.getAllLogs().map { entities ->
            entities.map { entity ->
                // Para logs históricos, cargamos las metas del snapshot JSON
                // Por simplicidad, aquí retornamos con lista vacía
                // En una implementación completa, parseariamos el snapshotJson
                ConfirmationLogMapper.toDomain(entity, emptyList())
            }
        }
    }

    override suspend fun getLatestLog(): ConfirmationLog? {
        val entity = confirmationLogDao.getLatestLog() ?: return null
        return ConfirmationLogMapper.toDomain(entity, emptyList())
    }

    override fun getLatestLogFlow(): Flow<ConfirmationLog?> {
        return confirmationLogDao.getLatestLogFlow().map { entity ->
            entity?.let { ConfirmationLogMapper.toDomain(it, emptyList()) }
        }
    }

    override suspend fun getLogById(logId: String): ConfirmationLog? {
        val entity = confirmationLogDao.getLogById(logId) ?: return null
        return ConfirmationLogMapper.toDomain(entity, emptyList())
    }

    override suspend fun countLogs(): Int {
        return confirmationLogDao.countLogs()
    }

    override suspend fun createConfirmationLog(log: ConfirmationLog) {
        confirmationLogDao.insertLog(ConfirmationLogMapper.toEntity(log))
    }
}

