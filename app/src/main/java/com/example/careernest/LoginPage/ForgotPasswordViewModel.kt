package com.example.careernest.LoginPage

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.auth
import com.google.firebase.Firebase

// State for this screen
data class ForgotPasswordUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val emailSentSuccessfully: Boolean = false
)

class ForgotPasswordViewModel : ViewModel() {

    var uiState by mutableStateOf(ForgotPasswordUiState())
        private set

    fun onEmailChange(email: String) {
        uiState = uiState.copy(email = email, errorMessage = null)
    }

    fun onSendResetLinkClick() {
        if (uiState.email.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email cannot be empty.")
            return
        }

        uiState = uiState.copy(isLoading = true)

        Firebase.auth.sendPasswordResetEmail(uiState.email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    uiState = uiState.copy(isLoading = false, emailSentSuccessfully = true)
                } else {
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = task.exception?.message ?: "An error occurred."
                    )
                }
            }
    }
}