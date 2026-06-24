package com.example.androidproj.domain

import com.example.androidproj.data.models.Repository
import com.example.androidproj.data.repository.FilterRepository
import com.example.androidproj.data.repository.GithubRepository
import com.example.androidproj.data.remote.result.ApiResult
import kotlinx.coroutines.flow.first

/**
 * Сценарий поиска репозиториев.
 * Читает сохранённые фильтры и собирает из базового запроса финальный запрос к GitHub
 * (добавляет квалификаторы language: и stars:>=). Это бизнес-логика доменного слоя.
 */
class SearchRepositoriesUseCase(
    private val repository: GithubRepository,
    private val filterRepository: FilterRepository
) {
    suspend operator fun invoke(
        query: String,
        perPage: Int = 30,
        page: Int = 1
    ): ApiResult<List<Repository>> {
        val settings = filterRepository.filterSettingsFlow.first()

        val finalQuery = buildString {
            append(query)
            if (settings.language.isNotBlank()) {
                append(" language:${settings.language}")
            }
            if (settings.minStars > 0) {
                append(" stars:>=${settings.minStars}")
            }
        }

        return repository.searchRepositories(
            query = finalQuery,
            sort = settings.sortBy,
            order = "desc",
            perPage = perPage,
            page = page
        )
    }
}
