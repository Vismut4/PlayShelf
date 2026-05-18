package com.example.playshelf.repository

import com.example.playshelf.data.MediaList
import com.example.playshelf.data.MediaListItem
import com.example.playshelf.data.MediaListDao
import com.example.playshelf.data.MediaListItemDao
import kotlinx.coroutines.flow.Flow

class MediaListRepository(
    private val mediaListDao: MediaListDao,
    private val mediaListItemDao: MediaListItemDao
) {
    fun getAllLists(): Flow<List<MediaList>> = mediaListDao.getAllLists()
    
    suspend fun getListById(id: Long): MediaList? = mediaListDao.getListById(id)
    
    suspend fun insertList(list: MediaList): Long = mediaListDao.insertList(list)
    
    suspend fun updateList(list: MediaList) = mediaListDao.updateList(list)
    
    suspend fun deleteList(list: MediaList) {
        mediaListItemDao.deleteItemsByListId(list.id)
        mediaListDao.deleteList(list)
    }
    
    suspend fun deleteListById(id: Long) {
        mediaListItemDao.deleteItemsByListId(id)
        mediaListDao.deleteListById(id)
    }
    
    fun getItemsByListId(listId: Long): Flow<List<MediaListItem>> = 
        mediaListItemDao.getItemsByListId(listId)
    
    suspend fun getItemById(id: Long): MediaListItem? = mediaListItemDao.getItemById(id)
    
    suspend fun insertItem(item: MediaListItem): Long = mediaListItemDao.insertItem(item)
    
    suspend fun updateItem(item: MediaListItem) = mediaListItemDao.updateItem(item)
    
    suspend fun deleteItem(item: MediaListItem) = mediaListItemDao.deleteItem(item)
    
    suspend fun deleteItemById(id: Long) = mediaListItemDao.deleteItemById(id)
    
    fun getAllFavoriteItems(): Flow<List<MediaListItem>> = mediaListItemDao.getAllFavoriteItems()
}
