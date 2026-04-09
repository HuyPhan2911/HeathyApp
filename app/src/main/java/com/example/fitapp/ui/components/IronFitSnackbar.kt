package com.example.fitapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.fitapp.ui.theme.*

@Composable
fun IronFitSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    snackbarMessage: SnackbarMessage? = null
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
    ) { data ->
        val bgColor = when (snackbarMessage?.type) {
            SnackbarType.SUCCESS -> IronSuccess
            SnackbarType.ERROR -> IronError
            SnackbarType.WARNING -> IronWarning
            else -> IronCyan
        }
        val icon = when (snackbarMessage?.type) {
            SnackbarType.SUCCESS -> Icons.Default.CheckCircle
            SnackbarType.ERROR -> Icons.Default.Error
            SnackbarType.WARNING -> Icons.Default.Warning
            else -> Icons.Default.Info
        }

        Snackbar(
            modifier = Modifier.padding(12.dp),
            containerColor = bgColor,
            contentColor = Color.White,
            shape = RoundedCornerShape(12.dp),
            action = {
                data.visuals.actionLabel?.let { actionLabel ->
                    TextButton(onClick = { data.performAction() }) {
                        Text(actionLabel, color = Color.Black)
                    }
                }
            }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(12.dp))
                Text(data.visuals.message, color = Color.White, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
