package com.example.careernest.ui

import JobViewModelFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.careernest.auth.AuthManager
import com.example.careernest.chatmodule.ChatScreen
import com.example.careernest.chatmodule.ChatsScreen
import com.example.careernest.data.repository.FirebaseApplicationRepository
import com.example.careernest.data.repository.FirebaseCompanyRepository
import com.example.careernest.data.repository.FirebaseJobRepository
import com.example.careernest.data.repository.FirebaseUserRepository
import com.example.careernest.ui.screens.employer.*
import com.example.careernest.ui.viewmodels.employer.CompanyViewModel
import com.example.careernest.ui.viewmodels.employer.CompanyViewModelFactory
import com.example.careernest.ui.viewmodels.employer.JobMatchedApplicantsViewModel
import com.example.careernest.ui.viewmodels.employer.JobMatchedApplicantsViewModelFactory
import com.example.careernest.ui.viewmodels.employer.JobSelectionViewModel
import com.example.careernest.ui.viewmodels.employer.JobSelectionViewModelFactory
import com.example.careernest.ui.viewmodels.jobs.JobViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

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
            val jobViewModel: JobViewModel = viewModel(
                factory  = JobViewModelFactory(
                        jobRepository = FirebaseJobRepository(FirebaseFirestore.getInstance()),
                        companyRepository = FirebaseCompanyRepository(FirebaseFirestore.getInstance()),
                        applicationRepository = FirebaseApplicationRepository(FirebaseFirestore.getInstance()),
                        userRepository = FirebaseUserRepository(FirebaseFirestore.getInstance())
                    )
                )
            val companyViewModel: CompanyViewModel = viewModel(
                factory = CompanyViewModelFactory(FirebaseCompanyRepository(FirebaseFirestore.getInstance()))
            )
            val matchedApplicantsViewModel: JobMatchedApplicantsViewModel = viewModel(
                factory = JobMatchedApplicantsViewModelFactory(
                    applicationRepository = FirebaseApplicationRepository(FirebaseFirestore.getInstance()),
                    jobRepository = FirebaseJobRepository(FirebaseFirestore.getInstance()),
                    userRepository = FirebaseUserRepository(FirebaseFirestore.getInstance())
                )
            )
            CompanyDashboardScreen(
                onJobClick = { job -> navController.navigate("applicants/${job.id}") },
                onAddJob = { navController.navigate("addJob") },
                onViewApplicants = { jobId -> navController.navigate("applicants/$jobId") },
                onJobSelected = { jobId -> navController.navigate("jobMatchedApplicants/$jobId") },
                jobViewModel = jobViewModel,
                companyViewModel = companyViewModel,
                matchedApplicantsViewModel = matchedApplicantsViewModel,
                currentUserId = currentUserId
            )
        }

        // ✅ Profile Tab now loads company profile
        composable("company_profile") {
            val companyViewModel: CompanyViewModel = viewModel(
                factory = CompanyViewModelFactory(FirebaseCompanyRepository(FirebaseFirestore.getInstance()))
            )
            CompanyProfileScreen(
                companyId = currentUserId, // TODO: pass logged-in companyId dynamically
                onEditProfile = { navController.navigate("edit_profile/{$currentUserId}") },
                onSignedOut = {
                    FirebaseAuth.getInstance().signOut()
                    onSignOut()
                },
                companyViewModel = companyViewModel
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
            val viewModel: JobSelectionViewModel = viewModel(
                factory = JobSelectionViewModelFactory(
                    // Pass in your REAL repositories here, not the fakes.
                    jobRepository = FirebaseJobRepository(FirebaseFirestore.getInstance()),
                    applicationRepository = FirebaseApplicationRepository(FirebaseFirestore.getInstance())
                )
            )
            JobSelectionScreen(
                employerId = "1", // TODO: pass logged-in employerId dynamically
                onBackClick = { navController.popBackStack() },
                onJobSelected = { jobId ->
                    navController.navigate("jobMatchedApplicants/$jobId")
                },
                viewModel = viewModel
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