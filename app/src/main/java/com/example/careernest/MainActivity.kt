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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.careernest.LoginPage.LoginScreen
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
import com.example.careernest.ui.NavGraph
import com.example.careernest.ui.theme.CareerNestTheme
import com.example.careernest.ui.components.BottomNavigationApp
import com.google.firebase.firestore.FirebaseFirestore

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
                Surface(
                    modifier = Modifier
                        .padding(
                            start = WindowInsets.safeDrawing.asPaddingValues()
                                .calculateStartPadding(layoutDirection),
                            end = WindowInsets.safeDrawing.asPaddingValues()
                                .calculateEndPadding(layoutDirection)
                        )
                ) {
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