package com.example.careernest.ui.screens.employer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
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
import com.example.careernest.data.model.ApplicationStatus
import com.example.careernest.data.repository.FakeApplicationRepository
import com.example.careernest.data.repository.FakeJobRepository
import com.example.careernest.data.repository.FakeUserRepository
import com.example.careernest.data.repository.FirebaseApplicationRepository
import com.example.careernest.data.repository.FirebaseJobRepository
import com.example.careernest.data.repository.FirebaseUserRepository
import com.example.careernest.ui.viewmodels.employer.ApplicationWithUserDetails
import com.example.careernest.ui.viewmodels.employer.ViewApplicantsViewModel
import com.example.careernest.ui.viewmodels.employer.ViewApplicantsViewModelFactory
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewApplicantsScreen(
    jobId: String,
    onBackClick: () -> Unit,
    viewModel: ViewApplicantsViewModel = viewModel(
        factory = ViewApplicantsViewModelFactory(
            applicationRepository = FirebaseApplicationRepository(FirebaseFirestore.getInstance()),
            jobRepository = FirebaseJobRepository(FirebaseFirestore.getInstance()),
            userRepository = FirebaseUserRepository(FirebaseFirestore.getInstance())
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val filteredApplications by viewModel.filteredApplications.collectAsState()

    LaunchedEffect(jobId) {
        viewModel.loadApplicationsForJob(jobId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.job?.title ?: "Job Applications",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Job Information Header
            uiState.job?.let { job ->
                JobInfoHeader(job = job)
            }

            // Tab Row for filtering applications
            TabRow(
                selectedTabIndex = uiState.selectedTab,
                containerColor = Color.White,
                contentColor = Color(0xFF2E3B82)
            ) {
                Tab(
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    text = { Text("All (${getTotalApplications(filteredApplications, 0)})") }
                )
                Tab(
                    selected = uiState.selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    text = { Text("Pending (${getTotalApplications(filteredApplications, 1)})") }
                )
                Tab(
                    selected = uiState.selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    text = { Text("Successful (${getTotalApplications(filteredApplications, 2)})") }
                )
                Tab(
                    selected = uiState.selectedTab == 3,
                    onClick = { viewModel.selectTab(3) },
                    text = { Text("Cancelled (${getTotalApplications(filteredApplications, 3)})") }
                )
            }

            // Content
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

                filteredApplications.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No applications found",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Gray
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredApplications) { applicationWithDetails ->
                            ApplicationCard(
                                applicationWithDetails = applicationWithDetails,
                                onStatusUpdate = { applicationId, newStatus ->
                                    viewModel.updateApplicationStatus(applicationId, newStatus)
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
fun JobInfoHeader(job: com.example.careernest.data.model.Job) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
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
    }
}

@Composable
fun ApplicationCard(
    applicationWithDetails: ApplicationWithUserDetails,
    onStatusUpdate: (String, ApplicationStatus) -> Unit
) {
    val application = applicationWithDetails.application
    val user = applicationWithDetails.user

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // User Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar placeholder
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            Color(0xFF2E3B82),
                            RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${user?.firstName ?: ""} ${user?.lastName ?: ""}".trim().takeIf { it.isNotEmpty() } ?: "Unknown User",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = user?.email ?: "No email available",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    if (!user?.phoneNumber.isNullOrEmpty()) {
                        Text(
                            text = user?.phoneNumber ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    if (!user?.homeLocation.isNullOrEmpty()) {
                        Text(
                            text = user?.homeLocation ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }

                // Status Badge
                StatusBadge(status = application.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Application Answer
            if (application.applicationAnswer.isNotEmpty()) {
                Text(
                    text = "Application Answer:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF2E3B82)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = application.applicationAnswer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // User Experience and Stats (if available)
            user?.let { userData ->
                if (userData.pendingApplications > 0 || userData.successfulApplications > 0 || userData.cancelledApplications > 0) {
                    Text(
                        text = "Application History:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF2E3B82)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (userData.pendingApplications > 0) {
                            Text(
                                text = "Pending: ${userData.pendingApplications}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF856404)
                            )
                        }
                        if (userData.successfulApplications > 0) {
                            Text(
                                text = "Successful: ${userData.successfulApplications}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF155724)
                            )
                        }
                        if (userData.cancelledApplications > 0) {
                            Text(
                                text = "Cancelled: ${userData.cancelledApplications}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF721C24)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Action Buttons (only show for PENDING applications)
            if (application.status == ApplicationStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onStatusUpdate(application.id, ApplicationStatus.SUCCESSFUL)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Accept", color = Color.White)
                    }

                    Button(
                        onClick = {
                            onStatusUpdate(application.id, ApplicationStatus.CANCELLED)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF44336)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: ApplicationStatus) {
    val (backgroundColor, textColor, text) = when (status) {
        ApplicationStatus.PENDING -> Triple(Color(0xFFFFF3CD), Color(0xFF856404), "Pending")
        ApplicationStatus.SUCCESSFUL -> Triple(Color(0xFFD4EDDA), Color(0xFF155724), "Accepted")
        ApplicationStatus.CANCELLED -> Triple(Color(0xFFF8D7DA), Color(0xFF721C24), "Rejected")
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

private fun getTotalApplications(applications: List<ApplicationWithUserDetails>, tabIndex: Int): Int {
    return when (tabIndex) {
        0 -> applications.size
        1 -> applications.count { it.application.status == ApplicationStatus.PENDING }
        2 -> applications.count { it.application.status == ApplicationStatus.SUCCESSFUL }
        3 -> applications.count { it.application.status == ApplicationStatus.CANCELLED }
        else -> 0
    }
}