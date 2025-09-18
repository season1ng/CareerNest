package com.example.careernest.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.ui.screens.ChatScreen
import com.example.careernest.ui.screens.employee.ProfileScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.careernest.data.model.Candidate
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.ui.screens.jobs.ApplicationFormScreen
import com.example.careernest.ui.screens.jobs.JobDetailScreen
import com.example.careernest.ui.screens.jobs.JobScreen
import com.example.careernest.ui.screens.employee.AddEducationScreen
import com.example.careernest.ui.screens.employee.ApplicationScreen
import com.example.careernest.ui.screens.employee.EditResumeScreen
import com.example.careernest.ui.screens.employee.EducationBackgroundScreen
import com.example.careernest.ui.screens.employee.JobPreferencesScreen
import com.example.careernest.ui.screens.employee.PersonalInformationScreen
import com.example.careernest.ui.screens.employee.ResumeScreen
import com.example.careernest.ui.screens.employee.ResumeViewerScreen
import com.example.careernest.ui.screens.employer.AddJobScreen
import com.example.careernest.ui.screens.employer.ApplicantsScreen
import com.example.careernest.ui.screens.employer.CompanyDashboardScreen
import com.example.careernest.ui.screens.employer.CompanyProfileScreen
import com.example.careernest.ui.screens.employer.EditProfileScreen
import com.example.careernest.ui.screens.employer.MatchedEmployeeScreen
import com.example.careernest.ui.screens.employer.ReviewsScreen
import com.example.careernest.ui.screens.employer.ViewApplicationScreen
import com.example.careernest.ui.viewmodels.employee.EducationViewModel
import com.example.careernest.ui.viewmodels.employee.JobPreferencesViewModel
import com.example.careernest.ui.viewmodels.jobs.JobViewModel
import com.example.careernest.ui.viewmodels.employee.ResumeViewModel
import com.example.careernest.ui.viewmodels.employee.UserViewModel
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun NavGraph(
    navController: NavHostController,
    jobRepository: JobRepository,
    companyRepository: CompanyRepository
){
    val userViewModel: UserViewModel = viewModel()
    val jobPreferencesViewModel: JobPreferencesViewModel = viewModel()
    val resumeViewModel: ResumeViewModel = viewModel()
    val educationViewModel: EducationViewModel = viewModel()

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
                            jobRepository = jobRepository,
                            companyRepository = companyRepository,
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
            ProfileScreen(navController = navController, userViewModel = userViewModel)
        }
        composable("application") {
            ApplicationScreen(navController = navController)
        }
        composable("personal_information") {
            PersonalInformationScreen(navController = navController, userViewModel = userViewModel)
        }
        composable("job_preferences") {
            JobPreferencesScreen(
                navController = navController,
                jobPreferencesViewModel = jobPreferencesViewModel
            )
        }
        composable(
            "add_education?educationId={educationId}",
            arguments = listOf(navArgument("educationId") {
                type = NavType.StringType
                nullable = true
            })
        ) { backStackEntry ->
            AddEducationScreen(
                navController = navController,
                educationViewModel = educationViewModel,
                educationId = backStackEntry.arguments?.getString("educationId")
            )
        }
        composable("education_background") {
            EducationBackgroundScreen(
                navController = navController,
                educationViewModel = educationViewModel
            )
        }
        composable("resume") {
            ResumeScreen(navController = navController, resumeViewModel = resumeViewModel)
        }
        composable("edit_resume") {
            EditResumeScreen(navController = navController, resumeViewModel = resumeViewModel)
        }
        composable("resume_viewer/{filePath}/{fileName}/{fileType}") { backStackEntry ->
            val filePath = backStackEntry.arguments?.getString("filePath")?.let {
                URLDecoder.decode(it, StandardCharsets.UTF_8.toString())
            } ?: ""
            val fileName = backStackEntry.arguments?.getString("fileName")?.let {
                URLDecoder.decode(it, StandardCharsets.UTF_8.toString())
            } ?: ""
            val fileType = backStackEntry.arguments?.getString("fileType") ?: ""

            ResumeViewerScreen(
                navController = navController,
                filePath = filePath,
                fileName = fileName,
                fileType = fileType
            )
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
                            jobRepository = jobRepository,
                            companyRepository = companyRepository,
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
                            jobRepository = jobRepository,
                            companyRepository = companyRepository,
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
        // In your NavHost...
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