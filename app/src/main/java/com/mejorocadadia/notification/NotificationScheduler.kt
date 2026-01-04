package com.mejorocadadia.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Programador de notificaciones diarias.
 * 
 * Programa un Worker que se ejecuta todos los días a las 6PM
 * para enviar una notificación de recordatorio al usuario.
 */
@Singleton
class NotificationScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val TARGET_TIME: LocalTime = LocalTime.of(18, 0) // 6:00 PM
    }

    /**
     * Programa la notificación diaria a las 6PM.
     * Si ya pasó la hora de hoy, se programa para mañana.
     */
    fun scheduleDailyReminder() {
        val workManager = WorkManager.getInstance(context)
        
        val initialDelay = calculateInitialDelay()
        
        val dailyWorkRequest = PeriodicWorkRequestBuilder<DailyReminderWorker>(
            repeatInterval = 24,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        )
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .addTag(DailyReminderWorker.WORK_NAME)
            .build()

        workManager.enqueueUniquePeriodicWork(
            DailyReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            dailyWorkRequest
        )
    }

    /**
     * Cancela las notificaciones diarias programadas.
     */
    fun cancelDailyReminder() {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(DailyReminderWorker.WORK_NAME)
    }

    /**
     * Calcula el delay inicial hasta la próxima ejecución a las 6PM.
     * 
     * @return Delay en milisegundos hasta las 6PM (hoy o mañana)
     */
    private fun calculateInitialDelay(): Long {
        val now = LocalDateTime.now()
        val targetToday = now.toLocalDate().atTime(TARGET_TIME)
        
        val targetDateTime = if (now.isBefore(targetToday)) {
            // Aún no son las 6PM de hoy
            targetToday
        } else {
            // Ya pasaron las 6PM, programar para mañana
            targetToday.plusDays(1)
        }
        
        return Duration.between(now, targetDateTime).toMillis()
    }

    /**
     * Verifica si las notificaciones diarias están programadas.
     */
    fun isScheduled(): Boolean {
        val workManager = WorkManager.getInstance(context)
        val workInfos = workManager.getWorkInfosForUniqueWork(DailyReminderWorker.WORK_NAME).get()
        return workInfos.any { !it.state.isFinished }
    }
}

