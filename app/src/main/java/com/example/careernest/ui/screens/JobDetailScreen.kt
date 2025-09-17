// File: com/example/careernest/ui/screens/JobDetailScreen.kt
package com.example.careernest.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.careernest.ui.viewmodels.JobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailScreen(
    navController: NavHostController,
    jobId: String,
    viewModel: JobViewModel // ViewModel is already correctly provided by NavGraph factory
) {
    val uiState by viewModel.uiState.collectAsState()

    // Trigger loading the specific job when the screen is composed or jobId changes
    LaunchedEffect(jobId) {
        viewModel.loadJobDetail(jobId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Job Details") },
                navigationIcon = { IconButton(onClick = { navController.navigateUp() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                }
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 4.dp
            ) {
                Button(
                    onClick = { navController.navigate("applicationForm/${jobId}") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 116.dp, start = 16.dp, end = 16.dp) ) {
                    Text("Apply Now")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopStart
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator() // Show loading spinner
            } else if (uiState.selectedJob != null) {
                val job = uiState.selectedJob!!
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())
                ) {
                    Text(job.companyName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(job.title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("📍 ${job.location}")
                    Text("💰 RM${job.minSalary} - RM${job.maxSalary}")
                    Text("🕒 ${job.type}")
                    Spacer(Modifier.height(12.dp))

                    Text("Job Description", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    job.description.forEach { desc -> Text("• $desc") }
                    if (job.description.isEmpty()) {
                        Text("No description", fontStyle = FontStyle.Italic)
                        Spacer(Modifier.height(12.dp))
                    }

                    Spacer(Modifier.height(12.dp))

                    Text("Benefits", fontWeight = FontWeight.Bold)
                    job.benefits.forEach { b -> Text("• $b") }
                    if (job.benefits.isEmpty()) {
                        Text("No benefits", fontStyle = FontStyle.Italic)
                        Spacer(Modifier.height(12.dp))
                    }

                    Spacer(Modifier.height(20.dp))
                    // Add more job details here
                }
            } else if (uiState.errorMessage != null) {
                Text(text = uiState.errorMessage!!) // Show error message if available
            } else {
                Text(text = "Job details not found.") // Generic "not found" if no specific error
            }
        }
    }
}