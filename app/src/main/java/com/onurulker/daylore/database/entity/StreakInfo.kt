package com.onurulker.daylore.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "streak")
data class StreakInfo(
    @PrimaryKey val id: Int = 1,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastOpenDate: String = "" // "yyyy-MM-dd" formatında
)
