package com.onurulker.daylore.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_days")
data class CachedDay(
    @PrimaryKey
    val dateKey: String, // format: "MM-dd"
    val eventsJson: String,
    val birthsJson: String,
    val categoriesJson: String = ""
)
