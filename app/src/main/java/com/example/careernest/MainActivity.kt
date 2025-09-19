package com.example.careernest

import android.media.ApplicationMediaCapabilities
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.careernest.LoginPage.LoginScreen
import com.example.careernest.LoginPage.SignUpScreen
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.FakeApplicationRepository
import com.example.careernest.data.repository.FakeCompanyRepository
import com.example.careernest.data.repository.FakeJobRepository
import com.example.careernest.data.repository.FakeUserRepository
import com.example.careernest.data.repository.FirebaseApplicationRepository
import com.example.careernest.data.repository.FirebaseCompanyRepository
import com.example.careernest.data.repository.FirebaseJobRepository
import com.example.careernest.data.repository.FirebaseUserRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.UserRepository
import com.example.careernest.ui.EmployeeNavGraph
import com.example.careernest.ui.theme.CareerNestTheme
import com.example.careernest.ui.components.BottomNavigationApp
import com.example.careernest.ui.components.EmployerBottomNavigationApp
import com.example.careernest.ui.screens.ForgotPasswordScreen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {

    private lateinit var jobRepository: JobRepository
    private lateinit var companyRepository: CompanyRepository
    private lateinit var applicationRepository: ApplicationRepository
    private lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val firestoreInstance = FirebaseFirestore.getInstance() // Get the Firestore instance
        jobRepository = FirebaseJobRepository(firestoreInstance) // Pass it to your FirebaseJobRepository
        companyRepository = FirebaseCompanyRepository(firestoreInstance)
        applicationRepository = FirebaseApplicationRepository(firestoreInstance)
        userRepository = FirebaseUserRepository(firestoreInstance)

        setContent {
            CareerNestTheme {
                val layoutDirection = LocalLayoutDirection.current
                val navController = rememberNavController()

                val auth = FirebaseAuth.getInstance()
                val currentUser = auth.currentUser
                var startDestination by rememberSaveable { mutableStateOf("auth") }

                LaunchedEffect(currentUser) {
                    if (currentUser != null) {
                        val firestore = FirebaseFirestore.getInstance()
                        val uid = currentUser.uid

                        // Check if user exists in employees
                        val userDoc = firestore.collection("users").document(uid).get().await()
                        if (userDoc.exists()) {
                            startDestination = "employee_app"
                        } else {
                            // Otherwise check companies
                            val companyDoc = firestore.collection("companies").document(uid).get().await()
                            if (companyDoc.exists()) {
                                startDestination = "employer_app"
                            } else {
                                startDestination = "auth" // fallback
                            }
                        }
                    } else {
                        startDestination = "auth"
                    }

                }

                Surface(
                    modifier = Modifier.padding(
                        start = WindowInsets.safeDrawing.asPaddingValues()
                            .calculateStartPadding(layoutDirection),
                        end = WindowInsets.safeDrawing.asPaddingValues()
                            .calculateEndPadding(layoutDirection)
                    )
                ) {
                    // Main navigation host that handles login and user type routing
                    NavHost(
                        navController = navController,
                        startDestination = startDestination
                    ) {
                        // Authentication flow
                        composable("auth") {
                            LoginScreen(
                                onLoginSuccess = { userType ->
                                    when (userType) {
                                        "Employee" -> {
                                            navController.navigate("employee_app") {
                                                popUpTo("auth") { inclusive = true }
                                            }
                                        }
                                        "Employer" -> {
                                            navController.navigate("employer_app") {
                                                popUpTo("auth") { inclusive = true }
                                            }
                                        }
                                    }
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
                                    navController.popBackStack()
                                },
                                onBackToLoginClicked = {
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

                        // Employee app with bottom navigation
                        composable("employee_app") {
                            val employeeNavController = rememberNavController()
                            BottomNavigationApp(
                                navController = employeeNavController,
                                jobRepository = jobRepository,
                                companyRepository = companyRepository,
                                applicationRepository = applicationRepository,
                                userRepository = userRepository,
                                onSignOut = {
                                    // Navigate back to auth when user signs out
                                    navController.navigate("auth") {
                                        popUpTo("employee_app") { inclusive = true }
                                    }
                                }
                            )
                        }

                        // Employer app with bottom navigation
                        composable("employer_app") {
                            val employerNavController = rememberNavController()
                            EmployerBottomNavigationApp(
                                navController = employerNavController,
                                onSignOut = {
                                    // Navigate back to auth when user signs out
                                    navController.navigate("auth") {
                                        popUpTo("employer_app") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JobApp(
    // <<--- IMPORTANT CHANGE: JobApp now accepts repositories
    jobRepository: JobRepository,
    companyRepository: CompanyRepository,
    applicationRepository: ApplicationRepository,
    userRepository: UserRepository
) {
    Surface(color = MaterialTheme.colorScheme.background) {
        val navController = rememberNavController()
        BottomNavigationApp(
            navController = navController,
            jobRepository = jobRepository,
            companyRepository = companyRepository,
            applicationRepository = applicationRepository,
            userRepository = userRepository
        )
    }
}

@Preview(showBackground = true)
@Composable
fun JobAppCompactPreview() {
    CareerNestTheme {
        Surface {
            // For preview, you'd typically provide fake implementations
            JobApp(
                jobRepository = FakeJobRepository(),       // Use Fake for preview
                companyRepository = FakeCompanyRepository(), // Use Fake for preview
                applicationRepository = FakeApplicationRepository(),
                userRepository = FakeUserRepository()
            )
        }
    }
}