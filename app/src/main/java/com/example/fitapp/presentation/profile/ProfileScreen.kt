package com.example.fitapp.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitapp.ui.components.GlassCard
import com.example.fitapp.ui.components.MetricCard
import com.example.fitapp.ui.components.SectionHeader
import com.example.fitapp.ui.theme.GlassBorder
import com.example.fitapp.ui.theme.IronBackground
import com.example.fitapp.ui.theme.IronCardSolid
import com.example.fitapp.ui.theme.IronCyan
import com.example.fitapp.ui.theme.IronError
import com.example.fitapp.ui.theme.IronOrange
import com.example.fitapp.ui.theme.IronSuccess
import com.example.fitapp.ui.theme.IronTextMuted
import com.example.fitapp.ui.theme.IronTextPrimary
import com.example.fitapp.ui.theme.IronTextSecondary

@Composable
fun ProfileScreen(
    onEditProfile: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                        onLoggedOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IronError)
                ) {
                    Text("Dang xuat")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Huy")
                }
            },
            title = { Text("Dang xuat") },
            text = { Text("Ban co chac muon dang xuat khoi IronFit?") }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(IronBackground),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(IronOrange.copy(alpha = 0.16f), Color.Transparent)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(IronOrange, IronCyan))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = uiState.user?.name?.ifBlank { "IronFit User" } ?: "IronFit User",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IronTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = uiState.email.ifBlank { "Chua co email" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = IronTextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onEditProfile, colors = ButtonDefaults.buttonColors(containerColor = IronOrange)) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Chinh sua ho so", color = Color.White)
                    }
                }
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
                    valueColor = IronOrange,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Buoi tap",
                    value = "${uiState.totalWorkouts}",
                    valueColor = IronCyan,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "PR",
                    value = "${uiState.totalPrs}",
                    valueColor = IronSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(title = "Thong tin co the")
                Spacer(modifier = Modifier.height(12.dp))
                GlassCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoRow("Chieu cao", formatMetric(uiState.user?.heightCm, "cm", uiState.useMetricSystem))
                        InfoRow("Can nang", formatMetric(uiState.user?.weightKg, "kg", uiState.useMetricSystem))
                        InfoRow("Tuoi", uiState.user?.age?.toString() ?: "--")
                        InfoRow("Gioi tinh", uiState.user?.gender ?: "--")
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(title = "Muc tieu")
                Spacer(modifier = Modifier.height(12.dp))
                GlassCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoRow("Goal", uiState.user?.goal ?: "--")
                        InfoRow("Level", uiState.user?.fitnessLevel ?: "--")
                        InfoRow("Ngay tap / tuan", uiState.user?.workoutDaysPerWeek?.toString() ?: "--")
                        InfoRow("TDEE", uiState.user?.tdee?.let { String.format("%.0f kcal", it) } ?: "--")
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(title = "Cai dat")
                Spacer(modifier = Modifier.height(12.dp))
                GlassCard {
                    Column {
                        SettingSwitchRow(
                            iconTint = IronOrange,
                            icon = { Icon(Icons.Default.DarkMode, contentDescription = null, tint = IronOrange) },
                            title = "Gym Mode",
                            subtitle = "Tang do tuong phan va chu de doc hon",
                            checked = uiState.gymModeEnabled,
                            onCheckedChange = viewModel::toggleGymMode
                        )
                        Divider(color = GlassBorder)
                        SettingSwitchRow(
                            iconTint = IronCyan,
                            icon = { Icon(Icons.Default.Straighten, contentDescription = null, tint = IronCyan) },
                            title = "Don vi metric",
                            subtitle = "Su dung kg va cm",
                            checked = uiState.useMetricSystem,
                            onCheckedChange = viewModel::toggleMetricSystem
                        )
                        Divider(color = GlassBorder)
                        SettingSwitchRow(
                            iconTint = IronSuccess,
                            icon = { Icon(Icons.Default.Notifications, contentDescription = null, tint = IronSuccess) },
                            title = "Thong bao",
                            subtitle = "Nhac nho buoi tap va dong bo",
                            checked = uiState.notificationsEnabled,
                            onCheckedChange = viewModel::toggleNotifications
                        )
                        Divider(color = GlassBorder)
                        SettingActionRow(
                            iconTint = IronTextSecondary,
                            icon = { Icon(Icons.Default.Language, contentDescription = null, tint = IronTextSecondary) },
                            title = "Ngon ngu",
                            subtitle = if (uiState.language == "vi") "Tieng Viet" else "English",
                            onClick = {
                                viewModel.updateLanguage(if (uiState.language == "vi") "en" else "vi")
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Button(
                    onClick = { showLogoutDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = IronError),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Dang xuat", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = IronTextSecondary, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = IronTextPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SettingSwitchRow(
    iconTint: Color,
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(modifier = Modifier.size(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = IronTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = IronTextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = IronOrange,
                uncheckedTrackColor = IronCardSolid
            )
        )
    }
}

@Composable
private fun SettingActionRow(
    iconTint: Color,
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(modifier = Modifier.size(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = IronTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = IronTextSecondary)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = IronTextMuted)
    }
}

private fun formatMetric(value: Float?, unit: String, metric: Boolean): String {
    if (value == null) return "--"
    return if (metric) {
        String.format("%.1f %s", value, unit)
    } else if (unit == "kg") {
        String.format("%.1f lbs", value * 2.20462f)
    } else {
        String.format("%.1f in", value / 2.54f)
    }
}
