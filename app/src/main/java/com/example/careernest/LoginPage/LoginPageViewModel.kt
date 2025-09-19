package com.example.careernest.LoginPage

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.careernest.data.model.Company
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
//import com.google.firebase.firestore.auth.User
import com.example.careernest.data.model.User
import com.google.firebase.firestore.firestore // <-- FIX 1: Import firestore
import com.google.firebase.Firebase

data class LoginPageUiState(
    val username: String = "",
    val password: String = "",
    val userType: String = "Employee",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccessful: Boolean = false
)

class LoginPageViewModel : ViewModel() {
    var uiState by mutableStateOf(LoginPageUiState())
        private set

    private val auth: FirebaseAuth = Firebase.auth
    private val db = Firebase.firestore // <-- FIX 1: Define the 'db' variable for Firestore

    fun onUsernameChange(newUsername: String) {
        uiState = uiState.copy(username = newUsername, errorMessage = null)
    }

    fun onPasswordChange(newPassword: String) {
        uiState = uiState.copy(password = newPassword, errorMessage = null)
    }

    fun onUserTypeChange(newUserType: String) {
        uiState = uiState.copy(userType = newUserType, errorMessage = null)
    }

    fun onLoginClicked() {
        if (uiState.username.isBlank() || uiState.password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Email and password cannot be empty.")
            return
        }

        uiState = uiState.copy(isLoading = true)

        auth.signInWithEmailAndPassword(uiState.username, uiState.password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("LoginVM", "Authentication successful.")

                    val firebaseUser = auth.currentUser
                    if (firebaseUser != null) {
                        val collectionName = if (uiState.userType == "Employee") "users" else "companies"
                        db.collection(collectionName).document(firebaseUser.uid).get()
                            .addOnSuccessListener { document ->
                                if (document != null && document.exists()) {
                                    if (uiState.userType == "Employer") {
                                        val companyProfile = document.toObject(Company::class.java)
                                        if (companyProfile?.userType == "Employer") {
                                            uiState = uiState.copy(isLoginSuccessful = true, isLoading = false)
                                        } else {
                                            auth.signOut()
                                            uiState = uiState.copy(errorMessage = "Incorrect user type selected.", isLoading = false)
                                        }
                                    } else {
                                        val userProfile = document.toObject(User::class.java)
                                        if (userProfile?.userType == uiState.userType) {
                                            uiState = uiState.copy(isLoginSuccessful = true, isLoading = false)
                                        } else {
                                            auth.signOut()
                                            uiState = uiState.copy(errorMessage = "Incorrect user type selected.", isLoading = false)
                                        }
                                    }
                                } else {
                                    Log.w("LoginVM", "User authenticated but profile not found in Firestore.")
                                    auth.signOut()
                                    uiState = uiState.copy(errorMessage = "User profile not found.", isLoading = false)
                                }
                            }
                            .addOnFailureListener { exception ->
                                Log.e("LoginVM", "Failed to fetch user profile.", exception)
                                auth.signOut()
                                uiState = uiState.copy(errorMessage = "Could not verify user role.", isLoading = false)
                            }
                    }
                } else {
                    Log.w("LoginVM", "Authentication failed.", task.exception)
                    uiState = uiState.copy(
                        errorMessage = task.exception?.message ?: "Login failed.",
                        isLoading = false
                    )
                }
            }
    } // <-- This brace correctly closes onLoginClicked

    /**
     * Call this from your UI after the successful login has been handled
     * (e.g., after navigating to the next screen).
     */
    fun onLoginHandled() {
        uiState = uiState.copy(isLoginSuccessful = false, errorMessage = null)
    }

} // <-- FIX 3: This brace correctly closes the LoginPageViewModel class