package com.example.fitapp.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitapp.ui.components.GradientButton
import com.example.fitapp.ui.components.SectionHeader
import com.example.fitapp.ui.theme.IronBackground
import com.example.fitapp.ui.theme.IronCardSolid
import com.example.fitapp.ui.theme.IronOrange
import com.example.fitapp.ui.theme.IronTextPrimary
import com.example.fitapp.ui.theme.IronTextSecondary
import androidx.compose.foundation.text.KeyboardOptions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var name by rememberSaveable { mutableStateOf("") }
    var height by rememberSaveable { mutableStateOf("170") }
    var weight by rememberSaveable { mutableStateOf("70") }
    var age by rememberSaveable { mutableStateOf("25") }
    var gender by rememberSaveable { mutableStateOf("male") }
    var goal by rememberSaveable { mutableStateOf("muscle_gain") }
    var level by rememberSaveable { mutableStateOf("beginner") }
    var workoutDays by rememberSaveable { mutableStateOf("3") }
    var initialized by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.user) {
        if (!initialized && uiState.user != null) {
            val user = uiState.user!!
            name = user.name
            height = user.heightCm.toInt().toString()
            weight = user.weightKg.toInt().toString()
            age = user.age.toString()
            gender = user.gender
            goal = user.goal
            level = user.fitnessLevel
            workoutDays = user.workoutDaysPerWeek.toString()
            initialized = true
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.saveEvents.collect {
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chinh sua ho so", color = IronTextPrimary) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back", color = IronOrange)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IronBackground)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = IronBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(IronBackground),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SectionHeader(title = "Thong tin co ban")
            }

            item {
                Field(label = "Ten hien thi", value = name, onValueChange = { name = it })
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Field(
                        label = "Chieu cao (cm)",
                        value = height,
                        onValueChange = { height = it },
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Number
                    )
                    Field(
                        label = "Can nang (kg)",
                        value = weight,
                        onValueChange = { weight = it },
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Number
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Field(
                        label = "Tuoi",
                        value = age,
                        onValueChange = { age = it },
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Number
                    )
                    Field(
                        label = "Ngay tap / tuan",
                        value = workoutDays,
                        onValueChange = { workoutDays = it },
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Number
                    )
                }
            }

            item {
                ChoiceGroup(
                    title = "Gioi tinh",
                    options = listOf("male" to "Nam", "female" to "Nu"),
                    selected = gender,
                    onSelected = { gender = it }
                )
            }
            item {
                ChoiceGroup(
                    title = "Muc tieu",
                    options = listOf(
                        "muscle_gain" to "Tang co",
                        "weight_loss" to "Giam mo",
                        "maintain" to "Duy tri"
                    ),
                    selected = goal,
                    onSelected = { goal = it }
                )
            }
            item {
                ChoiceGroup(
                    title = "Trinh do",
                    options = listOf(
                        "beginner" to "Beginner",
                        "intermediate" to "Intermediate",
                        "advanced" to "Advanced"
                    ),
                    selected = level,
                    onSelected = { level = it }
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                GradientButton(
                    text = if (uiState.isSaving) "Dang luu..." else "Luu ho so",
                    onClick = {
                        viewModel.saveProfile(
                            EditProfileDraft(
                                displayName = name.ifBlank { "IronFit User" },
                                heightCm = height.toFloatOrNull() ?: 170f,
                                weightKg = weight.toFloatOrNull() ?: 70f,
                                age = age.toIntOrNull() ?: 25,
                                gender = gender,
                                goal = goal,
                                level = level,
                                workoutDaysPerWeek = workoutDays.toIntOrNull() ?: 3
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = IronTextPrimary,
            unfocusedTextColor = IronTextPrimary,
            focusedBorderColor = IronOrange,
            unfocusedBorderColor = IronCardSolid,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedLabelColor = IronOrange,
            unfocusedLabelColor = IronTextSecondary
        )
    )
}

@Composable
private fun ChoiceGroup(
    title: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = IronTextPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (value, label) ->
                FilterChip(
                    selected = selected == value,
                    onClick = { onSelected(value) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IronOrange.copy(alpha = 0.18f),
                        selectedLabelColor = IronOrange,
                        containerColor = Color.Transparent,
                        labelColor = IronTextSecondary
                    )
                )
            }
        }
    }
}
