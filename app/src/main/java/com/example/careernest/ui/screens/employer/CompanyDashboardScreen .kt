package com.example.careernest.ui.screens.employer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.data.model.Job
import com.example.careernest.data.model.Candidate
import com.example.careernest.data.repository.FakeCompanyRepository
import com.example.careernest.data.repository.FakeJobRepository
import com.example.careernest.ui.viewmodels.jobs.JobViewModel
import com.example.careernest.ui.viewmodels.jobs.JobViewModelFactory
import com.example.careernest.ui.viewmodels.employer.CompanyViewModel
import com.example.careernest.ui.viewmodels.employer.CompanyViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyDashboardScreen(
    onJobClick: (Job) -> Unit,
    onViewProfile: () -> Unit,
    onEditProfile: () -> Unit,
    onAddJob: () -> Unit,
    onViewApplicants: (String) -> Unit, // Navigate to applicants for a job
    onViewMatchedEmployees: () -> Unit, // Navigate to matched employees screen
    onViewReviews: () -> Unit, // Navigate to reviews screen
    jobViewModel: JobViewModel = viewModel(
        factory = JobViewModelFactory(
            jobRepository = FakeJobRepository(),
            companyRepository = FakeCompanyRepository()
        )
    ),
    companyViewModel: CompanyViewModel = viewModel(
        factory = CompanyViewModelFactory(FakeCompanyRepository())
    )
) {
    val uiState by jobViewModel.uiState.collectAsState()
    val company by companyViewModel.company.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }

    // Load company data - using ID "1" which exists in your repository (Microsoft)
    LaunchedEffect(Unit) {
        println("Dashboard: Loading company data") // Debug log
        companyViewModel.loadCompany("1") // Use "1" for Microsoft from your repository
    }

    // Debug: Log the company and jobs state
    LaunchedEffect(company, uiState.jobs) {
        println("Dashboard: Company = $company") // Debug log
        println("Dashboard: Jobs count = ${uiState.jobs.size}") // Debug log
    }

    Scaffold(
        floatingActionButton = {
            if (selectedTab == 0) { // Only show FAB on Uploaded Jobs tab
                FloatingActionButton(
                    onClick = onAddJob,
                    containerColor = Color(0xFF2E3B82)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Job",
                        tint = Color.White
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Company Header - using data from ViewModel
            CompanyHeader(
                companyName = company?.name ?: "Loading...",
                rating = company?.rating ?: 0.0f,
                reviewCount = company?.reviewCount ?: 0,
                onViewProfile = onViewProfile,
                onEditProfile = onEditProfile
            )

            // Tab Layout
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color(0xFF2E3B82)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Uploaded Jobs") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Applications") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Matched Employees") }
                )
            }

            // Tab Content
            when (selectedTab) {
                0 -> UploadedJobsTab(
                    jobs = uiState.jobs,
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage,
                    onJobClick = onJobClick,
                    onViewApplicants = onViewApplicants
                )
                1 -> ApplicationsTab(
                    onViewApplicants = onViewApplicants,
                    jobs = uiState.jobs
                )
                2 -> MatchedEmployeesTab(
                    onViewMatchedEmployees = onViewMatchedEmployees
                )
            }
        }
    }
}

@Composable
fun CompanyHeader(
    companyName: String,
    rating: Float,
    reviewCount: Int,
    onViewProfile: () -> Unit,
    onEditProfile: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E3B82))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Company Logo
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                // Display company name initial or logo placeholder
                when (companyName) {
                    "Microsoft" -> {
                        // Microsoft logo colors placeholder
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFFF25022),
                                            Color(0xFF7FBA00),
                                            Color(0xFF00A4EF),
                                            Color(0xFFFFB900)
                                        )
                                    )
                                )
                        )
                    }
                    "Google" -> {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF4285F4))
                        )
                    }
                    else -> {
                        // Generic company logo - show first letter
                        Text(
                            text = companyName.take(1),
                            color = Color(0xFF2E3B82),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Company Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = companyName,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$rating ($reviewCount reviews)",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }

            // View/Edit Profile Button
            OutlinedButton(
                onClick = onViewProfile,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(Color.White)
                )
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("View or Edit Profile", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun UploadedJobsTab(
    jobs: List<Job>,
    isLoading: Boolean,
    errorMessage: String?,
    onJobClick: (Job) -> Unit,
    onViewApplicants: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(jobs) { job ->
                JobCard(
                    job = job,
                    onClick = { onJobClick(job) },
                    onViewApplicants = { onViewApplicants(job.id) }
                )
            }
        }

        errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
fun JobCard(job: Job, onClick: () -> Unit, onViewApplicants: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = job.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = job.location,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${job.type} • ${job.options}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            Button(
                onClick = onViewApplicants,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E3B82)
                ),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text("View Applicants", color = Color.White, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ApplicationsTab(
    onViewApplicants: (String) -> Unit,
    jobs: List<Job>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Recent Job Applications",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(jobs) { job ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onViewApplicants(job.id) },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = job.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${job.location} • ${job.type}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                        Text(
                            text = "View Applications",
                            color = Color(0xFF2E3B82),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MatchedEmployeesTab(
    onViewMatchedEmployees: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Find Your Perfect Match",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Discover candidates that match your job requirements",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onViewMatchedEmployees,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2E3B82)
            )
        ) {
            Text("View Matched Employees", color = Color.White)
        }
    }
}