package com.example.careernest.ui.screens.employer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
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
import com.example.careernest.ui.viewmodels.employer.JobMatchedApplicantsViewModel
import com.example.careernest.ui.viewmodels.employer.JobMatchedApplicantsViewModelFactory
import com.example.careernest.ui.viewmodels.employer.MatchedApplicationWithUserDetails
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Work
import com.example.careernest.data.repository.FirebaseApplicationRepository
import com.example.careernest.data.repository.FirebaseJobRepository
import com.example.careernest.data.repository.FirebaseUserRepository
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobMatchedApplicantsScreen(
    jobId: String,
    onBackClick: () -> Unit,
    viewModel: JobMatchedApplicantsViewModel = viewModel(
        factory = JobMatchedApplicantsViewModelFactory(
            applicationRepository = FirebaseApplicationRepository(FirebaseFirestore.getInstance()),
            jobRepository = FirebaseJobRepository(FirebaseFirestore.getInstance()),
            userRepository = FirebaseUserRepository(FirebaseFirestore.getInstance())
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val matchedApplicants by viewModel.matchedApplicants.collectAsState()

    LaunchedEffect(jobId) {
        viewModel.loadMatchedApplicantsForJob(jobId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Job Match: ${uiState.job?.title ?: "Loading..."}",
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

            // Match Summary Header
            if (matchedApplicants.isNotEmpty()) {
                MatchSummaryHeader(totalApplicants = matchedApplicants.size)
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

                matchedApplicants.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No applicants found for this job",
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
                        items(matchedApplicants.withIndex().toList()) { (index, matchedApplicant) ->
                            MatchedApplicantCard(
                                matchedApplicant = matchedApplicant,
                                rank = index + 1,
                                isTopMatch = index == 0
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchSummaryHeader(totalApplicants: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Star,
                contentDescription = null,
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Found $totalApplicants matched applicants",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun MatchedApplicantCard(
    matchedApplicant: MatchedApplicationWithUserDetails,
    rank: Int,
    isTopMatch: Boolean
) {
    val application = matchedApplicant.application
    val user = matchedApplicant.user
    val matchScore = matchedApplicant.matchScore

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(if (isTopMatch) 8.dp else 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isTopMatch) Color(0xFFF8F9FA) else Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isTopMatch) androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF4CAF50)) else null
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Rank and Match Score Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (isTopMatch) Color(0xFF4CAF50) else Color(0xFF2E3B82),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "#$rank",
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (isTopMatch) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Top Match",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Best Match",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    color = getMatchScoreColor(matchScore),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "${matchScore}% Match",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // User Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar placeholder
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            Color(0xFF2E3B82),
                            RoundedCornerShape(26.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${user?.firstName ?: ""} ${user?.lastName ?: ""}".trim().takeIf { it.isNotEmpty() } ?: "Unknown User",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E3B82)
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

                    // Enhanced Location Display with Icon
                    if (!user?.homeLocation.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = "Location",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = user?.homeLocation ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF2E3B82),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Status Badge
                StatusBadge(status = application.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Enhanced Skills Section
            user?.let { userData ->
                if (!userData.skills.isNullOrEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.Build,
                            contentDescription = "Skills",
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Skills",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E3B82)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    // Skills as chips using FlexboxLayout alternative
                    val skills = userData.skills!!.split(",", ";").map { it.trim() }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(skills.take(3)) { skill ->
                            if (skill.isNotEmpty()) {
                                Surface(
                                    color = Color(0xFFE8F5E8),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFF4CAF50))
                                ) {
                                    Text(
                                        text = skill,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF2E7D32),
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        if (skills.size > 3) {
                            item {
                                Surface(
                                    color = Color(0xFFF5F5F5),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "+${skills.size - 3} more",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF757575),
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Job Preferences Section
                if (!userData.jobPreferences.isNullOrEmpty()) {
                    Surface(
                        color = Color(0xFFF3E5F5),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Favorite,
                                    contentDescription = "Job Preferences",
                                    tint = Color(0xFF9C27B0),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Job Preferences",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7B1FA2)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = userData.jobPreferences!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF4A148C)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Experience Level if available
                if (!userData.experienceLevel.isNullOrEmpty()) {
                    Surface(
                        color = Color(0xFFFFF3E0),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.Work,
                                contentDescription = "Experience",
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Experience: ${userData.experienceLevel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE65100),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Application Answer
            if (application.applicationAnswer.isNotEmpty()) {
                Surface(
                    color = Color(0xFFF8F9FA),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "Application Message:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E3B82)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = application.applicationAnswer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF37474F)
                        )
                    }
                }
            }
        }
    }
}

private fun getMatchScoreColor(matchScore: Int): Color {
    return when {
        matchScore >= 80 -> Color(0xFF4CAF50) // Green for high match
        matchScore >= 60 -> Color(0xFFFF9800) // Orange for medium match
        else -> Color(0xFFF44336) // Red for low match
    }
}