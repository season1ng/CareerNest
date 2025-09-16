package com.example.careernest.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.data.repository.FakeCompanyRepository
import com.example.careernest.data.repository.FakeJobRepository
import com.example.careernest.ui.screens.ChatScreen
import com.example.careernest.ui.screens.ProfileScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.careernest.ui.screens.ApplicationFormScreen
import com.example.careernest.ui.screens.JobDetailScreen
import com.example.careernest.ui.screens.JobScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "job") {
        composable("job") {
            val viewModel: JobViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(
                        modelClass: Class<T>,
                        extras: CreationExtras
                    ): T {
                        val savedStateHandle = extras.createSavedStateHandle()
                        return JobViewModel(
                            jobRepository = FakeJobRepository(),
                            companyRepository = FakeCompanyRepository(),
                            savedStateHandle = savedStateHandle
                        ) as T
                    }
                }
            )
            JobScreen(navController = navController, viewModel = viewModel)
        }
        composable("chat") {
            ChatScreen(navController = navController)
        }
        composable("profile") {
            ProfileScreen(navController = navController)
        }
        composable("jobDetail/{jobId}") { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: return@composable

            val viewModel: JobViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(
                        modelClass: Class<T>,
                        extras: CreationExtras
                    ): T {
                        val savedStateHandle = extras.createSavedStateHandle()
                        return JobViewModel(
                            jobRepository = FakeJobRepository(),
                            companyRepository = FakeCompanyRepository(),
                            savedStateHandle = savedStateHandle
                        ) as T
                    }
                }
            )

            JobDetailScreen(
                navController = navController,
                jobId = jobId,
                viewModel = viewModel
            )
        }
        composable("applicationForm/{jobId}") { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: return@composable

            val viewModel: JobViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(
                        modelClass: Class<T>,
                        extras: CreationExtras
                    ): T {
                        val savedStateHandle = extras.createSavedStateHandle()
                        return JobViewModel(
                            jobRepository = FakeJobRepository(),
                            companyRepository = FakeCompanyRepository(),
                            savedStateHandle = savedStateHandle
                        ) as T
                    }
                }
            )

            ApplicationFormScreen(
                navController = navController,
                jobId = jobId,
                viewModel = viewModel
            )
        }

    }
}