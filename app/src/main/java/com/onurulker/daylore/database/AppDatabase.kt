package com.onurulker.daylore.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.onurulker.daylore.database.dao.FavoriteDao
import com.onurulker.daylore.database.dao.StreakDao
import com.onurulker.daylore.database.entity.FavoriteEvent
import com.onurulker.daylore.database.entity.StreakInfo
import com.onurulker.daylore.database.entity.CachedDay
import com.onurulker.daylore.database.dao.CachedDayDao

@Database(
    entities = [FavoriteEvent::class, StreakInfo::class, CachedDay::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoriteDao(): FavoriteDao
    abstract fun streakDao(): StreakDao
    abstract fun cachedDayDao(): CachedDayDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "daylore_database"
                )
                .fallbackToDestructiveMigration()
                .build().also { INSTANCE = it }
            }
        }
    }
}
