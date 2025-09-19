package com.example.careernest.ui.screens.employer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.data.model.Job
import com.example.careernest.data.repository.FakeApplicationRepository
import com.example.careernest.data.repository.FakeCompanyRepository
import com.example.careernest.data.repository.FakeJobRepository
import com.example.careernest.data.repository.FakeUserRepository
import com.example.careernest.data.repository.FirebaseApplicationRepository
import com.example.careernest.data.repository.FirebaseCompanyRepository
import com.example.careernest.data.repository.FirebaseJobRepository
import com.example.careernest.data.repository.FirebaseUserRepository
import com.example.careernest.ui.viewmodels.jobs.JobViewModel
import com.example.careernest.ui.viewmodels.jobs.JobViewModelFactory
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddJobScreen(
    currentUserId: String,
    onJobPosted: () -> Unit,
    onBack: (() -> Unit)? = null, // Add back navigation parameter
    jobViewModel: JobViewModel = viewModel(
        factory = JobViewModelFactory(
            jobRepository = FirebaseJobRepository(FirebaseFirestore.getInstance()),
            companyRepository = FirebaseCompanyRepository(FirebaseFirestore.getInstance()),
            applicationRepository = FirebaseApplicationRepository(FirebaseFirestore.getInstance()),
            userRepository = FirebaseUserRepository(FirebaseFirestore.getInstance())
        )
    )
) {
    // State for all Job model fields
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Full Time") }
    var options by remember { mutableStateOf("On-site") }
    var location by remember { mutableStateOf("") }
    var workHours by remember { mutableStateOf("") }
    var minSalary by remember { mutableStateOf("") }
    var maxSalary by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var benefits by remember { mutableStateOf("") }

    // Dropdown options
    val jobTypes = listOf("Full Time", "Part Time", "Contract", "Internship")
    val workOptions = listOf("On-site", "Remote", "Hybrid")

    var isTypeDropdownExpanded by remember { mutableStateOf(false) }
    var isOptionsDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post a New Job") },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Job Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Job Title") },
                placeholder = { Text("e.g. Senior Software Engineer") },
                modifier = Modifier.fillMaxWidth()
            )

            // Job Type Dropdown
            ExposedDropdownMenuBox(
                expanded = isTypeDropdownExpanded,
                onExpandedChange = { isTypeDropdownExpanded = !isTypeDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = type,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Job Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isTypeDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = isTypeDropdownExpanded,
                    onDismissRequest = { isTypeDropdownExpanded = false }
                ) {
                    jobTypes.forEach { jobType ->
                        DropdownMenuItem(
                            text = { Text(jobType) },
                            onClick = {
                                type = jobType
                                isTypeDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Work Options Dropdown
            ExposedDropdownMenuBox(
                expanded = isOptionsDropdownExpanded,
                onExpandedChange = { isOptionsDropdownExpanded = !isOptionsDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = options,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Work Style") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isOptionsDropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = isOptionsDropdownExpanded,
                    onDismissRequest = { isOptionsDropdownExpanded = false }
                ) {
                    workOptions.forEach { workOption ->
                        DropdownMenuItem(
                            text = { Text(workOption) },
                            onClick = {
                                options = workOption
                                isOptionsDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Location
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                placeholder = { Text("e.g. Kuala Lumpur, Malaysia") },
                modifier = Modifier.fillMaxWidth()
            )

            // Work Hours
            OutlinedTextField(
                value = workHours,
                onValueChange = { workHours = it },
                label = { Text("Work Hours per Day") },
                placeholder = { Text("e.g. 8") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Salary Range
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = minSalary,
                    onValueChange = { minSalary = it },
                    label = { Text("Min Salary (RM)") },
                    placeholder = { Text("3000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = maxSalary,
                    onValueChange = { maxSalary = it },
                    label = { Text("Max Salary (RM)") },
                    placeholder = { Text("5000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            // Job Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Job Description") },
                placeholder = { Text("Describe the role, responsibilities, and requirements...") },
                minLines = 4,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )

            // Benefits
            OutlinedTextField(
                value = benefits,
                onValueChange = { benefits = it },
                label = { Text("Benefits & Perks") },
                placeholder = { Text("e.g. Health insurance, Flexible hours, Remote work...") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            // Post Job Button
            Button(
                onClick = {
                    jobViewModel.loadCompanyNameAndLogo(currentUserId) { companyName, companyLogo ->
                        val job = Job(
                            companyId = currentUserId,
                            companyLogo = companyLogo,
                            companyName = companyName, // You might want to get this from user's company profile
                            title = title,
                            type = type,
                            options = options,
                            location = location,
                            workHours = workHours.toIntOrNull() ?: 8,
                            minSalary = minSalary.toIntOrNull() ?: 0,
                            maxSalary = maxSalary.toIntOrNull() ?: 0,
                            description = description,
                            benefits = benefits
                        )
                        jobViewModel.postJob(job)
                        onJobPosted()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E3B82)
                ),
                enabled = title.isNotBlank() && location.isNotBlank() && description.isNotBlank() && type.isNotBlank() && options.isNotBlank() && benefits.isNotBlank() && minSalary.isNotBlank() && maxSalary.isNotBlank()
            ) {
                Text("Post Job", color = Color.White)
            }
        }
    }
}