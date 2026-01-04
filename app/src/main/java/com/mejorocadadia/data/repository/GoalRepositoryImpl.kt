package com.mejorocadadia.data.repository

import com.mejorocadadia.data.dao.GoalDao
import com.mejorocadadia.data.db.SyncEvent
import com.mejorocadadia.data.db.SyncManager
import com.mejorocadadia.data.mapper.GoalMapper
import com.mejorocadadia.domain.models.AnnualGoalState
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.models.GoalType
import com.mejorocadadia.domain.repository.GoalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton
import com.mejorocadadia.data.db.entities.GoalType as EntityGoalType

/**
 * Implementación del repositorio de metas.
 * 
 * SINCRONIZACIÓN:
 * Cada operación de escritura notifica al SyncManager para mantener
 * la app y el widget en perfecta coordinación.
 */
@Singleton
class GoalRepositoryImpl @Inject constructor(
    private val goalDao: GoalDao
) : GoalRepository {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val dateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    override fun getAllGoals(): Flow<List<Goal>> {
        return goalDao.getAllGoals().map { entities ->
            entities.map { GoalMapper.toDomain(it) }
        }
    }

    override fun getGoalsByType(type: GoalType): Flow<List<Goal>> {
        val entityType = when (type) {
            GoalType.DAILY -> EntityGoalType.DAILY
            GoalType.ANNUAL -> EntityGoalType.ANNUAL
        }
        return goalDao.getGoalsByType(entityType).map { entities ->
            entities.map { GoalMapper.toDomain(it) }
        }
    }

    override fun getActiveDailyGoals(): Flow<List<Goal>> {
        return goalDao.getActiveDailyGoals().map { entities ->
            entities.map { GoalMapper.toDomain(it) }
        }
    }

    override fun getActiveAnnualGoals(): Flow<List<Goal>> {
        return goalDao.getActiveAnnualGoals().map { entities ->
            entities.map { GoalMapper.toDomain(it) }
        }
    }

    override fun getUnconfirmedGoals(): Flow<List<Goal>> {
        return goalDao.getUnconfirmedGoals().map { entities ->
            entities.map { GoalMapper.toDomain(it) }
        }
    }

    override fun getConfirmedGoals(): Flow<List<Goal>> {
        return goalDao.getConfirmedGoals().map { entities ->
            entities.map { GoalMapper.toDomain(it) }
        }
    }

    override suspend fun getGoalById(goalId: String): Goal? {
        return goalDao.getGoalById(goalId)?.let { GoalMapper.toDomain(it) }
    }

    override fun getGoalByIdFlow(goalId: String): Flow<Goal?> {
        return goalDao.getGoalByIdFlow(goalId).map { entity ->
            entity?.let { GoalMapper.toDomain(it) }
        }
    }

    override fun getActiveDailyGoalsForDate(date: LocalDate): Flow<List<Goal>> {
        val dateString = date.format(dateFormatter)
        return goalDao.getActiveDailyGoalsForDate(dateString).map { entities ->
            entities.map { GoalMapper.toDomain(it) }
        }
    }

    override suspend fun getActiveDailyGoalsForDateSync(date: LocalDate): List<Goal> {
        val dateString = date.format(dateFormatter)
        return goalDao.getActiveDailyGoalsForDateSync(dateString).map { GoalMapper.toDomain(it) }
    }

    override fun countUnconfirmedGoals(): Flow<Int> {
        return goalDao.countUnconfirmedGoals()
    }

    override suspend fun createGoal(goal: Goal) {
        goalDao.insertGoal(GoalMapper.toEntity(goal))
        // Notificar para sincronización App-Widget
        SyncManager.notifyChange(SyncEvent.GoalChanged(goal.id))
    }

    override suspend fun updateGoal(goal: Goal) {
        goalDao.updateGoal(GoalMapper.toEntity(goal))
        // Notificar para sincronización App-Widget
        SyncManager.notifyChange(SyncEvent.GoalChanged(goal.id))
    }

    override suspend fun deleteGoal(goalId: String) {
        goalDao.deleteGoalById(goalId)
        // Notificar para sincronización App-Widget
        SyncManager.notifyChange(SyncEvent.GoalChanged(goalId))
    }

    override suspend fun confirmAllGoals() {
        val timestamp = LocalDateTime.now().format(dateTimeFormatter)
        goalDao.confirmAllGoals(timestamp)
        // Notificar para sincronización App-Widget (confirmar metas afecta al widget)
        SyncManager.notifyChange(SyncEvent.GoalsConfirmed)
    }

    override suspend fun updateAnnualGoalState(goalId: String, state: AnnualGoalState) {
        val timestamp = LocalDateTime.now().format(dateTimeFormatter)
        goalDao.updateAnnualGoalState(goalId, state.name, timestamp)
        // Notificar para sincronización App-Widget
        SyncManager.notifyChange(SyncEvent.GoalChanged(goalId))
    }
}

