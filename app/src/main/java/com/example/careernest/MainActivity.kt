package com.example.careernest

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
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.FakeCompanyRepository
import com.example.careernest.data.repository.FakeJobRepository
import com.example.careernest.data.repository.FirebaseJobRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.ui.NavGraph
import com.example.careernest.ui.theme.CareerNestTheme
import com.example.careernest.ui.components.BottomNavigationApp
import com.example.careernest.ui.components.EmployerBottomNavigationApp
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {

    private lateinit var jobRepository: JobRepository
    private lateinit var companyRepository: CompanyRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val firestoreInstance = FirebaseFirestore.getInstance() // Get the Firestore instance
        jobRepository = FirebaseJobRepository(firestoreInstance) // Pass it to your FirebaseJobRepository
        companyRepository = FakeCompanyRepository() // Keep using FakeCompanyRepository for now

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
                    JobApp(
                        jobRepository = jobRepository,
                        companyRepository = companyRepository
                    )
                }
            }
        }
    }
}

//@Composable
//fun JobApp(
//    // <<--- IMPORTANT CHANGE: JobApp now accepts repositories
//    jobRepository: JobRepository,
//    companyRepository: CompanyRepository
//) {
//    val navController = rememberNavController()
//    Surface(color = MaterialTheme.colorScheme.background) {
//        BottomNavigationApp(
//            navController = navController,
//            jobRepository = jobRepository,
//            companyRepository = companyRepository
//        )
//    }
//}

@Composable
fun JobApp(
    jobRepository: JobRepository,
    companyRepository: CompanyRepository
) {
    val navController = rememberNavController()
    Surface(color = MaterialTheme.colorScheme.background) {
         BottomNavigationApp(
             navController = navController,
             jobRepository = jobRepository,
             companyRepository = companyRepository
         )

        EmployerBottomNavigationApp(navController = rememberNavController())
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
                companyRepository = FakeCompanyRepository() // Use Fake for preview
            )
        }
    }
}