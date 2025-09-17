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
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.ApplicationRepository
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
import com.example.careernest.ui.viewmodels.employee.ApplicationViewModel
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
    companyRepository: CompanyRepository,
    applicationRepository : ApplicationRepository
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
                            applicationRepository = applicationRepository,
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
            val jobViewModel: JobViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(
                        modelClass: Class<T>,
                        extras: CreationExtras
                    ): T {
                        val savedStateHandle = extras.createSavedStateHandle()
                        return JobViewModel(
                            jobRepository = jobRepository,
                            companyRepository = companyRepository,
                            applicationRepository = applicationRepository,
                            savedStateHandle = savedStateHandle
                        ) as T
                    }
                }
            )
            val applicationViewModel: ApplicationViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(
                        modelClass: Class<T>,
                        extras: CreationExtras
                    ): T {
                        // TODO: Replace with the actual logged-in userId (maybe from FirebaseAuth)
                        val userId = "demo_user_123"

                        return ApplicationViewModel(
                            jobRepository = jobRepository,
                            applicationRepository = applicationRepository,
                            userId = userId
                        ) as T
                    }
                }
            )

            ApplicationScreen(
                navController = navController,
                applicationViewModel = applicationViewModel
            )
        }
        composable("personal_information") {
            PersonalInformationScreen(navController = navController, userViewModel = userViewModel)
        }
        composable("job_preferences") {
            JobPreferencesScreen(navController = navController, jobPreferencesViewModel = jobPreferencesViewModel)
        }
        composable("add_education?educationId={educationId}",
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
                            applicationRepository = applicationRepository,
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
        composable(
            "applicationForm/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) {
            // Note: The jobId from the route is implicitly handled by the ViewModel's state,
            // which was set by the JobDetailScreen. We just need to get the shared ViewModel.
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
                            applicationRepository = applicationRepository,
                            savedStateHandle = savedStateHandle
                        ) as T
                    }
                }
            )

            ApplicationFormScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

    }
}