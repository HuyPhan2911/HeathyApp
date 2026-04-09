package com.example.fitapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.fitapp.ui.theme.*
import java.util.*

@Composable
fun WorkoutCalendarHeatmap(
    workoutDates: List<Long>,
    modifier: Modifier = Modifier
) {
    val weeks = 52
    val daysInWeek = 7
    val cellSize = 12.dp
    val cellSpacing = 4.dp

    val map = remember(workoutDates) {
        val countMap = mutableMapOf<Long, Int>()
        val cal = Calendar.getInstance()
        workoutDates.forEach { t ->
            cal.timeInMillis = t
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.clear(Calendar.MINUTE)
            cal.clear(Calendar.SECOND)
            cal.clear(Calendar.MILLISECOND)
            val day = cal.timeInMillis
            countMap[day] = countMap.getOrDefault(day, 0) + 1
        }
        countMap
    }

    val todayCal = Calendar.getInstance()
    todayCal.set(Calendar.HOUR_OF_DAY, 0)
    todayCal.clear(Calendar.MINUTE)
    todayCal.clear(Calendar.SECOND)
    todayCal.clear(Calendar.MILLISECOND)
    
    todayCal.add(Calendar.DAY_OF_YEAR, -(weeks * 7) + 1)
    while (todayCal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
        todayCal.add(Calendar.DAY_OF_YEAR, -1)
    }
    
    val startDate = todayCal.timeInMillis
    val intensities = remember(startDate, map) {
        val cal = Calendar.getInstance()
        cal.timeInMillis = startDate
        Array(weeks * daysInWeek) {
            val d = cal.timeInMillis
            val count = map[d] ?: 0
            cal.add(Calendar.DAY_OF_YEAR, 1)
            count
        }
    }

    GlassCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Hoạt Động 1 Năm Qua", style = MaterialTheme.typography.titleMedium, color = IronTextPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            ) {
                Canvas(
                    modifier = Modifier
                        .width((cellSize * weeks) + (cellSpacing * (weeks - 1)))
                        .height((cellSize * daysInWeek) + (cellSpacing * (daysInWeek - 1)))
                ) {
                    val sizePx = cellSize.toPx()
                    val spacePx = cellSpacing.toPx()
                    
                    for (week in 0 until weeks) {
                        for (day in 0 until daysInWeek) {
                            val index = week * daysInWeek + day
                            val count = intensities.getOrNull(index) ?: 0
                            
                            val color = when {
                                count == 0 -> IronCardSolid
                                count == 1 -> IronCyan.copy(alpha = 0.4f)
                                count == 2 -> IronCyan.copy(alpha = 0.8f)
                                else -> IronOrange
                            }
                            
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(
                                    x = week * (sizePx + spacePx),
                                    y = day * (sizePx + spacePx)
                                ),
                                size = Size(sizePx, sizePx),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                Text("Ít", style = MaterialTheme.typography.bodySmall, color = IronTextMuted)
                Spacer(modifier = Modifier.width(4.dp))
                Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(IronCardSolid))
                Spacer(modifier = Modifier.width(2.dp))
                Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(IronCyan.copy(alpha = 0.4f)))
                Spacer(modifier = Modifier.width(2.dp))
                Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(IronCyan.copy(alpha = 0.8f)))
                Spacer(modifier = Modifier.width(2.dp))
                Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(IronOrange))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Nhiều", style = MaterialTheme.typography.bodySmall, color = IronTextMuted)
            }
        }
    }
}
