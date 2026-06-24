package com.example.androidproj.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidproj.data.models.FilterSettings
import com.example.androidproj.data.repository.FilterRepository
import com.example.androidproj.presentation.cache.FilterBadgeCache
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FilterViewModel(
    private val filterRepository: FilterRepository,
    private val filterBadgeCache: FilterBadgeCache
) : ViewModel() {

    private val _settings = MutableStateFlow(FilterSettings())
    val settings: StateFlow<FilterSettings> = _settings.asStateFlow()

    init {
        viewModelScope.launch {
            val initialSettings = filterRepository.filterSettingsFlow.first()
            _settings.value = initialSettings
            filterBadgeCache.updateBadgeState(!initialSettings.isDefault)
        }
    }

    fun updateSortBy(sortBy: String) {
        _settings.value = _settings.value.copy(sortBy = sortBy)
    }

    fun updateMinStars(minStars: Int) {
        _settings.value = _settings.value.copy(minStars = minStars)
    }

    fun updateLanguage(language: String) {
        _settings.value = _settings.value.copy(language = language)
    }

    fun applyFilters(onComplete: () -> Unit) {
        viewModelScope.launch {
            filterRepository.saveFilterSettings(_settings.value)
            filterBadgeCache.updateBadgeState(!_settings.value.isDefault)
            onComplete()
        }
    }
}
