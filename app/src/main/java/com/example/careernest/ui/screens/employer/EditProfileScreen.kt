package com.example.careernest.ui.screens.employer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.ui.viewmodels.employer.CompanyViewModel
import com.example.careernest.ui.viewmodels.employer.CompanyViewModelFactory
import com.example.careernest.data.repository.FakeCompanyRepository
import com.example.careernest.data.repository.FirebaseCompanyRepository
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    companyId: String,
    onSave: () -> Unit,
    onBack: () -> Unit,
    companyViewModel: CompanyViewModel = viewModel(
        factory = CompanyViewModelFactory(FirebaseCompanyRepository(FirebaseFirestore.getInstance()))
    )
) {
    //  Collect the UI state from the ViewModel
    val uiState by companyViewModel.editProfileUiState.collectAsState()

    //  Trigger the data load when the screen first appears
    LaunchedEffect(Unit) {
        companyViewModel.loadProfileForEditing(companyId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        }
    ) { padding ->
        //  Handle the loading state
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = Color(0xFF2E3B82)
                )
            }
        } else {
            //  Display the main content with scrollable form
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Error message display (moved up to show any loading errors)
                uiState.errorMessage?.let { error ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = error,
                            color = Color(0xFFD32F2F),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Company Name
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = { companyViewModel.onNameChange(it) },
                    label = { Text("Company Name") },
                    placeholder = { Text("Enter company name") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Company Description
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = { companyViewModel.onDescriptionChange(it) },
                    label = { Text("Company Overview") },
                    placeholder = { Text("Describe your company...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 6
                )

                // Industry
                OutlinedTextField(
                    value = uiState.industry,
                    onValueChange = { companyViewModel.onIndustryChange(it) },
                    label = { Text("Industry") },
                    placeholder = { Text("e.g. Technology, Healthcare, Finance") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Location
                OutlinedTextField(
                    value = uiState.location,
                    onValueChange = { companyViewModel.onLocationChange(it) },
                    label = { Text("Location") },
                    placeholder = { Text("e.g. Kuala Lumpur, Malaysia") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Founded Year
                OutlinedTextField(
                    value = uiState.founded,
                    onValueChange = { companyViewModel.onFoundedChange(it) },
                    label = { Text("Founded") },
                    placeholder = { Text("e.g. 1975 or January 2020") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Number of Employees (as String to allow flexible formats)
                OutlinedTextField(
                    value = uiState.employeeCount,
                    onValueChange = { companyViewModel.onEmployeeCountChange(it) },
                    label = { Text("Number of Employees") },
                    placeholder = { Text("e.g. 500, 100-200, or 1000+") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Specialties
                OutlinedTextField(
                    value = uiState.specialties,
                    onValueChange = { companyViewModel.onSpecialtiesChange(it) },
                    label = { Text("Specialties") },
                    placeholder = { Text("e.g. Cloud computing, AI, Software development") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Save Button
                Button(
                    onClick = {
                        companyViewModel.saveProfile()
                        onSave()
                    },
                    enabled = !uiState.isSaving && uiState.name.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E3B82)
                    )
                ) {
                    if (uiState.isSaving) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Saving...", color = Color.White)
                        }
                    } else {
                        Text("Save Changes", color = Color.White)
                    }
                }
            }
        }
    }
}