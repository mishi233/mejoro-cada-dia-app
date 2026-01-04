package com.mejorocadadia.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Handshake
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
import com.mejorocadadia.domain.models.GoalType
import com.mejorocadadia.ui.components.*
import com.mejorocadadia.ui.theme.*
import com.mejorocadadia.ui.viewmodel.ConfirmationViewModel

/**
 * Pantalla de confirmación de metas.
 * 
 * Diseño moderno que enfatiza el compromiso personal.
 * Representa un momento de reflexión antes de activar las metas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmationScreen(
    onConfirmationComplete: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ConfirmationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Navegar cuando se complete la confirmación
    LaunchedEffect(uiState.confirmationSuccess) {
        if (uiState.confirmationSuccess) {
            onConfirmationComplete()
        }
    }

    // Mostrar errores
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(
                message = error,
                duration = SnackbarDuration.Long
            )
            viewModel.clearError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Confirmar Metas",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBack,
                            contentDescription = "Volver",
                            tint = TextPrimary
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
            MejoroLoadingIndicator()
            return@Scaffold
        }

        // Estado: todas confirmadas
        if (uiState.unconfirmedGoals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                SuccessLight.copy(alpha = 0.3f),
                                Background
                            )
                        )
                    )
                    .padding(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Ícono de éxito
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(MejoroCorners.XLARGE.dp))
                            .background(SuccessLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Success,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    
                    Text(
                        text = "¡Todo listo!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    
                    Text(
                        text = "Todas las metas están confirmadas.\nEs hora de cumplirlas.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    MejoroOutlinedButton(
                        text = "Volver al inicio",
                        onClick = onNavigateBack
                    )
                }
            }
            return@Scaffold
        }

        // Lista de metas a confirmar
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // === HEADER ===
            item {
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
                        .padding(20.dp)
                ) {
                    MejoroCard {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(MejoroCorners.MEDIUM.dp))
                                    .background(Primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Handshake,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            
                            Column {
                                Text(
                                    text = "Tu compromiso personal",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Al confirmar, estas metas quedarán registradas. Este paso representa tu compromiso con estos objetivos.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // === METAS DIARIAS ===
            val dailyGoals = uiState.unconfirmedGoals.filter { it.type == GoalType.DAILY }
            if (dailyGoals.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Metas Diarias (${dailyGoals.size})",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
                
                itemsIndexed(
                    items = dailyGoals,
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
                        ConfirmationGoalCard(
                            goal = goal,
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .padding(bottom = 10.dp)
                        )
                    }
                }
            }

            // === METAS ANUALES ===
            val annualGoals = uiState.unconfirmedGoals.filter { it.type == GoalType.ANNUAL }
            if (annualGoals.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader(
                        title = "Metas Anuales (${annualGoals.size})",
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
                
                itemsIndexed(
                    items = annualGoals,
                    key = { _, goal -> goal.id }
                ) { index, goal ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(
                            animationSpec = tween(
                                durationMillis = MejoroAnimations.DURATION_MEDIUM,
                                delayMillis = index * 50
                            )
                        )
                    ) {
                        ConfirmationGoalCard(
                            goal = goal,
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .padding(bottom = 10.dp)
                        )
                    }
                }
            }

            // === BOTÓN DE CONFIRMACIÓN ===
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MejoroButton(
                        text = if (uiState.isConfirming) "Confirmando..." else "Confirmar Todas las Metas",
                        onClick = { viewModel.confirmAllGoals() },
                        enabled = !uiState.isConfirming,
                        isLoading = uiState.isConfirming,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Text(
                        text = "${uiState.unconfirmedGoals.size} metas pendientes de confirmación",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextTertiary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
