package com.example.fitapp.presentation.workout

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fitapp.ui.theme.IronCardSolid
import com.example.fitapp.ui.theme.IronError
import com.example.fitapp.ui.theme.IronSuccess
import com.example.fitapp.ui.theme.IronTextPrimary
import com.example.fitapp.ui.theme.IronWarning

@Composable
fun RestTimerComposable(
    totalTimeSeconds: Int,
    currentTimeSeconds: Int,
    onAdd15s: () -> Unit,
    onMinus15s: () -> Unit,
    onSkip: () -> Unit
) {
    val progress = if (totalTimeSeconds > 0) currentTimeSeconds.toFloat() / totalTimeSeconds else 0f
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "timerProgress")

    val timerColor = when {
        currentTimeSeconds <= 5 -> IronError
        currentTimeSeconds <= 15 -> IronWarning
        else -> IronSuccess
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(200.dp)) {
                val strokeWidth = 12.dp.toPx()
                drawArc(
                    color = IronCardSolid,
                    startAngle = 270f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = timerColor,
                    startAngle = 270f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(strokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%02d:%02d", currentTimeSeconds / 60, currentTimeSeconds % 60),
                    style = MaterialTheme.typography.displayMedium,
                    color = timerColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "THOI GIAN NGHI",
                    style = MaterialTheme.typography.labelMedium,
                    color = IronTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
        ) {
            OutlinedButton(onClick = onMinus15s) {
                Text("-15s", color = IronTextPrimary)
            }
            OutlinedButton(onClick = onAdd15s) {
                Text("+15s", color = IronTextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onSkip,
            colors = ButtonDefaults.buttonColors(containerColor = IronWarning),
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .height(52.dp)
        ) {
            Icon(Icons.Default.SkipNext, contentDescription = null, tint = Color.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Tap luon!", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}
