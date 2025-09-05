package com.example.careernest.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.careernest.data.repository.FakeJobRepository


@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "job") {
        composable("job") {
            val viewModel = remember {
                JobViewModel(FakeJobRepository())
            }
            JobScreen(navController = navController, viewModel = viewModel)
        }
        composable("chat") {
            ChatScreen(navController = navController)
        }
        composable("profile") {
            ProfileScreen(navController = navController)
        }
        // later: add jobDetail...
    }
}