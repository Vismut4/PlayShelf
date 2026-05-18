package com.example.playshelf.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playshelf.data.igdb.IgdbGame
import com.example.playshelf.data.igdb.IgdbRepository
import com.example.playshelf.data.igdb.IgdbSearchResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class IgdbViewModel : ViewModel() {
    
    private val repository = IgdbRepository()
    
    private val _popularGames = MutableStateFlow<List<IgdbGame>>(emptyList())
    val popularGames: StateFlow<List<IgdbGame>> = _popularGames.asStateFlow()
    
    private val _searchResults = MutableStateFlow<List<IgdbSearchResponse>>(emptyList())
    val searchResults: StateFlow<List<IgdbSearchResponse>> = _searchResults.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    fun loadPopularGames(limit: Int = 100) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            val result = repository.getPopularGames(limit)
            if (result.isSuccess) {
                _popularGames.value = result.getOrNull() ?: emptyList()
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Unknown error"
                _popularGames.value = emptyList()
            }
            
            _isLoading.value = false
        }
    }
    
    fun searchGames(query: String, limit: Int = 20) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            val result = repository.searchGames(query, limit)
            if (result.isSuccess) {
                _searchResults.value = result.getOrNull() ?: emptyList()
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Unknown error"
                _searchResults.value = emptyList()
            }
            
            _isLoading.value = false
        }
    }
    
    fun clearError() {
        _error.value = null
    }
}
