package com.mejorocadadia.data.db

import android.content.Context
import com.mejorocadadia.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/**
 * Gestor centralizado de sincronización entre la App y el Widget.
 * 
 * PROPÓSITO:
 * Garantiza que cualquier cambio en los datos se refleje inmediatamente
 * tanto en la app como en el widget, manteniendo ambos en perfecta
 * coordinación visual.
 * 
 * ARQUITECTURA:
 * - Usa SharedFlow para notificar cambios a todos los observadores
 * - Cada cambio de datos DEBE pasar por aquí
 * - Automáticamente actualiza el widget cuando hay cambios desde la app
 * 
 * FLUJO DE SINCRONIZACIÓN:
 * 
 * App modifica datos:
 *   1. Repositorio modifica BD
 *   2. Repositorio llama a SyncManager.notifyChange()
 *   3. SyncManager emite evento al syncFlow
 *   4. SyncManager actualiza todos los widgets
 *   5. ViewModels que escuchan syncFlow refrescan sus datos
 * 
 * Widget modifica datos:
 *   1. Widget modifica BD directamente
 *   2. Widget llama a SyncManager.notifyChange()
 *   3. SyncManager emite evento al syncFlow
 *   4. SyncManager actualiza todos los widgets (otros widgets)
 *   5. ViewModels que escuchan syncFlow refrescan sus datos
 */
object SyncManager {
    
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    /**
     * Flow que emite cuando hay cambios que requieren sincronización.
     * 
     * Los ViewModels deben coleccionar este flow para saber cuándo
     * refrescar sus datos.
     * 
     * replay = 1 para que nuevos suscriptores reciban el último evento
     */
    private val _syncFlow = MutableSharedFlow<SyncEvent>(replay = 1)
    val syncFlow: SharedFlow<SyncEvent> = _syncFlow.asSharedFlow()
    
    @Volatile
    private var appContext: Context? = null
    
    /**
     * Inicializa el SyncManager con el contexto de la aplicación.
     * Debe llamarse desde Application.onCreate()
     */
    fun initialize(context: Context) {
        appContext = context.applicationContext
    }
    
    /**
     * Notifica un cambio en los datos y sincroniza automáticamente.
     * 
     * Esta función DEBE llamarse cada vez que se modifiquen datos
     * tanto desde la app como desde el widget.
     * 
     * OPTIMIZACIÓN:
     * - Usa debounce para evitar actualizaciones excesivas
     * - Espera a que las transacciones de BD se confirmen
     * 
     * @param event Tipo de evento de sincronización
     * @param source Origen del cambio (APP, WIDGET, SYSTEM)
     */
    suspend fun notifyChange(event: SyncEvent, source: SyncSource = SyncSource.APP) {
        // 1. Emitir evento para que los ViewModels refresquen
        _syncFlow.emit(event)
        
        // 2. También emitir en el DatabaseProvider (compatibilidad)
        DatabaseProvider.notifyDataChanged(event)
        
        // 3. Actualizar widgets con el nuevo sistema optimizado
        // Si el cambio viene del WIDGET, usar actualización inmediata
        // Si viene de la APP, usar debounce para agrupar cambios rápidos
        appContext?.let { context ->
            when (source) {
                SyncSource.WIDGET -> {
                    // El widget ya se actualizó a sí mismo, solo actualizar otros
                    WidgetUpdater.updateAllWidgets(context, immediate = true)
                }
                SyncSource.APP, SyncSource.SYSTEM -> {
                    // Desde la app, usar debounce para agrupar cambios
                    WidgetUpdater.updateAllWidgets(context, immediate = false)
                }
            }
        }
    }
    
    /**
     * Versión no-suspending para contextos sin coroutines.
     * Ejecuta la sincronización en background.
     */
    fun notifyChangeAsync(event: SyncEvent, source: SyncSource = SyncSource.APP) {
        scope.launch {
            notifyChange(event, source)
        }
    }
    
    /**
     * Fuerza una sincronización completa de todos los datos.
     * Útil cuando se detecta un posible desincronización.
     */
    suspend fun forceFullSync() {
        notifyChange(SyncEvent.RefreshAll, SyncSource.SYSTEM)
    }
    
    /**
     * Versión async de forceFullSync
     */
    fun forceFullSyncAsync() {
        scope.launch {
            forceFullSync()
        }
    }
}

/**
 * Origen del cambio de datos (para debugging y logging)
 */
enum class SyncSource {
    APP,      // Cambio originado desde la app principal
    WIDGET,   // Cambio originado desde el widget
    SYSTEM    // Cambio originado por el sistema (ej: sincronización forzada)
}

