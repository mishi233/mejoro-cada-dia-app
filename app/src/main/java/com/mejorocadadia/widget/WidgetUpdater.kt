package com.mejorocadadia.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Utilidad para actualizar todos los widgets de Mejoro Cada Día.
 * 
 * ESTRATEGIA DE ACTUALIZACIÓN INMEDIATA:
 * 
 * 1. Actualizar el estado del widget (refreshTimestamp) para invalidar caché
 * 2. Llamar a update() que re-ejecuta provideGlance() completamente
 * 3. Usar AppWidgetManager como fallback para forzar rebuild del sistema
 * 
 * IMPORTANTE: No usamos throttling ni debounce porque queremos
 * actualizaciones inmediatas cuando el usuario interactúa.
 */
object WidgetUpdater {
    
    private const val TAG = "WidgetUpdater"
    
    /**
     * Fuerza la actualización inmediata de todos los widgets.
     * 
     * Esta función:
     * 1. Obtiene todos los widgets activos
     * 2. Actualiza el estado de cada uno (invalida caché de Glance)
     * 3. Llama a update() que reconstruye el widget con datos frescos
     * 4. Usa AppWidgetManager como fallback adicional
     */
    suspend fun forceRefreshAllWidgets(context: Context) {
        android.util.Log.d(TAG, "forceRefreshAllWidgets: Iniciando actualización de widgets")
        
        // Ejecutar en IO para operaciones de estado
        withContext(Dispatchers.IO) {
            try {
                val manager = GlanceAppWidgetManager(context)
                val glanceIds = manager.getGlanceIds(MejoroWidget::class.java)
                
                android.util.Log.d(TAG, "forceRefreshAllWidgets: ${glanceIds.size} widgets encontrados")
                
                if (glanceIds.isNotEmpty()) {
                    val widget = MejoroWidget()
                    val timestamp = System.currentTimeMillis()
                    
                    glanceIds.forEach { glanceId ->
                        try {
                            // Paso 1: Cambiar el estado para invalidar caché de Glance
                            updateAppWidgetState(context, WidgetStateDefinition, glanceId) { prefs ->
                                prefs.toMutablePreferences().apply {
                                    this[WidgetStateKeys.REFRESH_TIMESTAMP] = timestamp
                                }
                            }
                            
                            // Paso 2: Forzar reconstrucción completa
                            widget.update(context, glanceId)
                            
                            android.util.Log.d(TAG, "Widget $glanceId actualizado")
                        } catch (e: Exception) {
                            android.util.Log.e(TAG, "Error actualizando widget $glanceId", e)
                        }
                    }
                }
                
                // Paso 3: Fallback usando AppWidgetManager directamente
                forceSystemWidgetUpdate(context)
                
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Error en forceRefreshAllWidgets", e)
            }
        }
    }
    
    /**
     * Fuerza una actualización a nivel de sistema usando AppWidgetManager.
     * 
     * Esto envía un broadcast APPWIDGET_UPDATE que el sistema Android
     * procesa inmediatamente, sin throttling.
     */
    private fun forceSystemWidgetUpdate(context: Context) {
        try {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, MejoroWidgetReceiver::class.java)
            val widgetIds = appWidgetManager.getAppWidgetIds(componentName)
            
            if (widgetIds.isNotEmpty()) {
                android.util.Log.d(TAG, "Forzando actualización de sistema para ${widgetIds.size} widgets")
                
                // Enviar broadcast de actualización
                val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
                    component = componentName
                }
                context.sendBroadcast(intent)
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error en forceSystemWidgetUpdate", e)
        }
    }
    
    /**
     * Actualiza todos los widgets (alias de forceRefreshAllWidgets).
     * 
     * @param context Contexto de la aplicación
     * @param immediate Ignorado - siempre es inmediato ahora
     */
    suspend fun updateAllWidgets(context: Context, immediate: Boolean = true) {
        forceRefreshAllWidgets(context)
    }
    
    /**
     * Actualiza todos los widgets inmediatamente.
     */
    suspend fun updateAllWidgetsImmediate(context: Context) {
        forceRefreshAllWidgets(context)
    }
    
    /**
     * Actualiza todos los widgets de forma asíncrona.
     * 
     * Útil para llamar desde contextos no-suspend.
     */
    fun updateAllWidgetsAsync(context: Context, scope: CoroutineScope = CoroutineScope(Dispatchers.IO)) {
        scope.launch {
            forceRefreshAllWidgets(context)
        }
    }
    
    /**
     * Actualiza los widgets sin usar coroutines.
     * 
     * Lanza la actualización en un nuevo scope de IO.
     */
    fun updateAllWidgetsSync(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            forceRefreshAllWidgets(context)
        }
    }
}
