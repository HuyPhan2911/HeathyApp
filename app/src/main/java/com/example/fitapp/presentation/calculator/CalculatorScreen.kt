package com.example.fitapp.presentation.calculator

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.example.fitapp.domain.usecase.CalculateTDEEUseCase
import com.example.fitapp.ui.components.*
import com.example.fitapp.ui.theme.*

@Composable
fun CalculatorScreen(
    onBack: () -> Unit = {},
    viewModel: CalculatorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IronBackground)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(IronOrange.copy(alpha = 0.1f), Color.Transparent)
                    )
                )
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = IronTextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MAY TINH",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IronTextPrimary
                )
            }
        }

        // Tabs
        val tabs = listOf("BMI", "Mỡ Cơ Thể", "TDEE", "Macro")
        ScrollableTabRow(
            selectedTabIndex = uiState.selectedTab,
            containerColor = IronSurface,
            contentColor = IronOrange,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab]),
                    color = IronOrange
                )
            }
        ) {
            tabs.forEachIndexed { index, tab ->
                Tab(
                    selected = uiState.selectedTab == index,
                    onClick = { viewModel.onTabSelected(index) },
                    text = {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (uiState.selectedTab == index) IronOrange else IronTextSecondary
                        )
                    }
                )
            }
        }

        // Content
        AnimatedContent(
            targetState = uiState.selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "calculator_content"
        ) { tab ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (tab) {
                    0 -> BMIContent(uiState, viewModel)
                    1 -> BodyFatContent(uiState, viewModel)
                    2 -> TDEEContent(uiState, viewModel)
                    3 -> MacroContent(uiState, viewModel)
                }
            }
        }
    }
}

@Composable
private fun CommonInputs(
    uiState: CalculatorUiState,
    viewModel: CalculatorViewModel,
    showGender: Boolean = true
) {
    GlassCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Thông Tin Cơ Bản", style = MaterialTheme.typography.titleMedium, color = IronTextPrimary, fontWeight = FontWeight.Bold)

            if (showGender) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GenderButton("👨 Nam", uiState.isMale) { viewModel.onGenderChanged(true) }
                    GenderButton("👩 Nữ", !uiState.isMale) { viewModel.onGenderChanged(false) }
                }
            }

            SmartSlider("Cân nặng", uiState.weightKg, 30f, 200f, 0.5f, "kg") { viewModel.onWeightChanged(it) }
            SmartSlider("Chiều cao", uiState.heightCm, 100f, 250f, 1f, "cm") { viewModel.onHeightChanged(it) }
            SmartSlider("Tuổi", uiState.age.toFloat(), 10f, 100f, 1f, "tuổi") { viewModel.onAgeChanged(it.toInt()) }
            
            // Cross-field validation (BMI)
            if (uiState.heightCm > 100f) {
                val currentBMI = uiState.weightKg / ((uiState.heightCm / 100f) * (uiState.heightCm / 100f))
                if (currentBMI > 50f) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = IronWarning, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cảnh báo: Chỉ số cân nặng/chiều cao quá cao", style = MaterialTheme.typography.bodySmall, color = IronWarning)
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.GenderButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) IronOrange.copy(alpha = 0.2f) else IronCardSolid)
            .border(
                1.dp,
                if (selected) IronOrange else Color.Transparent,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) IronOrange else IronTextSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun SmartSlider(
    label: String,
    value: Float,
    min: Float,
    max: Float,
    step: Float,
    unit: String,
    warningRange: ClosedFloatingPointRange<Float>? = null,
    dangerRange: ClosedFloatingPointRange<Float>? = null,
    onValueChange: (Float) -> Unit
) {
    var showKeyboard by remember { mutableStateOf(false) }
    var textValue by remember(value, showKeyboard) { 
        mutableStateOf(if (value % 1 == 0f) value.toInt().toString() else String.format("%.1f", value)) 
    }
    
    val trackColor = when {
        dangerRange != null && value in dangerRange -> IronError
        warningRange != null && value in warningRange -> IronWarning
        else -> IronOrange
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = IronTextSecondary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showKeyboard) {
                    OutlinedTextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        modifier = Modifier.width(80.dp).height(48.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = trackColor, textAlign = TextAlign.End),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = trackColor,
                            unfocusedBorderColor = IronCardSolid,
                            focusedTextColor = IronTextPrimary,
                            unfocusedTextColor = IronTextPrimary
                        )
                    )
                    IconButton(onClick = { 
                        showKeyboard = false
                        textValue.toFloatOrNull()?.let { 
                            val constrained = it.coerceIn(min, max)
                            onValueChange(constrained) 
                        }
                    }) {
                        Icon(Icons.Default.Done, contentDescription = "Xong", tint = IronSuccess)
                    }
                } else {
                    Text(
                        text = if (value % 1 == 0f) value.toInt().toString() else String.format("%.1f", value),
                        style = MaterialTheme.typography.titleMedium,
                        color = trackColor,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(unit, style = MaterialTheme.typography.bodySmall, color = IronTextMuted)
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = { showKeyboard = true }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Keyboard, contentDescription = "Nhập tay", tint = IronTextMuted)
                    }
                }
            }
        }
        val steps = ((max - min) / step).toInt() - 1
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = min..max,
            steps = if (steps > 0) steps else 0,
            colors = SliderDefaults.colors(
                thumbColor = trackColor,
                activeTrackColor = trackColor,
                inactiveTrackColor = IronCardSolid
            )
        )
    }
}

@Composable
private fun BMIContent(uiState: CalculatorUiState, viewModel: CalculatorViewModel) {
    CommonInputs(uiState, viewModel, showGender = false)

    // BMI Gauge Result
    if (uiState.bmi > 0) {
        GlassCard {
            Column(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Kết Quả BMI", style = MaterialTheme.typography.titleMedium, color = IronTextSecondary)
                Spacer(modifier = Modifier.height(16.dp))

                val bmiColor = when {
                    uiState.bmi < 18.5f -> IronInfo
                    uiState.bmi < 25f -> IronSuccess
                    uiState.bmi < 30f -> IronWarning
                    else -> IronError
                }

                Text(
                    text = String.format("%.1f", uiState.bmi),
                    style = MaterialTheme.typography.displayLarge,
                    color = bmiColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = uiState.bmiCategory,
                    style = MaterialTheme.typography.titleMedium,
                    color = bmiColor
                )

                Spacer(modifier = Modifier.height(20.dp))

                // BMI Range visualization
                BMIRangeBar(uiState.bmi)
            }
        }

        GradientButton("💾 Lưu Kết Quả", onClick = { viewModel.saveToDatabase() })
    }
}

@Composable
private fun BMIRangeBar(bmi: Float) {
    val ranges = listOf(
        Triple("Gầy", 0f..18.5f, IronInfo),
        Triple("BT", 18.5f..25f, IronSuccess),
        Triple("Thừa cân", 25f..30f, IronWarning),
        Triple("Béo phì", 30f..40f, IronError)
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            ranges.forEach { (_, range, color) ->
                val width = ((range.endInclusive - range.start) / 30f).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .weight(range.endInclusive - range.start)
                        .height(12.dp)
                        .background(color.copy(alpha = 0.6f))
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            ranges.forEach { (label, _, color) ->
                Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun BodyFatContent(uiState: CalculatorUiState, viewModel: CalculatorViewModel) {
    CommonInputs(uiState, viewModel, showGender = true)

    GlassCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Đo Vòng (cm)", style = MaterialTheme.typography.titleMedium, color = IronTextPrimary, fontWeight = FontWeight.Bold)
            SmartSlider("Cổ", uiState.neckCm, 25f, 60f, 0.5f, "cm") { viewModel.onNeckChanged(it) }
            SmartSlider(if (uiState.isMale) "Vòng bụng" else "Vòng eo", uiState.waistCm, 40f, 200f, 0.5f, "cm") { viewModel.onWaistChanged(it) }
            if (!uiState.isMale) {
                SmartSlider("Vòng hông", uiState.hipCm, 40f, 200f, 0.5f, "cm") { viewModel.onHipChanged(it) }
            }
            if (uiState.waistCm > uiState.heightCm) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Error, contentDescription = null, tint = IronError, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Lỗi: Vòng bụng không thể lớn hơn chiều cao", style = MaterialTheme.typography.bodySmall, color = IronError)
                }
            }
        }
    }

    if (uiState.bodyFatPercent > 0) {
        GlassCard {
            Column(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Mỡ Cơ Thể", style = MaterialTheme.typography.titleMedium, color = IronTextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "${String.format("%.1f", uiState.bodyFatPercent)}%",
                    style = MaterialTheme.typography.displayMedium,
                    color = IronPurple,
                    fontWeight = FontWeight.Bold
                )
                Text(uiState.bodyFatCategory, style = MaterialTheme.typography.titleSmall, color = IronTextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                AnimatedProgressBar(
                    progress = (uiState.bodyFatPercent / 40f).coerceIn(0f, 1f),
                    gradientColors = listOf(IronCyan, IronPurple)
                )
            }
        }
    }
}

@Composable
private fun TDEEContent(uiState: CalculatorUiState, viewModel: CalculatorViewModel) {
    CommonInputs(uiState, viewModel, showGender = true)

    GlassCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Mức Độ Hoạt Động", style = MaterialTheme.typography.titleMedium, color = IronTextPrimary, fontWeight = FontWeight.Bold)
            CalculateTDEEUseCase.ActivityLevel.entries.forEach { level ->
                val isSelected = uiState.activityLevel == level
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) IronOrange.copy(alpha = 0.15f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (isSelected) IronOrange.copy(alpha = 0.5f) else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { viewModel.onActivityLevelChanged(level) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { viewModel.onActivityLevelChanged(level) },
                        colors = RadioButtonDefaults.colors(selectedColor = IronOrange)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(level.label, style = MaterialTheme.typography.bodyMedium, color = if (isSelected) IronOrange else IronTextPrimary, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
                        Text(level.description, style = MaterialTheme.typography.bodySmall, color = IronTextMuted)
                    }
                }
            }
        }
    }

    if (uiState.tdee > 0) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("BMR", style = MaterialTheme.typography.labelMedium, color = IronTextSecondary)
                    Text("${uiState.bmr.toInt()}", style = MaterialTheme.typography.headlineSmall, color = IronCyan, fontWeight = FontWeight.Bold)
                    Text("kcal/ngày", style = MaterialTheme.typography.labelSmall, color = IronTextMuted)
                }
            }
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TDEE", style = MaterialTheme.typography.labelMedium, color = IronTextSecondary)
                    Text("${uiState.tdee.toInt()}", style = MaterialTheme.typography.headlineSmall, color = IronOrange, fontWeight = FontWeight.Bold)
                    Text("kcal/ngày", style = MaterialTheme.typography.labelSmall, color = IronTextMuted)
                }
            }
        }
    }
}

@Composable
private fun MacroContent(uiState: CalculatorUiState, viewModel: CalculatorViewModel) {
    // Goal selector
    GlassCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Mục Tiêu", style = MaterialTheme.typography.titleMedium, color = IronTextPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            val goals = listOf(
                Triple("muscle_gain", "💪 Tăng Cơ", IronSuccess),
                Triple("weight_loss", "🔥 Giảm Mỡ", IronError),
                Triple("maintain", "⚖️ Duy Trì", IronCyan)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                goals.forEach { (key, label, color) ->
                    val isSelected = uiState.goal == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) color.copy(alpha = 0.2f) else IronCardSolid)
                            .border(1.dp, if (isSelected) color else Color.Transparent, RoundedCornerShape(12.dp))
                            .clickable { viewModel.onGoalChanged(key) }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = if (isSelected) color else IronTextSecondary, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }

    // Macro results
    if (uiState.tdee > 0) {
        GlassCard {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Phân Bổ Macro", style = MaterialTheme.typography.titleMedium, color = IronTextPrimary, fontWeight = FontWeight.Bold)
                Text("Dựa trên ${uiState.tdee.toInt()} kcal/ngày", style = MaterialTheme.typography.bodySmall, color = IronTextMuted)
                Spacer(modifier = Modifier.height(16.dp))
                MacroRow("🥩 Protein", uiState.proteinGrams, uiState.proteinPercent, IronOrange)
                Spacer(modifier = Modifier.height(12.dp))
                MacroRow("🍚 Carb", uiState.carbGrams, uiState.carbPercent, IronCyan)
                Spacer(modifier = Modifier.height(12.dp))
                MacroRow("🥑 Fat", uiState.fatGrams, uiState.fatPercent, IronPurple)
            }
        }
    } else {
        GlassCard {
            Box(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Hãy tính TDEE trước để xem phân bổ Macro!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IronTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MacroRow(label: String, grams: Float, percent: Int, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = IronTextPrimary)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "${grams.toInt()}g",
                    style = MaterialTheme.typography.titleSmall,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("($percent%)", style = MaterialTheme.typography.bodySmall, color = IronTextMuted)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        AnimatedProgressBar(
            progress = percent / 100f,
            height = 6.dp,
            gradientColors = listOf(color, color.copy(alpha = 0.6f))
        )
    }
}

