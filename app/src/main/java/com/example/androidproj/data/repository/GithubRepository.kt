package com.example.androidproj.data.repository

import com.example.androidproj.data.models.Repository
import com.example.androidproj.data.remote.result.ApiResult

interface GithubRepository {
    suspend fun searchRepositories(
        query: String,
        sort: String,
        order: String,
        perPage: Int,
        page: Int
    ): ApiResult<List<Repository>>

    suspend fun getRepository(owner: String, repo: String): ApiResult<Repository>

    suspend fun getReadme(owner: String, repo: String): ApiResult<String>
}