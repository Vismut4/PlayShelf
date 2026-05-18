package com.example.playshelf.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.playshelf.data.MediaList
import com.example.playshelf.data.MediaListItem
import com.example.playshelf.data.MediaType
import com.example.playshelf.repository.MediaListRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MediaListViewModel(private val repository: MediaListRepository) : ViewModel() {
    
    val allLists = repository.getAllLists()
    
    private val _currentListItems = MutableStateFlow<List<MediaListItem>>(emptyList())
    val currentListItems: StateFlow<List<MediaListItem>> = _currentListItems.asStateFlow()
    
    private val _selectedList = MutableStateFlow<MediaList?>(null)
    val selectedList: StateFlow<MediaList?> = _selectedList.asStateFlow()
    
    fun selectList(list: MediaList) {
        _selectedList.value = list
        loadListItems(list.id)
    }
    
    fun clearSelectedList() {
        _selectedList.value = null
        _currentListItems.value = emptyList()
    }
    
    private fun loadListItems(listId: Long) {
        viewModelScope.launch {
            repository.getItemsByListId(listId).collect { items ->
                _currentListItems.value = items
            }
        }
    }
    
    fun createList(name: String) {
        viewModelScope.launch {
            val list = MediaList(name = name)
            repository.insertList(list)
        }
    }
    
    fun updateList(list: MediaList) {
        viewModelScope.launch {
            repository.updateList(list)
        }
    }
    
    fun deleteList(list: MediaList) {
        viewModelScope.launch {
            repository.deleteList(list)
            if (_selectedList.value?.id == list.id) {
                _selectedList.value = null
                _currentListItems.value = emptyList()
            }
        }
    }
    
    fun addListItem(
        listId: Long,
        title: String,
        genre: String,
        type: MediaType,
        isFavorite: Boolean,
        posterUrl: String? = null,
        rating: Int? = null,
        year: String? = null,
        tmdbId: Int? = null
    ) {
        viewModelScope.launch {
            val item = MediaListItem(
                listId = listId,
                title = title,
                genre = genre,
                type = type,
                isFavorite = isFavorite,
                posterUrl = posterUrl,
                rating = rating,
                year = year,
                tmdbId = tmdbId
            )
            repository.insertItem(item)
            loadListItems(listId)
        }
    }
    
    fun updateListItem(item: MediaListItem) {
        viewModelScope.launch {
            repository.updateItem(item)
            _selectedList.value?.let { loadListItems(it.id) }
        }
    }
    
    fun deleteListItem(item: MediaListItem) {
        viewModelScope.launch {
            repository.deleteItem(item)
            _selectedList.value?.let { loadListItems(it.id) }
        }
    }
    
    fun toggleFavorite(item: MediaListItem) {
        val updatedItem = item.copy(isFavorite = !item.isFavorite)
        updateListItem(updatedItem)
    }
    
    fun updateRating(item: MediaListItem, rating: Int) {
        val updatedItem = item.copy(rating = rating)
        updateListItem(updatedItem)
    }
}

class MediaListViewModelFactory(private val repository: MediaListRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MediaListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MediaListViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
