package com.example.fitapp.presentation.exercise

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.fitapp.ui.components.ShimmerBox
import com.example.fitapp.ui.theme.IronCardSolid
import com.example.fitapp.ui.theme.IronCyan
import com.example.fitapp.ui.theme.IronOrange
import com.example.fitapp.ui.theme.IronTextPrimary
import com.example.fitapp.ui.theme.IronTextSecondary

@Composable
fun ExerciseGifImage(
    gifUrl: String?,
    exerciseName: String,
    muscleGroup: String,
    modifier: Modifier = Modifier
) {
    if (gifUrl.isNullOrBlank()) {
        ExerciseFallbackCard(
            exerciseName = exerciseName,
            muscleGroup = muscleGroup,
            modifier = modifier
        )
        return
    }

    SubcomposeAsyncImage(
        model = gifUrl,
        contentDescription = exerciseName,
        contentScale = ContentScale.Fit,
        loading = {
            ShimmerBox(modifier = Modifier.fillMaxSize())
        },
        error = {
            ExerciseFallbackCard(
                exerciseName = exerciseName,
                muscleGroup = muscleGroup,
                modifier = Modifier.fillMaxSize()
            )
        },
        modifier = modifier
    )
}

@Composable
fun ExerciseFallbackCard(
    exerciseName: String,
    muscleGroup: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(IronCardSolid, Color(0xFF0A0A0F))
                )
            )
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = muscleGroupIcon(muscleGroup),
                contentDescription = null,
                tint = IronOrange,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = exerciseName,
                style = MaterialTheme.typography.titleSmall,
                color = IronTextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = getMuscleLabel(muscleGroup),
                style = MaterialTheme.typography.bodySmall,
                color = IronCyan,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            AnimatedDumbbellIcon()
        }
    }
}

@Composable
private fun AnimatedDumbbellIcon() {
    val transition = rememberInfiniteTransition(label = "exercise_fallback")
    val scale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "exercise_fallback_scale"
    )

    Box(
        modifier = Modifier
            .scale(scale)
            .clip(CircleShape)
            .background(IronOrange.copy(alpha = 0.12f))
            .size(36.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.FitnessCenter,
            contentDescription = null,
            tint = IronTextSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

private fun muscleGroupIcon(group: String): ImageVector = when (group.lowercase()) {
    "nguc", "chest" -> Icons.Default.FitnessCenter
    "lung", "back" -> Icons.Default.SelfImprovement
    "chan", "legs" -> Icons.Default.DirectionsRun
    "vai", "shoulders", "shoulder" -> Icons.Default.SportsMartialArts
    else -> Icons.Default.FitnessCenter
}
