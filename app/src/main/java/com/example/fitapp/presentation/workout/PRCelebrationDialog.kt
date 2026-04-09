package com.example.fitapp.presentation.workout

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.fitapp.ui.theme.IronCyan
import com.example.fitapp.ui.theme.IronOrange
import com.example.fitapp.ui.theme.IronTextPrimary

data class PREvent(
    val exerciseName: String,
    val weightKg: Float,
    val reps: Int,
    val improvement: Float
)

@Composable
fun PRCelebrationDialog(
    event: PREvent,
    onDismiss: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "pr_celebration")
    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pr_scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.Transparent) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1A1A27), Color(0xFF2D1A0A))
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(96.dp).scale(scale)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "KY LUC MOI!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFFFC107),
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = event.exerciseName,
                    style = MaterialTheme.typography.titleMedium,
                    color = IronTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${event.weightKg} kg x ${event.reps} reps",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IronCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "+${event.improvement.toInt()} volume",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF00E676)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = IronOrange)
                ) {
                    Text("Tiep tuc tap", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
