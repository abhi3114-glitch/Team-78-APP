package com.team78.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.team78.app.data.model.UserProfile
import com.team78.app.ui.theme.DarkSurface
import com.team78.app.ui.theme.SecondaryText
import com.team78.app.utils.Resource

@Composable
fun DashboardScreen(
    onNavigateToLogTask: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    onNavigateToPublicProfile: (String) -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val profileState by viewModel.profileState.collectAsState()
    val feedState by viewModel.feedState.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToLogTask,
                containerColor = Color.White,
                contentColor = Color.Black
            ) {
                Icon(Icons.Default.Add, contentDescription = "Log Task")
            }
        },
        bottomBar = {
            DashboardBottomBar(
                onNavigateToLeaderboard = onNavigateToLeaderboard,
                onNavigateToProfile = onNavigateToProfile
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            item {
                when (val state = profileState) {
                    is Resource.Loading -> {
                         Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }
                    is Resource.Error -> {
                         Text("Error loading profile", color = Color.Red)
                    }
                    is Resource.Success -> {
                        DashboardContent(user = state.data, onNavigateToAdmin = onNavigateToAdmin)
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "TEAM ACTIVITY",
                    style = MaterialTheme.typography.titleMedium,
                    color = SecondaryText
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Feed Items
            when (val state = feedState) {
                is Resource.Loading -> item { CircularProgressIndicator(color = Color.White) }
                is Resource.Error -> item { Text("Failed to load feed", color = SecondaryText) }
                is Resource.Success -> {
                    if (state.data.isEmpty()) {
                        item { Text("No activity yet.", color = SecondaryText) }
                    } else {
                         items(state.data) { item ->
                             com.team78.app.ui.screens.feed.FeedItem(
                                 item = item,
                                 onUserClick = { userId ->
                                     onNavigateToPublicProfile(userId)
                                 }
                             )
                             Spacer(modifier = Modifier.height(16.dp))
                         }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardContent(user: UserProfile, onNavigateToAdmin: () -> Unit) {
    Column {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Welcome back,",
            style = MaterialTheme.typography.titleMedium,
            color = SecondaryText
        )
        Text(
            text = user.name?.uppercase() ?: "MEMBER",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
             Icon(
                 imageVector = Icons.Default.Whatshot, 
                 contentDescription = "Streak",
                 tint = Color.Magenta, 
                 modifier = Modifier.size(20.dp)
             )
             Spacer(modifier = Modifier.width(4.dp))
             Text(
                 text = "${user.currentStreak} Day Streak",
                 style = MaterialTheme.typography.bodyMedium,
                 color = Color.Magenta,
                 fontWeight = FontWeight.Bold
             )
        }
        
        if (user.role == "admin") {
            Spacer(modifier = Modifier.height(8.dp))
            androidx.compose.material3.Button(
                onClick = onNavigateToAdmin,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = com.team78.app.ui.theme.DarkSurface
                ), 
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("ADMIN PANEL", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Points Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            InfoCard(
                title = "TOTAL POINTS",
                value = user.totalPoints.toString(),
                modifier = Modifier.weight(1f),
                gradient = androidx.compose.ui.graphics.Brush.horizontalGradient(
                    colors = listOf(com.team78.app.ui.theme.ElectricViolet, com.team78.app.ui.theme.NeonCyan)
                )
            )
            InfoCard(
                title = "WEEKLY SCORE",
                value = user.weeklyPoints.toString(),
                modifier = Modifier.weight(1f),
                 gradient = androidx.compose.ui.graphics.Brush.horizontalGradient(
                    colors = listOf(com.team78.app.ui.theme.HotPink, com.team78.app.ui.theme.BrightOrange)
                )
            )
        }
    }
}

@Composable
fun InfoCard(title: String, value: String, modifier: Modifier = Modifier, gradient: Brush? = null) {
    Card(
        modifier = modifier.height(120.dp),
        colors = CardDefaults.cardColors(containerColor = if (gradient == null) DarkSurface else Color.Transparent),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (gradient != null) Modifier.background(gradient) else Modifier
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, style = MaterialTheme.typography.labelMedium, color = if (gradient != null) Color.White.copy(alpha = 0.9f) else SecondaryText)
                Text(value, style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold), color = Color.White)
            }
        }
    }
}

@Composable
fun DashboardBottomBar(
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    NavigationBar(
        containerColor = Color.Black,
        contentColor = Color.White
    ) {
        NavigationBarItem(
            selected = true,
            onClick = { /* Current */ },
            icon = { Icon(Icons.Default.Star, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onNavigateToLeaderboard,
            icon = { Icon(Icons.Default.List, contentDescription = "Leaderboard") },
            label = { Text("Rankings") }
        )
        NavigationBarItem(
            selected = false,
            onClick = onNavigateToProfile,
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") }
        )
    }
}
