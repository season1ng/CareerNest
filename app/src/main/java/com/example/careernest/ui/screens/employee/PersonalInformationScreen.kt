package com.example.careernest.ui.screens.employee

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careernest.ui.viewmodels.employee.UserViewModel
import com.example.careernest.ui.viewmodels.PersonalInformationViewModel
import com.example.careernest.ui.viewmodels.UserViewModel

@Composable
fun PersonalInformationScreen(
    navController: NavController,
    userViewModel: UserViewModel = viewModel()
) {
    val user by userViewModel.user.collectAsState()
    val personalInfoViewModel: PersonalInformationViewModel = viewModel()
    val personalUiState by personalInfoViewModel.uiState.collectAsState()
    val isLoading by userViewModel.isLoading.collectAsState()
    val errorMessage by userViewModel.errorMessage.collectAsState()

    // Sync user data into personal info form on first load
    LaunchedEffect(user.id) {
        if (user.id.isNotEmpty()) {
            personalInfoViewModel.updateFirstName(user.firstName)
            personalInfoViewModel.updateLastName(user.lastName)
            personalInfoViewModel.updateEmail(user.email)
            personalInfoViewModel.updatePhoneNumber(user.phoneNumber)
            personalInfoViewModel.updateHomeLocation(user.homeLocation)
        }
    }

    errorMessage?.let { message ->
        LaunchedEffect(message) {
            kotlinx.coroutines.delay(3000)
            userViewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Personal\ninformation",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                lineHeight = 28.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        errorMessage?.let { message ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = message,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Form fields
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // First Name
            PersonalInfoField(
                label = "First name",
                value = personalUiState.firstName,
                onValueChange = { personalInfoViewModel.updateFirstName(it) },
                placeholder = "Enter first name",
                enabled = !isLoading
            )

            // Last Name
            PersonalInfoField(
                label = "Last Name:",
                value = personalUiState.lastName,
                onValueChange = { personalInfoViewModel.updateLastName(it) },
                placeholder = "Enter last name",
                enabled = !isLoading
            )

            // Email
            PersonalInfoField(
                label = "Email:",
                value = personalUiState.email,
                onValueChange = { personalInfoViewModel.updateEmail(it) },
                placeholder = "Enter email",
                enabled = !isLoading
            )
            personalUiState.emailError?.let { error ->
                Text(
                    text = error,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                )
            }

            PersonalInfoField(
                label = "Phone number:",
                value = personalUiState.phoneNumber,
                onValueChange = {
                    // Remove all non-digit characters
                    val digits = it.filter { ch -> ch.isDigit() }
                    val formatted = when {
                        digits.length > 2 -> digits.substring(0, 2) + "-" + digits.substring(2)
                        else -> digits
                    }
                    personalInfoViewModel.updatePhoneNumber(formatted)
                },
                placeholder = "Enter phone number",
                prefix = "+60",
                enabled = true
            )

            PersonalInfoField(
                label = "Home location:",
                value = personalUiState.homeLocation,
                onValueChange = { personalInfoViewModel.updateHomeLocation(it) },
                placeholder = "Enter district or town",
                enabled = !isLoading
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Save Button
        Button(
            onClick = {
                userViewModel.updateUser(
                    firstName = personalUiState.firstName,
                    lastName = personalUiState.lastName,
                    email = personalUiState.email,
                    phoneNumber = personalUiState.phoneNumber,
                    homeLocation = personalUiState.homeLocation
                )
                navController.popBackStack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2E3B82)
            ),
            shape = RoundedCornerShape(16.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White
                )
            } else {
                Text(
                    text = "Save",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun PersonalInfoField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    prefix: String? = null,
    enabled: Boolean = true
) {
    Column {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (prefix != null) {
                        Text(
                            text = prefix,
                            color = Color(0xFF6B7280),
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = placeholder,
                        color = Color(0xFF6B7280),
                        fontSize = 16.sp
                    )
                }
            },
            leadingIcon = if (prefix != null) {
                {
                    Text(
                        text = prefix,
                        color = Color(0xFF3B82F6),
                        fontSize = 16.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFF9CA3AF).copy(alpha = 0.3f),
                focusedContainerColor = Color(0xFF9CA3AF).copy(alpha = 0.3f),
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = Color(0xFF3B82F6)
            ),
            singleLine = true,
            enabled = enabled
        )
    }
}