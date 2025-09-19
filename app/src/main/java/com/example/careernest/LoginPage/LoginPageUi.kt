package com.example.careernest.LoginPage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.verticalScroll // <-- AND IMPORT THIS
import androidx.compose.foundation.rememberScrollState // <-- IMPORT THIS

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.careernest.R

// Define the colors to match the design for reusability
val NestBlue = Color(0xFF2C3E50)
val NestLightBackground = Color(0xFFFBFBFB)
val NestGrey = Color(0xFF7F8C8D)
val NestDarkGrey = Color(0xFF566573)


@Composable
fun LoginScreen(
    loginPageViewModel: LoginPageViewModel = viewModel(),
    onLoginSuccess: (userType: String) -> Unit,
    onCreateAccountClicked: () -> Unit = {},
    onForgotPasswordClicked: () -> Unit = {}
) {
    val uiState = loginPageViewModel.uiState

    if (uiState.isLoginSuccessful) {
        // LaunchedEffect prevents the navigation from being called multiple times
        LaunchedEffect(key1 = Unit) {
            // <<< CHANGE 3: Call the hoisted callback instead of navigating directly.
            onLoginSuccess(uiState.userType)
            loginPageViewModel.onLoginHandled() // Reset the login state in the ViewModel
        }
    }

    Surface(
        color = NestLightBackground,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top blue bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.15f) // Takes up 20% of the screen height
                    .background(NestBlue)
            )

            // Main content area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .weight(0.8f) // Takes up 80% of the screen height
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                // Logo
                Image(
                    painter = painterResource(id = R.drawable.career_nest), // Replace with your logo resource
                    contentDescription = "Nest Logo",
                    modifier = Modifier.size(100.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Slogan
                Text(
                    text = "Where careers are nurtured,\nsupported, and thrive.",
                    // fontFamily = FontFamily.Serif, // Uncomment when you add a custom serif font
                    color = NestDarkGrey,
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp,
                    lineHeight = 24.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                // "I am an..." Text
                Text(
                    text = "I am an...",
                    fontSize = 24.sp,
                    color = NestBlue,
                     fontFamily = FontFamily.Serif,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Employee/Employer Toggle
                UserTypeToggle(
                    selectedType = uiState.userType,
                    onTypeSelected = { loginPageViewModel.onUserTypeChange(it) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Username and Password Fields
                OutlinedTextField(
                    value = uiState.username,
                    onValueChange = { loginPageViewModel.onUsernameChange(it) },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.errorMessage != null, // --- CHANGE 3: Show error state
                    colors = TextFieldDefaults.colors(
                        // --- NEW LINES START HERE ---
                        focusedTextColor = Color.Black,    // Color of the text when the user is typing
                        unfocusedTextColor = Color.Black,  // Color of the text when the field is not focused
                        // --- NEW LINES END HERE ---

                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = NestBlue,
                        unfocusedIndicatorColor = NestGrey,
                        focusedLabelColor = NestBlue,
                        unfocusedLabelColor = NestGrey
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = { loginPageViewModel.onPasswordChange(it) },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.errorMessage != null, // --- CHANGE 3: Show error state
                    colors = TextFieldDefaults.colors(
                        // --- NEW LINES START HERE ---
                        focusedTextColor = Color.Black,    // Color of the text when the user is typing
                        unfocusedTextColor = Color.Black,  // Color of the text when the field is not focused
                        // --- NEW LINES END HERE ---

                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = NestBlue,
                        unfocusedIndicatorColor = NestGrey,
                        focusedLabelColor = NestBlue,
                        unfocusedLabelColor = NestGrey
                    )
                )

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Forgot Password / Create Account links
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onForgotPasswordClicked) {
                        Text("Forget password?", color = NestGrey)
                    }
                    TextButton(onClick = onCreateAccountClicked) {
                        Text("Create an account", color = NestGrey)
                    }
                }

                Spacer(modifier = Modifier.weight(1f)) // Pushes the login button to the bottom

                // Login Button
                Button(
                    onClick = { loginPageViewModel.onLoginClicked() },
                    enabled = !uiState.isLoading, // --- CHANGE 5: Disable button when loading
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NestBlue)
                ){
                if (uiState.isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            }
                else{
                    Text("Login", fontSize = 18.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.height(32.dp))
            }}
        }
    }
}

@Composable
fun UserTypeToggle(selectedType: String, onTypeSelected: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // Employee Button
        Button(
            onClick = { onTypeSelected("Employee") },
            shape = RoundedCornerShape(50), // Fully rounded
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedType == "Employee") NestBlue else NestLightBackground,
                contentColor = if (selectedType == "Employee") Color.White else NestBlue
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = if (selectedType == "Employee") 4.dp else 0.dp)
        ) {
            Text("Employee")
        }

        // Employer Button
        OutlinedButton(
            onClick = { onTypeSelected("Employer") },
            shape = RoundedCornerShape(50), // Fully rounded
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


@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(
        onLoginSuccess = { userType -> /* In preview, do nothing */ },
        onCreateAccountClicked = {},
        onForgotPasswordClicked = {}
    )}