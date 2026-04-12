package com.example.playshelf.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaListDao {
    @Query("SELECT * FROM media_lists ORDER BY createdAt DESC")
    fun getAllLists(): Flow<List<MediaList>>

    @Query("SELECT * FROM media_lists WHERE id = :id")
    suspend fun getListById(id: Long): MediaList?

    @Insert
    suspend fun insertList(list: MediaList): Long

    @Update
    suspend fun updateList(list: MediaList)

    @Delete
    suspend fun deleteList(list: MediaList)

    @Query("DELETE FROM media_lists WHERE id = :id")
    suspend fun deleteListById(id: Long)
}
