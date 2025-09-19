package com.example.careernest.ui.screens.jobs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careernest.ui.CompanyCard
import com.example.careernest.ui.JobCard
import com.example.careernest.ui.viewmodels.jobs.JobViewModel

enum class SearchMode {
    JOB, COMPANY
}

@Composable
fun JobScreen(
    navController: NavController,
    viewModel: JobViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showFilters by rememberSaveable { mutableStateOf(false) }
    // Use ViewModel's searchMode instead of local state
    val currentSearchMode = uiState.searchMode

    val jobTypes = listOf("Full Time", "Part Time")
    val options = listOf("Remote", "On-site", "Hybrid")
    val keyboardController = LocalSoftwareKeyboardController.current
    //viewModel.addSampleJobsForTesting()
    //viewModel.addSampleCompaniesForTesting()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(WindowInsets.safeDrawing.asPaddingValues())
    ) {
        Text(
            "Search by...",
            style = MaterialTheme.typography.titleMedium,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 25.dp, bottom = 5.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 25.dp, bottom = 13.dp)
                .align(Alignment.Start)
        ) {
            Button(
                onClick = {
                    keyboardController?.hide()
                    showFilters = false
                    viewModel.onSearchModeChange(SearchMode.JOB)
                },
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentSearchMode == SearchMode.JOB)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .height(25.dp)
                    .width(80.dp)
            ) {
                Text(
                    "Job",
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    color = if (currentSearchMode == SearchMode.JOB)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = {
                    keyboardController?.hide()
                    showFilters = false
                    viewModel.onSearchModeChange(SearchMode.COMPANY)
                },
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentSearchMode == SearchMode.COMPANY)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .height(25.dp)
                    .width(80.dp)
            ) {
                Text(
                    "Company",
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    color = if (currentSearchMode == SearchMode.COMPANY)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onSurface
                )
            }
        }

        OutlinedTextField(
            value = uiState.query,
            onValueChange = { viewModel.onQueryChange(it) },
            placeholder = {
                Text(
                    if (currentSearchMode == SearchMode.JOB)
                        "Enter keywords"
                    else
                        "Enter company name"
                )
            },
            trailingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 25.dp, end = 25.dp)
        )

        // Only show filters button and filters for Job search mode
        if (currentSearchMode == SearchMode.JOB) {
            Button(
                onClick = { showFilters = !showFilters },
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .height(35.dp)
                    .width(150.dp)
                    .align(Alignment.End)
                    .padding(top = 8.dp, end = 25.dp)
            ) {
                Text(
                    if (showFilters) "Hide Filters" else "Show Filters",
                    fontSize = 15.sp
                )
            }

            AnimatedVisibility(visible = showFilters) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(25.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Work Types filter
                    Text("Work Types", fontWeight = FontWeight.Bold)
                    Row {
                        jobTypes.forEach { type ->
                            val isChecked = uiState.selectedTypes.contains(type)

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        viewModel.onTypeChange(type, checked)
                                    }
                                )
                                Text(text = type)
                            }
                        }
                    }

                    // Remote Options filter
                    Text("Remote Options", fontWeight = FontWeight.Bold)
                    Row {
                        options.forEach { option ->
                            val isChecked = uiState.remoteOptions.contains(option)

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        viewModel.onRemoteOptionsChange(option, checked)
                                    }
                                )
                                Text(text = option)
                            }
                        }
                    }

                    // Salary filter
                    Text("Salary (MYR per month)", fontWeight = FontWeight.Bold)
                    Column(Modifier.padding(start = 8.dp)) {
                        Row {
                            Text(
                                "From",
                                modifier = Modifier.align(Alignment.CenterVertically).width(100.dp)
                            )
                            Spacer(Modifier.width(20.dp))
                            Text(
                                "To",
                                modifier = Modifier.align(Alignment.CenterVertically).width(100.dp)
                            )
                        }
                        Row {
                            OutlinedTextField(
                                value = uiState.minSalary?.toString() ?: "",
                                onValueChange = { viewModel.minSalaryChange(it) },
                                placeholder = { Text("Min") },
                                modifier = Modifier.width(100.dp)
                            )
                            Spacer(Modifier.width(20.dp))
                            OutlinedTextField(
                                value = uiState.maxSalary?.toString() ?: "",
                                onValueChange = { viewModel.maxSalaryChange(it) },
                                placeholder = { Text("Max") },
                                modifier = Modifier.width(100.dp)
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(Modifier.padding(top = 20.dp, start = 20.dp, end = 20.dp, bottom = 80.dp)) {
            // Only show "Recommended" in JOB mode
            if (currentSearchMode == SearchMode.JOB) {
                item {
                    Text(
                        "Recommended",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 10.dp, bottom = 12.dp)
                    )
                }
            }

            // Loading indicator
            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(48.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (currentSearchMode == SearchMode.JOB)
                                    "Loading jobs..."
                                else
                                    "Loading companies...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // Show content only when not loading
                if (currentSearchMode == SearchMode.COMPANY) {
                    // Display companies
                    if (uiState.companies.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No companies found",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(uiState.companies) { company ->
                            CompanyCard(
                                company = company,
                                onViewClick = {
                                    navController.navigate("company_detail/${company.id}")
                                }
                            )
                            Spacer(Modifier.height(20.dp))
                        }
                    }
                } else {
                    // Display jobs
                    if (uiState.jobs.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No jobs found",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(uiState.jobs) { job ->
                            JobCard(
                                job = job,
                                onApplyClick = {
                                    navController.navigate("jobDetail/${job.id}")
                                },
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxWidth()
                                    .height(250.dp)
                            )
                            Spacer(Modifier.height(20.dp))
                        }
                    }
                }
            }
        }
    }
}