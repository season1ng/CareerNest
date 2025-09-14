package com.example.careernest.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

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

    Column(
        modifier = Modifier
            .fillMaxSize()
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

        Spacer(Modifier.height(12.dp))

        Text("Benefits", fontWeight = FontWeight.Bold)
        job.benefits.forEach { b -> Text("• $b") }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { /* maybe trigger confirmation or API call */ },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Apply Now")
        }
    }
}