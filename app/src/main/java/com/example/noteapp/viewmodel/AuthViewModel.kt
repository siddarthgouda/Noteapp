package com.example.noteapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.noteapp.data.api.RetrofitInstance
import com.example.noteapp.data.local.DataStore
import com.example.noteapp.data.models.LoginRequest
import com.example.noteapp.data.models.SignupRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val dataStore: DataStore) : ViewModel() {
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _navigationTrigger = MutableStateFlow<Boolean?>(null)
    val navigationTrigger: StateFlow<Boolean?> = _navigationTrigger.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        viewModelScope.launch {
            dataStore.authToken.collect { token ->
                _isAuthenticated.value = !token.isNullOrEmpty()
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isEmpty() || password.isEmpty()) {
            _errorMessage.value = "Please fill all fields"
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body() != null) {
                    response.body()?.let { authResponse ->
                        dataStore.saveAuthToken("Bearer ${authResponse.token}")
                        dataStore.saveUserId(authResponse.user.id)
                        _navigationTrigger.value = true // Trigger navigation
                    }
                } else {
                    _errorMessage.value = "Login failed: ${response.message()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signup(username: String, email: String, password: String) {
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            _errorMessage.value = "Please fill all fields"
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.signup(SignupRequest(username, email, password))
                if (response.isSuccessful && response.body() != null) {
                    response.body()?.let { authResponse ->
                        dataStore.saveAuthToken("Bearer ${authResponse.token}")
                        dataStore.saveUserId(authResponse.user.id)
                        _navigationTrigger.value = true // Trigger navigation
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    _errorMessage.value = "Signup failed: ${errorBody ?: response.message()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            dataStore.clearAuthData()
            _navigationTrigger.value = false // Trigger navigation to login
        }
    }

    fun clearNavigationTrigger() {
        _navigationTrigger.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }
}