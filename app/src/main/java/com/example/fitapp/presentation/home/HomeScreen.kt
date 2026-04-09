package com.example.fitapp.presentation.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitapp.data.model.Exercise
import com.example.fitapp.ui.components.*
import com.example.fitapp.ui.theme.*

@Composable
fun HomeScreen(
    onNavigateToWorkoutSession: (String) -> Unit = {},
    onNavigateToWorkout: () -> Unit = {},
    onNavigateToCalculator: () -> Unit = {},
    onNavigateToProgress: () -> Unit = {},
    onNavigateToAIChat: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(IronBackground, Color(0xFF0F0F1E))
                )
            )
    ) {
        if (uiState.isLoading) {
            HomeShimmerContent()
        } else {
            HomeContent(
                uiState = uiState,
                onNavigateToWorkoutSession = onNavigateToWorkoutSession,
                onNavigateToWorkout = onNavigateToWorkout,
                onNavigateToCalculator = onNavigateToCalculator,
                onNavigateToProgress = onNavigateToProgress,
                onNavigateToAIChat = onNavigateToAIChat
            )
        }
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onNavigateToWorkoutSession: (String) -> Unit,
    onNavigateToWorkout: () -> Unit,
    onNavigateToCalculator: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onNavigateToAIChat: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Header
        item {
            HomeHeader(
                greeting = uiState.greeting,
                streakDays = uiState.streakDays
            )
        }

        // Hero Streak Card
        item {
            StreakHeroCard(
                streakDays = uiState.streakDays,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Quick Stats Row
        item {
            QuickStatsRow(
                calories = uiState.weeklyCalories,
                workouts = uiState.weeklyWorkouts,
                weight = uiState.currentWeight,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Today's Workout
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(title = "Lịch Tập Hôm Nay", action = "Xem tất cả", onActionClick = onNavigateToWorkout)
                Spacer(modifier = Modifier.height(12.dp))
                TodayWorkoutCard(
                    workoutName = uiState.todayWorkout?.name ?: "Chưa có lịch tập",
                    daysPerWeek = uiState.todayWorkout?.daysPerWeek ?: 0,
                    onStartClick = {
                        val planName = uiState.todayWorkout?.name ?: "Buổi tập nhanh"
                        onNavigateToWorkoutSession(planName)
                    }
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Body Metrics
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(
                    title = "Chỉ Số Cơ Thể",
                    action = "Chi tiết",
                    onActionClick = onNavigateToProgress
                )
                Spacer(modifier = Modifier.height(12.dp))
                BodyMetricsRow(
                    bmi = uiState.currentBmi,
                    bodyFat = uiState.currentBodyFat,
                    onCalculatorClick = onNavigateToCalculator
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // AI Tip
        item {
            AiTipCard(
                tip = uiState.aiTip,
                onAiChatClick = onNavigateToAIChat,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Recent Exercises
        if (uiState.recentExercises.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Bài Tập Phổ Biến",
                    action = "Xem tất cả",
                    onActionClick = {},
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.recentExercises) { exercise ->
                        ExerciseQuickCard(exercise = exercise)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun HomeHeader(
    greeting: String,
    streakDays: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        IronOrange.copy(alpha = 0.15f),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "IRONFIT",
                    style = MaterialTheme.typography.displaySmall,
                    color = IronOrange,
                    letterSpacing = 4.sp
                )
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.bodyLarge,
                    color = IronTextSecondary
                )
            }
            // Avatar placeholder
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(IronOrange, Color(0xFFFF3366))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun StreakHeroCard(
    streakDays: Int,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "🔥", fontSize = 48.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$streakDays",
                        style = MaterialTheme.typography.displayMedium,
                        color = IronOrange,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "ngày",
                        style = MaterialTheme.typography.bodyLarge,
                        color = IronTextSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Text(
                    text = "Chuỗi tập luyện liên tiếp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IronTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                AnimatedProgressBar(
                    progress = (streakDays % 7) / 7f,
                    height = 6.dp,
                    gradientColors = listOf(IronOrange, Color(0xFFFF3366))
                )
                Text(
                    text = "${streakDays % 7}/7 ngày tuần này",
                    style = MaterialTheme.typography.labelSmall,
                    color = IronTextMuted
                )
            }
        }
    }
}

@Composable
private fun QuickStatsRow(
    calories: Int,
    workouts: Int,
    weight: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MetricCard(
            title = "Calories",
            value = "$calories",
            unit = "kcal",
            icon = { Icon(Icons.Default.LocalFireDepartment, null, tint = IronOrange, modifier = Modifier.size(20.dp)) },
            valueColor = IronOrange,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            title = "Buổi tập",
            value = "$workouts",
            unit = "/tuần",
            icon = { Icon(Icons.Default.FitnessCenter, null, tint = IronCyan, modifier = Modifier.size(20.dp)) },
            valueColor = IronCyan,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            title = "Cân nặng",
            value = String.format("%.1f", weight),
            unit = "kg",
            icon = { Icon(Icons.Default.MonitorWeight, null, tint = IronSuccess, modifier = Modifier.size(20.dp)) },
            valueColor = IronSuccess,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TodayWorkoutCard(
    workoutName: String,
    daysPerWeek: Int,
    onStartClick: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = workoutName,
                        style = MaterialTheme.typography.titleLarge,
                        color = IronTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (daysPerWeek > 0) {
                        Text(
                            text = "$daysPerWeek ngày/tuần",
                            style = MaterialTheme.typography.bodySmall,
                            color = IronTextSecondary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(IronSuccess.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Hôm nay",
                        style = MaterialTheme.typography.labelSmall,
                        color = IronSuccess
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            AnimatedProgressBar(
                progress = 0.6f,
                height = 6.dp,
                showLabel = true,
                label = "Tiến độ"
            )
            Spacer(modifier = Modifier.height(16.dp))
            GradientButton(
                text = "BẮT ĐẦU TẬP",
                onClick = onStartClick,
                icon = { Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
            )
        }
    }
}

@Composable
private fun BodyMetricsRow(
    bmi: Float,
    bodyFat: Float,
    onCalculatorClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val bmiColor = when {
            bmi < 18.5f -> IronInfo
            bmi < 25f -> IronSuccess
            bmi < 30f -> IronWarning
            else -> IronError
        }
        MetricCard(
            title = "BMI",
            value = if (bmi > 0) String.format("%.1f", bmi) else "--",
            icon = { Text("⚖️", fontSize = 16.sp) },
            valueColor = bmiColor,
            modifier = Modifier.weight(1f),
            onClick = onCalculatorClick
        )
        MetricCard(
            title = "Mỡ cơ thể",
            value = if (bodyFat > 0) String.format("%.1f", bodyFat) else "--",
            unit = "%",
            icon = { Text("📊", fontSize = 16.sp) },
            valueColor = IronPurple,
            modifier = Modifier.weight(1f),
            onClick = onCalculatorClick
        )
    }
}

@Composable
private fun AiTipCard(
    tip: String,
    onAiChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onAiChatClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(IronCyan, IronPurple)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🤖", fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "IronBot Tip",
                    style = MaterialTheme.typography.labelMedium,
                    color = IronCyan,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tip,
                    style = MaterialTheme.typography.bodySmall,
                    color = IronTextSecondary,
                    lineHeight = 18.sp
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = IronTextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ExerciseQuickCard(exercise: Exercise) {
    val muscleColor = when (exercise.primaryMuscle) {
        "chest" -> MuscleChest
        "back" -> MuscleBack
        "shoulders" -> MuscleShoulders
        "biceps" -> MuscleBiceps
        "triceps" -> MuscleTriceps
        "legs" -> MuscleLegs
        "core" -> MuscleCore
        else -> IronOrange
    }

    GlassCard {
        Column(
            modifier = Modifier
                .width(120.dp)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(muscleColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = muscleColor,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = exercise.nameVi,
                style = MaterialTheme.typography.labelSmall,
                color = IronTextPrimary,
                maxLines = 2,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(muscleColor.copy(alpha = 0.2f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = exercise.level.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelSmall,
                    color = muscleColor,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
private fun HomeShimmerContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ShimmerBox(modifier = Modifier.fillMaxWidth().height(80.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth().height(120.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ShimmerBox(modifier = Modifier.weight(1f).height(90.dp))
            ShimmerBox(modifier = Modifier.weight(1f).height(90.dp))
            ShimmerBox(modifier = Modifier.weight(1f).height(90.dp))
        }
        ShimmerBox(modifier = Modifier.fillMaxWidth().height(160.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth().height(80.dp))
    }
}
