package com.example.fitapp.presentation.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitapp.ui.components.*
import com.example.fitapp.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(pageCount = { viewModel.onboardingPages.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) onComplete()
    }

    if (uiState.isSetupMode) {
        ProfileSetupScreen(uiState = uiState, viewModel = viewModel)
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(IronBackground)
        ) {
            // Skip button
            TextButton(
                onClick = { viewModel.startProfileSetup() },
                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
            ) {
                Text("Bỏ qua", color = IronTextSecondary, style = MaterialTheme.typography.labelLarge)
            }

            // Pager content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = true
            ) { page ->
                viewModel.onPageChanged(page)
                OnboardingPage(
                    page = viewModel.onboardingPages[page],
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Bottom section
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 32.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page indicators
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(viewModel.onboardingPages.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) IronOrange else IronTextMuted)
                                .animateContentSize()
                                .width(if (isSelected) 32.dp else 8.dp)
                                .height(8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))

                if (pagerState.currentPage < viewModel.onboardingPages.size - 1) {
                    GradientButton(
                        text = "TIẾP THEO",
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        icon = { Icon(Icons.Default.ArrowForward, null, tint = Color.White) }
                    )
                } else {
                    GradientButton(
                        text = "BẮT ĐẦU NGAY",
                        onClick = { viewModel.startProfileSetup() },
                        icon = { Icon(Icons.Default.Bolt, null, tint = Color.White) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPage(
    page: com.example.fitapp.presentation.onboarding.OnboardingPage,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp, vertical = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Big emoji animation
        val infiniteTransition = rememberInfiniteTransition(label = "bounce")
        val offsetY by infiniteTransition.animateFloat(
            initialValue = -10f,
            targetValue = 10f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bounce_y"
        )

        Text(
            text = page.emoji,
            fontSize = 100.sp,
            modifier = Modifier.offset(y = offsetY.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))

        GradientText(
            text = page.title,
            style = MaterialTheme.typography.displaySmall,
            gradientColors = listOf(IronOrange, Color(0xFFFF3366))
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = page.subtitle,
            style = MaterialTheme.typography.titleLarge,
            color = IronTextPrimary,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            color = IronTextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun ProfileSetupScreen(
    uiState: OnboardingUiState,
    viewModel: OnboardingViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IronBackground)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        // Progress bar
        val totalSteps = 5
        AnimatedProgressBar(
            progress = (uiState.currentStep + 1) / totalSteps.toFloat(),
            height = 6.dp,
            showLabel = true,
            label = "Bước ${uiState.currentStep + 1}/$totalSteps"
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Step content
        AnimatedContent(
            targetState = uiState.currentStep,
            transitionSpec = {
                if (targetState > initialState) {
                    slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                } else {
                    slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                }
            },
            modifier = Modifier.weight(1f),
            label = "setup_step"
        ) { step ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                when (step) {
                    0 -> Step1BasicInfo(uiState, viewModel)
                    1 -> Step2Measurements(uiState, viewModel)
                    2 -> Step3Goal(uiState, viewModel)
                    3 -> Step4FitnessLevel(uiState, viewModel)
                    4 -> Step5WorkoutDays(uiState, viewModel)
                }
            }
        }

        // Navigation buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.currentStep > 0) {
                OutlinedButton(
                    onClick = viewModel::onPrevStep,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = IronOrange),
                    border = BorderStroke(1.dp, IronOrange)
                ) {
                    Icon(Icons.Default.ArrowBack, null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Quay lại")
                }
            }
            GradientButton(
                text = if (uiState.currentStep < 4) "TIẾP THEO" else "HOÀN THÀNH 🎉",
                onClick = viewModel::onNextStep,
                modifier = if (uiState.currentStep > 0) Modifier.weight(1.5f) else Modifier.fillMaxWidth(),
                icon = if (uiState.currentStep < 4) { { Icon(Icons.Default.ArrowForward, null, tint = Color.White) } } else null
            )
        }
    }
}

@Composable
private fun SetupStep(title: String, subtitle: String, emoji: String, content: @Composable () -> Unit) {
    Column {
        Text(emoji, fontSize = 48.sp)
        Spacer(modifier = Modifier.height(12.dp))
        GradientText(text = title, style = MaterialTheme.typography.headlineSmall)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = IronTextSecondary)
        Spacer(modifier = Modifier.height(24.dp))
        content()
    }
}

@Composable
private fun Step1BasicInfo(uiState: OnboardingUiState, viewModel: OnboardingViewModel) {
    SetupStep("Thông Tin Cơ Bản", "Hãy cho chúng tôi biết về bạn", "👤") {
        OutlinedTextField(
            value = uiState.name,
            onValueChange = viewModel::onNameChanged,
            label = { Text("Tên của bạn", color = IronTextSecondary) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = IronOrange, unfocusedBorderColor = GlassBorder,
                focusedTextColor = IronTextPrimary, unfocusedTextColor = IronTextPrimary, cursorColor = IronOrange
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Person, null, tint = IronOrange) }
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Gender
        Text("Giới tính", style = MaterialTheme.typography.bodyMedium, color = IronTextSecondary)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("male" to "👨 Nam", "female" to "👩 Nữ").forEach { (key, label) ->
                val isSelected = uiState.gender == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) IronOrange.copy(alpha = 0.2f) else IronCardSolid)
                        .border(1.dp, if (isSelected) IronOrange else Color.Transparent, RoundedCornerShape(12.dp))
                        .clickable { viewModel.onGenderChanged(key) }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, style = MaterialTheme.typography.bodyMedium, color = if (isSelected) IronOrange else IronTextSecondary, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Age slider
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Tuổi", style = MaterialTheme.typography.bodyMedium, color = IronTextSecondary)
                Text("${uiState.age} tuổi", style = MaterialTheme.typography.titleSmall, color = IronOrange, fontWeight = FontWeight.Bold)
            }
            Slider(value = uiState.age.toFloat(), onValueChange = { viewModel.onAgeChanged(it.toInt()) },
                valueRange = 13f..80f,
                colors = SliderDefaults.colors(thumbColor = IronOrange, activeTrackColor = IronOrange, inactiveTrackColor = IronCardSolid))
        }
    }
}

@Composable
private fun Step2Measurements(uiState: OnboardingUiState, viewModel: OnboardingViewModel) {
    SetupStep("Số Đo Cơ Thể", "Nhập chiều cao và cân nặng hiện tại", "📏") {
        // Height
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Chiều cao", style = MaterialTheme.typography.bodyMedium, color = IronTextSecondary)
                Text("${uiState.heightCm.toInt()} cm", style = MaterialTheme.typography.titleSmall, color = IronCyan, fontWeight = FontWeight.Bold)
            }
            Slider(value = uiState.heightCm, onValueChange = viewModel::onHeightChanged, valueRange = 140f..220f,
                colors = SliderDefaults.colors(thumbColor = IronCyan, activeTrackColor = IronCyan, inactiveTrackColor = IronCardSolid))
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Weight
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Cân nặng hiện tại", style = MaterialTheme.typography.bodyMedium, color = IronTextSecondary)
                Text("${uiState.weightKg.toInt()} kg", style = MaterialTheme.typography.titleSmall, color = IronOrange, fontWeight = FontWeight.Bold)
            }
            Slider(value = uiState.weightKg, onValueChange = viewModel::onWeightChanged, valueRange = 30f..200f,
                colors = SliderDefaults.colors(thumbColor = IronOrange, activeTrackColor = IronOrange, inactiveTrackColor = IronCardSolid))
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Target Weight
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Cân nặng mục tiêu", style = MaterialTheme.typography.bodyMedium, color = IronTextSecondary)
                Text("${uiState.targetWeightKg.toInt()} kg", style = MaterialTheme.typography.titleSmall, color = IronSuccess, fontWeight = FontWeight.Bold)
            }
            Slider(value = uiState.targetWeightKg, onValueChange = viewModel::onTargetWeightChanged, valueRange = 30f..200f,
                colors = SliderDefaults.colors(thumbColor = IronSuccess, activeTrackColor = IronSuccess, inactiveTrackColor = IronCardSolid))
        }
    }
}

@Composable
private fun Step3Goal(uiState: OnboardingUiState, viewModel: OnboardingViewModel) {
    SetupStep("Mục Tiêu", "Bạn muốn đạt được điều gì?", "🎯") {
        val goals = listOf(
            Triple("muscle_gain", "💪 Tăng Cơ", "Xây dựng khối lượng cơ bắp"),
            Triple("weight_loss", "🔥 Giảm Mỡ", "Đốt cháy mỡ thừa, gọn dáng"),
            Triple("maintain", "⚖️ Duy Trì", "Giữ vóc dáng hiện tại"),
            Triple("health", "❤️ Sức Khỏe", "Cải thiện sức khỏe tổng thể")
        )
        goals.forEach { (key, title, desc) ->
            val isSelected = uiState.goal == key
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) IronOrange.copy(alpha = 0.1f) else IronCardSolid)
                    .border(2.dp, if (isSelected) IronOrange else Color.Transparent, RoundedCornerShape(16.dp))
                    .clickable { viewModel.onGoalChanged(key) }
                    .padding(16.dp)
            ) {
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = if (isSelected) IronOrange else IronTextPrimary, fontWeight = FontWeight.Bold)
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = IronTextSecondary)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun Step4FitnessLevel(uiState: OnboardingUiState, viewModel: OnboardingViewModel) {
    SetupStep("Trình Độ", "Trình độ tập luyện của bạn?", "🏋️") {
        val levels = listOf(
            Triple("beginner", "Người Mới", "Dưới 6 tháng tập luyện"),
            Triple("intermediate", "Trung Cấp", "6 tháng - 2 năm tập luyện"),
            Triple("advanced", "Nâng Cao", "Hơn 2 năm tập luyện")
        )
        levels.forEach { (key, title, desc) ->
            val isSelected = uiState.fitnessLevel == key
            val color = when (key) { "beginner" -> IronSuccess; "intermediate" -> IronWarning; else -> IronError }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) color.copy(alpha = 0.1f) else IronCardSolid)
                    .border(2.dp, if (isSelected) color else Color.Transparent, RoundedCornerShape(16.dp))
                    .clickable { viewModel.onFitnessLevelChanged(key) }
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(12.dp).clip(CircleShape).background(color)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = if (isSelected) color else IronTextPrimary, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = IronTextSecondary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun Step5WorkoutDays(uiState: OnboardingUiState, viewModel: OnboardingViewModel) {
    SetupStep("Lịch Tập", "Bạn có thể tập bao nhiêu ngày/tuần?", "📅") {
        val days = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
        Text("Chọn số ngày tập mỗi tuần", style = MaterialTheme.typography.bodyMedium, color = IronTextSecondary)
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            days.forEachIndexed { index, day ->
                val isSelected = index < uiState.workoutDaysPerWeek
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) IronOrange.copy(alpha = 0.2f) else IronCardSolid)
                        .border(1.dp, if (isSelected) IronOrange else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { viewModel.onWorkoutDaysChanged(index + 1) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) IronOrange else IronTextMuted,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        GlassCard {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "${uiState.workoutDaysPerWeek} ngày/tuần",
                    style = MaterialTheme.typography.displaySmall,
                    color = IronOrange,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    when (uiState.workoutDaysPerWeek) {
                        in 1..2 -> "Nhẹ - Phù hợp cho người mới bắt đầu"
                        in 3..4 -> "Vừa phải - Cân bằng tập luyện và nghỉ ngơi"
                        in 5..6 -> "Chuyên sâu - Cho người có kinh nghiệm"
                        else -> "Elite - Chỉ dành cho vận động viên chuyên nghiệp"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = IronTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
