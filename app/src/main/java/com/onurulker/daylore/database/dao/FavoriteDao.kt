package com.onurulker.daylore.database.dao

import androidx.room.*
import com.onurulker.daylore.database.entity.FavoriteEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY savedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(event: FavoriteEvent)

    @Query("DELETE FROM favorites WHERE eventId = :eventId")
    suspend fun deleteFavorite(eventId: String)

    @Query("SELECT COUNT(*) > 0 FROM favorites WHERE eventId = :eventId")
    fun isFavorite(eventId: String): Flow<Boolean>
}
