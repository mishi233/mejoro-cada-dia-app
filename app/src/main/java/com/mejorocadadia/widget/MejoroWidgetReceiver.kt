package com.mejorocadadia.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.state.updateAppWidgetState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Receiver del widget que conecta el sistema Android con el GlanceAppWidget.
 * 
 * Este receiver es declarado en el AndroidManifest y es el punto de entrada
 * para las actualizaciones del widget desde el sistema operativo.
 * 
 * OPTIMIZACIONES PARA ACTUALIZACIÓN INMEDIATA:
 * 
 * 1. Sobrescribimos onReceive para detectar todos los tipos de actualización
 * 2. Antes de cada actualización, invalidamos el estado del widget
 * 3. Esto garantiza que Glance reconstruya el widget con datos frescos
 */
class MejoroWidgetReceiver : GlanceAppWidgetReceiver() {
    
    override val glanceAppWidget: GlanceAppWidget = MejoroWidget()
    
    /**
     * Sobrescribimos onReceive para invalidar el estado antes de la actualización.
     * 
     * Esto garantiza que cuando el sistema (o nosotros) solicitemos una actualización,
     * el widget se reconstruya completamente con datos frescos de la BD.
     */
    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("MejoroWidgetReceiver", "onReceive: action=${intent.action}")
        
        // Invalidar estado antes de que Glance procese la actualización
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE) {
            val widgetIds = intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS)
            if (widgetIds != null && widgetIds.isNotEmpty()) {
                invalidateWidgetState(context)
            }
        }
        
        // Continuar con el procesamiento normal de Glance
        super.onReceive(context, intent)
    }
    
    /**
     * Invalida el estado de todos los widgets para forzar reconstrucción.
     * 
     * Esta operación es rápida porque solo escribe en DataStore.
     */
    private fun invalidateWidgetState(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val manager = GlanceAppWidgetManager(context)
                val glanceIds = manager.getGlanceIds(MejoroWidget::class.java)
                val timestamp = System.currentTimeMillis()
                
                glanceIds.forEach { glanceId ->
                    try {
                        updateAppWidgetState(context, WidgetStateDefinition, glanceId) { prefs ->
                            prefs.toMutablePreferences().apply {
                                this[WidgetStateKeys.REFRESH_TIMESTAMP] = timestamp
                            }
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("MejoroWidgetReceiver", "Error invalidating state for $glanceId", e)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("MejoroWidgetReceiver", "Error in invalidateWidgetState", e)
            }
        }
    }
}
