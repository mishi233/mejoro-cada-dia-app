package com.mejorocadadia

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.mejorocadadia.data.db.SyncManager
import com.mejorocadadia.notification.NotificationScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Clase Application principal de Mejoro Cada Día.
 * 
 * Inicializa Hilt para inyección de dependencias,
 * configura WorkManager para tareas en background,
 * programa las notificaciones diarias de recordatorio,
 * e inicializa el sistema de sincronización App-Widget.
 */
@HiltAndroidApp
class MejoroCadaDiaApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var notificationScheduler: NotificationScheduler

    override fun onCreate() {
        super.onCreate()
        // Inicializar el sistema de sincronización App-Widget
        SyncManager.initialize(this)
        
        // Programar las notificaciones diarias a las 6PM
        notificationScheduler.scheduleDailyReminder()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}

