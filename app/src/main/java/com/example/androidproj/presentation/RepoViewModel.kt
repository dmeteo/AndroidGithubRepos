    package com.example.androidproj.presentation

    import androidx.lifecycle.ViewModel
    import androidx.lifecycle.viewModelScope
    import com.example.androidproj.data.models.Repository
    import com.example.androidproj.data.repository.FavoritesRepository
    import com.example.androidproj.domain.GetRepositoryUseCase
    import com.example.androidproj.domain.GetReadmeUseCase
    import com.example.androidproj.domain.SearchRepositoriesUseCase
    import kotlinx.coroutines.CancellationException
    import kotlinx.coroutines.flow.MutableStateFlow
    import kotlinx.coroutines.flow.StateFlow
    import kotlinx.coroutines.flow.asStateFlow
    import kotlinx.coroutines.launch

    class RepoViewModel(
        private val searchRepositoriesUseCase: SearchRepositoriesUseCase,
        private val getRepositoryUseCase: GetRepositoryUseCase,
        private val getReadmeUseCase: GetReadmeUseCase,
        private val favoritesRepository: FavoritesRepository
    ) : ViewModel() {

        companion object {
            private const val DEFAULT_SEARCH_QUERY = "kotlin"
        }

        private val _repositories = MutableStateFlow<List<Repository>>(emptyList())
        val repositories: StateFlow<List<Repository>> = _repositories.asStateFlow()

        private val _selectedRepository = MutableStateFlow<Repository?>(null)
        val selectedRepository: StateFlow<Repository?> = _selectedRepository.asStateFlow()

        // Состояние списка: простые флаги вместо обёртки-результата.
        // Ошибки приходят из data-слоя исключениями и ловятся в try/catch ниже.
        private val _isLoading = MutableStateFlow(false)
        val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

        private val _errorMessage = MutableStateFlow<String?>(null)
        val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

        // Состояние экрана деталей.
        private val _detailsLoading = MutableStateFlow(false)
        val detailsLoading: StateFlow<Boolean> = _detailsLoading.asStateFlow()

        private val _detailsError = MutableStateFlow<String?>(null)
        val detailsError: StateFlow<String?> = _detailsError.asStateFlow()

        private val _searchQuery = MutableStateFlow(DEFAULT_SEARCH_QUERY)
        val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

        init {
            loadRepositories()
        }

        fun loadRepositories(query: String = _searchQuery.value) {
            viewModelScope.launch {
                _isLoading.value = true
                _errorMessage.value = null
                _searchQuery.value = query

                try {
                    _repositories.value = searchRepositoriesUseCase(query)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _errorMessage.value = e.message ?: "Неизвестная ошибка"
                } finally {
                    _isLoading.value = false
                }
            }
        }

        fun selectRepository(repository: Repository) {
            viewModelScope.launch {
                _selectedRepository.value = repository
                _detailsLoading.value = true
                _detailsError.value = null

                try {
                    val repoWithDetails = getRepositoryUseCase(repository.owner, repository.name)
                    loadReadmeForRepo(repoWithDetails)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _detailsError.value = e.message ?: "Неизвестная ошибка"
                } finally {
                    _detailsLoading.value = false
                }
            }
        }

        private suspend fun loadReadmeForRepo(repo: Repository) {
            val readme = try {
                getReadmeUseCase(repo.owner, repo.name)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                "Не удалось загрузить README: ${e.message}"
            }
            _selectedRepository.value = repo.copy(readme = readme)
        }

        fun clearSelection() {
            _selectedRepository.value = null
            _detailsError.value = null
            _detailsLoading.value = false
        }

        fun refreshRepositories() {
            loadRepositories(_searchQuery.value)
        }

        fun refreshDetails() {
            val currentRepo = _selectedRepository.value
            if (currentRepo != null) {
                selectRepository(currentRepo)
            }
        }

        fun addFavorite(repository: Repository) {
            viewModelScope.launch {
                favoritesRepository.addFavorite(repository)
            }
        }

        fun removeFavorite(repository: Repository) {
            viewModelScope.launch {
                favoritesRepository.removeFavorite(repository.id)
            }
        }

        fun isFavorite(id: Long) = favoritesRepository.isFavorite(id)
    }