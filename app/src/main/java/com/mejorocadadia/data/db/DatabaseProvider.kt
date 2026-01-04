package com.mejorocadadia.data.db

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Proveedor singleton de la base de datos.
 * 
 * PROPÓSITO:
 * Garantiza una única instancia de la BD en toda la aplicación,
 * incluyendo el widget. Esto es crítico para que:
 * 1. Los Flows de Room se invaliden correctamente cuando hay cambios
 * 2. El widget y la app trabajen con la misma conexión
 * 
 * SINCRONIZACIÓN:
 * También provee un mecanismo de notificación para que los componentes
 * puedan enterarse de cambios en los datos (syncTrigger).
 * 
 * USO:
 * - Widget: DatabaseProvider.getDatabase(context)
 * - App (Hilt): Usar el módulo DatabaseModule que internamente usa esto
 */
object DatabaseProvider {
    
    @Volatile
    private var INSTANCE: AppDatabase? = null
    
    /**
     * Flow que emite cuando hay cambios que requieren sincronización.
     * 
     * Cualquier componente puede observar este flow para saber cuándo
     * debe refrescar sus datos. Útil para forzar actualización de UI
     * cuando el widget modifica datos.
     */
    private val _syncTrigger = MutableSharedFlow<SyncEvent>(replay = 1)
    val syncTrigger: SharedFlow<SyncEvent> = _syncTrigger.asSharedFlow()
    
    /**
     * Obtiene la instancia singleton de la base de datos.
     * 
     * Thread-safe con double-checked locking.
     * 
     * @param context Contexto de la aplicación (se usará applicationContext)
     * @return Instancia singleton de AppDatabase
     */
    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
        }
    }
    
    private fun buildDatabase(context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration() // Solo para desarrollo
            .build()
    }
    
    /**
     * Notifica a todos los observadores que hubo un cambio en los datos.
     * 
     * Debe llamarse después de modificar datos desde fuera del flujo
     * normal de Room (por ejemplo, desde el widget).
     * 
     * @param event Tipo de evento de sincronización
     */
    suspend fun notifyDataChanged(event: SyncEvent) {
        _syncTrigger.emit(event)
    }
    
    /**
     * Versión no-suspending para llamar desde contextos sin coroutines.
     */
    fun notifyDataChangedSync(event: SyncEvent): Boolean {
        return _syncTrigger.tryEmit(event)
    }
}

/**
 * Eventos de sincronización para comunicar qué tipo de datos cambió.
 */
sealed class SyncEvent {
    /**
     * Cambio en el estado de cumplimiento de una meta diaria.
     * @param goalId ID de la meta afectada
     * @param isFailed Nuevo estado (true = incumplida)
     */
    data class DailyRecordChanged(
        val goalId: String,
        val isFailed: Boolean
    ) : SyncEvent()
    
    /**
     * Se creó, modificó o eliminó una meta.
     */
    data class GoalChanged(val goalId: String) : SyncEvent()
    
    /**
     * Múltiples metas fueron confirmadas.
     */
    object GoalsConfirmed : SyncEvent()
    
    /**
     * Solicitud general de refrescar todos los datos.
     */
    object RefreshAll : SyncEvent()
}

