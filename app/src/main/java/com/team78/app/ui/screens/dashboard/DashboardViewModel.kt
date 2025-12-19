package com.team78.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.team78.app.data.model.UserProfile
import com.team78.app.data.repository.UserRepository
import com.team78.app.data.repository.UserRepositoryImpl
import com.team78.app.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import com.team78.app.data.repository.FeedRepository
import com.team78.app.data.repository.FeedRepositoryImpl
import com.team78.app.data.repository.TaskWithUser

class DashboardViewModel(
    private val repository: UserRepository = UserRepositoryImpl(),
    private val feedRepository: FeedRepository = FeedRepositoryImpl()
) : ViewModel() {

    private val _profileState = MutableStateFlow<Resource<UserProfile>>(Resource.Loading)
    val profileState: StateFlow<Resource<UserProfile>> = _profileState.asStateFlow()

    private val _feedState = MutableStateFlow<Resource<List<TaskWithUser>>>(Resource.Loading)
    val feedState: StateFlow<Resource<List<TaskWithUser>>> = _feedState.asStateFlow()

    init {
        loadProfile()
        loadFeed()
    }

    fun loadProfile() {
        viewModelScope.launch {
            repository.getCurrentUserProfile().collect { result ->
                when (result) {
                    is Resource.Error -> {
                        android.util.Log.e("DashboardViewModel", "Profile Load Error: ${result.message}", result.exception)
                        _profileState.value = result
                    }
                    else -> {
                        _profileState.value = result
                    }
                }
            }
        }
    }
    
    fun loadFeed() {
        viewModelScope.launch {
            feedRepository.getGlobalFeed().collect {
                _feedState.value = it
            }
        }
    }
}
