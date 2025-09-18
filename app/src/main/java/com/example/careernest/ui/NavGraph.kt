package com.example.careernest.ui

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.ui.screens.ChatScreenKS
import com.example.careernest.chatmodule.ChatScreen
import com.example.careernest.ui.screens.employee.ProfileScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.careernest.LoginPage.LoginScreen
import com.example.careernest.LoginPage.SignUpScreen
import com.example.careernest.auth.AuthManager
import com.example.careernest.chatmodule.ChatScreen
import com.example.careernest.chatmodule.ChatViewModel
import com.example.careernest.chatmodule.ChatsScreen
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.ui.screens.ForgotPasswordScreen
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
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import androidx.compose.ui.platform.LocalContext
import com.example.careernest.data.repository.UserRepository
import com.example.careernest.ui.screens.JobPreferencesViewModelFactory
import com.example.careernest.ui.screens.ResumeViewModelFactory
import com.example.careernest.ui.screens.UserViewModelFactory
import com.example.careernest.ui.screens.jobs.CompanyDetailScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    jobRepository: JobRepository,
    companyRepository: CompanyRepository,
    applicationRepository : ApplicationRepository,
    userRepository: UserRepository
){
    val authManager = remember { AuthManager() }
    val currentUserId = authManager.getCurrentUserId() ?: authManager.getMockUserId()
//    val userViewModel: UserViewModel = viewModel()
//    val jobPreferencesViewModel: JobPreferencesViewModel = viewModel()
//    val resumeViewModel: ResumeViewModel = viewModel()
//    val educationViewModel: EducationViewModel = viewModel()
//fun NavGraph(navController: NavHostController) {


    val context = LocalContext.current.applicationContext
    val userViewModel: UserViewModel = viewModel(factory = UserViewModelFactory(context))
    val jobPreferencesViewModel: JobPreferencesViewModel = viewModel(factory = JobPreferencesViewModelFactory(context))
    val resumeViewModel: ResumeViewModel = viewModel(factory = ResumeViewModelFactory(context))
    val educationViewModel: EducationViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return EducationViewModel(currentUserId) as T
            }
        }
    )

    val isUserLoggedIn = Firebase.auth.currentUser != null

    // Dynamically set the start destination based on the login status.
    val startDestination = if (isUserLoggedIn) {
        // If logged in, start at the main job screen.
        "job"
    } else {
        // If not logged in, start at the login screen.
        "login"
    }

    NavHost(navController = navController, startDestination = startDestination) {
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
                            userRepository = userRepository,
                            savedStateHandle = savedStateHandle
                        ) as T
                    }
                }
            )
            JobScreen(navController = navController, viewModel = viewModel)

        }
//        composable("chat") {
//            ChatScreen(navController = navController)
//        }
        composable("chat") {
            ChatsScreen(
                onChatClicked = { chatId ->
                    // Navigate to a specific chat when an item is clicked
                    navController.navigate("chat/$chatId")
                }
            )
        }

// Add a route for a specific chat, passing the chatId as an argument
        composable("chat/{chatId}") {
            // We need a custom factory to pass the chatId to the ViewModel
            val chatViewModel: ChatViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                        val savedStateHandle = extras.createSavedStateHandle()
                        return ChatViewModel(savedStateHandle) as T
                    }
                }
            )
            ChatScreen(chatViewModel = chatViewModel)
        }
        composable("login") {
            // The lambda for onLoginSuccess now receives the userType as a parameter
            LoginScreen(onLoginSuccess = { userType ->

                // --- THIS IS THE NEW LOGIC ---
                // Use a 'when' statement to decide where to navigate
                when (userType) {
                    "Employee" -> {
                        navController.navigate("job") {
                            // This logic is the same: clear the back stack
                            popUpTo("login") {
                                inclusive = true
                            }
                        }
                    }
                    "Employer" -> {
                        // Navigate to your new destination for employers
                        navController.navigate("employer_dashboard") { // <-- CHANGE THIS to your actual route
                            // Use the same logic to clear the back stack
                            popUpTo("login") {
                                inclusive = true
                            }
                        }
                    }
                    // You can add an 'else' block for safety, though it's unlikely to be hit
                    else -> {
                        // Handle unexpected user type, maybe navigate to a default screen or log an error
                        Log.e("NavGraph", "Unknown user type on login: $userType")
                    }
                }
                // --- END OF NEW LOGIC ---

            },
                onCreateAccountClicked = {
                    navController.navigate("signup")
                },
                onForgotPasswordClicked = {
                    navController.navigate("forgot_password")
                }
            )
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
            // Both userViewModel and profileViewModel will be created here.
            // If you haven't defined userViewModel at the NavGraph level, you can
            // create it here or pass it down from MainActivity.
            // For simplicity, let's assume it's available.

            // The call to your screen now includes the onSignedOut lambda.
            ProfileScreen(
                navController = navController,
                userViewModel = userViewModel, // Pass the existing userViewModel

                // --- THIS IS THE CRITICAL ADDITION ---
                // Provide the navigation logic for the onSignedOut event.
                onSignedOut = {
                    // This code will execute when the ProfileViewModel signals a sign-out.
                    navController.navigate("login") {
                        // This is a powerful command that clears the entire back stack.
                        // It ensures that after signing out, the user cannot press the
                        // back button to get back into the protected parts of the app.
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                        // Also ensures that we don't create multiple copies of the login screen
                        launchSingleTop = true
                    }
                }
                // --- END OF ADDITION ---
            )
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
                            userRepository = userRepository,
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
                        val userId = currentUserId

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
                fileType = fileType,
                resumeViewModel = resumeViewModel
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
                            userRepository = userRepository,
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
            "company_detail/{companyId}",
            arguments = listOf(navArgument("companyId") { type = NavType.StringType })
        ) { backStackEntry ->
            val companyId = backStackEntry.arguments?.getString("companyId") ?: ""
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
                            userRepository = userRepository,
                            savedStateHandle = savedStateHandle
                        ) as T
                    }
                }
            )
            CompanyDetailScreen(navController, viewModel, companyId)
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
                            userRepository = userRepository,
                            savedStateHandle = savedStateHandle
                        ) as T
                    }
                }
            )

            ApplicationFormScreen(
                navController = navController,
                viewModel = viewModel,
                currentUserId = currentUserId
            )
        }

    }
}