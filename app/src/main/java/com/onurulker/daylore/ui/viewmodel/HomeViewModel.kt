package com.onurulker.daylore.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.onurulker.daylore.database.AppDatabase
import com.onurulker.daylore.database.entity.FavoriteEvent
import com.onurulker.daylore.database.entity.StreakInfo
import com.onurulker.daylore.model.EventCategory
import com.onurulker.daylore.network.GeminiCategoryService
import com.onurulker.daylore.network.model.WikiBirth
import com.onurulker.daylore.network.model.WikiEvent
import com.onurulker.daylore.repository.EventRepository
import com.onurulker.daylore.streak.StreakManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = EventRepository(db)
    private val streakManager = StreakManager(db)

    // ---- UI State ----
    private val _events = MutableStateFlow<List<WikiEvent>>(emptyList())
    val events: StateFlow<List<WikiEvent>> = _events.asStateFlow()

    private val _births = MutableStateFlow<List<WikiBirth>>(emptyList())
    val births: StateFlow<List<WikiBirth>> = _births.asStateFlow()

    private val _streak = MutableStateFlow<StreakInfo?>(null)
    val streak: StateFlow<StreakInfo?> = _streak.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _showMilestone = MutableStateFlow(false)
    val showMilestone: StateFlow<Boolean> = _showMilestone.asStateFlow()

    // Gemini'den gelen kategori haritası: eventId → EventCategory
    private val _categories = MutableStateFlow<Map<String, EventCategory>>(emptyMap())
    val categories: StateFlow<Map<String, EventCategory>> = _categories.asStateFlow()

    // Gemini kategoriler yüklenirken true
    private val _categoriesLoading = MutableStateFlow(false)
    val categoriesLoading: StateFlow<Boolean> = _categoriesLoading.asStateFlow()

    init {
        loadEvents()
        viewModelScope.launch {
            streakManager.getStreakFlow().collect { _streak.value = it }
        }
    }

    fun loadEvents() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _categories.value = emptyMap()

            // 1) Streak güncelle
            try {
                val streakInfo = streakManager.checkAndUpdateStreak()
                if (streakManager.isMilestone(streakInfo.currentStreak)) {
                    _showMilestone.value = true
                }
            } catch (_: Exception) {}

            val cal = java.util.Calendar.getInstance()
            val month = String.format("%02d", cal.get(java.util.Calendar.MONTH) + 1)
            val day   = String.format("%02d", cal.get(java.util.Calendar.DAY_OF_MONTH))
            val dateKey = "$month-$day"
            val gson = com.google.gson.Gson()

            // 2) Cache Kontrolü
            val cached = repository.getCachedDay(dateKey)
            if (cached != null) {
                try {
                    val eventType = object : com.google.gson.reflect.TypeToken<List<WikiEvent>>() {}.type
                    val birthType = object : com.google.gson.reflect.TypeToken<List<WikiBirth>>() {}.type
                    val catMapType = object : com.google.gson.reflect.TypeToken<Map<String, String>>() {}.type
                    
                    val cachedEvents: List<WikiEvent> = gson.fromJson(cached.eventsJson, eventType)
                    val cachedBirths: List<WikiBirth> = gson.fromJson(cached.birthsJson, birthType)
                    
                    if (cachedEvents.isNotEmpty()) {
                        Log.d("HomeViewModel", "Cache'den veri yüklendi: $dateKey")
                        _events.value = cachedEvents
                        _births.value = cachedBirths
                        
                        if (cached.categoriesJson.isNotEmpty()) {
                            val catStringMap: Map<String, String> = gson.fromJson(cached.categoriesJson, catMapType)
                            _categories.value = catStringMap.mapValues { 
                                try { EventCategory.valueOf(it.value) } catch (e: Exception) { EventCategory.OTHER }
                            }
                            _isLoading.value = false
                            return@launch // Tüm veriler cache'te vardı, networke çıkma!
                        }
                        // Eğer categoriesJson boşsa, daha önce Gemini bitmeden kapanmış olabilir, fetching devam edebilir.
                    }
                } catch(e: Exception) {
                    Log.e("HomeViewModel", "Cache okuma hatası", e)
                }
            }

            // 3) Olayları çek (API)
            val result = repository.getEventsForToday()

            result.onFailure { err ->
                if (_events.value.isEmpty()) { // Cache'ten de gelmemişse hata göster
                    _error.value = "Ağ bağlantısı yok ve günlük veri henüz indirilmedi."
                }
                _isLoading.value = false
                return@launch
            }

            val (rawEvents, birthList) = result.getOrNull() ?: return@launch

            // Ham listeyi hemen göster — kullanıcı beklemez
            _events.value = rawEvents
            _births.value = birthList
            _isLoading.value = false

            // 4) Gemini: filtrele + kategorile
            launch {
                _categoriesLoading.value = true
                var finalEvents = rawEvents
                var finalCatMap = emptyMap<String, EventCategory>()
                
                try {
                    val (filtered, catMap) = GeminiCategoryService.filterClassifyAndFill(rawEvents)
                    if (filtered.size >= 3) {
                        finalEvents = filtered
                        _events.value = finalEvents
                    }
                    finalCatMap = catMap.ifEmpty {
                        finalEvents.associate { e ->
                            e.uniqueId to EventCategory.detect(e.text, e.title, e.pageDescription)
                        }
                    }
                    _categories.value = finalCatMap
                } catch (e: Exception) {
                    Log.e("HomeViewModel", "Gemini hatası: ${e.message}")
                    finalCatMap = finalEvents.associate { e ->
                        e.uniqueId to EventCategory.detect(e.text, e.title, e.pageDescription)
                    }
                    _categories.value = finalCatMap
                } finally {
                    _categoriesLoading.value = false
                    
                    // İş bitince her şeyi Room'a cache'le
                    try {
                        val eventsJson = gson.toJson(finalEvents)
                        val birthsJson = gson.toJson(birthList)
                        val stringCatMap = finalCatMap.mapValues { it.value.name }
                        val categoriesJson = gson.toJson(stringCatMap)
                        
                        repository.saveCachedDay(
                            com.onurulker.daylore.database.entity.CachedDay(
                                dateKey = dateKey,
                                eventsJson = eventsJson,
                                birthsJson = birthsJson,
                                categoriesJson = categoriesJson
                            )
                        )
                        repository.clearOldCaches(dateKey)
                    } catch (e: Exception) {
                        Log.e("HomeViewModel", "Cache yazma hatası", e)
                    }
                }
            }
        }
    }

    /** Bir olayın kategorisini döndürür: önce Gemini haritası, yoksa regex */
    fun categoryFor(event: WikiEvent): EventCategory =
        _categories.value[event.uniqueId]
            ?: EventCategory.detect(event.text, event.title, event.pageDescription)

    fun toggleFavorite(event: WikiEvent, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            if (currentlyFavorite) repository.removeFavorite(event.uniqueId)
            else repository.addFavorite(event)
        }
    }

    fun isFavoriteFlow(eventId: String): Flow<Boolean> = repository.isFavorite(eventId)

    fun dismissMilestone() { _showMilestone.value = false }
}
