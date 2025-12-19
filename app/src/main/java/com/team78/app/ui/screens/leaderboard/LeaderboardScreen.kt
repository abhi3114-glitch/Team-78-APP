package com.team78.app.ui.screens.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.team78.app.data.model.UserProfile
import com.team78.app.ui.theme.BlackBackground
import com.team78.app.ui.theme.DarkSurface
import com.team78.app.ui.theme.PrimaryAccent
import com.team78.app.ui.theme.SecondaryText
import com.team78.app.utils.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(
    onNavigateBack: () -> Unit,
    onUserClick: (String) -> Unit, // Add callback
    viewModel: LeaderboardViewModel = viewModel()
) {
    val leaderboardState by viewModel.leaderboardState.collectAsState()
    val isWeekly by viewModel.isWeekly.collectAsState()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Rankings") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BlackBackground,
                        titleContentColor = Color.White
                    )
                )
                
                TabRow(
                    selectedTabIndex = if (isWeekly) 0 else 1,
                    containerColor = BlackBackground,
                    contentColor = Color.White,
                    indicator = { tabPositions ->
                        if (isWeekly) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[0]),
                                color = Color.White
                            )
                        } else {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[1]),
                                color = Color.White
                            )
                        }
                    }
                ) {
                    Tab(
                        selected = isWeekly,
                        onClick = { viewModel.toggleSort(true) },
                        text = { Text("WEEKLY") }
                    )
                    Tab(
                        selected = !isWeekly,
                        onClick = { viewModel.toggleSort(false) },
                        text = { Text("ALL TIME") }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = leaderboardState) {
                is Resource.Loading -> CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
                is Resource.Error -> Text(
                    text = state.message,
                    color = com.team78.app.ui.theme.ErrorColor,
                    modifier = Modifier.align(Alignment.Center)
                )
                is Resource.Success -> {
                    LeaderboardList(users = state.data, isWeekly = isWeekly, onUserClick = onUserClick)
                }
            }
        }
    }
}

@Composable
fun LeaderboardList(users: List<UserProfile>, isWeekly: Boolean, onUserClick: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(users) { index, user ->
            LeaderboardItem(
                rank = index + 1,
                user = user,
                points = if (isWeekly) user.weeklyPoints else user.totalPoints,
                onClick = { user.id?.let { onUserClick(it) } } // Assuming id exists on UserProfile
            )
        }
    }
}

@Composable
fun LeaderboardItem(rank: Int, user: UserProfile, points: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(DarkSurface, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#$rank",
            color = if (rank <= 3) Color.White else SecondaryText,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(40.dp)
        )
        
        Text(
            text = user.name ?: "Unknown",
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        
        Text(
            text = "$points pts",
            color = PrimaryAccent,
            fontWeight = FontWeight.Bold
        )
    }
}
