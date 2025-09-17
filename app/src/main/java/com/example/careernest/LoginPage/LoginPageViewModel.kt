package com.example.careernest.LoginPage

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

data class LoginPageUiState(
    val username: String = "",
    val password: String = "",
    val userType: String = "Employee",

    val isLoading: Boolean = false,         // To show a loading spinner
    val errorMessage: String? = null,       // To show an error message
    val isLoginSuccessful: Boolean = false  // To trigger navigation
)

class LoginPageViewModel : ViewModel(){
    var uiState by mutableStateOf(LoginPageUiState())
        private set

    // Get an instance of the Firebase Authentication service
    private val auth: FirebaseAuth = Firebase.auth

    fun onUsernameChange(newUsername: String){
        uiState = uiState.copy(username = newUsername, errorMessage = null)
    }

    fun onPasswordChange(newPassword: String) {
        uiState = uiState.copy(password = newPassword, errorMessage = null)
    }

    fun onUserTypeChange(newUserType: String) {
        uiState = uiState.copy(userType = newUserType, errorMessage = null)
    }

    fun onLoginClicked() {
        // Are both username and password filled
        if (uiState.username.isBlank() || uiState.password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email and password cannot be empty.")
            return
        }


        uiState = uiState.copy(isLoading = true, errorMessage = null)


        val username = uiState.username
        val password = uiState.password
        val userType = uiState.userType

        viewModelScope.launch {
            try {
                // --- 4. Call Firebase to Sign In ---
                // Firebase Auth uses email, so we use the 'username' field as the email.
                auth.signInWithEmailAndPassword(uiState.username, uiState.password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            // --- 5. Handle Success ---
                            // Login was successful, update the state to trigger navigation.
                            uiState = uiState.copy(isLoading = false, isLoginSuccessful = true)
                            println("Login successful! User: ${auth.currentUser?.email}")

                        } else {
                            // --- 6. Handle Failure ---
                            // If sign in fails, display a message to the user.
                            uiState = uiState.copy(
                                isLoading = false,
                                errorMessage = task.exception?.message ?: "An unknown error occurred."
                            )
                            println("Login failed: ${task.exception?.message}")
                        }
                    }
            } catch (e: Exception) {
                // Handle potential exceptions from the coroutine itself
                uiState = uiState.copy(isLoading = false, errorMessage = e.message)
            }
        }
    }

    /**
     * Call this from your UI after the successful login has been handled
     * (e.g., after navigating to the next screen).
     */
    fun onLoginHandled() {
        uiState = uiState.copy(isLoginSuccessful = false, errorMessage = null)
    }
}
