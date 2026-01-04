package com.mejorocadadia.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.*
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.color.ColorProvider
import androidx.glance.layout.*
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.mejorocadadia.data.db.DatabaseProvider
import com.mejorocadadia.data.db.SyncEvent
import com.mejorocadadia.data.db.SyncManager
import com.mejorocadadia.data.db.SyncSource
import com.mejorocadadia.domain.models.Goal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Widget de Mejoro Cada Día usando Glance (Jetpack Compose for Widgets).
 * 
 * TEMA CLARO MODERNO:
 * - Fondo blanco limpio
 * - Tarjetas con sombras sutiles
 * - Colores acordes al nuevo diseño de la app
 * 
 * ARQUITECTURA DE ACTUALIZACIÓN:
 * 1. Cada llamada a update() re-ejecuta provideGlance() COMPLETAMENTE
 * 2. Los datos se cargan frescos de la BD en cada reconstrucción
 * 3. No dependemos del estado de Glance para los datos (solo para forzar rebuild)
 */
class MejoroWidget : GlanceAppWidget() {
    
    override val stateDefinition: GlanceStateDefinition<Preferences>
        get() = WidgetStateDefinition

    /**
     * Punto de entrada para construir el contenido del widget.
     * Esta función se ejecuta COMPLETAMENTE cada vez que se llama a update().
     */
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val goals = loadActiveGoals(context)
        val failedGoalIds = loadFailedGoalIds(context)
        
        provideContent {
            val prefs = currentState<Preferences>()
            @Suppress("UNUSED_VARIABLE")
            val timestamp = prefs[WidgetStateKeys.REFRESH_TIMESTAMP] ?: 0L
            
            MejoroWidgetContent(
                goals = goals,
                failedGoalIds = failedGoalIds
            )
        }
    }

    /**
     * Carga las metas diarias activas de forma síncrona.
     */
    private suspend fun loadActiveGoals(context: Context): List<Goal> {
        return withContext(Dispatchers.IO) {
            try {
                val database = DatabaseProvider.getDatabase(context)
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val entities = database.goalDao().getActiveDailyGoalsForDateSync(today)
                
                entities.map { entity ->
                    Goal(
                        id = entity.id,
                        title = entity.title,
                        description = entity.description,
                        type = com.mejorocadadia.domain.models.GoalType.valueOf(entity.type.name),
                        startDate = LocalDate.parse(entity.startDate),
                        endDate = entity.endDate?.let { LocalDate.parse(it) },
                        priority = com.mejorocadadia.domain.models.Priority.valueOf(entity.priority.name),
                        expectedFulfilled = entity.expectedFulfilled,
                        confirmed = entity.confirmed,
                        state = com.mejorocadadia.domain.models.AnnualGoalState.valueOf(entity.state.name),
                        targetDate = entity.targetDate?.let { LocalDate.parse(it) },
                        createdAt = java.time.LocalDateTime.parse(entity.createdAt),
                        updatedAt = java.time.LocalDateTime.parse(entity.updatedAt)
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("MejoroWidget", "Error loading goals", e)
                emptyList()
            }
        }
    }

    /**
     * Carga los IDs de metas incumplidas de forma síncrona.
     */
    private suspend fun loadFailedGoalIds(context: Context): Set<String> {
        return withContext(Dispatchers.IO) {
            try {
                val database = DatabaseProvider.getDatabase(context)
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val records = database.dailyRecordDao().getRecordsForDateSync(today)
                records.map { it.goalId }.toSet()
            } catch (e: Exception) {
                android.util.Log.e("MejoroWidget", "Error loading failed goals", e)
                emptySet()
            }
        }
    }
    
    companion object {
        /**
         * Actualiza todos los widgets de forma inmediata.
         */
        suspend fun forceImmediateUpdate(context: Context) {
            try {
                val widget = MejoroWidget()
                val manager = GlanceAppWidgetManager(context)
                val glanceIds = manager.getGlanceIds(MejoroWidget::class.java)
                
                glanceIds.forEach { glanceId ->
                    updateAppWidgetState(context, WidgetStateDefinition, glanceId) { prefs ->
                        prefs.toMutablePreferences().apply {
                            this[WidgetStateKeys.REFRESH_TIMESTAMP] = System.currentTimeMillis()
                        }
                    }
                    widget.update(context, glanceId)
                }
            } catch (e: Exception) {
                android.util.Log.e("MejoroWidget", "Error in forceImmediateUpdate", e)
            }
        }
        
        /**
         * Notifica al sistema que los widgets necesitan actualización.
         */
        fun notifyWidgetsChanged(context: Context) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val componentName = ComponentName(context, MejoroWidgetReceiver::class.java)
                val widgetIds = appWidgetManager.getAppWidgetIds(componentName)
                
                if (widgetIds.isNotEmpty()) {
                    appWidgetManager.notifyAppWidgetViewDataChanged(widgetIds, android.R.id.list)
                }
            } catch (e: Exception) {
                android.util.Log.e("MejoroWidget", "Error notifying widget change", e)
            }
        }
    }
}


// ============================================
// COLORES DEL WIDGET (Tema Claro Moderno)
// ============================================
private object WidgetColors {
    // Fondos
    val Background = Color(0xFFF8FAFC)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceVariant = Color(0xFFF1F5F9)
    
    // Primario
    val Primary = Color(0xFF7C3AED)
    val PrimaryContainer = Color(0xFFEDE9FE)
    
    // Estados
    val Success = Color(0xFF22C55E)
    val SuccessLight = Color(0xFFDCFCE7)
    val Error = Color(0xFFEF4444)
    val ErrorLight = Color(0xFFFEE2E2)
    
    // Textos
    val TextPrimary = Color(0xFF0F172A)
    val TextSecondary = Color(0xFF64748B)
    val TextOnPrimary = Color(0xFFFFFFFF)
    
    // Bordes
    val Border = Color(0xFFE2E8F0)
}


/**
 * Fecha límite del reto: 31 de diciembre de 2026.
 */
private val CHALLENGE_END_DATE: LocalDate = LocalDate.of(2026, 12, 31)

/**
 * Contenido visual del widget con tema claro moderno.
 */
@Composable
private fun MejoroWidgetContent(
    goals: List<Goal>,
    failedGoalIds: Set<String>
) {
    // Calcular días restantes
    val today = LocalDate.now()
    val daysRemaining = ChronoUnit.DAYS.between(today, CHALLENGE_END_DATE).coerceAtLeast(0)
    
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetColors.Background)
            .padding(16.dp)
    ) {
        // Header con días restantes
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally
        ) {
            // Título y metas
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = "Metas de Hoy",
                    style = TextStyle(
                        color = ColorProvider(day = WidgetColors.TextPrimary, night = WidgetColors.TextPrimary),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                
                // Contador de metas cumplidas
                val fulfilled = goals.count { it.id !in failedGoalIds }
                val total = goals.size
                Text(
                    text = if (total > 0) "$fulfilled de $total cumplidas" else "Sin metas",
                    style = TextStyle(
                        color = ColorProvider(day = WidgetColors.TextSecondary, night = WidgetColors.TextSecondary),
                        fontSize = 12.sp
                    )
                )
            }
            
            // Badge de días restantes
            if (daysRemaining > 0) {
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(8.dp)
                        .background(WidgetColors.PrimaryContainer)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$daysRemaining",
                            style = TextStyle(
                                color = ColorProvider(day = WidgetColors.Primary, night = WidgetColors.Primary),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "días",
                            style = TextStyle(
                                color = ColorProvider(day = WidgetColors.Primary, night = WidgetColors.Primary),
                                fontSize = 9.sp
                            )
                        )
                    }
                }
                
                Spacer(modifier = GlanceModifier.width(8.dp))
            }
            
            // Botón de sincronización
            Box(
                modifier = GlanceModifier
                    .size(36.dp)
                    .cornerRadius(12.dp)
                    .background(WidgetColors.PrimaryContainer)
                    .clickable(onClick = actionRunCallback<RefreshWidgetAction>()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "↻",
                    style = TextStyle(
                        color = ColorProvider(day = WidgetColors.Primary, night = WidgetColors.Primary),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        
        Spacer(modifier = GlanceModifier.height(12.dp))
        
        if (goals.isEmpty()) {
            // Estado vacío
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(WidgetColors.Surface)
                    .cornerRadius(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "🎯",
                        style = TextStyle(fontSize = 28.sp)
                    )
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Text(
                        text = "Sin metas activas",
                        style = TextStyle(
                            color = ColorProvider(day = WidgetColors.TextSecondary, night = WidgetColors.TextSecondary),
                            fontSize = 14.sp
                        )
                    )
                }
            }
        } else {
            LazyColumn {
                items(goals, itemId = { it.id.hashCode().toLong() }) { goal ->
                    val isFailed = goal.id in failedGoalIds
                    
                    WidgetGoalItem(
                        goal = goal,
                        isFailed = isFailed
                    )
                    
                    Spacer(modifier = GlanceModifier.height(8.dp))
                }
            }
        }
    }
}

/**
 * Item individual de meta en el widget con diseño moderno.
 */
@Composable
private fun WidgetGoalItem(
    goal: Goal,
    isFailed: Boolean
) {
    val backgroundColor = if (isFailed) WidgetColors.ErrorLight else WidgetColors.Surface
    val statusColor = if (isFailed) WidgetColors.Error else WidgetColors.Success
    val checkBgColor = if (isFailed) WidgetColors.SurfaceVariant else WidgetColors.SuccessLight
    
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(backgroundColor)
            .cornerRadius(12.dp)
            .clickable(
                onClick = actionRunCallback<ToggleGoalStatusAction>(
                    parameters = actionParametersOf(
                        ActionParameters.Key<String>("goalId") to goal.id,
                        ActionParameters.Key<Boolean>("currentlyFailed") to isFailed
                    )
                )
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Checkbox visual
        Box(
            modifier = GlanceModifier
                .size(32.dp)
                .cornerRadius(16.dp)
                .background(checkBgColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isFailed) "✕" else "✓",
                style = TextStyle(
                    color = ColorProvider(day = statusColor, night = statusColor),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        
        Spacer(modifier = GlanceModifier.width(12.dp))
        
        // Contenido
        Column(modifier = GlanceModifier.defaultWeight()) {
            Text(
                text = goal.title,
                style = TextStyle(
                    color = ColorProvider(day = WidgetColors.TextPrimary, night = WidgetColors.TextPrimary),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1
            )
            
            Text(
                text = if (isFailed) "Incumplida" else "Cumplida",
                style = TextStyle(
                    color = ColorProvider(day = statusColor, night = statusColor),
                    fontSize = 11.sp
                )
            )
        }
    }
}

/**
 * Action callback para refrescar el widget manualmente.
 */
class RefreshWidgetAction : ActionCallback {
    
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        android.util.Log.d("MejoroWidget", "RefreshWidgetAction: Actualizando...")
        
        updateAppWidgetState(context, WidgetStateDefinition, glanceId) { prefs ->
            prefs.toMutablePreferences().apply {
                this[WidgetStateKeys.REFRESH_TIMESTAMP] = System.currentTimeMillis()
            }
        }
        
        MejoroWidget().update(context, glanceId)
    }
}

/**
 * Action callback para alternar el estado de una meta desde el widget.
 */
class ToggleGoalStatusAction : ActionCallback {
    
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val goalId = parameters[ActionParameters.Key<String>("goalId")] ?: return
        
        android.util.Log.d("MejoroWidget", "ToggleGoalStatusAction: goalId=$goalId")
        
        SyncManager.initialize(context)
        
        val newIsFailed: Boolean? = withContext(Dispatchers.IO) {
            try {
                val database = DatabaseProvider.getDatabase(context)
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val now = java.time.LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                
                val existingRecord = database.dailyRecordDao().getRecord(goalId, today)
                val actuallyFailed = existingRecord != null
                
                if (actuallyFailed) {
                    database.dailyRecordDao().deleteRecord(goalId, today)
                    android.util.Log.d("MejoroWidget", "Meta $goalId marcada como CUMPLIDA")
                    false
                } else {
                    val record = com.mejorocadadia.data.db.entities.DailyRecordEntity(
                        id = java.util.UUID.randomUUID().toString(),
                        goalId = goalId,
                        date = today,
                        fulfilled = false,
                        createdAt = now
                    )
                    database.dailyRecordDao().insertRecord(record)
                    android.util.Log.d("MejoroWidget", "Meta $goalId marcada como INCUMPLIDA")
                    true
                }
            } catch (e: Exception) {
                android.util.Log.e("MejoroWidget", "Error toggling goal status", e)
                null
            }
        }
        
        // Actualizar widget inmediatamente
        updateAppWidgetState(context, WidgetStateDefinition, glanceId) { prefs ->
            prefs.toMutablePreferences().apply {
                this[WidgetStateKeys.REFRESH_TIMESTAMP] = System.currentTimeMillis()
            }
        }
        
        MejoroWidget().update(context, glanceId)
        
        // Notificar al SyncManager
        if (newIsFailed != null) {
            SyncManager.notifyChange(
                event = SyncEvent.DailyRecordChanged(goalId = goalId, isFailed = newIsFailed),
                source = SyncSource.WIDGET
            )
        }
    }
}
