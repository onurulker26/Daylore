package com.onurulker.daylore.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.onurulker.daylore.database.AppDatabase
import com.onurulker.daylore.database.entity.FavoriteEvent
import com.onurulker.daylore.repository.EventRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EventRepository(AppDatabase.getInstance(application))

    val favorites: StateFlow<List<FavoriteEvent>> = repository.getAllFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun removeFromFavorites(eventId: String) {
        viewModelScope.launch {
            repository.removeFavorite(eventId)
        }
    }
}
