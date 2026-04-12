package com.example.playshelf.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media_lists")
data class MediaList(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)
