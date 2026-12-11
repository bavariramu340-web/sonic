package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val artKey: String,
    val sortOrder: Int,
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
