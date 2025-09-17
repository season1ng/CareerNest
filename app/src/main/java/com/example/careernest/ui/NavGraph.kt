package com.example.careernest.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.ui.screens.ChatScreen
import com.example.careernest.ui.screens.ProfileScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.careernest.LoginPage.LoginScreen
import com.example.careernest.LoginPage.SignUpScreen
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.ui.screens.ApplicationFormScreen
import com.example.careernest.ui.screens.JobDetailScreen
import com.example.careernest.ui.screens.JobScreen
import com.example.careernest.ui.screens.*
import com.example.careernest.ui.viewmodels.EducationViewModel
import com.example.careernest.ui.viewmodels.JobPreferencesViewModel
import com.example.careernest.ui.viewmodels.JobViewModel
import com.example.careernest.ui.viewmodels.ResumeViewModel
import com.example.careernest.ui.viewmodels.UserViewModel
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

    NavHost(navController = navController, startDestination = "login") {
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
        composable("login"){
            LoginScreen(onLoginSuccess = {
                // This is the instruction for what to do on success.
                // We tell the navController to go to the "application" screen.
                navController.navigate("job") {
                    // This is the crucial part for a good user experience.
                    // It removes the login screen from the back stack.
                    popUpTo("login") {
                        inclusive = true
                    }
                }
            },
                onCreateAccountClicked = {
                    navController.navigate("signup")
                },
                onForgotPasswordClicked = {
                    navController.navigate("forgot_password")
                })
        }
        composable("signup") {
            SignUpScreen(
                onSignUpSuccess = {
                    // This simply navigates BACK to the previous screen (Login)
                    navController.popBackStack()
                },
                onBackToLoginClicked = {
                    // This behavior remains the same
                    navController.popBackStack()
                }
            )
        }
        composable("forgot_password") {
            ForgotPasswordScreen(
                onBackClicked = {
                    navController.popBackStack()
                }
            )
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

    }
}