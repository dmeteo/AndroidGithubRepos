package com.example.androidproj.data.repository

import com.example.androidproj.data.mapper.decodeReadmeContent
import com.example.androidproj.data.mapper.toDomain
import com.example.androidproj.data.models.Repository
import com.example.androidproj.data.remote.api.GithubApi
import com.example.androidproj.data.remote.result.ApiResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GithubRepositoryImpl(
    private val githubApi: GithubApi
) : GithubRepository {

    override suspend fun searchRepositories(
        query: String,
        sort: String,
        order: String,
        perPage: Int,
        page: Int
    ): ApiResult<List<Repository>> = withContext(Dispatchers.IO) {
        runCatching {
            val response = githubApi.searchRepositories(query, sort, order, perPage, page)
            if (response.isSuccessful) {
                val repos = response.body()?.items?.map { it.toDomain() } ?: emptyList()
                ApiResult.Success(repos)
            } else {
                ApiResult.Error("Ошибка при загрузке репозиториев: ${response.code()}")
            }
        }.getOrElse { throwable ->
            ApiResult.Error("Сетевая ошибка: ${throwable.message}")
        }
    }

    override suspend fun getRepository(owner: String, repo: String): ApiResult<Repository> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = githubApi.getRepository(owner, repo)
                if (response.isSuccessful) {
                    val repository = response.body()?.toDomain()
                        ?: return@withContext ApiResult.Error("Репозиторий не найден")
                    ApiResult.Success(repository)
                } else {
                    ApiResult.Error("Ошибка при загрузке репозитория: ${response.code()}")
                }
            }.getOrElse { throwable ->
                ApiResult.Error("Сетевая ошибка: ${throwable.message}")
            }
        }

    override suspend fun getReadme(owner: String, repo: String): ApiResult<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = githubApi.getReadme(owner, repo)
                if (response.isSuccessful) {
                    val rawContent = response.body()?.content
                        ?: return@withContext ApiResult.Error("README не найден")
                    val decodedText = decodeReadmeContent(rawContent)
                    ApiResult.Success(decodedText)
                } else {
                    ApiResult.Error("Ошибка при загрузке README: ${response.code()}")
                }
            }.getOrElse { throwable ->
                ApiResult.Error("Сетевая ошибка при загрузке README: ${throwable.message}")
            }
        }
}