package com.example.careernest.ui.screens.employer

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.ui.viewmodels.employer.CompanyViewModel
import com.example.careernest.ui.viewmodels.employer.CompanyViewModelFactory
// Assuming you have a FakeCompanyRepository for previews/testing
import com.example.careernest.data.repository.FakeCompanyRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    companyId: String,
    onSave: () -> Unit,
    onBack: () -> Unit,
    companyViewModel: CompanyViewModel = viewModel(
        factory = CompanyViewModelFactory(FakeCompanyRepository()) // Use your actual factory
    )
) {
    // 1. Collect the UI state from the ViewModel
    val uiState by companyViewModel.editProfileUiState.collectAsState()

    // 2. Trigger the data load when the screen first appears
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
                }
            )
        }
    ) { padding ->
        // 3. Handle the loading state
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            // 4. Display the main content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // The value comes directly from the ViewModel
                OutlinedTextField(
                    value = uiState.name,
                    // Events are sent up to the ViewModel
                    onValueChange = { companyViewModel.onNameChange(it) },
                    label = { Text("Company Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = { companyViewModel.onDescriptionChange(it) },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 5
                )

                Spacer(Modifier.weight(1f)) // Pushes the button to the bottom

                Button(
                    onClick = {
                        companyViewModel.saveProfile() // Tell the ViewModel to save
                        onSave() // Navigate back
                    },
                    // Disable button while saving to prevent double clicks
                    enabled = !uiState.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}
