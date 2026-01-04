package com.mejorocadadia.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Today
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
import com.mejorocadadia.domain.models.Goal
import com.mejorocadadia.ui.components.*
import com.mejorocadadia.ui.theme.*
import com.mejorocadadia.ui.viewmodel.GoalsViewModel
import kotlinx.coroutines.launch

/**
 * Pantalla de gestión de metas.
 * 
 * Diseño moderno con:
 * - Header con título grande
 * - Tabs elegantes para cambiar entre tipos
 * - FAB flotante para crear metas
 * - Animaciones de entrada escalonadas
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun GoalsScreen(
    onNavigateToCreateGoal: () -> Unit,
    viewModel: GoalsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreateGoal,
                modifier = Modifier
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                        ambientColor = Primary.copy(alpha = 0.3f),
                        spotColor = Primary.copy(alpha = 0.4f)
                    ),
                shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                containerColor = Primary,
                contentColor = TextOnPrimary
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Crear meta",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // === HEADER ===
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PrimaryContainer.copy(alpha = 0.3f),
                                Background
                            )
                        )
                    )
                    .padding(horizontal = 20.dp)
                    .padding(top = 24.dp, bottom = 16.dp)
            ) {
                Text(
                    text = "Mis Metas",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
            }

            // === TABS MODERNOS ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp)
                    .clip(RoundedCornerShape(MejoroCorners.MEDIUM.dp))
                    .background(SurfaceVariant),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TabButton(
                    text = "Diarias",
                    count = uiState.dailyGoals.size,
                    icon = Icons.Rounded.Today,
                    selected = pagerState.currentPage == 0,
                    onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                    modifier = Modifier.weight(1f)
                )
                
                TabButton(
                    text = "Anuales",
                    count = uiState.annualGoals.size,
                    icon = Icons.Rounded.CalendarMonth,
                    selected = pagerState.currentPage == 1,
                    onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                    modifier = Modifier.weight(1f)
                )
            }

            // === CONTENT ===
            if (uiState.isLoading) {
                MejoroLoadingIndicator()
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> GoalsList(
                            goals = uiState.dailyGoals,
                            emptyMessage = "No tienes metas diarias",
                            emptySubtitle = "Toca + para crear tu primera meta diaria",
                            emptyEmoji = "📅",
                            onGoalClick = { /* TODO: Edit */ }
                        )
                        1 -> GoalsList(
                            goals = uiState.annualGoals,
                            emptyMessage = "No tienes metas anuales",
                            emptySubtitle = "Toca + para definir tus objetivos del año",
                            emptyEmoji = "🎯",
                            onGoalClick = { /* TODO: Edit */ }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(
    text: String,
    count: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) Surface else Color.Transparent,
        animationSpec = tween(MejoroAnimations.DURATION_SHORT),
        label = "tabBg"
    )
    
    val contentColor by animateColorAsState(
        targetValue = if (selected) Primary else TextSecondary,
        animationSpec = tween(MejoroAnimations.DURATION_SHORT),
        label = "tabContent"
    )
    
    Surface(
        onClick = onClick,
        modifier = modifier.padding(4.dp),
        shape = RoundedCornerShape(MejoroCorners.SMALL.dp),
        color = backgroundColor,
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
            
            if (count > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Primary.copy(alpha = 0.15f) else TextSecondary.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun GoalsList(
    goals: List<Goal>,
    emptyMessage: String,
    emptySubtitle: String,
    emptyEmoji: String,
    onGoalClick: (Goal) -> Unit
) {
    if (goals.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = emptyEmoji,
                    style = MaterialTheme.typography.displayLarge
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = emptySubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 100.dp // Espacio para FAB
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(
                items = goals,
                key = { _, goal -> goal.id }
            ) { index, goal ->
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
                        initialOffsetY = { it / 3 }
                    )
                ) {
                    GoalCard(
                        goal = goal,
                        onClick = { onGoalClick(goal) }
                    )
                }
            }
        }
    }
}
