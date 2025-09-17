package com.example.careernest.ui.viewmodels

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.Firebase

/**
 * Data class to hold the state for the SignUp Screen.
 */
data class SignUpPageUiState(
    val username: String = "", // In Firebase, this will be the email
    val password: String = "",
    val confirmPassword: String = "",
    val userType: String = "Employee",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSignUpSuccessful: Boolean = false
)

/**
 * The ViewModel responsible for the business logic of the SignUp Screen.
 */
class SignUpPageViewModel : ViewModel() {

    var uiState by mutableStateOf(SignUpPageUiState())
        private set

    // Get an instance of the Firebase Authentication service
    private val auth: FirebaseAuth = Firebase.auth

    // --- Event Handlers (No changes here) ---

    fun onUsernameChange(username: String) {
        uiState = uiState.copy(username = username, errorMessage = null)
    }

    fun onPasswordChange(password: String) {
        uiState = uiState.copy(password = password, errorMessage = null)
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        uiState = uiState.copy(confirmPassword = confirmPassword, errorMessage = null)
    }

    fun onUserTypeChange(userType: String) {
        uiState = uiState.copy(userType = userType)
    }

    // --- THIS IS THE MODIFIED FUNCTION ---
    fun onSignUpClicked() {
        // --- 1. LOCAL VALIDATION ---
        if (uiState.username.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(uiState.username).matches()) {
            uiState = uiState.copy(errorMessage = "Please enter a valid email address.")
            return
        }
        if (uiState.password.length < 6) { // Firebase requires at least 6 characters
            uiState = uiState.copy(errorMessage = "Password must be at least 6 characters.")
            return
        }
        if (uiState.password != uiState.confirmPassword) {
            uiState = uiState.copy(errorMessage = "Passwords do not match.")
            return
        }

        // --- 2. START FIREBASE PROCESS ---

        // Set loading state to true to show the progress indicator in the UI
        uiState = uiState.copy(isLoading = true)

        // Use the username as the email for Firebase Auth
        auth.createUserWithEmailAndPassword(uiState.username, uiState.password)
            .addOnCompleteListener { task ->
                // This listener is called when the Firebase operation is complete

                if (task.isSuccessful) {
                    // Sign up success
                    Log.d("SignUpViewModel", "createUserWithEmail:success")
                    // You could also get the user object: val user = auth.currentUser

                    // TODO: Here you could save additional user info (like userType)
                    // to Firestore or Realtime Database.

                    // Update the UI state to trigger navigation
                    uiState = uiState.copy(isSignUpSuccessful = true, isLoading = false)

                } else {
                    // If sign up fails, display a message to the user.
                    Log.w("SignUpViewModel", "createUserWithEmail:failure", task.exception)

                    // Update the UI state with the error message from Firebase
                    uiState = uiState.copy(
                        errorMessage = task.exception?.message ?: "An unknown error occurred.",
                        isLoading = false
                    )
                }
            }
    }
}