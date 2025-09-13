package com.example.careernest.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.data.repository.FakeCompanyRepository
import com.example.careernest.data.repository.FakeJobRepository
import com.example.careernest.ui.screens.ChatScreen
import com.example.careernest.ui.screens.ProfileScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "job") {
        composable("job") {
            val viewModel = remember {
                JobViewModel(
                    jobRepository = FakeJobRepository(),
                    companyRepository = FakeCompanyRepository()
                )
            }
            JobScreen(navController = navController, viewModel = viewModel)
        }
        composable("chat") {
            ChatScreen(navController = navController)
        }
        composable("profile") {
            ProfileScreen(navController = navController)
        }
    }
}