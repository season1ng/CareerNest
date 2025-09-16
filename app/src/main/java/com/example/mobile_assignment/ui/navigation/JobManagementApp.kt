package com.example.mobile_assignment.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.example.mobile_assignment.ui.components.CustomBottomNavigation
import com.example.mobile_assignment.ui.screens.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun JobManagementApp() {
    val navController = rememberNavController()
    var showBottomBar by remember { mutableStateOf(true) }

    Scaffold(
        bottomBar = {
            val backstackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backstackEntry?.destination?.route
            if (showBottomBar) {
                CustomBottomNavigation(currentRoute = currentRoute, onNavigate = { route ->
                    if (route != currentRoute) {
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                })
            }
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            NavigationGraph(navController = navController, onBottomBarVisibilityChange = { showBottomBar = it })
        }
    }
}

@Composable
fun NavigationGraph(navController: NavHostController, onBottomBarVisibilityChange: (Boolean) -> Unit) {
    NavHost(navController = navController, startDestination = "applicants") {
        composable("applicants") { ApplicantsScreen(navController = navController) }
        composable("chat") { ChatScreen(navController = navController) }
        composable("jobs") { CompanyJobScreen(navController = navController) }

        // Middle tab now points to Company Profile instead of Job Management
        composable("company_profile") { CompanyProfileScreen(navController = navController) }

        // Extra features if still needed
        composable("add_job") {
            AddJobScreen(
                navController = navController,
                onBottomBarVisibilityChange = onBottomBarVisibilityChange
            )
        }
        composable("edit_profile") {
            EditProfileScreen(navController, onBottomBarVisibilityChange)
        }
    }
}

