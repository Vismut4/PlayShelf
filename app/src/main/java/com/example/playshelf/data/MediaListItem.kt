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
    val isFavorite: Boolean = false,
    val posterUrl: String? = null,
    val rating: Int? = null,
    val year: String? = null,
    val tmdbId: Int? = null
)

enum class MediaType {
    FILM,
    SERIAL,
    GRA,
    MULTISEK
}
