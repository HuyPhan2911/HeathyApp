package com.example.fitapp.presentation.ai_chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitapp.data.model.ChatMessage
import com.example.fitapp.ui.components.GlassCard
import com.example.fitapp.ui.components.TypingIndicator
import com.example.fitapp.ui.theme.GlassBorder
import com.example.fitapp.ui.theme.IronBackground
import com.example.fitapp.ui.theme.IronCardSolid
import com.example.fitapp.ui.theme.IronCyan
import com.example.fitapp.ui.theme.IronOrange
import com.example.fitapp.ui.theme.IronSurface
import com.example.fitapp.ui.theme.IronTextMuted
import com.example.fitapp.ui.theme.IronTextPrimary
import com.example.fitapp.ui.theme.IronTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AIChatScreen(
    context: String? = null,
    onBackClick: (() -> Unit)? = null,
    onNavigateToExerciseLibrary: () -> Unit = {},
    viewModel: ChatViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(context) {
        if (context != null) {
            viewModel.handleContext(context)
        }
    }

    LaunchedEffect(uiState.messages.size, uiState.errorMsg, uiState.isLoading) {
        val targetIndex = when {
            uiState.messages.isNotEmpty() -> uiState.messages.lastIndex
            else -> 0
        }
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(targetIndex)
        }
        if (!uiState.isLoading) {
            keyboardController?.hide()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = IronBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(IronBackground)
        ) {
            Header(
                showBack = onBackClick != null,
                onBackClick = { onBackClick?.invoke() },
                onOpenLibrary = onNavigateToExerciseLibrary,
                onClearChat = viewModel::clearChat
            )

            Divider(color = GlassBorder, thickness = 1.dp)

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.messages.isEmpty()) {
                    item(key = "welcome") {
                        WelcomeMessage()
                    }
                }

                items(
                    items = uiState.messages,
                    key = { message -> message.id }
                ) { message ->
                    AnimatedVisibility(
                        visible = true,
                        enter = slideInVertically(initialOffsetY = { it / 3 }) + fadeIn()
                    ) {
                        ChatBubble(message = message)
                    }
                }

                if (uiState.isLoading) {
                    item(key = "typing") {
                        AITypingBubble()
                    }
                }

                if (uiState.errorMsg != null) {
                    item(key = "error_bubble") {
                        ErrorBubble(
                            text = uiState.errorMsg.orEmpty(),
                            canRetry = uiState.canRetry,
                            onRetry = viewModel::retry,
                            onDismiss = viewModel::dismissError
                        )
                    }
                }
            }

            ChatInputBar(
                value = uiState.currentInput,
                onValueChange = viewModel::onInputChanged,
                onSend = viewModel::sendMessage,
                isLoading = uiState.isLoading
            )
        }
    }
}

@Composable
private fun Header(
    showBack: Boolean,
    onBackClick: () -> Unit,
    onOpenLibrary: () -> Unit,
    onClearChat: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(IronCyan.copy(alpha = 0.1f), Color.Transparent)
                )
            )
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showBack) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = IronTextPrimary)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(brush = Brush.linearGradient(listOf(IronCyan, IronOrange))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("AI", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "IronBot",
                        style = MaterialTheme.typography.titleMedium,
                        color = IronTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tra loi nhanh, co timeout va retry ro rang",
                        style = MaterialTheme.typography.bodySmall,
                        color = IronTextSecondary
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onOpenLibrary) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = IronCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Thu vien", color = IronCyan, fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = onClearChat) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = IronTextMuted)
                }
            }
        }
    }
}

@Composable
private fun WelcomeMessage() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text("IronBot", color = IronTextPrimary, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Hoi ve ky thuat tap, lich tap, dinh duong hoac cach thay the bai tap.",
            color = IronTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        listOf(
            "Bai tay tap nhu nao?",
            "Tao lich tap 3 ngay mot tuan cho nguoi moi",
            "Cach squat an toan cho dau goi",
            "Goi y bua an tang co de lam"
        ).forEach { prompt ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(IronCardSolid)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(prompt, color = IronTextSecondary, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.isFromUser
    val timeString = remember(message.timestamp) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(brush = Brush.linearGradient(listOf(IronCyan, IronOrange))),
                contentAlignment = Alignment.Center
            ) {
                Text("AI", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 300.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 6.dp,
                            bottomEnd = if (isUser) 6.dp else 16.dp
                        )
                    )
                    .background(
                        if (isUser) Brush.horizontalGradient(listOf(IronOrange, Color(0xFFFF7A45)))
                        else Brush.verticalGradient(listOf(IronCardSolid.copy(alpha = 0.95f), IronCardSolid))
                    )
                    .then(
                        if (!isUser) Modifier.border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                        else Modifier
                    )
                    .padding(12.dp)
            ) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else IronTextPrimary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = timeString,
                style = MaterialTheme.typography.labelSmall,
                color = IronTextMuted
            )
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(IronOrange.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = IronOrange, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun AITypingBubble() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(brush = Brush.linearGradient(listOf(IronCyan, IronOrange))),
            contentAlignment = Alignment.Center
        ) {
            Text("AI", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(8.dp))
        GlassCard {
            TypingIndicator()
        }
    }
}

@Composable
private fun ErrorBubble(
    text: String,
    canRetry: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x33FFB300))
            .border(1.dp, Color(0x66FFB300), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Loi", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = onDismiss) {
                    Text("Dong", color = Color(0xFFFFD54F))
                }
            }
            Text(text, color = Color(0xFFFFECB3), style = MaterialTheme.typography.bodyMedium)
            if (canRetry) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onRetry) {
                    Text("Thu lai", color = Color(0xFFFFD54F), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    isLoading: Boolean
) {
    Surface(color = IronSurface, tonalElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = !isLoading,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Hoi IronBot bat cu dieu gi...", color = IronTextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IronOrange,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = IronTextPrimary,
                    unfocusedTextColor = IronTextPrimary,
                    disabledTextColor = IronTextMuted,
                    disabledBorderColor = GlassBorder,
                    cursorColor = IronOrange,
                    focusedContainerColor = IronCardSolid,
                    unfocusedContainerColor = IronCardSolid,
                    disabledContainerColor = IronCardSolid.copy(alpha = 0.8f)
                ),
                shape = RoundedCornerShape(20.dp),
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() })
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (value.isNotBlank() && !isLoading) Brush.horizontalGradient(listOf(IronOrange, Color(0xFFFF7A45)))
                        else Brush.horizontalGradient(listOf(IronCardSolid, IronCardSolid))
                    )
                    .clickable(enabled = value.isNotBlank() && !isLoading) { onSend() },
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = IronOrange,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        tint = if (value.isNotBlank()) Color.White else IronTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
