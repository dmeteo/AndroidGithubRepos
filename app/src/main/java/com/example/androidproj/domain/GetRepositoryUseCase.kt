package com.example.androidproj.domain

import com.example.androidproj.data.models.Repository
import com.example.androidproj.data.repository.GithubRepository
import com.example.androidproj.data.remote.result.ApiResult

class GetRepositoryUseCase(
    private val repository: GithubRepository
) {
    suspend operator fun invoke(owner: String, repo: String): ApiResult<Repository> {
        return repository.getRepository(owner, repo)
    }
}