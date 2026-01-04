package com.mejorocadadia.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mejorocadadia.domain.models.AnnualGoalState
import com.mejorocadadia.ui.components.*
import com.mejorocadadia.ui.theme.*
import com.mejorocadadia.ui.viewmodel.DashboardViewModel
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Pantalla principal (Dashboard).
 * 
 * Diseño moderno y limpio que muestra:
 * - Saludo personalizado con fecha
 * - Estadísticas rápidas del día
 * - Lista de metas diarias con estado
 * - Sección de metas anuales
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToConfirmation: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        MejoroLoadingIndicator()
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // === HEADER CON GRADIENTE ===
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PrimaryContainer.copy(alpha = 0.4f),
                                Background
                            )
                        )
                    )
                    .padding(horizontal = 20.dp)
                    .padding(top = 24.dp, bottom = 16.dp)
            ) {
                Column {
                    // Saludo y fecha
                    Text(
                        text = "Hoy",
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = uiState.todayDate.format(
                            DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
                                .withLocale(Locale("es", "ES"))
                        ).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            }
        }
        
        // === COUNTDOWN HASTA FIN DEL RETO ===
        item {
            val countdown = uiState.challengeCountdown
            
            AnimatedVisibility(
                visible = countdown.daysRemaining > 0,
                enter = fadeIn() + expandVertically()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 16.dp)
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                            ambientColor = Primary.copy(alpha = 0.15f),
                            spotColor = Primary.copy(alpha = 0.2f)
                        ),
                    shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Header del countdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(MejoroCorners.MEDIUM.dp))
                                        .background(PrimaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccessTime,
                                        contentDescription = null,
                                        tint = Primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "Reto 2026",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            
                            // Porcentaje del año
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(MejoroCorners.SMALL.dp))
                                    .background(
                                        if (countdown.percentageCompleted >= 50f) 
                                            SuccessLight 
                                        else 
                                            PrimaryContainer
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${countdown.percentageCompleted.toInt()}% del año",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (countdown.percentageCompleted >= 50f) Success else Primary
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Número grande de días
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "${countdown.daysRemaining}",
                                style = MaterialTheme.typography.displayMedium,
                                color = Primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "días",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextSecondary,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        
                        Text(
                            text = "para completar tus metas",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Barra de progreso del año
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LinearProgressIndicator(
                                progress = countdown.percentageCompleted / 100f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Primary,
                                trackColor = PrimaryContainer,
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Info adicional
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${countdown.weeksRemaining}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "semanas",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(32.dp)
                                        .background(Divider)
                                )
                                
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${countdown.monthsRemaining}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "meses",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // === RESUMEN RÁPIDO ===
        item {
            val fulfilledCount = uiState.dailyGoals.count { it.fulfilled }
            val totalCount = uiState.dailyGoals.size
            val percentage = if (totalCount > 0) (fulfilledCount * 100) / totalCount else 100
            
            if (totalCount > 0) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Card de progreso del día
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .shadow(
                                    elevation = 2.dp,
                                    shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                                    ambientColor = Shadow,
                                    spotColor = Shadow
                                ),
                            shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                            colors = CardDefaults.cardColors(containerColor = Surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$fulfilledCount/$totalCount",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (fulfilledCount == totalCount) Success else Primary
                                )
                                Text(
                                    text = "metas cumplidas",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        
                        // Card de porcentaje
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .shadow(
                                    elevation = 2.dp,
                                    shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                                    ambientColor = Shadow,
                                    spotColor = Shadow
                                ),
                            shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (percentage >= 100) SuccessLight else Surface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrendingUp,
                                        contentDescription = null,
                                        tint = if (percentage >= 100) Success else Primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "$percentage%",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = if (percentage >= 100) Success else Primary
                                    )
                                }
                                Text(
                                    text = "cumplimiento",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // === BANNER DE METAS NO CONFIRMADAS ===
        if (uiState.hasUnconfirmedGoals) {
            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + expandVertically()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 16.dp)
                            .shadow(
                                elevation = 2.dp,
                                shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                                ambientColor = Warning.copy(alpha = 0.2f),
                                spotColor = Warning.copy(alpha = 0.3f)
                            ),
                        shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                        colors = CardDefaults.cardColors(containerColor = WarningLight),
                        onClick = onNavigateToConfirmation
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(MejoroCorners.MEDIUM.dp))
                                    .background(Warning.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = null,
                                    tint = Warning,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Metas pendientes de confirmar",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Toca para revisar y confirmar tus compromisos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // === SECCIÓN DE METAS DIARIAS ===
        item {
            SectionHeader(
                title = "Metas Diarias",
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        if (uiState.dailyGoals.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "🎯",
                            style = MaterialTheme.typography.displayMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No hay metas diarias activas",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Crea nuevas metas desde la pestaña Metas",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            itemsIndexed(
                items = uiState.dailyGoals,
                key = { _, item -> item.goal.id }
            ) { index, goalStatus ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(
                        animationSpec = tween(
                            durationMillis = MejoroAnimations.DURATION_MEDIUM,
                            delayMillis = index * 50
                        )
                    ) + slideInVertically(
                        animationSpec = tween(
                            durationMillis = MejoroAnimations.DURATION_MEDIUM,
                            delayMillis = index * 50
                        ),
                        initialOffsetY = { it / 2 }
                    )
                ) {
                    DailyGoalCard(
                        goalStatus = goalStatus,
                        onMarkFailed = { viewModel.markGoalFailed(goalStatus.goal.id) },
                        onMarkFulfilled = { viewModel.markGoalFulfilled(goalStatus.goal.id) },
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp)
                    )
                }
            }
        }

        // === SECCIÓN DE METAS ANUALES ===
        if (uiState.annualGoals.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(
                    title = "Metas Anuales",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            
            // Contador de metas anuales cumplidas
            item {
                val completedCount = uiState.annualGoals.count { it.state == AnnualGoalState.COMPLETED }
                val totalCount = uiState.annualGoals.size
                
                if (totalCount > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(MejoroCorners.MEDIUM.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (completedCount == totalCount) SuccessLight else PrimaryContainer.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Progreso anual",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (completedCount == totalCount) Success else Primary
                                )
                                Text(
                                    text = "$completedCount de $totalCount cumplidas",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (completedCount == totalCount) Success else Primary
                                )
                            }
                        }
                    }
                }
            }

            items(
                items = uiState.annualGoals,
                key = { it.id }
            ) { goal ->
                AnnualGoalCard(
                    goal = goal,
                    onMarkCompleted = { viewModel.requestAnnualGoalCompletion(goal) },
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp)
                )
            }
        }
    }

    // === DIÁLOGO DE CONFIRMACIÓN DE META ANUAL ===
    uiState.annualGoalToConfirm?.let { goal ->
        AlertDialog(
            onDismissRequest = { viewModel.cancelAnnualGoalConfirmation() },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Warning,
                    contentDescription = null,
                    tint = Warning,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "¿Marcar como cumplida?",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Estás a punto de marcar como cumplida:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
                        shape = RoundedCornerShape(MejoroCorners.MEDIUM.dp)
                    ) {
                        Text(
                            text = goal.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    
                    Text(
                        text = "⚠️ Esta acción no se puede deshacer. Las metas anuales solo se pueden cumplir una vez.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Warning
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmAnnualGoalCompletion() },
                    colors = ButtonDefaults.buttonColors(containerColor = Success)
                ) {
                    Text("Sí, la cumplí")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelAnnualGoalConfirmation() }) {
                    Text("Cancelar")
                }
            }
        )
    }
    
    // === DIÁLOGO DE FELICITACIÓN POR COMPLETAR EL RETO (31 dic 2026) ===
    if (uiState.isChallengeCompleted) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissChallengeCompleted() },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Celebration,
                    contentDescription = null,
                    tint = Success,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "🎉 ¡Felicidades! 🎉",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Has completado el reto",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        color = TextPrimary
                    )
                    
                    Text(
                        text = "Llegaste al 31 de diciembre de 2026. Has demostrado una dedicación increíble durante todo este tiempo.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = TextSecondary
                    )
                    
                    Text(
                        text = "🏆 ¡Eres una persona extraordinaria! 🏆",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        color = Success
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissChallengeCompleted() },
                    colors = ButtonDefaults.buttonColors(containerColor = Success)
                ) {
                    Text("¡Gracias!")
                }
            }
        )
    }

    // Snackbar de error
    uiState.error?.let { error ->
        Snackbar(
            modifier = Modifier.padding(16.dp),
            containerColor = ErrorContainer,
            contentColor = Error,
            action = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK", color = Primary)
                }
            }
        ) {
            Text(error)
        }
    }
    
    // Snackbar de éxito (meta anual cumplida)
    uiState.successMessage?.let { message ->
        Snackbar(
            modifier = Modifier.padding(16.dp),
            containerColor = SuccessContainer,
            contentColor = Success,
            action = {
                TextButton(onClick = { viewModel.clearSuccessMessage() }) {
                    Text("OK", color = Success)
                }
            }
        ) {
            Text(message)
        }
    }
}
