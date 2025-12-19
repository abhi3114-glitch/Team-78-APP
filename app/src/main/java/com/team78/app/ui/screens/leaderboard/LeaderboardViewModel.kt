package com.team78.app.ui.screens.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.team78.app.data.model.UserProfile
import com.team78.app.data.repository.LeaderboardRepository
import com.team78.app.data.repository.LeaderboardRepositoryImpl
import com.team78.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LeaderboardViewModel(
    private val repository: LeaderboardRepository = LeaderboardRepositoryImpl()
) : ViewModel() {

    private val _leaderboardState = MutableStateFlow<Resource<List<UserProfile>>>(Resource.Loading)
    val leaderboardState: StateFlow<Resource<List<UserProfile>>> = _leaderboardState.asStateFlow()
    
    // UI State for selected tab
    private val _isWeekly = MutableStateFlow(true)
    val isWeekly: StateFlow<Boolean> = _isWeekly.asStateFlow()

    init {
        loadLeaderboard(true)
    }

    fun toggleSort(weekly: Boolean) {
        if (_isWeekly.value != weekly) {
            _isWeekly.value = weekly
            loadLeaderboard(weekly)
        }
    }

    private fun loadLeaderboard(weekly: Boolean) {
        viewModelScope.launch {
            repository.getLeaderboard(weekly).collect {
                _leaderboardState.value = it
            }
        }
    }
}
