package com.mejorocadadia.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Paleta de colores de Mejoro Cada Día.
 * 
 * Diseño moderno, minimalista y luminoso.
 * Tema claro que transmite calma, motivación y progreso.
 */

// === COLORES PRIMARIOS ===
val Primary = Color(0xFF7C3AED)           // Morado suave - Color principal
val PrimaryLight = Color(0xFF9F67FF)       // Morado claro para hover/focus
val PrimaryDark = Color(0xFF5B21B6)        // Morado oscuro para estados activos
val PrimaryContainer = Color(0xFFEDE9FE)   // Contenedor morado suave

// === COLORES SECUNDARIOS ===
val Secondary = Color(0xFF2563EB)          // Azul profundo alternativo
val SecondaryContainer = Color(0xFFDBEAFE) // Contenedor azul suave

// === COLORES DE ESTADO ===
val Success = Color(0xFF22C55E)            // Verde menta - Metas cumplidas
val SuccessLight = Color(0xFFDCFCE7)       // Fondo verde suave
val SuccessContainer = Color(0xFFBBF7D0)   // Contenedor verde

val Error = Color(0xFFEF4444)              // Rojo suave no agresivo - Fallos
val ErrorLight = Color(0xFFFEE2E2)         // Fondo rojo suave
val ErrorContainer = Color(0xFFFECACA)     // Contenedor rojo

val Warning = Color(0xFFF59E0B)            // Ámbar - Advertencias
val WarningLight = Color(0xFFFEF3C7)       // Fondo ámbar suave

// === FONDOS ===
val Background = Color(0xFFF8FAFC)         // Gris muy claro / blanco roto
val Surface = Color(0xFFFFFFFF)            // Blanco puro para cards
val SurfaceVariant = Color(0xFFF1F5F9)     // Gris muy suave para superficies secundarias
val SurfaceElevated = Color(0xFFFFFFFF)    // Surface con elevación

// === TEXTOS ===
val TextPrimary = Color(0xFF0F172A)        // Gris oscuro - Texto principal
val TextSecondary = Color(0xFF64748B)      // Gris medio - Texto secundario
val TextTertiary = Color(0xFF94A3B8)       // Gris claro - Texto terciario
val TextOnPrimary = Color(0xFFFFFFFF)      // Texto sobre color primario

// === BORDES Y DIVISORES ===
val Border = Color(0xFFE2E8F0)             // Borde suave
val BorderFocused = Color(0xFF7C3AED)      // Borde cuando está enfocado
val Divider = Color(0xFFF1F5F9)            // Divisor sutil

// === PRIORIDADES ===
val PriorityLow = Color(0xFF3B82F6)        // Azul - Prioridad baja
val PriorityMedium = Color(0xFFF59E0B)     // Ámbar - Prioridad media
val PriorityHigh = Color(0xFFEF4444)       // Rojo - Prioridad alta

// === HEATMAP (Intensidades de cumplimiento) ===
val Heatmap0 = Color(0xFFF1F5F9)           // Sin actividad
val Heatmap25 = Color(0xFFDCFCE7)          // 25% cumplimiento
val Heatmap50 = Color(0xFFBBF7D0)          // 50% cumplimiento
val Heatmap75 = Color(0xFF86EFAC)          // 75% cumplimiento
val Heatmap100 = Color(0xFF22C55E)         // 100% cumplimiento

// === SOMBRAS Y OVERLAYS ===
val Overlay = Color(0x0A0F172A)            // Overlay muy sutil
val Shadow = Color(0x1A0F172A)             // Sombra suave

// === GRADIENTES (para fondos decorativos) ===
val GradientStart = Color(0xFFF8FAFC)      // Inicio del gradiente
val GradientEnd = Color(0xFFEDE9FE)        // Fin del gradiente (tinte morado)

// === NAVEGACIÓN ===
val NavBarBackground = Color(0xFFFFFFFF)   // Fondo de navigation bar
val NavItemActive = Color(0xFF7C3AED)      // Item activo
val NavItemInactive = Color(0xFF94A3B8)    // Item inactivo

// === COLORES LEGACY (para compatibilidad) ===
val Card = Surface
val Accent = Primary
val BorderSubtle = Border
val OnSurfaceVariant = TextSecondary
