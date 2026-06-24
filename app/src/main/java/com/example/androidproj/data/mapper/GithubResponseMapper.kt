package com.example.androidproj.data.mapper

import android.util.Base64
import com.example.androidproj.data.models.Repository
import com.example.androidproj.data.models.api.GithubRepoResponse

fun GithubRepoResponse.toDomain(): Repository {
    return Repository(
        id = id,
        name = name,
        owner = owner.login,
        avatarUrl = owner.avatarUrl ?: "",
        description = description ?: "Описание отсутствует",
        stars = stars,
        forks = forks,
        language = language ?: "Не указан",
        updatedAt = updatedAt.substring(0, 10),
        license = license?.name,
        topics = topics ?: emptyList(),
        readme = "Загрузка README..."
    )
}

fun decodeReadmeContent(encodedContent: String): String {
    return try {
        val decodedBytes = Base64.decode(encodedContent, Base64.DEFAULT)
        String(decodedBytes)
    } catch (e: Exception) {
        "Не удалось декодировать README: ${e.message}"
    }
}