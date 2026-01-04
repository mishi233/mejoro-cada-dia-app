package com.mejorocadadia.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mejorocadadia.data.db.entities.ConfirmationLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operaciones con logs de confirmación.
 * 
 * Los logs de confirmación son inmutables una vez creados.
 * Representan un snapshot de los compromisos del usuario en un momento dado.
 */
@Dao
interface ConfirmationLogDao {

    @Query("SELECT * FROM confirmation_logs ORDER BY confirmedAt DESC")
    fun getAllLogs(): Flow<List<ConfirmationLogEntity>>

    @Query("SELECT * FROM confirmation_logs ORDER BY confirmedAt DESC LIMIT 1")
    suspend fun getLatestLog(): ConfirmationLogEntity?

    @Query("SELECT * FROM confirmation_logs ORDER BY confirmedAt DESC LIMIT 1")
    fun getLatestLogFlow(): Flow<ConfirmationLogEntity?>

    @Query("SELECT * FROM confirmation_logs WHERE id = :logId")
    suspend fun getLogById(logId: String): ConfirmationLogEntity?

    @Query("SELECT COUNT(*) FROM confirmation_logs")
    suspend fun countLogs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ConfirmationLogEntity)
}

