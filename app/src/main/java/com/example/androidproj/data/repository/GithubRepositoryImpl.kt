package com.example.androidproj.data.repository

import com.example.androidproj.data.mapper.decodeReadmeContent
import com.example.androidproj.data.mapper.toDomain
import com.example.androidproj.data.models.Repository
import com.example.androidproj.data.remote.api.GithubApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class GithubRepositoryImpl(
    private val githubApi: GithubApi
) : GithubRepository {

    override suspend fun searchRepositories(
        query: String,
        sort: String,
        order: String,
        perPage: Int,
        page: Int
    ): List<Repository> = withContext(Dispatchers.IO) {
        val response = githubApi.searchRepositories(query, sort, order, perPage, page)
        if (!response.isSuccessful) {
            throw IOException("Ошибка при загрузке репозиториев: ${response.code()}")
        }
        response.body()?.items?.map { it.toDomain() } ?: emptyList()
    }

    override suspend fun getRepository(owner: String, repo: String): Repository =
        withContext(Dispatchers.IO) {
            val response = githubApi.getRepository(owner, repo)
            if (!response.isSuccessful) {
                throw IOException("Ошибка при загрузке репозитория: ${response.code()}")
            }
            response.body()?.toDomain()
                ?: throw IllegalStateException("Репозиторий не найден")
        }

    override suspend fun getReadme(owner: String, repo: String): String =
        withContext(Dispatchers.IO) {
            val response = githubApi.getReadme(owner, repo)
            if (!response.isSuccessful) {
                throw IOException("Ошибка при загрузке README: ${response.code()}")
            }
            val rawContent = response.body()?.content
                ?: throw IllegalStateException("README не найден")
            decodeReadmeContent(rawContent)
        }
}
