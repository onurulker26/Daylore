package com.onurulker.daylore.streak

import com.onurulker.daylore.database.AppDatabase
import com.onurulker.daylore.database.entity.StreakInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class StreakManager(private val db: AppDatabase) {

    private val streakDao = db.streakDao()
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun getStreakFlow(): Flow<StreakInfo?> = streakDao.getStreak()

    suspend fun checkAndUpdateStreak(): StreakInfo = withContext(Dispatchers.IO) {
        val today = LocalDate.now().format(formatter)
        val yesterday = LocalDate.now().minusDays(1).format(formatter)

        val current: StreakInfo? = streakDao.getStreak().first()
        val streak = current ?: StreakInfo(currentStreak = 0, lastOpenDate = "")

        val updated = when (streak.lastOpenDate) {
            today -> streak
            yesterday -> {
                val newCurrent = streak.currentStreak + 1
                streak.copy(
                    currentStreak = newCurrent,
                    longestStreak = maxOf(newCurrent, streak.longestStreak),
                    lastOpenDate = today
                )
            }
            else -> streak.copy(currentStreak = 1, lastOpenDate = today)
        }

        if (updated != streak) {
            streakDao.updateStreak(updated)
        }
        updated
    }

    fun isMilestone(streak: Int): Boolean = streak in listOf(7, 30, 100)
}
