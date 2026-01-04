package com.mejorocadadia.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.TrendingDown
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
import com.mejorocadadia.domain.models.HeatmapDay
import com.mejorocadadia.ui.components.*
import com.mejorocadadia.ui.theme.*
import com.mejorocadadia.ui.viewmodel.StatisticsViewModel
import java.time.format.TextStyle
import java.util.Locale

/**
 * Pantalla de estadísticas.
 * 
 * Diseño moderno con:
 * - Cards de resumen con íconos y colores
 * - Heatmap visual de actividad
 * - Gráfico de progreso mensual
 * - Lista de metas más incumplidas
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Estadísticas ${uiState.selectedYear}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.exportToCsv() }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FileDownload,
                            contentDescription = "Exportar CSV",
                            tint = Primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Background
                )
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            MejoroLoadingIndicator(modifier = Modifier.padding(paddingValues))
            return@Scaffold
        }

        val stats = uiState.statistics
        if (stats == null) {
            EmptyState(
                message = "No hay datos para mostrar aún.\nComienza a registrar tus metas.",
                modifier = Modifier.padding(paddingValues)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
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
                                    SuccessLight.copy(alpha = 0.3f),
                                    Background
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Tu progreso este año",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            }

            // === CARDS DE RESUMEN PRINCIPAL ===
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Cumplimiento
                    StatsHighlightCard(
                        title = "Cumplimiento",
                        value = "${String.format("%.0f", stats.totalFulfillmentPercentage)}%",
                        subtitle = "${stats.totalExpectedDays - stats.totalFailures}/${stats.totalExpectedDays} días",
                        icon = Icons.Rounded.TrendingUp,
                        iconTint = if (stats.totalFulfillmentPercentage >= 70) Success else Warning,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Racha actual
                    StatsHighlightCard(
                        title = "Racha Actual",
                        value = "${stats.currentStreak}",
                        subtitle = "días seguidos",
                        icon = Icons.Rounded.LocalFireDepartment,
                        iconTint = if (stats.currentStreak >= 7) Error else Warning,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Mejor racha
                    StatsHighlightCard(
                        title = "Mejor Racha",
                        value = "${stats.bestStreak}",
                        subtitle = "días",
                        icon = Icons.Rounded.EmojiEvents,
                        iconTint = PriorityMedium,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Incumplimientos
                    StatsHighlightCard(
                        title = "Incumplimientos",
                        value = "${stats.totalFailures}",
                        subtitle = "total",
                        icon = Icons.Rounded.TrendingDown,
                        iconTint = Error,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // === HEATMAP ===
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SectionHeader(
                    title = "Actividad Reciente",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            item {
                MejoroCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Últimos 35 días en filas de 7
                        val recentDays = stats.heatmapData.takeLast(35)
                        val weeks = recentDays.chunked(7)
                        
                        weeks.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                week.forEach { day ->
                                    HeatmapCell(day = day)
                                }
                                // Rellenar semana incompleta
                                repeat(7 - week.size) {
                                    Spacer(modifier = Modifier.size(28.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        
                        // Leyenda
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Menos",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextTertiary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            listOf(Heatmap0, Heatmap25, Heatmap50, Heatmap75, Heatmap100).forEach { color ->
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(color)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Más",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextTertiary
                            )
                        }
                    }
                }
            }

            // === COMPARACIÓN MENSUAL ===
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SectionHeader(
                    title = "Progreso Mensual",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            item {
                MejoroCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        stats.monthlyComparison.forEach { monthly ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = monthly.month.month.getDisplayName(
                                        TextStyle.SHORT,
                                        Locale("es", "ES")
                                    ).replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.width(48.dp)
                                )
                                
                                Spacer(modifier = Modifier.width(12.dp))
                                
                                PercentageBar(
                                    percentage = monthly.fulfillmentPercentage,
                                    modifier = Modifier.weight(1f)
                                )
                                
                                Spacer(modifier = Modifier.width(12.dp))
                                
                                Text(
                                    text = "${String.format("%.0f", monthly.fulfillmentPercentage)}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = when {
                                        monthly.fulfillmentPercentage >= 90 -> Success
                                        monthly.fulfillmentPercentage >= 70 -> TextPrimary
                                        else -> Error
                                    },
                                    modifier = Modifier.width(44.dp),
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }
                }
            }

            // === METAS MÁS INCUMPLIDAS ===
            if (stats.mostFailedGoals.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionHeader(
                        title = "Áreas de Mejora",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                items(stats.mostFailedGoals) { goalFailure ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 8.dp)
                            .shadow(
                                elevation = 1.dp,
                                shape = RoundedCornerShape(MejoroCorners.MEDIUM.dp),
                                ambientColor = Error.copy(alpha = 0.1f),
                                spotColor = Error.copy(alpha = 0.15f)
                            ),
                        shape = RoundedCornerShape(MejoroCorners.MEDIUM.dp),
                        colors = CardDefaults.cardColors(containerColor = ErrorLight.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Error)
                                )
                                Text(
                                    text = goalFailure.goal.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                            }
                            
                            StatusBadge(
                                text = "${goalFailure.failureCount} fallos",
                                color = Error
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    // Snackbars
    uiState.exportSuccess?.let { message ->
        Snackbar(
            modifier = Modifier.padding(16.dp),
            containerColor = SuccessLight,
            contentColor = Success,
            action = {
                TextButton(onClick = { viewModel.clearMessages() }) {
                    Text("OK", color = Primary)
                }
            }
        ) {
            Text(message)
        }
    }
}

@Composable
private fun StatsHighlightCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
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
        colors = CardDefaults.cardColors(containerColor = Surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Ícono
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(MejoroCorners.MEDIUM.dp))
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary
            )
        }
    }
}

@Composable
private fun HeatmapCell(day: HeatmapDay) {
    val color = when {
        day.fulfillmentPercentage >= 100 -> Heatmap100
        day.fulfillmentPercentage >= 75 -> Heatmap75
        day.fulfillmentPercentage >= 50 -> Heatmap50
        day.fulfillmentPercentage >= 25 -> Heatmap25
        else -> Heatmap0
    }
    
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(color)
    )
}
