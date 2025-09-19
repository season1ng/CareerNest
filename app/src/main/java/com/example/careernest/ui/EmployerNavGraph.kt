package com.example.careernest.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.careernest.auth.AuthManager
import com.example.careernest.chatmodule.ChatScreen
import com.example.careernest.chatmodule.ChatsScreen
import com.example.careernest.ui.screens.employer.*

@Composable
fun EmployerNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onSignOut: () -> Unit = {}
) {
    val authManager = remember { AuthManager() }
    val currentUserId = authManager.getCurrentUserId() ?: authManager.getMockUserId()
    NavHost(
        navController = navController,
        startDestination = "myJobs", // ✅ start with Jobs
        modifier = modifier
    ) {
        // ✅ Candidates Tab
        composable("candidates") {
            //ApplicantsScreen(jobId = "demoJobId")
        }

        // ✅ Chat Tab
        composable("chat") {
            ChatsScreen(
                onChatClicked = { chatId ->
                    // Navigate to a specific chat when an item is clicked
                    navController.navigate("chat/$chatId")
                }
            )
        }

        // ✅ Job Management Tab
        composable("myJobs") {
            CompanyDashboardScreen(
                onJobClick = { job -> navController.navigate("applicants/${job.id}") },
                onAddJob = { navController.navigate("addJob") },
                onViewApplicants = { jobId -> navController.navigate("applicants/$jobId") },
                onJobSelected = { jobId -> navController.navigate("jobMatchedApplicants/$jobId") },
                currentUserId
            )
        }

        // ✅ Profile Tab now loads company profile
        composable("company_profile") {
            CompanyProfileScreen(
                companyId = currentUserId, // TODO: pass logged-in companyId dynamically
                onEditProfile = { navController.navigate("edit_profile/{$currentUserId}") },
                onSignOut = onSignOut
            )
        }

        // ✅ Add Job
        composable("addJob") {
            AddJobScreen(
                onJobPosted = { navController.navigate("myJobs") },
                onBack = { navController.popBackStack() },
                currentUserId = currentUserId
            )
        }

        // ✅ Applicants for a Job - UPDATED TO USE ViewApplicantsScreen
        composable(
            route = "applicants/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            ViewApplicantsScreen(
                jobId = jobId,
                onBackClick = { navController.popBackStack() }
            )
        }

        // ✅ Edit Company Profile
        composable("edit_profile/{companyId}") { backStackEntry ->
            val companyId = backStackEntry.arguments?.getString("companyId") ?: ""
            EditProfileScreen(
                companyId = currentUserId,
                onSave = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        // ✅ Company Reviews
        composable("reviews/{companyId}") { backStackEntry ->
            val companyId = backStackEntry.arguments?.getString("companyId") ?: ""
            ReviewsScreen(companyId = companyId, onBack = { navController.popBackStack() })
        }

        // ✅ NEW: Job Selection for Matching - Select which job to view matched applicants for
        composable("jobSelection") {
            JobSelectionScreen(
                employerId = "1", // TODO: pass logged-in employerId dynamically
                onBackClick = { navController.popBackStack() },
                onJobSelected = { jobId ->
                    navController.navigate("jobMatchedApplicants/$jobId")
                }
            )
        }

        // ✅ NEW: Job Matched Applicants - View matched applicants for a specific job
        composable(
            route = "jobMatchedApplicants/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            JobMatchedApplicantsScreen(
                jobId = jobId,
                onBackClick = { navController.popBackStack() }
            )
        }


    }
}