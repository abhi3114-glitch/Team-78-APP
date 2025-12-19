package com.team78.app.ui.screens.profile

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.team78.app.data.model.UserBadge
import com.team78.app.data.model.UserProfile
import com.team78.app.data.repository.BadgeRepository
import com.team78.app.data.repository.BadgeRepositoryImpl
import com.team78.app.data.repository.UserRepository
import com.team78.app.data.repository.UserRepositoryImpl
import com.team78.app.ui.theme.BlackBackground
import com.team78.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope

class PublicProfileViewModel(
    private val userId: String,
    private val userRepository: UserRepository = UserRepositoryImpl(),
    private val badgeRepository: BadgeRepository = BadgeRepositoryImpl()
) : ViewModel() {

    private val _profileState = MutableStateFlow<Resource<UserProfile>>(Resource.Loading)
    val profileState: StateFlow<Resource<UserProfile>> = _profileState.asStateFlow()

    private val _badgesState = MutableStateFlow<Resource<List<UserBadge>>>(Resource.Loading)
    val badgesState: StateFlow<Resource<List<UserBadge>>> = _badgesState.asStateFlow()

    private val _activityState = MutableStateFlow<Resource<Map<String, Int>>>(Resource.Success(emptyMap()))
    val activityState: StateFlow<Resource<Map<String, Int>>> = _activityState.asStateFlow()

    init {
        viewModelScope.launch {
            userRepository.getUserProfile(userId).collect {
                _profileState.value = it
            }
        }
        viewModelScope.launch {
            badgeRepository.getUserBadges(userId).collect {
                _badgesState.value = it
            }
        }
        viewModelScope.launch {
            _activityState.value = userRepository.getUserActivity(userId)
        }
    }
}

class PublicProfileViewModelFactory(private val userId: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return PublicProfileViewModel(userId) as T
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileScreen(
    userId: String,
    onBack: () -> Unit
) {
    val viewModel: PublicProfileViewModel = viewModel(factory = PublicProfileViewModelFactory(userId))
    val profileState by viewModel.profileState.collectAsState()
    val activityState by viewModel.activityState.collectAsState()
    
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Profile", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BlackBackground)
            )
        },
        containerColor = BlackBackground
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (val state = profileState) {
                is Resource.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color.White) }
                is Resource.Error -> Text("Error loading profile", color = Color.Red)
                is Resource.Success -> {
                    ProfileHeader(user = state.data, onAvatarClick = {}) // Read only
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                         modifier = Modifier.fillMaxWidth(),
                         horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                         // Streak: Orange/Red
                         com.team78.app.ui.screens.dashboard.InfoCard(
                             title = "STREAK", 
                             value = "${state.data.currentStreak} Days", 
                             modifier = Modifier.weight(1f).border(1.dp, Color(0xFFFF4500), RoundedCornerShape(12.dp))
                         )
                         Spacer(modifier = Modifier.width(16.dp))
                         // Weekly Points: Cyan/Neon Blue
                         com.team78.app.ui.screens.dashboard.InfoCard(
                             title = "WEEKLY", 
                             value = "${state.data.weeklyPoints} Pts", 
                             modifier = Modifier.weight(1f).border(1.dp, Color(0xFF00E5FF), RoundedCornerShape(12.dp))
                         )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    when (val actState = activityState) {
                        is Resource.Success -> {
                            if (actState.data.isNotEmpty()) {
                                com.team78.app.ui.components.ActivityBarChart(
                                     activityMap = actState.data,
                                     modifier = Modifier.fillMaxWidth().height(200.dp)
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }
                        else -> {}
                    }

                    Text("Badges", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Badge List
                    val badgesState by viewModel.badgesState.collectAsState()
                    when (val bState = badgesState) {
                        is Resource.Success -> {
                            if (bState.data.isNotEmpty()) {
                                androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                                    columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(3),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.height(300.dp) // Constrained height for nested scroll safety
                                ) {
                                    items(bState.data) { badge ->
                                        com.team78.app.ui.screens.profile.BadgeItem(badge)
                                    }
                                }
                            } else {
                                Text("No badges earned yet.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        is Resource.Loading -> CircularProgressIndicator(color = Color.White)
                        else -> Text("Failed to load badges", color = Color.Red)
                    }
                }
            }
        }
    }
}
