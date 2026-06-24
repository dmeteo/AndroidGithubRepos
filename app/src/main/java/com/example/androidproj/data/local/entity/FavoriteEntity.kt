package com.example.androidproj.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.androidproj.data.models.Repository

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    val owner: String,
    val avatarUrl: String,
    val description: String,
    val stars: Int,
    val forks: Int,
    val language: String,
    val updatedAt: String,
    val license: String?
) {
    fun toRepository() = Repository(
        id = id,
        name = name,
        owner = owner,
        avatarUrl = avatarUrl,
        description = description,
        stars = stars,
        forks = forks,
        language = language,
        updatedAt = updatedAt,
        license = license,
        topics = emptyList(),
        readme = ""
    )

    companion object {
        fun fromRepository(repo: Repository) = FavoriteEntity(
            id = repo.id,
            name = repo.name,
            owner = repo.owner,
            avatarUrl = repo.avatarUrl,
            description = repo.description,
            stars = repo.stars,
            forks = repo.forks,
            language = repo.language,
            updatedAt = repo.updatedAt,
            license = repo.license
        )
    }
}
