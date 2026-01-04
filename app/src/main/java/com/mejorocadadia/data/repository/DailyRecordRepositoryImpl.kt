package com.mejorocadadia.data.repository

import com.mejorocadadia.data.dao.DailyRecordDao
import com.mejorocadadia.data.db.SyncEvent
import com.mejorocadadia.data.db.SyncManager
import com.mejorocadadia.data.db.entities.DailyRecordEntity
import com.mejorocadadia.data.mapper.DailyRecordMapper
import com.mejorocadadia.domain.models.DailyRecord
import com.mejorocadadia.domain.repository.DailyRecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación del repositorio de registros diarios.
 * 
 * SINCRONIZACIÓN:
 * Cada operación de escritura notifica al SyncManager para mantener
 * la app y el widget en perfecta coordinación.
 */
@Singleton
class DailyRecordRepositoryImpl @Inject constructor(
    private val dailyRecordDao: DailyRecordDao
) : DailyRecordRepository {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    override fun getRecordsByGoal(goalId: String): Flow<List<DailyRecord>> {
        return dailyRecordDao.getRecordsByGoal(goalId).map { entities ->
            entities.map { DailyRecordMapper.toDomain(it) }
        }
    }

    override fun getRecordsForDate(date: LocalDate): Flow<List<DailyRecord>> {
        val dateString = date.format(dateFormatter)
        return dailyRecordDao.getRecordsForDate(dateString).map { entities ->
            entities.map { DailyRecordMapper.toDomain(it) }
        }
    }

    override suspend fun getRecordsForDateSync(date: LocalDate): List<DailyRecord> {
        val dateString = date.format(dateFormatter)
        return dailyRecordDao.getRecordsForDateSync(dateString).map { DailyRecordMapper.toDomain(it) }
    }

    override suspend fun getRecord(goalId: String, date: LocalDate): DailyRecord? {
        val dateString = date.format(dateFormatter)
        return dailyRecordDao.getRecord(goalId, dateString)?.let { DailyRecordMapper.toDomain(it) }
    }

    override fun getRecordFlow(goalId: String, date: LocalDate): Flow<DailyRecord?> {
        val dateString = date.format(dateFormatter)
        return dailyRecordDao.getRecordFlow(goalId, dateString).map { entity ->
            entity?.let { DailyRecordMapper.toDomain(it) }
        }
    }

    override fun getRecordsInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<DailyRecord>> {
        val startString = startDate.format(dateFormatter)
        val endString = endDate.format(dateFormatter)
        return dailyRecordDao.getRecordsInRange(startString, endString).map { entities ->
            entities.map { DailyRecordMapper.toDomain(it) }
        }
    }

    override suspend fun getRecordsInRangeSync(startDate: LocalDate, endDate: LocalDate): List<DailyRecord> {
        val startString = startDate.format(dateFormatter)
        val endString = endDate.format(dateFormatter)
        return dailyRecordDao.getRecordsInRangeSync(startString, endString).map { DailyRecordMapper.toDomain(it) }
    }

    override suspend fun countFailuresForGoal(goalId: String, startDate: LocalDate, endDate: LocalDate): Int {
        val startString = startDate.format(dateFormatter)
        val endString = endDate.format(dateFormatter)
        return dailyRecordDao.countFailuresForGoal(goalId, startString, endString)
    }

    override suspend fun countTotalFailures(startDate: LocalDate, endDate: LocalDate): Int {
        val startString = startDate.format(dateFormatter)
        val endString = endDate.format(dateFormatter)
        return dailyRecordDao.countTotalFailures(startString, endString)
    }

    override suspend fun getFailureDatesForGoal(goalId: String, startDate: LocalDate, endDate: LocalDate): List<LocalDate> {
        val startString = startDate.format(dateFormatter)
        val endString = endDate.format(dateFormatter)
        return dailyRecordDao.getFailureDatesForGoal(goalId, startString, endString)
            .map { LocalDate.parse(it, dateFormatter) }
    }

    override suspend fun getFailureCountsByDate(startDate: LocalDate, endDate: LocalDate): Map<LocalDate, Int> {
        val startString = startDate.format(dateFormatter)
        val endString = endDate.format(dateFormatter)
        return dailyRecordDao.getFailureCountsByDate(startString, endString)
            .associate { LocalDate.parse(it.date, dateFormatter) to it.count }
    }

    override suspend fun getMostFailedGoalIds(startDate: LocalDate, endDate: LocalDate, limit: Int): Map<String, Int> {
        val startString = startDate.format(dateFormatter)
        val endString = endDate.format(dateFormatter)
        return dailyRecordDao.getMostFailedGoals(startString, endString, limit)
            .associate { it.goalId to it.count }
    }

    /**
     * Marca una meta como incumplida.
     * 
     * Usa IGNORE para idempotencia: si ya existe un registro, no hace nada.
     * Notifica al SyncManager para sincronizar app y widget.
     * 
     * @return true si se creó un nuevo registro, false si ya existía
     */
    override suspend fun markAsFailed(goalId: String, date: LocalDate): Boolean {
        val dateString = date.format(dateFormatter)
        val now = LocalDateTime.now().format(dateTimeFormatter)
        
        val record = DailyRecordEntity(
            id = UUID.randomUUID().toString(),
            goalId = goalId,
            date = dateString,
            fulfilled = false, // Siempre false cuando se marca como fallido
            createdAt = now
        )
        
        // INSERT IGNORE - retorna -1 si ya existe (por unique constraint)
        val result = dailyRecordDao.insertRecord(record)
        val isNewRecord = result != -1L
        
        // Notificar cambio para sincronización App-Widget
        if (isNewRecord) {
            SyncManager.notifyChange(
                SyncEvent.DailyRecordChanged(goalId = goalId, isFailed = true)
            )
        }
        
        return isNewRecord
    }

    /**
     * Marca una meta como cumplida (elimina el registro de incumplimiento).
     * Notifica al SyncManager para sincronizar app y widget.
     */
    override suspend fun markAsFulfilled(goalId: String, date: LocalDate) {
        val dateString = date.format(dateFormatter)
        dailyRecordDao.deleteRecord(goalId, dateString)
        
        // Notificar cambio para sincronización App-Widget
        SyncManager.notifyChange(
            SyncEvent.DailyRecordChanged(goalId = goalId, isFailed = false)
        )
    }

    override suspend fun isFulfilled(goalId: String, date: LocalDate): Boolean {
        val dateString = date.format(dateFormatter)
        return dailyRecordDao.getRecord(goalId, dateString) == null
    }
}

