package com.example.careernest.ui.screens.employer

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.data.model.Job
import com.example.careernest.data.repository.FakeCompanyRepository
import com.example.careernest.data.repository.FakeJobRepository
import com.example.careernest.ui.viewmodels.jobs.JobViewModel
import com.example.careernest.ui.viewmodels.jobs.JobViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddJobScreen(
    onJobPosted: () -> Unit,
    jobViewModel: JobViewModel = viewModel(
        factory = JobViewModelFactory(
            jobRepository = FakeJobRepository(),
            companyRepository = FakeCompanyRepository()
        )
    )
) {
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Full Time") }
    var options by remember { mutableStateOf("On-site") }
    var location by remember { mutableStateOf("") }
    var minSalary by remember { mutableStateOf("") }
    var maxSalary by remember { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Post a Job") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Job Title") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = type,
                onValueChange = { type = it },
                label = { Text("Job Type") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = options,
                onValueChange = { options = it },
                label = { Text("Remote / On-site") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = minSalary,
                onValueChange = { minSalary = it },
                label = { Text("Min Salary") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = maxSalary,
                onValueChange = { maxSalary = it },
                label = { Text("Max Salary") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val job = Job(
                        id = System.currentTimeMillis().toString(),
                        companyLogo = "default_logo",
                        companyName = "My Company",
                        title = title,
                        type = type,
                        options = options,
                        location = location,
                        workHours = 8,
                        minSalary = minSalary.toIntOrNull() ?: 0,
                        maxSalary = maxSalary.toIntOrNull() ?: 0,
                        description = ""
                    )
                    jobViewModel.postJob(job)
                    onJobPosted()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Post Job")
            }
        }
    }
}
