package com.example.careernest.ui.screens.jobs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.careernest.ui.viewmodels.jobs.JobViewModel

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

    val isApplyButtonEnabled = !uiState.isLoading && uiState.selectedJob != null && uiState.errorMessage == null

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
                    onClick = {
                        if (isApplyButtonEnabled) {
                            navController.navigate("applicationForm/${jobId}")
                        }
                    },
                    enabled = isApplyButtonEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding()
                ) {
                    Text("Apply Now")
                }
            }
        },
        floatingActionButton = {
            androidx.compose.material3.FloatingActionButton(
                onClick = {
                    // Navigate to chat screen
                    //navController.navigate("chat/${jobId}") + employeeid and employerid
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.surface

            ) {
                Icon(
                    imageVector = Icons.Default.Chat, // replace with a chat/message icon
                    contentDescription = "Chat"
                )
            }
        },
        floatingActionButtonPosition = androidx.compose.material3.FabPosition.End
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
                    Row (verticalAlignment = Alignment.CenterVertically){
                        Box(
                            modifier = Modifier
                                .size(65.dp)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = job.companyLogo,
                                contentDescription = "Company Logo",
                                modifier = Modifier.size(65.dp) // shrink image inside the box
                            )
                        }
                        Text(job.companyName, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(job.title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    IconText(
                        icon = Icons.Default.LocationOn,
                        text = job.location
                    )

                    IconText(
                        icon = Icons.Default.AttachMoney,
                        text = "RM${job.minSalary} - RM${job.maxSalary}"
                    )

                    IconText(
                        icon = Icons.Default.Work,
                        text = job.type
                    )

                    IconText(
                        icon = Icons.Default.Schedule,
                        text = "${job.workHours} Hours / Day"
                    )
                    Spacer(Modifier.height(12.dp))

                    Text("Job Description", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (job.description.isEmpty()) {
                        Text("No description", fontStyle = FontStyle.Italic)
                        Spacer(Modifier.height(12.dp))
                    } else {
                        Text("• ${job.description}")
                        Spacer(Modifier.height(12.dp))
                    }

                    Spacer(Modifier.height(12.dp))

                    Text("Benefits", fontWeight = FontWeight.Bold)
                    if (job.benefits.isEmpty()) {
                        Text("No benefits", fontStyle = FontStyle.Italic)
                        Spacer(Modifier.height(12.dp))
                    } else {
                        Text("• ${job.benefits}")
                        Spacer(Modifier.height(12.dp))
                    }

                    Spacer(Modifier.height(20.dp))
                    // Add more job details here
                }
            } else if (uiState.errorMessage != null) {
                Text(text = uiState.errorMessage!!, textAlign = TextAlign.Center) // Show error message if available
            } else {
                Text(text = "Job details not found.", textAlign = TextAlign.Center) // Generic "not found" if no specific error
            }
        }
    }
}

@Composable
fun JobLocation(location: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = "Location",
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = location,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun JobSalary(minSalary: Int, maxSalary: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.AttachMoney, // or Icons.Default.Paid
            contentDescription = "Salary",
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "RM$minSalary - RM$maxSalary",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun JobType(type: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Work, // or Icons.Default.BusinessCenter
            contentDescription = "Job Type",
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.secondary
        )
        Text(
            text = type,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun JobWorkHours(workHours: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Schedule, // or Icons.Default.AccessTime
            contentDescription = "Work Hours",
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.tertiary
        )
        Text(
            text = workHours,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Method 2: Generic reusable component
@Composable
fun IconText(
    icon: ImageVector,
    text: String,
    iconColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
    textColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant,
    iconSize: androidx.compose.ui.unit.Dp = 16.dp,
    spacing: androidx.compose.ui.unit.Dp = 6.dp
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = iconColor
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor
        )
    }
}