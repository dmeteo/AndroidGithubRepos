package com.example.androidproj.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidproj.data.models.Repository
import com.example.androidproj.data.repository.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    private val _favorites = MutableStateFlow<List<Repository>>(emptyList())
    val favorites: StateFlow<List<Repository>> = _favorites.asStateFlow()

    init {
        viewModelScope.launch {
            favoritesRepository.getFavorites().collect { list ->
                _favorites.value = list
            }
        }
    }

    fun removeFavorite(repository: Repository) {
        viewModelScope.launch {
            favoritesRepository.removeFavorite(repository.id)
        }
    }
}
