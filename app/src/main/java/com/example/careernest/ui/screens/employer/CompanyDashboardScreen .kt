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
    onAddJob: () -> Unit,
    onViewApplicants: (String) -> Unit,
    onViewMatchedEmployees: () -> Unit,
    onViewReviews: () -> Unit,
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

    // Load company data and jobs for that company
    LaunchedEffect(Unit) {
        println("Dashboard: Loading company data")
        companyViewModel.loadCompany("1") // Load Microsoft (ID "1")
    }

    // Load jobs when company data is available
    LaunchedEffect(company) {
        company?.let { companyData ->
            println("Dashboard: Loading jobs for company: ${companyData.name}")
            jobViewModel.loadJobsForCompany(companyData.name)
        }
    }

    // Debug: Log the company and jobs state
    LaunchedEffect(company, uiState.jobs) {
        println("Dashboard: Company = $company")
        println("Dashboard: Jobs count = ${uiState.jobs.size}")
        println("Dashboard: Jobs = ${uiState.jobs}")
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
                    text = { Text("View Applications") }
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
                    jobs = uiState.jobs // This will now show only company jobs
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
                when (companyName) {
                    "Microsoft" -> {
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

            // UPDATED: Separate View and Edit buttons
            Column {
                OutlinedButton(
                    onClick = onViewProfile,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Color.White)
                    ),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("View Profile", fontSize = 10.sp)
                }

                Spacer(modifier = Modifier.height(4.dp))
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
                val timePosted = calculateTimePosted(job.datePosted)

                JobCard(
                    job = job,
                    onClick = { onJobClick(job) },
                    applicationCount = job.applicationCount,
                    department = job.department,
                    timePosted = timePosted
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
fun JobCard(
    job: Job,
    onClick: () -> Unit,
    applicationCount: Int = 0,
    department: String = "",
    timePosted: String = ""
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Job Title
            Text(
                text = job.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Location and Job Type
            Text(
                text = "${job.location} (${job.type})",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Black
            )

            // Department or additional info (only show if not empty)
            if (department.isNotEmpty()) {
                Text(
                    text = department,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }

            // Company info (only show if different from logged-in company)
            if (job.companyName.isNotEmpty()) {
                Text(
                    text = job.companyName,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Time and Application Count Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Time posted (only show if provided)
                if (timePosted.isNotEmpty()) {
                    Text(
                        text = timePosted,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                // Application count badge
                Surface(
                    color = Color(0xFF2E3B82),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "$applicationCount Apply",
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(jobs) { job ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Job Title
                        Text(
                            text = job.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Location and Job Type
                        Text(
                            text = "${job.location} (${job.type})",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Black
                        )

                        if (job.department.isNotEmpty()) {
                            Text(
                                text = job.department,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Black
                            )
                        }

                        if (job.companyName.isNotEmpty()) {
                            Text(
                                text = job.companyName,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Row with Time + Applications Count
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // You can add calculateTimePosted(job.datePosted) here if needed
                            Spacer(modifier = Modifier.width(1.dp))

                            // Application count badge (CLICKABLE in this tab)
                            Surface(
                                color = Color(0xFF2E3B82),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.clickable { onViewApplicants(job.id) }
                            ) {
                                Text(
                                    text = "${job.applicationCount} Apply",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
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

private fun calculateTimePosted(datePosted: Long): String {
    val now = System.currentTimeMillis()
    val diffInMillis = now - datePosted
    val diffInDays = diffInMillis / (1000 * 60 * 60 * 24)

    return when {
        diffInDays == 0L -> "Today"
        diffInDays == 1L -> "1 day ago"
        diffInDays < 30 -> "$diffInDays days ago"
        diffInDays < 365 -> "${diffInDays / 30} months ago"
        else -> "${diffInDays / 365} years ago"
    }
}