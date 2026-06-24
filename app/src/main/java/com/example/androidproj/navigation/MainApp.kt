package com.example.androidproj.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.androidproj.presentation.RepoViewModel
import com.example.androidproj.presentation.screens.MainScreen
import com.example.androidproj.presentation.screens.RepoDetailsScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    viewModel: RepoViewModel
) {
    var activeTab by remember { mutableStateOf(0) }

    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        composable(route = Screen.Main.route) {
            MainScreen(
                viewModel = viewModel,
                onRepoClick = { chosenRepo ->
                    viewModel.selectRepository(chosenRepo)
                    navController.navigate(Screen.RepoDetails.route)
                },
                selectedTab = activeTab,
                onTabSelected = { tab -> activeTab = tab }
            )
        }

        composable(route = Screen.RepoDetails.route) {
            val currentRepo = viewModel.selectedRepository.collectAsState().value

            LaunchedEffect(currentRepo) {
                if (currentRepo == null) {
                    navController.popBackStack()
                }
            }

            if (currentRepo != null) {
                RepoDetailsScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}