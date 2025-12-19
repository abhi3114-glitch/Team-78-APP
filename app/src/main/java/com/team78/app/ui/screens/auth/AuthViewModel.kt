package com.team78.app.ui.screens.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.team78.app.data.repository.AuthRepository
import com.team78.app.data.repository.AuthRepositoryImpl
import com.team78.app.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: AuthRepository = AuthRepositoryImpl(application.applicationContext)
    private val _authState = MutableStateFlow<Resource<Unit>?>(null)
    val authState: StateFlow<Resource<Unit>?> = _authState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch { // Main
            _authState.value = Resource.Loading
            
            // Switch to IO for logic
            val result = withContext(Dispatchers.IO) {
                repository.login(email, password)
            }
            
            if (result is Resource.Error) {
                android.util.Log.e("AuthViewModel", "Login Error: ${result.message}", result.exception)
            }
            _authState.value = result // Main
        }
    }

    fun signUp(email: String, password: String, name: String) {
        viewModelScope.launch {
            _authState.value = Resource.Loading
            _authState.value = repository.signUp(email, password, name)
        }
    }
    
    fun resetState() {
        _authState.value = null
    }
}
