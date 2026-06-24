package com.example.androidproj.data.repository

import com.example.androidproj.data.models.Repository

interface GithubRepository {
    suspend fun searchRepositories(
        query: String,
        sort: String,
        order: String,
        perPage: Int,
        page: Int
    ): List<Repository>

    suspend fun getRepository(owner: String, repo: String): Repository

    suspend fun getReadme(owner: String, repo: String): String
}