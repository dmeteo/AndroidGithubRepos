package com.example.androidproj.data.repository

import com.example.androidproj.data.local.dao.FavoriteDao
import com.example.androidproj.data.local.entity.FavoriteEntity
import com.example.androidproj.data.models.Repository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritesRepository(private val favoriteDao: FavoriteDao) {
    
    fun getFavorites(): Flow<List<Repository>> {
        return favoriteDao.getAllFavorites().map { entities ->
            entities.map { it.toRepository() }
        }
    }

    suspend fun addFavorite(repository: Repository) {
        favoriteDao.insertFavorite(FavoriteEntity.fromRepository(repository))
    }

    suspend fun removeFavorite(id: Long) {
        favoriteDao.deleteFavorite(id)
    }

    fun isFavorite(id: Long): Flow<Boolean> {
        return favoriteDao.isFavorite(id)
    }
}
