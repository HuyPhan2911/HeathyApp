package com.example.fitapp.presentation.workout_planner

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitapp.data.model.WorkoutDay
import com.example.fitapp.data.model.WorkoutExercise
import com.example.fitapp.ui.components.GlassCard
import com.example.fitapp.ui.components.GradientButton
import com.example.fitapp.ui.theme.IronBackground
import com.example.fitapp.ui.theme.IronCardSolid
import com.example.fitapp.ui.theme.IronCyan
import com.example.fitapp.ui.theme.IronOrange
import com.example.fitapp.ui.theme.IronTextMuted
import com.example.fitapp.ui.theme.IronTextPrimary
import com.example.fitapp.ui.theme.IronTextSecondary
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutPlannerScreen(
    onBack: () -> Unit,
    viewModel: WorkoutPlannerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = IronBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Lich tap theo thu") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = IronOrange)
            }
            return@Scaffold
        }

        val plan = uiState.plan

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(IronBackground)
                .padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(containerColor = IronCardSolid)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(IronOrange.copy(alpha = 0.15f), CircleShape)
                                    .padding(10.dp)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = IronOrange)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = plan?.name ?: "Lich tap cua toi",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = IronTextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Ban tu dat Thu 2, Thu 3... tap gi. Khong con preset co dinh nua.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IronTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            uiState.pendingExercise?.let { exercise ->
                item {
                    GlassCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Dang them bai tap moi",
                                style = MaterialTheme.typography.labelLarge,
                                color = IronOrange
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = exercise.nameVi.ifBlank { exercise.nameEn },
                                style = MaterialTheme.typography.titleMedium,
                                color = IronTextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = uiState.note,
                                onValueChange = viewModel::onNoteChanged,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Ghi chu cho bai nay") },
                                leadingIcon = {
                                    Icon(Icons.Default.EditNote, contentDescription = null)
                                }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            GradientButton(
                                text = "Them vao ${plan?.days?.firstOrNull { it.dayNumber == uiState.selectedDayNumber }?.dayName ?: "lich tap"}",
                                onClick = viewModel::addPendingExerciseToSelectedDay,
                                icon = {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                                }
                            )
                        }
                    }
                }
            }

            items(plan?.days ?: emptyList(), key = { it.dayNumber }) { day ->
                WorkoutDayCard(
                    day = day,
                    isSelected = day.dayNumber == uiState.selectedDayNumber,
                    onSelected = { viewModel.onDaySelected(day.dayNumber) },
                    onSaveFocus = { focus -> viewModel.saveDayFocus(day.dayNumber, focus) },
                    onMoveExercise = { exerciseId, direction ->
                        viewModel.moveExercise(day.dayNumber, exerciseId, direction)
                    },
                    onRemoveExercise = { exerciseId ->
                        viewModel.removeExercise(day.dayNumber, exerciseId)
                    }
                )
            }
        }
    }
}

@Composable
private fun WorkoutDayCard(
    day: WorkoutDay,
    isSelected: Boolean,
    onSelected: () -> Unit,
    onSaveFocus: (String) -> Unit,
    onMoveExercise: (Int, Int) -> Unit,
    onRemoveExercise: (Int) -> Unit
) {
    var focusDraft by remember(day.dayNumber, day.focusArea) { mutableStateOf(day.focusArea) }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isSelected) IronOrange.copy(alpha = 0.12f) else IronCardSolid
        ),
        onClick = onSelected
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = day.dayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = IronTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (day.focusArea.isBlank()) "Ban chua dat noi dung cho ngay nay" else day.focusArea,
                        style = MaterialTheme.typography.bodySmall,
                        color = IronTextSecondary
                    )
                }
                AssistChip(
                    onClick = onSelected,
                    label = { Text("${day.exercises.size} bai") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = focusDraft,
                onValueChange = { focusDraft = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Hom nay tap gi?") },
                placeholder = { Text("Vi du: Chan - Mong") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = { onSaveFocus(focusDraft) },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Luu noi dung ngay tap")
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (day.exercises.isEmpty()) {
                Text(
                    text = "Chua co bai tap nao trong ngay nay.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IronTextMuted
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    day.exercises.forEachIndexed { index, workoutExercise ->
                        WorkoutExerciseCard(
                            workoutExercise = workoutExercise,
                            isFirst = index == 0,
                            isLast = index == day.exercises.lastIndex,
                            onMove = onMoveExercise,
                            onRemove = onRemoveExercise
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutExerciseCard(
    workoutExercise: WorkoutExercise,
    isFirst: Boolean,
    isLast: Boolean,
    onMove: (Int, Int) -> Unit,
    onRemove: (Int) -> Unit
) {
    var dragAccumulator by remember(workoutExercise.exerciseId) { mutableFloatStateOf(0f) }

    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = IronBackground),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = workoutExercise.exerciseName,
                    style = MaterialTheme.typography.titleSmall,
                    color = IronTextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${workoutExercise.sets} sets • ${workoutExercise.reps} reps • nghi ${workoutExercise.restSeconds}s",
                    style = MaterialTheme.typography.bodySmall,
                    color = IronCyan
                )
                if (workoutExercise.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = workoutExercise.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = IronTextSecondary
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = { onMove(workoutExercise.exerciseId, -1) },
                        enabled = !isFirst
                    ) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Len tren")
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(IronCardSolid, CircleShape)
                            .draggable(
                                orientation = Orientation.Vertical,
                                state = rememberDraggableState { delta ->
                                    dragAccumulator += delta
                                    if (abs(dragAccumulator) >= 48f) {
                                        onMove(
                                            workoutExercise.exerciseId,
                                            if (dragAccumulator > 0f) 1 else -1
                                        )
                                        dragAccumulator = 0f
                                    }
                                },
                                onDragStopped = { dragAccumulator = 0f }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.DragHandle,
                            contentDescription = "Keo de doi vi tri",
                            tint = IronOrange
                        )
                    }
                    IconButton(
                        onClick = { onMove(workoutExercise.exerciseId, 1) },
                        enabled = !isLast
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Xuong duoi")
                    }
                }

                TextButton(onClick = { onRemove(workoutExercise.exerciseId) }) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null)
                }
            }
        }
    }
}
