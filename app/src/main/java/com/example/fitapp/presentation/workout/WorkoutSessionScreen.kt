package com.example.fitapp.presentation.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitapp.presentation.exercise.ExerciseFallbackCard
import com.example.fitapp.ui.components.GlassCard
import com.example.fitapp.ui.components.GradientButton
import com.example.fitapp.ui.theme.IronBackground
import com.example.fitapp.ui.theme.IronCardSolid
import com.example.fitapp.ui.theme.IronCyan
import com.example.fitapp.ui.theme.IronOrange
import com.example.fitapp.ui.theme.IronSuccess
import com.example.fitapp.ui.theme.IronTextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSessionScreen(
    planName: String,
    onNavigateBack: () -> Unit,
    viewModel: WorkoutSessionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(planName) {
        viewModel.startSession(planName)
    }

    uiState.prEvent?.let { event ->
        PRCelebrationDialog(
            event = event,
            onDismiss = viewModel::dismissPrDialog
        )
    }

    if (uiState.state == SessionState.COMPLETED) {
        WorkoutCompletedScreen(uiState, onNavigateBack)
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(uiState.planName, style = MaterialTheme.typography.titleMedium, color = IronTextPrimary)
                        Text(
                            text = String.format("%02d:%02d", uiState.elapsedTimeSeconds / 60, uiState.elapsedTimeSeconds % 60),
                            style = MaterialTheme.typography.bodySmall,
                            color = IronOrange
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = IronTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IronBackground)
            )
        },
        bottomBar = {
            Box(modifier = Modifier.padding(16.dp)) {
                GradientButton(
                    text = "KET THUC BUOI TAP",
                    onClick = viewModel::finishSession
                )
            }
        },
        containerColor = IronBackground
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (uiState.state == SessionState.RESTING) {
                Box(modifier = Modifier.align(Alignment.Center)) {
                    RestTimerComposable(
                        totalTimeSeconds = uiState.restTimeTotal,
                        currentTimeSeconds = uiState.restTimeRemaining,
                        onAdd15s = { viewModel.modifyRestTime(15) },
                        onMinus15s = { viewModel.modifyRestTime(-15) },
                        onSkip = viewModel::skipRest
                    )
                }
            } else {
                ActiveExerciseView(
                    uiState = uiState,
                    onInputChanged = viewModel::updateInput,
                    onCompleteSet = viewModel::completeSet
                )
            }
        }
    }
}

@Composable
private fun ActiveExerciseView(
    uiState: WorkoutSessionUiState,
    onInputChanged: (String, String) -> Unit,
    onCompleteSet: () -> Unit
) {
    val currentLog = uiState.logs.getOrNull(uiState.currentExerciseIndex)
    val setNumber = (currentLog?.sets?.size ?: 0) + 1

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassCard {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(IronCardSolid),
                contentAlignment = Alignment.Center
            ) {
                ExerciseFallbackCard(
                    exerciseName = uiState.currentExerciseName,
                    muscleGroup = "chest",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = uiState.currentExerciseName,
            style = MaterialTheme.typography.headlineSmall,
            color = IronTextPrimary,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Set $setNumber",
            style = MaterialTheme.typography.titleMedium,
            color = IronCyan
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = uiState.currentSetKg,
                onValueChange = { onInputChanged(it, uiState.currentSetReps) },
                label = { Text("Weight (kg)") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IronOrange,
                    unfocusedBorderColor = IronCardSolid,
                    focusedTextColor = IronTextPrimary,
                    unfocusedTextColor = IronTextPrimary
                )
            )

            OutlinedTextField(
                value = uiState.currentSetReps,
                onValueChange = { onInputChanged(uiState.currentSetKg, it) },
                label = { Text("Reps") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IronOrange,
                    unfocusedBorderColor = IronCardSolid,
                    focusedTextColor = IronTextPrimary,
                    unfocusedTextColor = IronTextPrimary
                )
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onCompleteSet,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = IronSuccess),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("HOAN THANH SET $setNumber", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WorkoutCompletedScreen(uiState: WorkoutSessionUiState, onNavigateBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(IronBackground).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Xong!", fontSize = 48.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "HOAN THANH BUOI TAP!",
            style = MaterialTheme.typography.headlineMedium,
            color = IronOrange,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(32.dp))

        GlassCard {
            Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
                Text("Volume: ${uiState.totalVolumeKg} kg", style = MaterialTheme.typography.titleMedium, color = IronTextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Thoi gian: ${uiState.elapsedTimeSeconds / 60} phut", style = MaterialTheme.typography.titleMedium, color = IronTextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Bai tap: ${uiState.logs.size}", style = MaterialTheme.typography.titleMedium, color = IronTextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        GradientButton(text = "VE TRANG CHU", onClick = onNavigateBack)
    }
}
