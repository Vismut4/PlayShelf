package com.example.playshelf.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaListItemDao {
    @Query("SELECT * FROM media_list_items WHERE listId = :listId ORDER BY id ASC")
    fun getItemsByListId(listId: Long): Flow<List<MediaListItem>>

    @Query("SELECT * FROM media_list_items WHERE id = :id")
    suspend fun getItemById(id: Long): MediaListItem?

    @Insert
    suspend fun insertItem(item: MediaListItem): Long

    @Update
    suspend fun updateItem(item: MediaListItem)

    @Delete
    suspend fun deleteItem(item: MediaListItem)

    @Query("DELETE FROM media_list_items WHERE id = :id")
    suspend fun deleteItemById(id: Long)

    @Query("DELETE FROM media_list_items WHERE listId = :listId")
    suspend fun deleteItemsByListId(listId: Long)

    @Query("SELECT * FROM media_list_items WHERE isFavorite = 1")
    fun getAllFavoriteItems(): Flow<List<MediaListItem>>
}
