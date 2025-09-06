package com.example.careernest.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@Composable
fun JobScreen(
    navController: NavController, //later on used on onclick for some navigation
    viewModel: JobViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val jobTypes = listOf("Full Time", "Part Time")
    val options = listOf("Remote", "On-site", "Hybrid")
    var minSalaryText by rememberSaveable { mutableStateOf("") }
    var maxSalaryText by rememberSaveable { mutableStateOf("") }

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
            modifier = Modifier.padding(start=25.dp,bottom=5.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 25.dp, bottom = 13.dp)
                .align(Alignment.Start)
        ){
            Button(
                onClick = { /**/ },
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .height(25.dp)
                    .width(80.dp)
            ) {
                Text(
                    "Job",
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = { /**/ },
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .height(25.dp)
                    .width(80.dp)
            ) {
                Text(
                    "Company",
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        OutlinedTextField(
            value = uiState.query,
            onValueChange = { viewModel.onQueryChange(it) },
            placeholder = { Text("Enter keywords") },
            trailingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 25.dp, end = 25.dp)
        )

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
            ) {
                // Example filter UI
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

                // Example dropdown or checkbox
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

                Text("Salary (MYR per month)", fontWeight = FontWeight.Bold)
                Column (Modifier.padding(start=8.dp)){
                    Row {
                        Text("From", modifier = Modifier.align(Alignment.CenterVertically).width(100.dp))
                        Spacer(Modifier.width(20.dp))
                        Text("To", modifier = Modifier.align(Alignment.CenterVertically).width(100.dp))
                    }
                    Row {
                        OutlinedTextField(
                            value = minSalaryText,
                            onValueChange = { newText ->
                                minSalaryText = newText
                                viewModel.minSalaryChange(newText) },
                            placeholder = { Text("Min") },
                            modifier = Modifier.width(100.dp)
                        )
                        Spacer(Modifier.width(20.dp))
                        OutlinedTextField(
                            value = maxSalaryText,
                            onValueChange = { newText ->
                                maxSalaryText = newText
                                viewModel.maxSalaryChange(newText) },
                            placeholder = { Text("Max") },
                            modifier = Modifier.width(100.dp)
                        )
                    }
                }
            }
        }

        LazyColumn (Modifier.padding(20.dp)){
            item {
                Text(
                    "Recommended",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start=10.dp,bottom = 12.dp)
                )
            }
            items(uiState.jobs) { job ->
                JobCard(
                    job = job,
                    onApplyClick = {
                        // later: navController.navigate("jobDetail/${job.id}")
                    }
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}