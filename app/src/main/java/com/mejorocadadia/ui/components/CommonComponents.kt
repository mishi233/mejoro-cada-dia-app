package com.mejorocadadia.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mejorocadadia.ui.theme.*

/**
 * Botón principal de la app.
 * Diseño moderno con sombra sutil y animación de press.
 */
@Composable
fun MejoroButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .height(56.dp)
            .shadow(
                elevation = if (enabled) 4.dp else 0.dp,
                shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                ambientColor = Primary.copy(alpha = 0.2f),
                spotColor = Primary.copy(alpha = 0.3f)
            ),
        shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Primary,
            contentColor = TextOnPrimary,
            disabledContainerColor = Primary.copy(alpha = 0.4f),
            disabledContentColor = TextOnPrimary.copy(alpha = 0.6f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 2.dp
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = TextOnPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/**
 * Botón secundario (outlined) con estilo moderno.
 */
@Composable
fun MejoroOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                colors = if (enabled) listOf(Primary, PrimaryLight) else listOf(Border, Border)
            )
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = Primary,
            disabledContentColor = TextTertiary
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/**
 * Campo de texto estilizado con diseño moderno.
 */
@Composable
fun MejoroTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    supportingText: String? = null,
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { 
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            ) 
        },
        modifier = modifier.fillMaxWidth(),
        singleLine = singleLine,
        maxLines = maxLines,
        isError = isError,
        supportingText = supportingText?.let {
            { Text(text = it, style = MaterialTheme.typography.bodySmall) }
        },
        shape = RoundedCornerShape(MejoroCorners.MEDIUM.dp),
        colors = OutlinedTextFieldDefaults.colors(
            // Colores normales
            focusedBorderColor = Primary,
            unfocusedBorderColor = Border,
            focusedLabelColor = Primary,
            unfocusedLabelColor = TextSecondary,
            cursorColor = Primary,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            // Colores de error
            errorBorderColor = Error,
            errorLabelColor = Error,
            errorCursorColor = Error,
            // Containers
            focusedContainerColor = Surface,
            unfocusedContainerColor = SurfaceVariant.copy(alpha = 0.5f),
            errorContainerColor = ErrorLight.copy(alpha = 0.3f)
        )
    )
}

/**
 * Indicador de carga con animación suave.
 */
@Composable
fun MejoroLoadingIndicator(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Indicador con efecto de pulso
        val infiniteTransition = rememberInfiniteTransition(label = "loading")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )
        
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = Primary.copy(alpha = alpha),
            strokeWidth = 4.dp,
            trackColor = PrimaryContainer
        )
    }
}

/**
 * Estado vacío con mensaje e ícono opcional.
 */
@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
    icon: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon?.invoke()
        
        if (icon != null) {
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Card de estadísticas con diseño moderno.
 */
@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    valueColor: Color = TextPrimary
) {
    Card(
        modifier = modifier
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                ambientColor = Shadow,
                spotColor = Shadow
            ),
        shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                color = valueColor
            )
            
            subtitle?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary
                )
            }
        }
    }
}

/**
 * Barra de porcentaje con animación y colores dinámicos.
 */
@Composable
fun PercentageBar(
    percentage: Double,
    modifier: Modifier = Modifier
) {
    val animatedPercentage by animateFloatAsState(
        targetValue = (percentage / 100).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(
            durationMillis = MejoroAnimations.DURATION_MEDIUM,
            easing = FastOutSlowInEasing
        ),
        label = "percentage"
    )
    
    val barColor by animateColorAsState(
        targetValue = when {
            percentage >= 90 -> Success
            percentage >= 70 -> Color(0xFF84CC16) // Lime
            percentage >= 50 -> Warning
            else -> Error
        },
        animationSpec = tween(MejoroAnimations.DURATION_SHORT),
        label = "barColor"
    )
    
    Box(
        modifier = modifier
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction = animatedPercentage)
                .clip(RoundedCornerShape(4.dp))
                .background(barColor)
        )
    }
}

/**
 * Sección con título y estilo consistente.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        
        action?.invoke()
    }
}

/**
 * Badge/Chip para mostrar estados o categorías.
 */
@Composable
fun StatusBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val backgroundColor = color.copy(alpha = 0.12f)
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(MejoroCorners.SMALL.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

/**
 * Divider sutil para separar secciones.
 */
@Composable
fun MejoroDivider(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .height(1.dp)
            .background(Divider)
    )
}

/**
 * Card contenedor estándar con sombra sutil.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MejoroCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = modifier
        .shadow(
            elevation = 2.dp,
            shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
            ambientColor = Shadow,
            spotColor = Shadow
        )
    
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = cardModifier,
            shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
            colors = CardDefaults.cardColors(containerColor = Surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            content = content
        )
    } else {
        Card(
            modifier = cardModifier,
            shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
            colors = CardDefaults.cardColors(containerColor = Surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            content = content
        )
    }
}
