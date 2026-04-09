package com.example.fitapp.presentation.exercise

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitapp.data.model.Exercise
import com.example.fitapp.ui.components.*
import com.example.fitapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(
    onExerciseClick: (Int) -> Unit = {},
    onOpenPlanner: () -> Unit = {},
    viewModel: ExerciseViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFilterSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IronBackground)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(IronPurple.copy(alpha = 0.1f), Color.Transparent)))
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                "THƯ VIỆN BÀI TẬP",
                style = MaterialTheme.typography.headlineMedium,
                color = IronTextPrimary
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchChanged,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Tìm bài tập...", color = IronTextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = IronTextMuted) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.onSearchChanged("") }) {
                            Icon(Icons.Default.Clear, null, tint = IronTextMuted)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IronPurple,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = IronTextPrimary,
                    unfocusedTextColor = IronTextPrimary,
                    cursorColor = IronPurple,
                    focusedContainerColor = IronCardSolid,
                    unfocusedContainerColor = IronCardSolid
                ),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(IronCardSolid)
                    .clickable { showFilterSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Tune, "Lọc", tint = IronOrange)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Mo chi tiet de them bai vao lich tap theo tung thu.",
                style = MaterialTheme.typography.bodySmall,
                color = IronTextSecondary,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onOpenPlanner) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Lich cua toi")
            }
        }

        // Count
        Text(
            "${uiState.filteredExercises.size} bài tập",
            style = MaterialTheme.typography.labelMedium,
            color = IronTextMuted,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Exercise Grid
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = IronOrange)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.filteredExercises) { exercise ->
                    ExerciseGridCard(
                        exercise = exercise,
                        onClick = { onExerciseClick(exercise.id) },
                        onBookmark = { viewModel.onBookmarkToggle(exercise) }
                    )
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = IronBackground,
            dragHandle = { BottomSheetDefaults.DragHandle(color = IronTextMuted) }
        ) {
            FilterSheetContent(
                uiState = uiState,
                onMuscleChanged = viewModel::onMuscleFilterChanged,
                onLevelChanged = viewModel::onLevelFilterChanged,
                onEquipmentChanged = viewModel::onEquipmentFilterChanged
            )
        }
    }
}

@Composable
fun ExerciseGridCard(
    exercise: Exercise,
    onClick: () -> Unit,
    onBookmark: () -> Unit
) {
    val muscleColor = getMuscleColor(exercise.primaryMuscle)
    val levelColor = when (exercise.level) {
        "beginner" -> IronSuccess
        "intermediate" -> IronWarning
        "advanced" -> IronError
        else -> IronSuccess
    }
    val levelStars = when (exercise.level) {
        "beginner" -> "★☆☆"
        "intermediate" -> "★★☆"
        "advanced" -> "★★★"
        else -> "★☆☆"
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column {
            // Exercise Image/GIF
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(muscleColor.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                ExerciseGifImage(
                    gifUrl = exercise.gifUrl,
                    exerciseName = exercise.nameVi,
                    muscleGroup = exercise.primaryMuscle,
                    modifier = Modifier.fillMaxSize()
                )

                // Bookmark icon
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(IronCardSolid.copy(alpha = 0.8f))
                        .clickable { onBookmark() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (exercise.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (exercise.isBookmarked) IronOrange else IronTextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = exercise.nameVi,
                    style = MaterialTheme.typography.titleSmall,
                    color = IronTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(muscleColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = getMuscleLabel(exercise.primaryMuscle),
                            style = MaterialTheme.typography.labelSmall,
                            color = muscleColor,
                            fontSize = 9.sp
                        )
                    }
                    Text(
                        text = levelStars,
                        style = MaterialTheme.typography.labelSmall,
                        color = levelColor,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun FilterSheetContent(
    uiState: ExerciseUiState,
    onMuscleChanged: (String) -> Unit,
    onLevelChanged: (String) -> Unit,
    onEquipmentChanged: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Bộ lọc", style = MaterialTheme.typography.titleLarge, color = IronTextPrimary, fontWeight = FontWeight.Bold)

        // Muscle
        Column {
            Text("Nhóm Cơ", style = MaterialTheme.typography.labelLarge, color = IronTextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            val muscleFilters = listOf("all" to "Tất cả", "chest" to "Ngực", "back" to "Lưng", "shoulders" to "Vai", "biceps" to "Tay trước", "triceps" to "Tay sau", "legs" to "Chân", "core" to "Bụng")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                muscleFilters.forEach { (key, label) ->
                    val isSelected = uiState.selectedMuscle == key
                    val color = getMuscleColor(key)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onMuscleChanged(key) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = color.copy(alpha = 0.2f),
                            selectedLabelColor = color,
                            containerColor = IronCardSolid,
                            labelColor = IronTextSecondary
                        )
                    )
                }
            }
        }

        // Level
        Column {
            Text("Độ Khó", style = MaterialTheme.typography.labelLarge, color = IronTextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            val levelFilters = listOf("all" to "Tất cả", "beginner" to "Cơ bản", "intermediate" to "Trung cấp", "advanced" to "Nâng cao")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                levelFilters.forEach { (key, label) ->
                    val isSelected = uiState.selectedLevel == key
                    FilterChip(
                        selected = isSelected,
                        onClick = { onLevelChanged(key) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IronOrange.copy(alpha = 0.2f),
                            selectedLabelColor = IronOrange,
                            containerColor = IronCardSolid,
                            labelColor = IronTextSecondary
                        )
                    )
                }
            }
        }

        // Equipment
        Column {
            Text("Dụng Cụ", style = MaterialTheme.typography.labelLarge, color = IronTextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            val equipmentFilters = listOf("all" to "Tất cả", "bodyweight" to "Bodyweight", "dumbbell" to "Tạ đơn", "barbell" to "Tạ đòn", "machine" to "Máy tập", "cable" to "Cáp")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                equipmentFilters.forEach { (key, label) ->
                    val isSelected = uiState.selectedEquipment == key
                    FilterChip(
                        selected = isSelected,
                        onClick = { onEquipmentChanged(key) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IronCyan.copy(alpha = 0.2f),
                            selectedLabelColor = IronCyan,
                            containerColor = IronCardSolid,
                            labelColor = IronTextSecondary
                        )
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}


@Composable
fun ExerciseDetailScreen(
    exerciseId: Int,
    onBack: () -> Unit,
    onAddToWorkoutPlan: (Int) -> Unit = {},
    onAskAI: (String) -> Unit = {},
    viewModel: ExerciseViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val exercise = uiState.exercises.find { it.id == exerciseId }

    if (exercise == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = IronOrange)
        }
        return
    }

    val muscleColor = getMuscleColor(exercise.primaryMuscle)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IronBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // Hero Image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(muscleColor.copy(alpha = 0.1f))
        ) {
            ExerciseGifImage(
                gifUrl = exercise.gifUrl,
                exerciseName = exercise.nameVi,
                muscleGroup = exercise.primaryMuscle,
                modifier = Modifier.fillMaxSize()
            )

            // Back + Bookmark buttons
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(IronCardSolid.copy(alpha = 0.8f)).clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ArrowBack, null, tint = IronTextPrimary)
                }
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(IronCardSolid.copy(alpha = 0.8f))
                        .clickable { viewModel.onBookmarkToggle(exercise) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (exercise.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        null,
                        tint = if (exercise.isBookmarked) IronOrange else IronTextPrimary
                    )
                }
            }
        }

        // Content
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(exercise.nameVi, style = MaterialTheme.typography.headlineSmall, color = IronTextPrimary, fontWeight = FontWeight.Bold)
                    Text(exercise.nameEn, style = MaterialTheme.typography.bodyMedium, color = IronTextSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val levelText = when (exercise.level) {
                        "beginner" -> "Cơ bản"
                        "intermediate" -> "Trung cấp"
                        else -> "Nâng cao"
                    }
                    val levelColor = when (exercise.level) {
                        "beginner" -> IronSuccess
                        "intermediate" -> IronWarning
                        else -> IronError
                    }
                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(levelColor.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Text(levelText, style = MaterialTheme.typography.labelSmall, color = levelColor)
                    }
                }
            }

            // Muscle badges
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(muscleColor.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text(getMuscleLabel(exercise.primaryMuscle), style = MaterialTheme.typography.labelMedium, color = muscleColor)
                }
                exercise.secondaryMuscles.take(2).forEach { muscle ->
                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(IronCardSolid).padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Text(getMuscleLabel(muscle), style = MaterialTheme.typography.labelMedium, color = IronTextSecondary)
                    }
                }
            }

            // Description
            if (exercise.description.isNotBlank()) {
                GlassCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("📋 Mô Tả", style = MaterialTheme.typography.titleSmall, color = IronOrange, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(exercise.description, style = MaterialTheme.typography.bodyMedium, color = IronTextSecondary)
                    }
                }
            }

            // Tips
            if (exercise.tips.isNotBlank()) {
                GlassCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("💡 Mẹo Kỹ Thuật", style = MaterialTheme.typography.titleSmall, color = IronCyan, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(exercise.tips, style = MaterialTheme.typography.bodyMedium, color = IronTextSecondary)
                    }
                }
            }

            // Equipment
            GlassCard {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.FitnessCenter, null, tint = IronOrange, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Dụng cụ cần thiết", style = MaterialTheme.typography.labelMedium, color = IronTextSecondary)
                        Text(exercise.equipment.replace("_", " ").replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodyMedium, color = IronTextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            GradientButton(
                text = "+ THÊM VÀO LỊCH TẬP",
                onClick = { onAddToWorkoutPlan(exercise.id) },
                icon = { Icon(Icons.Default.Add, null, tint = Color.White) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Sau khi bam, ban se chon ngay tap va ghi chu o man hinh tiep theo.",
                style = MaterialTheme.typography.bodySmall,
                color = IronTextSecondary
            )

            OutlinedButton(
                onClick = { onAskAI(exercise.nameVi) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = IronCyan),
                border = BorderStroke(1.dp, IronCyan)
            ) {
                Icon(Icons.Default.SmartToy, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hỏi IronBot về bài tập này")
            }
        }
    }
}

fun getMuscleColor(muscle: String): Color = when (muscle) {
    "chest" -> MuscleChest
    "back" -> MuscleBack
    "shoulders" -> MuscleShoulders
    "biceps" -> MuscleBiceps
    "triceps" -> MuscleTriceps
    "legs" -> MuscleLegs
    "core" -> MuscleCore
    else -> IronOrange
}

fun getMuscleLabel(muscle: String): String = when (muscle) {
    "chest" -> "Ngực"
    "back" -> "Lưng"
    "shoulders" -> "Vai"
    "biceps" -> "Tay trước"
    "triceps" -> "Tay sau"
    "legs" -> "Chân"
    "core" -> "Bụng"
    "glutes" -> "Mông"
    "hamstrings" -> "Đùi sau"
    "forearms" -> "Cẳng tay"
    "traps" -> "Thang"
    "calves" -> "Bắp chân"
    "rear_delts" -> "Vai sau"
    "upper_chest" -> "Ngực trên"
    "hip_flexors" -> "Gập hông"
    "obliques" -> "Bụng chéo"
    "inner_thighs" -> "Đùi trong"
    else -> muscle.replaceFirstChar { it.uppercase() }
}
