package com.onurulker.daylore.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.onurulker.daylore.database.entity.CachedDay

@Dao
interface CachedDayDao {
    @Query("SELECT * FROM cached_days WHERE dateKey = :dateKey")
    suspend fun getCachedDay(dateKey: String): CachedDay?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedDay(day: CachedDay)

    @Query("DELETE FROM cached_days WHERE dateKey != :dateKey")
    suspend fun deleteOldCaches(dateKey: String)
}
