package com.mejorocadadia.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mejorocadadia.domain.models.GoalType
import com.mejorocadadia.domain.models.Priority
import com.mejorocadadia.ui.components.*
import com.mejorocadadia.ui.theme.*
import com.mejorocadadia.ui.viewmodel.GoalsViewModel

/**
 * Pantalla para crear una nueva meta.
 * 
 * Diseño moderno con:
 * - Selectores visuales para tipo y prioridad
 * - Campos de texto elegantes
 * - Animaciones suaves
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGoalScreen(
    onNavigateBack: () -> Unit,
    viewModel: GoalsViewModel = hiltViewModel()
) {
    val formState by viewModel.formState.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    // Navegar atrás cuando se crea exitosamente
    LaunchedEffect(uiState.successMessage) {
        if (uiState.successMessage != null) {
            onNavigateBack()
            viewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nueva Meta",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.resetForm()
                            onNavigateBack()
                        }
                    ) {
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // === HEADER CON GRADIENTE ===
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PrimaryContainer.copy(alpha = 0.2f),
                                Background
                            )
                        )
                    )
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Define tu próximo compromiso personal",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // === TIPO DE META ===
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Tipo de Meta",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GoalTypeCard(
                            type = GoalType.DAILY,
                            label = "Diaria",
                            description = "Compromiso para cada día",
                            icon = Icons.Rounded.Today,
                            selected = formState.type == GoalType.DAILY,
                            onClick = { viewModel.updateType(GoalType.DAILY) },
                            modifier = Modifier.weight(1f)
                        )
                        
                        GoalTypeCard(
                            type = GoalType.ANNUAL,
                            label = "Anual",
                            description = "Objetivo a largo plazo",
                            icon = Icons.Rounded.CalendarMonth,
                            selected = formState.type == GoalType.ANNUAL,
                            onClick = { viewModel.updateType(GoalType.ANNUAL) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // === TÍTULO ===
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Título",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary
                    )
                    
                    MejoroTextField(
                        value = formState.title,
                        onValueChange = { viewModel.updateTitle(it) },
                        label = "¿Qué quieres lograr?"
                    )
                }

                // === DESCRIPCIÓN ===
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Descripción (opcional)",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary
                    )
                    
                    MejoroTextField(
                        value = formState.description,
                        onValueChange = { viewModel.updateDescription(it) },
                        label = "Detalles adicionales...",
                        singleLine = false,
                        maxLines = 4
                    )
                }

                // === PRIORIDAD ===
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Prioridad",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PriorityCard(
                            priority = Priority.LOW,
                            label = "Baja",
                            selected = formState.priority == Priority.LOW,
                            onClick = { viewModel.updatePriority(Priority.LOW) },
                            modifier = Modifier.weight(1f)
                        )
                        
                        PriorityCard(
                            priority = Priority.MEDIUM,
                            label = "Media",
                            selected = formState.priority == Priority.MEDIUM,
                            onClick = { viewModel.updatePriority(Priority.MEDIUM) },
                            modifier = Modifier.weight(1f)
                        )
                        
                        PriorityCard(
                            priority = Priority.HIGH,
                            label = "Alta",
                            selected = formState.priority == Priority.HIGH,
                            onClick = { viewModel.updatePriority(Priority.HIGH) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // === BOTÓN DE CREAR ===
                MejoroButton(
                    text = "Crear Meta",
                    onClick = { viewModel.createGoal() },
                    enabled = formState.isValid,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Error snackbar
    uiState.error?.let { error ->
        Snackbar(
            modifier = Modifier.padding(16.dp),
            containerColor = ErrorContainer,
            contentColor = Error,
            action = {
                TextButton(onClick = { viewModel.clearMessages() }) {
                    Text("OK", color = Primary)
                }
            }
        ) {
            Text(error)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalTypeCard(
    @Suppress("UNUSED_PARAMETER") type: GoalType,
    label: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) PrimaryContainer else Surface,
        animationSpec = tween(MejoroAnimations.DURATION_SHORT),
        label = "bg"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (selected) Primary else Border,
        animationSpec = tween(MejoroAnimations.DURATION_SHORT),
        label = "border"
    )

    Card(
        modifier = modifier
            .shadow(
                elevation = if (selected) 4.dp else 1.dp,
                shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
                ambientColor = if (selected) Primary.copy(alpha = 0.15f) else Shadow,
                spotColor = if (selected) Primary.copy(alpha = 0.2f) else Shadow
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(MejoroCorners.LARGE.dp)
            ),
        onClick = onClick,
        shape = RoundedCornerShape(MejoroCorners.LARGE.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(MejoroCorners.MEDIUM.dp))
                    .background(if (selected) Primary.copy(alpha = 0.15f) else SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) Primary else TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = if (selected) Primary else TextPrimary
            )
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            
            // Indicador de selección
            AnimatedVisibility(
                visible = selected,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PriorityCard(
    priority: Priority,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val priorityColor = when (priority) {
        Priority.LOW -> PriorityLow
        Priority.MEDIUM -> PriorityMedium
        Priority.HIGH -> PriorityHigh
    }
    
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) priorityColor.copy(alpha = 0.15f) else Surface,
        animationSpec = tween(MejoroAnimations.DURATION_SHORT),
        label = "bg"
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (selected) priorityColor else Border,
        animationSpec = tween(MejoroAnimations.DURATION_SHORT),
        label = "border"
    )

    Card(
        modifier = modifier
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(MejoroCorners.MEDIUM.dp)
            ),
        onClick = onClick,
        shape = RoundedCornerShape(MejoroCorners.MEDIUM.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 2.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Indicador de color
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(priorityColor)
            )
            
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) priorityColor else TextSecondary
            )
        }
    }
}
