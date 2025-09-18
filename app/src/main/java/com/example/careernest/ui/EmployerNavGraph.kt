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
        startDestination = "candidates", // ✅ clean start
        modifier = modifier
    ) {
        // ✅ Applicants Tab (simple route for bottom nav)
        composable("candidates") {
            ApplicantsScreen(jobId = "demoJobId") // You can wire a real jobId later
        }

        // ✅ Chat Tab
        composable("chat") {
            ChatScreen(navController = navController)
        }

        // ✅ Job Management Tab - NOW USING COMPANY DASHBOARD
        composable("myJobs") {
            CompanyDashboardScreen(
                onJobClick = { job ->
                    navController.navigate("applicants/${job.id}")
                },
                onViewProfile = {
                    // Use actual company ID that exists in repository ("1" for Microsoft)
                    navController.navigate("companyProfile/1")
                },
                onEditProfile = {
                    // Use actual company ID that exists in repository ("1" for Microsoft)
                    navController.navigate("editProfile/1")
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
                    navController.navigate("reviews/1") // Microsoft's reviews
                }
            )
        }

        // ✅ Add Job
        composable("addJob") {
            AddJobScreen(
                onJobPosted = { navController.navigate("myJobs") }
            )
        }

        // ✅ Applicants for a Job (parameterized)
        composable("applicants/{jobId}") { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            ApplicantsScreen(jobId = jobId)
        }

        // ✅ Company Profile
        composable(
            // The route to your company profile screen
            route = "company_profile/{companyId}",
            arguments = listOf(navArgument("companyId") { type = NavType.StringType })
        ) { backStackEntry ->

            val companyId = backStackEntry.arguments?.getString("companyId")

            if (companyId != null) {
                CompanyProfileScreen(
                    companyId = companyId,

                    // --- THIS IS THE FIX ---
                    // You are now telling the screen what to do when "Edit Profile" is clicked.
                    onEditProfile = {
                        // Navigate to the edit screen, passing the same companyId
                        navController.navigate("edit_profile/$companyId")
                    },

                    // Also connect the back button
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }


        // ✅ Edit Company Profile
        composable(
            route = "edit_profile/{companyId}", // The route includes a placeholder for the ID
            arguments = listOf(navArgument("companyId") { type = NavType.StringType })
        ) { backStackEntry ->
            // Extract the companyId from the navigation arguments
            val companyId = backStackEntry.arguments?.getString("companyId")

            // Ensure the ID is not null before showing the screen
            if (companyId != null) {
                EditProfileScreen(
                    companyId = companyId,
                    onSave = {
                        // When saving is done, navigate back to the previous screen
                        navController.popBackStack()
                    },
                    onBack = {
                        // When the back arrow is clicked, also navigate back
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