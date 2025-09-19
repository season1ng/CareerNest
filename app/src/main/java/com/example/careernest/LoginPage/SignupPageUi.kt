package com.example.careernest.LoginPage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.R
import com.example.careernest.ui.viewmodels.SignUpPageViewModel

val NestMutedGrey = Color(0xFFBDC3C7)

@Composable
fun SignUpScreen(
    signUpViewModel: SignUpPageViewModel = viewModel(),
    onSignUpSuccess: () -> Unit = {},
    onBackToLoginClicked: () -> Unit = {}
) {
    val uiState = signUpViewModel.uiState

    if (uiState.isSignUpSuccessful) {
        LaunchedEffect(key1 = Unit) {
            onSignUpSuccess()
        }
    }

    Surface(
        color = NestLightBackground,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.15f)
                    .background(NestBlue)
            )
            // Add verticalScroll to handle smaller screens or landscape mode
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.85f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.career_nest),
                    contentDescription = "Nest Logo",
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .size(80.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Sign Up",
                    fontSize = 32.sp,
                    color = NestBlue,
                    fontFamily = FontFamily.Serif,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = uiState.username,
                    onValueChange = { signUpViewModel.onUsernameChange(it) },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.errorMessage != null,
                    colors = customTextFieldColors()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = { signUpViewModel.onPasswordChange(it) },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.errorMessage != null,
                    colors = customTextFieldColors()
                )
                Text(
                    text = "*Password must contain 6 or more characters.",
                    color = NestGrey,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .padding(start = 4.dp, top = 4.dp)
                        .fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = uiState.confirmPassword,
                    onValueChange = { signUpViewModel.onConfirmPasswordChange(it) },
                    label = { Text("Confirm Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.errorMessage != null,
                    colors = customTextFieldColors()
                )
                Spacer(modifier = Modifier.height(16.dp))

                // --- NEW TEXT FIELDS START HERE ---
                OutlinedTextField(
                    value = uiState.firstName,
                    onValueChange = { signUpViewModel.onFirstNameChange(it) },
                    label = {
                        Text(
                            if (uiState.userType == "Employee") "First Name" else "Company Name"
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.errorMessage != null,
                    colors = customTextFieldColors()
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = uiState.lastName,
                    onValueChange = { signUpViewModel.onLastNameChange(it) },
                    label = {
                        Text(
                            if (uiState.userType == "Employee") "Last Name" else "Industry"
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.errorMessage != null,
                    colors = customTextFieldColors()
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = uiState.phoneNumber,
                    onValueChange = { signUpViewModel.onPhoneNumberChange(it) },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.errorMessage != null,
                    colors = customTextFieldColors()
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = uiState.homeLocation,
                    onValueChange = { signUpViewModel.onHomeLocationChange(it) },
                    label = { Text("Location (e.g., City, State)") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.errorMessage != null,
                    colors = customTextFieldColors()
                )
                // --- NEW TEXT FIELDS END HERE ---

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "I am an",
                    fontSize = 16.sp,
                    color = NestGrey,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))
                UserTypeToggle(
                    selectedType = uiState.userType,
                    onTypeSelected = { signUpViewModel.onUserTypeChange(it) },
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(32.dp)) // Add some space before the button

                Button(
                    onClick = { signUpViewModel.onSignUpClicked() },
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NestBlue)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Sign Up", fontSize = 18.sp, color = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}


@Composable
private fun customTextFieldColors(): TextFieldColors {
    return TextFieldDefaults.colors(
        focusedTextColor = Color.Black,
        unfocusedTextColor = Color.Black,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = NestBlue,
        unfocusedIndicatorColor = NestMutedGrey,
        focusedLabelColor = NestBlue,
        unfocusedLabelColor = NestGrey,
        errorIndicatorColor = MaterialTheme.colorScheme.error
    )
}

@Composable
fun UserTypeToggle(
    selectedType: String,
    onTypeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        Button(
            onClick = { onTypeSelected("Employee") },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedType == "Employee") NestBlue else NestLightBackground,
                contentColor = if (selectedType == "Employee") Color.White else NestBlue
            ),
            border = BorderStroke(1.dp, NestBlue),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = if (selectedType == "Employee") 4.dp else 0.dp)
        ) {
            Text("Employee")
        }
        OutlinedButton(
            onClick = { onTypeSelected("Employer") },
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, NestBlue),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (selectedType == "Employer") NestBlue else NestLightBackground,
                contentColor = if (selectedType == "Employer") Color.White else NestBlue
            )
        ) {
            Text("Employer")
        }
    }
}

@Preview(showBackground = true, device = "id:pixel_4")
@Composable
fun SignUpScreenPreview() {
    SignUpScreen(
        onSignUpSuccess = {}
    )
}