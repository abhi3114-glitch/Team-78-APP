package com.team78.app.ui.screens.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.team78.app.data.repository.TaskWithUser
import com.team78.app.ui.theme.DarkSurface
import com.team78.app.ui.theme.PrimaryAccent
import com.team78.app.ui.theme.SecondaryText

@Composable
fun FeedList(tasks: List<TaskWithUser>, onUserClick: (String) -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(tasks) { item ->
            FeedItem(item, onUserClick)
        }
    }
}

@Composable
fun FeedItem(item: TaskWithUser, onUserClick: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar
                Box(modifier = Modifier.clickable { onUserClick(item.task.userId) }) {
                    if (item.userAvatar != null) {
                        AsyncImage(
                            model = item.userAvatar,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(Modifier.size(40.dp).background(Color.Gray, CircleShape))
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.clickable { onUserClick(item.task.userId) }) {
                    Text(
                        text = item.userName ?: "Unknown",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "completed ${item.categoryName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText
                    )
                }
                
                
                Spacer(modifier = Modifier.weight(1f))
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "+${item.task.pointsAtThatTime} PTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = com.team78.app.utils.TimeUtils.getRelativeTime(item.task.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (!item.task.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.task.imageUrl,
                    contentDescription = "Proof",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            if (!item.task.description.isNullOrBlank()) {
                Text(
                    text = item.task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray
                )
            }
        }
    }
}
