package com.mejorocadadia.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.*
import com.mejorocadadia.data.db.AppDatabase
import com.mejorocadadia.data.db.entities.DailyRecordEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

/**
 * BroadcastReceiver alternativo para manejar acciones del widget.
 * 
 * Este receiver está disponible como alternativa al ActionCallback de Glance,
 * útil si se necesita mayor control o compatibilidad con versiones anteriores.
 * 
 * FLUJO:
 * 1. Widget envía broadcast con action MARK_GOAL_FAILED
 * 2. Receiver extrae goalId del intent
 * 3. Se delega a WorkManager para ejecución en background
 * 4. Worker actualiza Room y refresca widget
 * 
 * NOTA: En la implementación actual usamos ActionCallback de Glance,
 * pero este receiver queda disponible para casos especiales.
 */
class WidgetActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_MARK_GOAL_FAILED = "com.mejorocadadia.action.MARK_GOAL_FAILED"
        const val EXTRA_GOAL_ID = "goal_id"
        const val EXTRA_DATE = "date"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_MARK_GOAL_FAILED) return
        
        val goalId = intent.getStringExtra(EXTRA_GOAL_ID) ?: return
        val date = intent.getStringExtra(EXTRA_DATE) 
            ?: LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

        // Usar WorkManager para operación en background
        val workRequest = OneTimeWorkRequestBuilder<MarkGoalFailedWorker>()
            .setInputData(
                workDataOf(
                    "goalId" to goalId,
                    "date" to date
                )
            )
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }
}

/**
 * Worker para marcar una meta como fallida en background.
 * 
 * Usa WorkManager para garantizar que la operación se complete
 * incluso si la app se cierra o el dispositivo entra en doze mode.
 */
class MarkGoalFailedWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val goalId = inputData.getString("goalId") ?: return Result.failure()
        val date = inputData.getString("date") ?: return Result.failure()
        
        return try {
            val database = androidx.room.Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                AppDatabase.DATABASE_NAME
            ).build()
            
            val now = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            
            // Verificar si ya existe (idempotencia)
            val existing = database.dailyRecordDao().getRecord(goalId, date)
            
            if (existing == null) {
                val record = DailyRecordEntity(
                    id = UUID.randomUUID().toString(),
                    goalId = goalId,
                    date = date,
                    fulfilled = false,
                    createdAt = now
                )
                database.dailyRecordDao().insertRecord(record)
            }
            
            // Refrescar todos los widgets
            refreshWidgets()
            
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private suspend fun refreshWidgets() {
        // Usar el helper centralizado para actualizar widgets
        WidgetUpdater.updateAllWidgets(context)
    }
}

