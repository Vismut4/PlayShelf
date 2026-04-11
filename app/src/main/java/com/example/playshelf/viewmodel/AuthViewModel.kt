package com.example.playshelf.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playshelf.data.User
import com.example.playshelf.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage
    
    fun registerUser(name: String, nickname: String, email: String, password: String, confirmPassword: String) {
        if (password != confirmPassword) {
            _errorMessage.value = "Passwords do not match"
            return
        }
        
        if (name.isBlank() || nickname.isBlank() || email.isBlank() || password.isBlank()) {
            _errorMessage.value = "All fields are required"
            return
        }
        
        _isLoading.value = true
        _errorMessage.value = null
        
        viewModelScope.launch {
            val result = repository.registerUser(name, nickname, email, password)
            _isLoading.value = false
            
            result.fold(
                onSuccess = { user ->
                    _currentUser.value = user
                },
                onFailure = { error ->
                    _errorMessage.value = error.message
                }
            )
        }
    }
    
    fun loginUser(nickname: String, password: String) {
        if (nickname.isBlank() || password.isBlank()) {
            _errorMessage.value = "All fields are required"
            return
        }
        
        _isLoading.value = true
        _errorMessage.value = null
        
        viewModelScope.launch {
            val result = repository.loginUser(nickname, password)
            _isLoading.value = false
            
            result.fold(
                onSuccess = { user ->
                    _currentUser.value = user
                },
                onFailure = { error ->
                    _errorMessage.value = error.message
                }
            )
        }
    }
    
    fun logout() {
        _currentUser.value = null
        _errorMessage.value = null
    }
    
    fun clearError() {
        _errorMessage.value = null
    }
}
