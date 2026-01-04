package com.mejorocadadia.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mejorocadadia.MainActivity
import com.mejorocadadia.R
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Helper para gestionar las notificaciones push de recordatorio diario.
 * 
 * Se encarga de:
 * - Crear el canal de notificaciones
 * - Cargar las frases motivacionales desde el JSON
 * - Mostrar las notificaciones con una frase aleatoria
 */
@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_ID = "mejoro_cada_dia_reminders"
        const val CHANNEL_NAME = "Recordatorios diarios"
        const val CHANNEL_DESCRIPTION = "Notificaciones de recordatorio para registrar tu progreso diario"
        const val NOTIFICATION_ID = 1001
    }

    private val notificationManager: NotificationManagerCompat = NotificationManagerCompat.from(context)
    private var phrases: List<String> = emptyList()

    init {
        createNotificationChannel()
        loadPhrases()
    }

    /**
     * Crea el canal de notificaciones para Android 8.0+
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                setShowBadge(true)
            }
            
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Carga las frases motivacionales desde el archivo JSON
     */
    private fun loadPhrases() {
        try {
            val inputStream = context.resources.openRawResource(R.raw.motivational_phrases)
            val jsonString = inputStream.bufferedReader().use { it.readText() }
            val phrasesData = Json.decodeFromString<PhrasesData>(jsonString)
            phrases = phrasesData.phrases
        } catch (e: Exception) {
            // Fallback en caso de error
            phrases = listOf("¡Sigue adelante! ¿Ya registraste tu progreso de hoy?")
        }
    }

    /**
     * Obtiene una frase motivacional aleatoria
     */
    fun getRandomPhrase(): String {
        return if (phrases.isNotEmpty()) {
            phrases.random()
        } else {
            "¡Sigue adelante! ¿Ya registraste tu progreso de hoy?"
        }
    }

    /**
     * Muestra una notificación con una frase motivacional aleatoria
     */
    fun showDailyReminder() {
        // Verificar permiso de notificaciones para Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        val phrase = getRandomPhrase()

        // Intent para abrir la app al tocar la notificación
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Mejoro Cada Día")
            .setContentText(phrase)
            .setStyle(NotificationCompat.BigTextStyle().bigText(phrase))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        try {
            notificationManager.notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // Permiso no otorgado
        }
    }

    /**
     * Verifica si las notificaciones están habilitadas
     */
    fun areNotificationsEnabled(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            notificationManager.areNotificationsEnabled()
        }
    }
}

/**
 * Modelo de datos para las frases motivacionales
 */
@Serializable
data class PhrasesData(
    val phrases: List<String>
)

