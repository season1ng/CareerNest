package com.example.careernest.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.careernest.data.model.Candidate
import com.example.careernest.ui.screens.ChatScreen
import com.example.careernest.ui.screens.employer.*

@Composable
fun EmployerNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "candidates",
        modifier = modifier
    ) {
        // ✅ Applicants Tab
        composable("candidates") {
            ApplicantsScreen(jobId = "demoJobId")
        }

        // ✅ Chat Tab
        composable("chat") {
            ChatScreen(navController = navController)
        }

        // ✅ Job Management Tab - FIXED NAVIGATION ROUTES
        composable("myJobs") {
            CompanyDashboardScreen(
                onJobClick = { job ->
                    navController.navigate("applicants/${job.id}")
                },
                onViewProfile = {
                    // FIXED: Use the correct route name that matches the composable
                    navController.navigate("company_profile/1")
                },
                onAddJob = {
                    navController.navigate("addJob")
                },
                onViewApplicants = { jobId ->
                    navController.navigate("applicants/$jobId")
                },
                onViewMatchedEmployees = {
                    navController.navigate("matchedEmployees")
                },
                onViewReviews = {
                    navController.navigate("reviews/1")
                }
            )
        }

        // ✅ Add Job
        composable("addJob") {
            AddJobScreen(
                onJobPosted = { navController.navigate("myJobs") },
                onBack = { navController.popBackStack() }

            )
        }

        // ✅ Applicants for a Job
        composable("applicants/{jobId}") { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            ApplicantsScreen(jobId = jobId)
        }

        // ✅ Company Profile - ROUTE NAME MATCHES NOW
        composable(
            route = "company_profile/{companyId}",
            arguments = listOf(navArgument("companyId") { type = NavType.StringType })
        ) { backStackEntry ->
            val companyId = backStackEntry.arguments?.getString("companyId")

            if (companyId != null) {
                CompanyProfileScreen(
                    companyId = companyId,
                    onEditProfile = {
                        navController.navigate("edit_profile/$companyId")
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // ✅ Edit Company Profile - ROUTE NAME MATCHES NOW
        composable(
            route = "edit_profile/{companyId}",
            arguments = listOf(navArgument("companyId") { type = NavType.StringType })
        ) { backStackEntry ->
            val companyId = backStackEntry.arguments?.getString("companyId")

            if (companyId != null) {
                EditProfileScreen(
                    companyId = companyId,
                    onSave = {
                        navController.popBackStack()
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // ✅ Company Reviews
        composable("reviews/{companyId}") { backStackEntry ->
            val companyId = backStackEntry.arguments?.getString("companyId") ?: ""
            ReviewsScreen(
                companyId = companyId,
                onBack = { navController.popBackStack() }
            )
        }

        // ✅ Matched Employees
        composable("matchedEmployees") {
            MatchedEmployeeScreen(
                matchedCandidates = emptyList(),
                onCandidateClick = { candidate ->
                    navController.navigate("viewApplication/${candidate.id}")
                }
            )
        }

        // ✅ View Application
        composable("viewApplication/{candidateId}") { backStackEntry ->
            val candidateId = backStackEntry.arguments?.getString("candidateId") ?: ""

            val candidate = Candidate(
                id = candidateId,
                name = "John Doe",
                position = "Software Engineer",
                experience = "3 years",
                skills = "Kotlin, Jetpack Compose",
                location = "KL",
                matchPercentage = 85
            )

            ViewApplicationScreen(
                candidate = candidate,
                onAccept = { navController.popBackStack() },
                onReject = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}