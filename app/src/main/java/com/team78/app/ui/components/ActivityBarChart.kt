package com.team78.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ActivityBarChart(
    activityMap: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    val daysToShow = 7
    val today = LocalDate.now()
    
    // Calculate last 7 days including today
    val chartData = remember(activityMap) {
        (0 until daysToShow).map { offset ->
            val date = today.minusDays((daysToShow - 1 - offset).toLong())
            val dateKey = date.format(DateTimeFormatter.ISO_DATE)
            val count = activityMap[dateKey] ?: 0
            val label = date.dayOfWeek.name.take(3) // MON, TUE
            Triple(date, label, count)
        }
    }

    val maxCount = remember(chartData) {
        chartData.maxOfOrNull { it.third }?.coerceAtLeast(5) ?: 5 // Min 5 scale
    }

    Column(modifier = modifier) {
        Text(
            "WEEKLY ACTIVITY", 
            style = MaterialTheme.typography.labelSmall, 
            color = Color.Gray, 
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            chartData.forEach { (_, label, count) ->
                val barHeightFraction = (count.toFloat() / maxCount.toFloat()).coerceIn(0.05f, 1f)
                
                // Animate bar height
                val animatedHeight by animateFloatAsState(targetValue = barHeightFraction, label = "barHeight")

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    // Count Label (Optional, maybe if count > 0)
                    if (count > 0) {
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF39D353), // Green for non-zero
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    
                    // The Bar
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(animatedHeight)
                            .width(12.dp)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(
                                if (count > 0) Color(0xFF39D353) else Color(0xFF1E1E1E)
                            )
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Day Label
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (label == today.dayOfWeek.name.take(3)) Color.White else Color.Gray,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
