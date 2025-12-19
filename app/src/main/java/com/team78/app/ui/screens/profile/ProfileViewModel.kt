package com.team78.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.team78.app.data.model.UserBadge
import com.team78.app.data.model.UserProfile
import com.team78.app.data.repository.AuthRepository
import com.team78.app.data.repository.AuthRepositoryImpl
import com.team78.app.data.repository.BadgeRepository
import com.team78.app.data.repository.BadgeRepositoryImpl
import com.team78.app.data.repository.UserRepository
import com.team78.app.data.repository.UserRepositoryImpl
import com.team78.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

import android.app.Application
import androidx.lifecycle.AndroidViewModel

class ProfileViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val userRepository: UserRepository = UserRepositoryImpl()
    private val badgeRepository: BadgeRepository = BadgeRepositoryImpl()
    private val authRepository: AuthRepository = AuthRepositoryImpl(application.applicationContext)

    private val _profileState = MutableStateFlow<Resource<UserProfile>>(Resource.Loading)
    val profileState: StateFlow<Resource<UserProfile>> = _profileState.asStateFlow()

    private val _badgesState = MutableStateFlow<Resource<List<UserBadge>>>(Resource.Loading)
    val badgesState: StateFlow<Resource<List<UserBadge>>> = _badgesState.asStateFlow()

    private val _allBadgesState = MutableStateFlow<Resource<List<com.team78.app.data.model.Badge>>>(Resource.Loading)
    val allBadgesState: StateFlow<Resource<List<com.team78.app.data.model.Badge>>> = _allBadgesState.asStateFlow()
    
    // UI State for Dialog
    private val _showBadgeDialog = MutableStateFlow(false)
    val showBadgeDialog: StateFlow<Boolean> = _showBadgeDialog.asStateFlow()

    private val _activityState = MutableStateFlow<Resource<Map<String, Int>>>(Resource.Success(emptyMap()))
    val activityState: StateFlow<Resource<Map<String, Int>>> = _activityState.asStateFlow()

    init {
        loadData()
        loadAllBadges()
    }
    
    fun toggleBadgeDialog(show: Boolean) {
        _showBadgeDialog.value = show
    }

    fun refreshData() {
        loadData()
        loadAllBadges()
    }

    private fun loadData() {
        viewModelScope.launch {
            userRepository.getCurrentUserProfile().collect {
                _profileState.value = it
                if (it is Resource.Success) {
                    it.data.id?.let { id ->
                         loadBadges(id)
                         loadActivity(id)
                    }
                }
            }
        }
    }

    private fun loadBadges(userId: String) {
        viewModelScope.launch {
            badgeRepository.getUserBadges(userId).collect {
                _badgesState.value = it
            }
        }
    }
    
    private fun loadAllBadges() {
        viewModelScope.launch {
            badgeRepository.getAllBadges().collect {
                _allBadgesState.value = it
            }
        }
    }

    private fun loadActivity(userId: String) {
        viewModelScope.launch {
            _activityState.value = userRepository.getUserActivity(userId)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            // In a real app we would navigate to auth screen via a global flow
        }
    }

    fun uploadAvatar(bytes: ByteArray) {
        viewModelScope.launch {
            // Optimistic update or loading state could go here
            userRepository.uploadAvatar(bytes)
            // Refresh profile to get new URL
            userRepository.getCurrentUserProfile().collect {
                _profileState.value = it
            }
        }
    }
}
