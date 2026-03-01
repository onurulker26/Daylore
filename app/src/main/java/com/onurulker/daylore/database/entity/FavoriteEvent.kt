package com.onurulker.daylore.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEvent(
    @PrimaryKey val eventId: String,
    val title: String,
    val year: Int,
    val description: String,
    val imageUrl: String?,
    val pageUrl: String,
    val savedAt: Long = System.currentTimeMillis()
)
