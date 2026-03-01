package com.onurulker.daylore.repository

import android.util.Log
import com.onurulker.daylore.database.AppDatabase
import com.onurulker.daylore.database.entity.FavoriteEvent
import com.onurulker.daylore.network.NetworkModule
import com.onurulker.daylore.network.model.WikiBirth
import com.onurulker.daylore.network.model.WikiEvent
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class EventRepository(private val db: AppDatabase) {

    private val api = NetworkModule.wikipediaApi
    private val favoriteDao = db.favoriteDao()

    /**
     * TR "all" endpoint → boşsa EN "all" fallback.
     * Türkiye odağı Gemini'nin prompt katmanında sağlanıyor.
     * Daha fazla olay = daha iyi Gemini filtresi için 15 çekiyoruz.
     */
    suspend fun getEventsForToday(): Result<Pair<List<WikiEvent>, List<WikiBirth>>> {
        val cal = Calendar.getInstance()
        val month = String.format("%02d", cal.get(Calendar.MONTH) + 1)
        val day   = String.format("%02d", cal.get(Calendar.DAY_OF_MONTH))

        Log.d("EventRepository", "Tarih: $day/$month")

        return try {
            val tr = api.getAllEventsTR(month, day)
            Log.d("EventRepository", "TR: ${tr.events.size} olay, ${tr.births.size} doğum")

            if (tr.events.isNotEmpty()) {
                Result.success(Pair(tr.events.take(15), tr.births.take(6)))
            } else {
                Log.d("EventRepository", "TR boş, EN deneniyor...")
                fetchEN(month, day)
            }
        } catch (trErr: Exception) {
            Log.w("EventRepository", "TR hata: ${trErr.message} — EN deneniyor")
            fetchEN(month, day)
        }
    }

    private suspend fun fetchEN(month: String, day: String): Result<Pair<List<WikiEvent>, List<WikiBirth>>> {
        return try {
            val en = api.getAllEventsEN(month, day)
            Log.d("EventRepository", "EN: ${en.events.size} olay, ${en.births.size} doğum")
            Result.success(Pair(en.events.take(15), en.births.take(6)))
        } catch (enErr: Exception) {
            Log.e("EventRepository", "EN de başarısız: ${enErr.message}")
            Result.failure(enErr)
        }
    }

    fun getAllFavorites(): Flow<List<FavoriteEvent>> = favoriteDao.getAllFavorites()
    fun isFavorite(eventId: String): Flow<Boolean> = favoriteDao.isFavorite(eventId)

    // --- Offline Cache Functions ---
    suspend fun getCachedDay(dateKey: String): com.onurulker.daylore.database.entity.CachedDay? {
        return db.cachedDayDao().getCachedDay(dateKey)
    }

    suspend fun saveCachedDay(day: com.onurulker.daylore.database.entity.CachedDay) {
        db.cachedDayDao().insertCachedDay(day)
    }

    suspend fun clearOldCaches(dateKey: String) {
        db.cachedDayDao().deleteOldCaches(dateKey)
    }

    suspend fun addFavorite(event: WikiEvent) {
        favoriteDao.insertFavorite(
            FavoriteEvent(
                eventId = event.uniqueId,
                title  = event.title,
                year   = event.year,
                description = event.text,
                imageUrl = event.imageUrl,
                pageUrl  = event.pageUrl
            )
        )
    }

    suspend fun removeFavorite(eventId: String) = favoriteDao.deleteFavorite(eventId)
}
