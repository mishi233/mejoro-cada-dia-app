package com.mejorocadadia.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mejorocadadia.domain.models.AnnualGoalState
import com.mejorocadadia.domain.models.DailyGoalStatus
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.domain.models.Priority
import com.mejorocadadia.ui.theme.*

/**
 * Card para mostrar una meta diaria con su estado de cumplimiento.
 * 
 * Diseño moderno con:
 * - Check visual grande y animado
 * - Feedback háptico al interactuar
 * - Animaciones suaves de estado
 * - Sombras sutiles
 */
@Composable
fun DailyGoalCard(
    goalStatus: DailyGoalStatus,
    onMarkFailed: () -> Unit,
    onMarkFulfilled: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isFulfilled = goalStatus.fulfilled
    
    // Animaciones de estado
    val cardScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cardScale"
    )
    
    val backgroundColor by animateColorAsState(
        targetValue = if (isFulfilled) Surface else ErrorLight.copy(alpha = 0.4f),
        animationSpec = tween(MejoroAnimations.DURATION_MEDIUM),
        label = "backgroundColor"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isFulfilled) Border else Error.copy(alpha = 0.3f),
        animationSpec = tween(MejoroAnimations.DURATION_MEDIUM),
        label = "borderColor"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .scale(cardScale)
            .shadow(
                elevation = if (isFulfilled) 2.dp else 1.dp,
                shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                ambientColor = if (isFulfilled) Shadow else Error.copy(alpha = 0.1f),
                spotColor = if (isFulfilled) Shadow else Error.copy(alpha = 0.15f)
            )
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(MejoroCorners.LARGE.dp)
            ),
        shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Check visual grande
            GoalCheckButton(
                isChecked = isFulfilled,
                onToggle = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (isFulfilled) onMarkFailed() else onMarkFulfilled()
                }
            )
            
            // Contenido principal
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Título con prioridad
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = goalStatus.goal.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isFulfilled) TextPrimary else TextPrimary,
                        textDecoration = if (!isFulfilled) TextDecoration.None else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    
                    PriorityBadge(priority = goalStatus.goal.priority)
                }
                
                // Descripción
                goalStatus.goal.description?.let { desc ->
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Estado badge
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    StatusBadge(
                        text = if (isFulfilled) "Cumplida" else "Incumplida",
                        color = if (isFulfilled) Success else Error
                    )
                }
            }
        }
    }
}

/**
 * Botón de check grande y animado.
 */
@Composable
private fun GoalCheckButton(
    isChecked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    
    // Animación de escala al presionar
    val scale by animateFloatAsState(
        targetValue = if (isChecked) 1f else 0.95f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )
    
    // Animación de color
    val containerColor by animateColorAsState(
        targetValue = if (isChecked) Success else SurfaceVariant,
        animationSpec = tween(MejoroAnimations.DURATION_MEDIUM),
        label = "containerColor"
    )
    
    val iconColor by animateColorAsState(
        targetValue = if (isChecked) TextOnPrimary else TextTertiary,
        animationSpec = tween(MejoroAnimations.DURATION_MEDIUM),
        label = "iconColor"
    )
    
    Box(
        modifier = modifier
            .size(48.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = rememberRipple(bounded = true, color = if (isChecked) Success else Primary),
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = isChecked,
            transitionSpec = {
                (scaleIn(animationSpec = tween(200)) + fadeIn())
                    .togetherWith(scaleOut(animationSpec = tween(200)) + fadeOut())
            },
            label = "checkIcon"
        ) { checked ->
            Icon(
                imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (checked) "Cumplida" else "No cumplida",
                tint = iconColor,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

/**
 * Badge de prioridad con colores distintivos.
 */
@Composable
fun PriorityBadge(
    priority: Priority,
    modifier: Modifier = Modifier
) {
    val (color, label) = when (priority) {
        Priority.LOW -> PriorityLow to "Baja"
        Priority.MEDIUM -> PriorityMedium to "Media"
        Priority.HIGH -> PriorityHigh to "Alta"
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(MejoroCorners.SMALL.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

/**
 * Indicador visual de prioridad (punto de color).
 */
@Composable
fun PriorityIndicator(
    priority: Priority,
    modifier: Modifier = Modifier
) {
    val color = when (priority) {
        Priority.LOW -> PriorityLow
        Priority.MEDIUM -> PriorityMedium
        Priority.HIGH -> PriorityHigh
    }
    
    Box(
        modifier = modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color)
    )
}

/**
 * Card simple para mostrar una meta (sin estado de cumplimiento).
 * Usado en la pantalla de gestión de metas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalCard(
    goal: Goal,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                ambientColor = Shadow,
                spotColor = Shadow
            ),
        onClick = onClick,
        shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
            pressedElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Indicador de prioridad grande
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(MejoroCorners.MEDIUM.dp))
                    .background(
                        when (goal.priority) {
                            Priority.LOW -> PriorityLow.copy(alpha = 0.12f)
                            Priority.MEDIUM -> PriorityMedium.copy(alpha = 0.12f)
                            Priority.HIGH -> PriorityHigh.copy(alpha = 0.12f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                PriorityIndicator(priority = goal.priority)
            }
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                goal.description?.let { desc ->
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            
            // Flecha de navegación sutil
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Card para la pantalla de confirmación.
 */
@Composable
fun ConfirmationGoalCard(
    goal: Goal,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 1.dp,
                shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                ambientColor = Shadow,
                spotColor = Shadow
            ),
        shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PriorityIndicator(priority = goal.priority)
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                
                goal.description?.let { desc ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Card para mostrar una meta anual con posibilidad de marcarla como cumplida.
 * 
 * Las metas anuales:
 * - Solo se pueden marcar como cumplidas UNA VEZ
 * - NO se pueden marcar como incumplidas
 * - Requieren confirmación antes de marcarse como cumplidas
 */
@Composable
fun AnnualGoalCard(
    goal: Goal,
    onMarkCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isCompleted = goal.state == AnnualGoalState.COMPLETED
    
    // Animaciones de estado
    val backgroundColor by animateColorAsState(
        targetValue = if (isCompleted) SuccessLight else Surface,
        animationSpec = tween(MejoroAnimations.DURATION_MEDIUM),
        label = "backgroundColor"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isCompleted) Success.copy(alpha = 0.3f) else Border,
        animationSpec = tween(MejoroAnimations.DURATION_MEDIUM),
        label = "borderColor"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isCompleted) 3.dp else 2.dp,
                shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                ambientColor = if (isCompleted) Success.copy(alpha = 0.1f) else Shadow,
                spotColor = if (isCompleted) Success.copy(alpha = 0.15f) else Shadow
            )
            .border(
                width = if (isCompleted) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(MejoroCorners.LARGE.dp)
            ),
        shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Icono de estado
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(MejoroCorners.MEDIUM.dp))
                    .background(
                        if (isCompleted) Success.copy(alpha = 0.2f)
                        else Primary.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Outlined.EmojiEvents else Icons.Rounded.Star,
                    contentDescription = null,
                    tint = if (isCompleted) Success else Primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            // Contenido
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = goal.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    
                    PriorityBadge(priority = goal.priority)
                }
                
                goal.description?.let { desc ->
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Badge de estado
                StatusBadge(
                    text = if (isCompleted) "✓ Cumplida" else "Pendiente",
                    color = if (isCompleted) Success else Primary
                )
            }
            
            // Botón para marcar como cumplida (solo si está pendiente)
            if (!isCompleted) {
                FilledTonalButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onMarkCompleted()
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Success.copy(alpha = 0.15f),
                        contentColor = Success
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Marcar cumplida",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Cumplir",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
