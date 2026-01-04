package com.mejorocadadia.ui.theme

import android.app.Activity
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Esquema de colores claro de Mejoro Cada Día.
 * 
 * Diseño moderno, minimalista y luminoso:
 * - Fondo: #F8FAFC (gris muy claro)
 * - Primario: #7C3AED (morado suave)
 * - Success: #22C55E (verde menta)
 * - Error: #EF4444 (rojo suave)
 * - Texto: #0F172A (gris oscuro)
 */
private val LightColorScheme = lightColorScheme(
    // Colores primarios
    primary = Primary,
    onPrimary = TextOnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = PrimaryDark,
    
    // Colores secundarios
    secondary = Secondary,
    onSecondary = TextOnPrimary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = Secondary,
    
    // Colores terciarios (success)
    tertiary = Success,
    onTertiary = TextOnPrimary,
    tertiaryContainer = SuccessContainer,
    onTertiaryContainer = Success,
    
    // Fondos
    background = Background,
    onBackground = TextPrimary,
    
    // Superficies
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceTint = Primary,
    
    // Inverso
    inverseSurface = TextPrimary,
    inverseOnSurface = Surface,
    inversePrimary = PrimaryLight,
    
    // Errores
    error = Error,
    onError = TextOnPrimary,
    errorContainer = ErrorContainer,
    onErrorContainer = Error,
    
    // Bordes
    outline = Border,
    outlineVariant = Divider,
    
    // Scrim
    scrim = Overlay
)

/**
 * Especificaciones de animación para la app.
 * Animaciones suaves y rápidas que no distraen.
 */
object MejoroAnimations {
    // Duración estándar para animaciones
    const val DURATION_SHORT = 150
    const val DURATION_MEDIUM = 250
    const val DURATION_LONG = 350
    
    // Specs de spring para animaciones fluidas
    val springDefault = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )
    
    val springGentle = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessLow
    )
    
    val springSnappy = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessHigh
    )
}

/**
 * Especificaciones de elevación/sombras.
 */
object MejoroElevation {
    const val NONE = 0
    const val CARD = 2
    const val ELEVATED = 4
    const val MODAL = 8
}

/**
 * Especificaciones de esquinas redondeadas.
 */
object MejoroCorners {
    const val SMALL = 8     // Para chips, badges
    const val MEDIUM = 12   // Para cards pequeñas
    const val LARGE = 16    // Para cards principales
    const val XLARGE = 20   // Para modales, bottom sheets
    const val FULL = 9999   // Para botones circulares
}

/**
 * Tema principal de Mejoro Cada Día.
 * 
 * Usa un tema claro moderno y minimalista que transmite:
 * - Calma y serenidad
 * - Motivación y progreso
 * - Disciplina y enfoque
 */
@Composable
fun MejoroCadaDiaTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Fondo claro para status bar y navigation bar
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.surface.toArgb()
            
            // Íconos oscuros en barras de sistema (tema claro)
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = true
                isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
