package com.example.playshelf.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playshelf.data.tmdb.TmdbMovie
import com.example.playshelf.data.tmdb.TmdbRepository
import com.example.playshelf.data.tmdb.TmdbSearchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TmdbViewModel : ViewModel() {
    
    private val repository = TmdbRepository()
    
    private val _popularMovies = MutableStateFlow<List<TmdbMovie>>(emptyList())
    val popularMovies: StateFlow<List<TmdbMovie>> = _popularMovies.asStateFlow()
    
    private val _searchResults = MutableStateFlow<List<TmdbSearchResult>>(emptyList())
    val searchResults: StateFlow<List<TmdbSearchResult>> = _searchResults.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    fun loadPopularMovies() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            val allMovies = mutableListOf<TmdbMovie>()
            
            // Load 5 pages to get 100 movies (20 per page)
            for (page in 1..5) {
                val result = repository.getPopularMovies(page)
                if (result.isSuccess) {
                    allMovies.addAll(result.getOrNull()?.results ?: emptyList())
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Unknown error"
                    break
                }
            }
            
            _popularMovies.value = allMovies
            _isLoading.value = false
        }
    }
    
    fun searchMulti(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            val result = repository.searchMulti(query)
            if (result.isSuccess) {
                _searchResults.value = result.getOrNull()?.results ?: emptyList()
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Unknown error"
                _searchResults.value = emptyList()
            }
            
            _isLoading.value = false
        }
    }
    
    fun searchMovies(query: String, year: Int? = null, withGenres: String? = null) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            val result = repository.searchMovies(query, year = year, withGenres = withGenres)
            if (result.isSuccess) {
                val movies = result.getOrNull()?.results ?: emptyList()
                _searchResults.value = movies.map { movie ->
                    TmdbSearchResult(
                        id = movie.id,
                        mediaType = "movie",
                        title = movie.title,
                        name = null,
                        overview = movie.overview,
                        posterPath = movie.posterPath,
                        backdropPath = movie.backdropPath,
                        releaseDate = movie.releaseDate,
                        firstAirDate = null,
                        voteAverage = movie.voteAverage,
                        popularity = movie.popularity,
                        genreIds = movie.genreIds,
                        adult = movie.adult,
                        originalLanguage = movie.originalLanguage
                    )
                }
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Unknown error"
                _searchResults.value = emptyList()
            }
            
            _isLoading.value = false
        }
    }
    
    fun searchTvShows(query: String, firstAirDateYear: Int? = null, withGenres: String? = null) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            val result = repository.searchTvShows(query, firstAirDateYear = firstAirDateYear, withGenres = withGenres)
            if (result.isSuccess) {
                _searchResults.value = result.getOrNull()?.results ?: emptyList()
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
