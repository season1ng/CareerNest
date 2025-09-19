package com.example.careernest.ui.screens.employer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.data.model.Job
import com.example.careernest.data.repository.FakeApplicationRepository
import com.example.careernest.data.repository.FakeJobRepository
import com.example.careernest.ui.viewmodels.employer.JobSelectionViewModel
import com.example.careernest.ui.viewmodels.employer.JobSelectionViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobSelectionScreen(
    employerId: String,
    onBackClick: () -> Unit,
    onJobSelected: (String) -> Unit,
    viewModel: JobSelectionViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val jobsWithCounts by viewModel.jobsWithCounts.collectAsState()

    LaunchedEffect(Unit) { // Use Unit as the key to run this block ONLY ONCE.
        // The check is now in the UI layer.
        // "If the list of jobs is currently empty, then it's the first time load, so call the ViewModel."
        if (uiState.jobsWithCounts.isEmpty()) {
            viewModel.loadJobsForEmployer(employerId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Select Job for Matching",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2E3B82),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF2E3B82))
                }
            }

            uiState.errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = uiState.errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.clearError() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E3B82))
                    ) {
                        Text("Retry", color = Color.White)
                    }
                }
            }

            jobsWithCounts.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Work,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No jobs found",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Gray
                        )
                        Text(
                            text = "Create some jobs first to see applicant matches",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Choose a job to view matched applicants",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF2E3B82),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    items(jobsWithCounts) { jobWithCount ->
                        JobSelectionCard(
                            job = jobWithCount.job,
                            applicantCount = jobWithCount.applicantCount,
                            onClick = { onJobSelected(jobWithCount.job.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun JobSelectionCard(
    job: Job,
    applicantCount: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = job.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E3B82)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${job.location} • ${job.type}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                    if (job.department.isNotEmpty()) {
                        Text(
                            text = job.department,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Surface(
                        color = if (applicantCount > 0) Color(0xFF4CAF50) else Color(0xFF9E9E9E),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.People,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$applicantCount",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (job.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = job.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (applicantCount > 0) "View $applicantCount applicants" else "No applicants yet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (applicantCount > 0) Color(0xFF2E3B82) else Color.Gray,
                    fontWeight = FontWeight.Medium
                )

                if (applicantCount > 0) {
                    Surface(
                        color = Color(0xFF2E3B82),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "View Matches",
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}