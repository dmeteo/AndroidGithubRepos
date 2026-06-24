package com.example.androidproj.data.models

data class FilterSettings(
    val sortBy: String = "stars",
    val minStars: Int = 0,
    val language: String = ""
) {
    val isDefault: Boolean
        get() = sortBy == "stars" && minStars == 0 && language.isEmpty()
}
