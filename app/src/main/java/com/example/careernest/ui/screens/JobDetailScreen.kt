package com.example.careernest.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.careernest.ui.JobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailScreen(
    navController: NavController,
    jobId: String,
    viewModel: JobViewModel
) {
    val job = viewModel.getJobById(jobId)

    if (job == null) {
        Text("Job not found", modifier = Modifier.padding(16.dp))
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Job Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 4.dp
            ) {
                Button( // HERE GOT UI PROBLEM
                    onClick = { navController.navigate("applicationForm/${job.id}") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 116.dp, start = 16.dp, end = 16.dp)
                ) {
                    Text("Apply Now")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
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
            if (job.description.isEmpty()) {
                Text("No benefits", fontStyle = FontStyle.Italic)
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}
