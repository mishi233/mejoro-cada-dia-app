package com.mejorocadadia.widget

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.glance.state.GlanceStateDefinition
import kotlinx.coroutines.flow.first
import java.io.File

/**
 * Estado del widget usando DataStore.
 * 
 * PROPÓSITO:
 * Forzar la reconstrucción del widget cuando hay cambios.
 * Glance puede cachear el contenido del widget y no reconstruirlo
 * aunque llamemos a update(). Al cambiar el estado (refreshTimestamp),
 * forzamos a Glance a detectar un cambio y reconstruir el widget.
 * 
 * FLUJO:
 * 1. Cuando queremos actualizar el widget, incrementamos refreshTimestamp
 * 2. Glance detecta que el estado cambió
 * 3. Glance reconstruye el widget llamando a provideGlance()
 * 4. El widget muestra los datos actualizados de la BD
 */

// DataStore global para el estado del widget
private val Context.widgetDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mejoro_widget_state"
)

/**
 * Claves para el estado del widget
 */
object WidgetStateKeys {
    val REFRESH_TIMESTAMP = longPreferencesKey("refresh_timestamp")
}

/**
 * Definición del estado del widget para Glance.
 * 
 * Usa DataStore para persistir el estado entre actualizaciones.
 */
object WidgetStateDefinition : GlanceStateDefinition<Preferences> {
    
    override suspend fun getDataStore(
        context: Context,
        fileKey: String
    ): DataStore<Preferences> {
        return context.widgetDataStore
    }
    
    override fun getLocation(context: Context, fileKey: String): File {
        return File(context.filesDir, "datastore/$fileKey")
    }
}

/**
 * Funciones de utilidad para manejar el estado del widget
 */
object WidgetStateManager {
    
    /**
     * Incrementa el timestamp de refresco para forzar la reconstrucción del widget.
     * 
     * Cada vez que se llama esta función, el widget será forzado a reconstruirse
     * porque Glance detectará un cambio en el estado.
     */
    suspend fun triggerRefresh(context: Context) {
        context.widgetDataStore.edit { prefs ->
            prefs[WidgetStateKeys.REFRESH_TIMESTAMP] = System.currentTimeMillis()
        }
    }
    
    /**
     * Obtiene el timestamp de la última actualización.
     */
    suspend fun getLastRefreshTimestamp(context: Context): Long {
        return context.widgetDataStore.data.first()[WidgetStateKeys.REFRESH_TIMESTAMP] ?: 0L
    }
}

