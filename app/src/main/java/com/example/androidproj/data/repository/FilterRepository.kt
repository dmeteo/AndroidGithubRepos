package com.example.androidproj.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.androidproj.data.models.FilterSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "filter_settings")

class FilterRepository(private val context: Context) {
    
    companion object {
        val SORT_BY = stringPreferencesKey("sort_by")
        val MIN_STARS = intPreferencesKey("min_stars")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val filterSettingsFlow: Flow<FilterSettings> = context.dataStore.data.map { preferences ->
        FilterSettings(
            sortBy = preferences[SORT_BY] ?: "stars",
            minStars = preferences[MIN_STARS] ?: 0,
            language = preferences[LANGUAGE] ?: ""
        )
    }

    suspend fun saveFilterSettings(settings: FilterSettings) {
        context.dataStore.edit { preferences ->
            preferences[SORT_BY] = settings.sortBy
            preferences[MIN_STARS] = settings.minStars
            preferences[LANGUAGE] = settings.language
        }
    }
}
