package com.example.playshelf.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_list_items")
data class MediaListItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val listId: Long,
    val title: String,
    val genre: String,
    val type: MediaType,
    val isFavorite: Boolean = false
)

enum class MediaType {
    FILM,
    SERIAL,
    GRA,
    MULTISEK
}
