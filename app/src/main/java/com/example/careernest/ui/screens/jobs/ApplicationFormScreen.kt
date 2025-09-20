package com.example.careernest.ui.screens.jobs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.careernest.auth.AuthManager
import com.example.careernest.ui.viewmodels.jobs.JobViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationFormScreen(navController: NavController, viewModel: JobViewModel, currentUserId: String) {
    var answer by rememberSaveable { mutableStateOf("") }
    var isError by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()
    val job = uiState.selectedJob

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showSuccessDialog by rememberSaveable { mutableStateOf(false) }
    // Validation function
    fun validateAnswer(): Boolean {
        return when {
            answer.isBlank() -> {
                isError = true
                errorMessage = "Please provide an answer"
                false
            }
            answer.trim().length < 10 -> {
                isError = true
                errorMessage = "Answer must be at least 10 characters"
                false
            }
            else -> {
                isError = false
                errorMessage = ""
                true
            }
        }
    }

    // Clear error when user starts typing
    LaunchedEffect(answer) {
        if (isError && answer.isNotBlank()) {
            isError = false
            errorMessage = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Application Form") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        bottomBar = {
            Surface(shadowElevation = 4.dp) {
                Button(
                    onClick = {
                        if (job == null) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Job information not available",
                                    actionLabel = "OK"
                                )
                            }
                            return@Button
                        }

                        if (validateAnswer()) {
                            // Validation passed, submit the application
                            viewModel.submitApplication(
                                userId = currentUserId,
                                job = job, // Safe to use now since we checked for null
                                answer = answer.trim()
                            )
                            showSuccessDialog = true
                            println("Submitted for ${job.title}")
                        } else {
                            // Show error message in snackbar
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = errorMessage,
                                    actionLabel = "OK"
                                )
                            }
                        }
                    },
                    enabled = job != null, // Disable if job is not loaded
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding()
                ) {
                    Text("Submit Application")
                }
            }
        }
    ) { innerPadding ->
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = {
                    showSuccessDialog = false
                    navController.navigate("jobs") {
                        popUpTo("jobs") { inclusive = false }
                    }
                },
                title = {
                    Text(text = "Application Submitted!")
                },
                text = {
                    Text(text = "Your application has been submitted successfully. You can view its status in your profile.")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showSuccessDialog = false
                            navController.navigate("job") {
                                popUpTo("job") { inclusive = false }
                            }
                        }
                    ) {
                        Text("OK")
                    }
                }
            )
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text("Why are you suitable for this job?", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = answer,
                onValueChange = {
                    answer = it
                },
                placeholder = { Text("Type to write...") },
                isError = isError,
                supportingText = {
                    if (isError) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text(
                            text = "${answer.length} characters",
                            color = Color.Gray
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )

            if (answer.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Character count: ${answer.trim().length}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (answer.trim().length >= 10) Color.Green else Color.Red
                )
            }
        }
    }
}
