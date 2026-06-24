package com.example.androidproj.domain

import com.example.androidproj.data.repository.GithubRepository
import com.example.androidproj.data.remote.result.ApiResult

class GetReadmeUseCase(
    private val repository: GithubRepository
) {
    suspend operator fun invoke(owner: String, repo: String): ApiResult<String> {
        return repository.getReadme(owner, repo)
    }
}