package com.example.careernest.LoginPage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
    // <<< CHANGE 1: Use the real ViewModel
    signUpViewModel: SignUpPageViewModel = viewModel(),
    onSignUpSuccess: () -> Unit = {},
    onBackToLoginClicked: () -> Unit = {}
) {
    // <<< CHANGE 2: Get the state from the ViewModel
    val uiState = signUpViewModel.uiState

    if (uiState.isSignUpSuccessful) {
        // This effect will run once when isSignUpSuccessful becomes true
        LaunchedEffect(key1 = Unit) {
            onSignUpSuccess() // Signal to the NavGraph to navigate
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.85f)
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

                // <<< CHANGE 3: Connect fields to the ViewModel's state and events
                OutlinedTextField(
                    value = uiState.username,
                    onValueChange = { signUpViewModel.onUsernameChange(it) },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.errorMessage != null, // Show error state
                    colors = customTextFieldColors()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = uiState.password,
                    onValueChange = { signUpViewModel.onPasswordChange(it) },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    isError = uiState.errorMessage != null, // Show error state
                    colors = customTextFieldColors()
                )
                Text(
                    text = "*Password must contain alphabets and numbers.",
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
                    isError = uiState.errorMessage != null, // Show error state
                    colors = customTextFieldColors()
                )

                // <<< CHANGE 4: Conditionally display the error message from the ViewModel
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
                Spacer(modifier = Modifier.weight(1f))

                // <<< CHANGE 5: Call the ViewModel's onSignUpClicked function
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
        // Make the border red when isError = true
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

// <<< CHANGE 4: Added the Preview function
@Preview(showBackground = true, device = "id:pixel_4")
@Composable
fun SignUpScreenPreview() {
    SignUpScreen(
        onSignUpSuccess = {} // Provide an empty lambda for the preview
    )
}