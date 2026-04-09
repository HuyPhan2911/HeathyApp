package com.example.fitapp.presentation.progress

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitapp.ui.components.AchievementBadge
import com.example.fitapp.ui.components.GlassCard
import com.example.fitapp.ui.components.GradientButton
import com.example.fitapp.ui.components.MetricCard
import com.example.fitapp.ui.components.SectionHeader
import com.example.fitapp.ui.components.WorkoutCalendarHeatmap
import com.example.fitapp.ui.theme.IronBackground
import com.example.fitapp.ui.theme.IronCardSolid
import com.example.fitapp.ui.theme.IronCyan
import com.example.fitapp.ui.theme.IronOrange
import com.example.fitapp.ui.theme.IronSuccess
import com.example.fitapp.ui.theme.IronTextMuted
import com.example.fitapp.ui.theme.IronTextPrimary
import com.example.fitapp.ui.theme.IronTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var savedToken by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(uiState.lastSavedAt) {
        if (uiState.lastSavedAt != 0L) {
            savedToken = uiState.lastSavedAt
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = IronBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(IronBackground),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(IronSuccess.copy(alpha = 0.1f), Color.Transparent)))
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Text("TIEN TRINH", style = MaterialTheme.typography.headlineMedium, color = IronTextPrimary)
                }
            }

            item {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "Streak",
                        value = "${uiState.streakDays}",
                        unit = "ngay",
                        icon = { Text("S", fontSize = 18.sp) },
                        valueColor = IronOrange,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Buoi tap",
                        value = "${uiState.totalWorkouts}",
                        icon = { androidx.compose.material3.Icon(Icons.Default.FitnessCenter, null, tint = IronCyan) },
                        valueColor = IronCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "Can nang",
                        value = if (uiState.recentMetrics.isNotEmpty()) String.format("%.1f", uiState.recentMetrics.first().weightKg) else "--",
                        unit = "kg",
                        icon = { Text("W", fontSize = 18.sp) },
                        valueColor = IronSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(title = "Ghi can nang hom nay")
                    Spacer(modifier = Modifier.height(12.dp))
                    GlassCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${uiState.weightInput.toInt()} kg",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = IronOrange,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(90.dp)
                                )
                                Slider(
                                    value = uiState.weightInput,
                                    onValueChange = viewModel::onWeightInputChanged,
                                    valueRange = 30f..200f,
                                    modifier = Modifier.weight(1f),
                                    colors = SliderDefaults.colors(
                                        thumbColor = IronSuccess,
                                        activeTrackColor = IronSuccess,
                                        inactiveTrackColor = IronCardSolid
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            GradientButton(
                                text = "Luu can nang",
                                onClick = viewModel::logWeight,
                                gradientColors = listOf(IronSuccess, IronCyan),
                                icon = {
                                    AnimatedContent(targetState = savedToken == uiState.lastSavedAt && uiState.lastSavedAt != 0L, label = "save_state") { saved ->
                                        if (saved) {
                                            Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
                                        } else {
                                            Text("+", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            if (uiState.weightHistory.size >= 2) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        SectionHeader(title = "Lich su can nang")
                        Spacer(modifier = Modifier.height(12.dp))
                        WeightChartComposable(data = uiState.weightHistory)
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(title = "Lich su tap luyen")
                    Spacer(modifier = Modifier.height(12.dp))
                    WorkoutCalendarHeatmap(workoutDates = uiState.sessions.map { it.date })
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(title = "Thanh tich")
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.achievements) { achievement ->
                        AchievementBadge(
                            emoji = achievement.iconEmoji,
                            title = achievement.title,
                            isUnlocked = achievement.isUnlocked,
                            modifier = Modifier.width(90.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            if (uiState.personalRecords.isNotEmpty()) {
                item {
                    SectionHeader(title = "Personal Records", modifier = Modifier.padding(horizontal = 20.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                }
                items(uiState.personalRecords.take(5)) { pr ->
                    val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(pr.date))
                    GlassCard(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(pr.exerciseName, style = MaterialTheme.typography.bodyMedium, color = IronTextPrimary, fontWeight = FontWeight.SemiBold)
                                Text(dateStr, style = MaterialTheme.typography.bodySmall, color = IronTextMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${pr.weightKg.toInt()} kg", style = MaterialTheme.typography.titleMedium, color = IronOrange, fontWeight = FontWeight.Bold)
                                Text("x ${pr.reps} reps", style = MaterialTheme.typography.bodySmall, color = IronTextSecondary)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}
