package com.example.androidproj.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.androidproj.data.models.Repository
import com.example.androidproj.presentation.RepoViewModel
import com.example.androidproj.presentation.cache.FilterBadgeCache
import com.example.androidproj.presentation.components.StateHandler
import com.example.androidproj.presentation.components.RepoListItem
import org.koin.compose.koinInject

/**
 * Главный экран приложения с BottomNavigation и поиском
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: RepoViewModel,
    onRepoClick: (Repository) -> Unit,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val repoList = viewModel.repositories.collectAsState().value
    val isLoading = viewModel.isLoading.collectAsState().value
    val errorMessage = viewModel.errorMessage.collectAsState().value

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = resolveTabTitle(selectedTab)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            AppBottomBar(
                currentTab = selectedTab,
                onTabChange = onTabSelected
            )
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (selectedTab) {
            TAB_REPOS -> {
                Box(modifier = contentModifier) {
                    RepositoryListContent(
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        repositories = repoList,
                        onRetry = { viewModel.refreshRepositories() },
                        onItemClick = onRepoClick,
                        onSearch = { query -> viewModel.loadRepositories(query) }
                    )
                }
            }
            TAB_PROFILE -> {
                Box(modifier = contentModifier) {
                    com.example.androidproj.presentation.screens.FavoritesScreen(
                        onItemClick = onRepoClick
                    )
                }
            }
            TAB_SETTINGS -> {
                Box(modifier = contentModifier) {
                    com.example.androidproj.presentation.screens.FilterScreen(
                        onApplyClick = {
                            viewModel.loadRepositories()
                            onTabSelected(TAB_REPOS)
                        }
                    )
                }
            }
            else -> {
                Box(modifier = contentModifier) {
                    RepositoryListContent(
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        repositories = repoList,
                        onRetry = { viewModel.refreshRepositories() },
                        onItemClick = onRepoClick,
                        onSearch = { query -> viewModel.loadRepositories(query) }
                    )
                }
            }
        }
    }
}

private const val TAB_REPOS = 0
private const val TAB_PROFILE = 1
private const val TAB_SETTINGS = 2

private fun resolveTabTitle(tab: Int): String = when (tab) {
    TAB_REPOS -> "Репозитории GitHub"
    TAB_PROFILE -> "Избранное"
    TAB_SETTINGS -> "Фильтры"
    else -> "Репозитории GitHub"
}

/**
 * Контент со строкой поиска и списком репозиториев
 */
@Composable
private fun RepositoryListContent(
    isLoading: Boolean,
    errorMessage: String?,
    repositories: List<Repository>,
    onRetry: () -> Unit,
    onItemClick: (Repository) -> Unit,
    onSearch: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SearchField(onSearch = onSearch)

        StateHandler(
            isLoading = isLoading,
            errorMessage = errorMessage,
            onRetry = onRetry
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(repositories) { repo ->
                    RepoListItem(
                        repository = repo,
                        onClick = { onItemClick(repo) }
                    )
                }
            }
        }
    }
}

/**
 * Строка поиска репозиториев
 */
@Composable
private fun SearchField(onSearch: (String) -> Unit) {
    var searchText by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = searchText,
        onValueChange = { searchText = it },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("Поиск репозиториев...") },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = "Поиск",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                if (searchText.isNotBlank()) {
                    onSearch(searchText.trim())
                    focusManager.clearFocus()
                }
            }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            cursorColor = MaterialTheme.colorScheme.primary
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    )
}

/**
 * Нижняя навигационная панель приложения
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun AppBottomBar(
    currentTab: Int,
    onTabChange: (Int) -> Unit
) {
    val badgeCache: FilterBadgeCache = koinInject()
    val hasActiveFilters by badgeCache.hasActiveFilters.collectAsState()

    NavigationBar {
        NavigationBarItem(
            selected = currentTab == TAB_REPOS,
            onClick = { onTabChange(TAB_REPOS) },
            icon = { Icon(Icons.Default.List, contentDescription = "Репозитории") },
            label = { Text("Каталог") }
        )
        NavigationBarItem(
            selected = currentTab == TAB_SETTINGS,
            onClick = { onTabChange(TAB_SETTINGS) },
            icon = {
                androidx.compose.material3.BadgedBox(
                    badge = {
                        if (hasActiveFilters) {
                            androidx.compose.material3.Badge()
                        }
                    }
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Фильтры")
                }
            },
            label = { Text("Фильтры") }
        )
        NavigationBarItem(
            selected = currentTab == TAB_PROFILE,
            onClick = { onTabChange(TAB_PROFILE) },
            icon = { Icon(Icons.Default.Star, contentDescription = "Избранное") },
            label = { Text("Избранное") }
        )

    }
}

/**
 * Контент для экрана профиля
 */
@Composable
private fun ProfileContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Text(
            text = "Экран профиля",
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

@Composable
private fun SettingsContent() {
    // Left for safety, but replaced by FilterScreen directly above
}