package com.mejorocadadia.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Worker que se ejecuta diariamente a las 6PM para mostrar
 * una notificación de recordatorio con una frase motivacional.
 * 
 * Utiliza Hilt para inyección de dependencias.
 */
@HiltWorker
class DailyReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val WORK_NAME = "daily_reminder_work"
    }

    override suspend fun doWork(): Result {
        return try {
            notificationHelper.showDailyReminder()
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}

