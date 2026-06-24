package com.example.androidproj.domain

import com.example.androidproj.data.repository.GithubRepository

class GetReadmeUseCase(
    private val repository: GithubRepository
) {
    suspend operator fun invoke(owner: String, repo: String): String {
        return repository.getReadme(owner, repo)
    }
}