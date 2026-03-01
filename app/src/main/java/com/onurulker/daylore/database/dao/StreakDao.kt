package com.onurulker.daylore.database.dao

import androidx.room.*
import com.onurulker.daylore.database.entity.StreakInfo
import kotlinx.coroutines.flow.Flow

@Dao
interface StreakDao {

    @Query("SELECT * FROM streak WHERE id = 1")
    fun getStreak(): Flow<StreakInfo?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateStreak(streak: StreakInfo)
}
