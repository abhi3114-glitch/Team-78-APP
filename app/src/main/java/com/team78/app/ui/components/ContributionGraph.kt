package com.team78.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.height
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ContributionGraph(
    activityMap: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    // Show full year (52 weeks)
    val weeksToShow = 52
    val daysToShow = weeksToShow * 7
    val today = LocalDate.now()
    // Align end date to today, so we count back
    val startDate = today.minusDays(daysToShow.toLong() - 1)
    
    val dates = remember {
        (0 until daysToShow).map { offset ->
            startDate.plusDays(offset.toLong())
        }
    }

    val weeks = remember(dates) { dates.chunked(7) }

    // Layout: Row(DayLabels, Column(MonthLabels, Grid))
    Column(modifier = modifier) {
        Text("ACTIVITY HISTORY", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            // Day Labels (Mon, Wed, Fri)
        Column(
            modifier = Modifier.padding(top = 24.dp, end = 4.dp), // Top padding to skip Month row height
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 7 rows. We only label specific ones. 
            // GitHub usually labels Mon (index 1), Wed (index 3), Fri (index 5) 
            // Assuming start of week is Sunday=0 or Monday=0. Let's assume standard ISO logic or check.
            // Loop 0..6
            repeat(7) { dayIndex ->
                if (dayIndex == 1 || dayIndex == 3 || dayIndex == 5) {
                    val label = when(dayIndex) {
                        1 -> "Mon"
                        3 -> "Wed"
                        5 -> "Fri"
                        else -> ""
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        fontSize = 10.sp,
                        modifier = Modifier.height(12.dp) // Match square size
                    )
                } else {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        // Main Graph Area
        Column {
            // Month Labels Row
            val scrollState = androidx.compose.foundation.rememberScrollState() // Start at 0, scroll to end later

            // Ensure we are at the end (Today)
            androidx.compose.runtime.LaunchedEffect(Unit) {
                scrollState.scrollTo(scrollState.maxValue)
            }

            Row(
               modifier = Modifier
                   .fillMaxWidth()
                   .horizontalScroll(scrollState)
            ) {
                 Column {
                    Row(
                       modifier = Modifier.height(20.dp),
                       horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        var lastMonth: java.time.Month? = null
                        weeks.forEach { week ->
                            val firstDayOfWeek = week.first()
                            val month = firstDayOfWeek.month
                            
                            if (month != lastMonth) {
                                Box(modifier = Modifier.width(12.dp)) { // Capture only 1 column of layout space
                                    Text(
                                        text = month.name.take(3), 
                                        style = MaterialTheme.typography.labelSmall, 
                                        color = Color.Gray,
                                        fontSize = 10.sp,
                                        softWrap = false,
                                        modifier = Modifier.requiredWidth(40.dp) // Overflow to the right
                                    )
                                }
                                lastMonth = month
                            } else {
                                Spacer(modifier = Modifier.width(12.dp))
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
    
                    // The Grid
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weeks.forEach { week ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                week.forEach { date ->
                                    val dateString = date.format(DateTimeFormatter.ISO_DATE)
                                    val count = activityMap[dateString] ?: 0
                                    ActivitySquare(count = count)
                                }
                            }
                        }
                    }
                 }
            }
        }
    }
    }
}

@Composable
fun ActivitySquare(count: Int) {
    val color = when {
        count == 0 -> Color(0xFF1E1E1E) // Empty (Dark Grey)
        count <= 1 -> Color(0xFF26A641) // Low (Visible Bright Green)
        count <= 3 -> Color(0xFF006D32) // Medium (Darker Green)
        else -> Color(0xFF39D353) // High (Neon Green)
    }
    
    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(color)
    )
}
