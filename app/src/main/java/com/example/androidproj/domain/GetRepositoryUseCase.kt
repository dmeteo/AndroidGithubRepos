package com.example.androidproj.domain

import com.example.androidproj.data.models.Repository
import com.example.androidproj.data.repository.GithubRepository

class GetRepositoryUseCase(
    private val repository: GithubRepository
) {
    suspend operator fun invoke(owner: String, repo: String): Repository {
        return repository.getRepository(owner, repo)
    }
}