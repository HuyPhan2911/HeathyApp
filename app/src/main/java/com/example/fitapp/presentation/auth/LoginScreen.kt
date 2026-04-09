package com.example.fitapp.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitapp.ui.components.GlassCard
import com.example.fitapp.ui.components.GradientButton
import com.example.fitapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToForgotPass: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            onNavigateToHome()
            viewModel.resetState()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0A0F), Color(0xFF1A1A27))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "IRONFIT",
                style = MaterialTheme.typography.displayMedium,
                color = IronOrange,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Đăng nhập để tiếp tục",
                style = MaterialTheme.typography.bodyMedium,
                color = IronTextSecondary
            )
            Spacer(modifier = Modifier.height(32.dp))

            GlassCard {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = IronTextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IronOrange,
                            unfocusedBorderColor = IronCardSolid,
                            focusedTextColor = IronTextPrimary,
                            unfocusedTextColor = IronTextPrimary
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Mật khẩu") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = IronTextSecondary) },
                        trailingIcon = {
                            val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(image, contentDescription = null, tint = IronTextSecondary)
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = IronOrange,
                            unfocusedBorderColor = IronCardSolid,
                            focusedTextColor = IronTextPrimary,
                            unfocusedTextColor = IronTextPrimary
                        ),
                        singleLine = true
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "Quên mật khẩu?",
                            style = MaterialTheme.typography.bodySmall,
                            color = IronCyan,
                            modifier = Modifier.clickable { onNavigateToForgotPass() }
                        )
                    }

                    if (uiState is AuthUiState.Error) {
                        Text(
                            text = (uiState as AuthUiState.Error).message,
                            color = IronError,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    GradientButton(
                        text = "Đăng Nhập",
                        onClick = { viewModel.loginWithEmail(email, password) },
                        isLoading = uiState is AuthUiState.Loading
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = IronCardSolid)
                        Text(" HOẶC ", color = IronTextMuted, style = MaterialTheme.typography.labelSmall)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = IronCardSolid)
                    }

                    Button(
                        onClick = { /* Google Sign In */ },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IronCardSolid),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Đăng nhập với Google", color = IronTextPrimary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row {
                        Text("Chưa có tài khoản? ", color = IronTextSecondary)
                        Text(
                            "Đăng ký",
                            color = IronOrange,
                            modifier = Modifier.clickable { onNavigateToRegister() },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
