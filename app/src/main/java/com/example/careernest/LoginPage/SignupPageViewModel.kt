package com.example.careernest.ui.viewmodels

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.careernest.data.model.Company
import com.example.careernest.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore // Import firestore
import com.google.firebase.Firebase

/**
 * Data class to hold the state for the SignUp Screen.
 */
data class SignUpPageUiState(
    // Existing fields
    val username: String = "", // Email
    val password: String = "",
    val confirmPassword: String = "",

    // --- 1. ADD NEW STATE PROPERTIES FOR THE NEW FIELDS ---
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val homeLocation: String = "",
    // ---------------------------------------------------

    // Existing fields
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

    private val auth: FirebaseAuth = Firebase.auth
    private val db = Firebase.firestore // Get an instance of the Firestore database

    // --- EXISTING EVENT HANDLERS ---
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

    // --- 2. ADD NEW EVENT HANDLERS FOR THE NEW FIELDS ---
    fun onFirstNameChange(firstName: String) {
        uiState = uiState.copy(firstName = firstName, errorMessage = null)
    }
    fun onLastNameChange(lastName: String) {
        uiState = uiState.copy(lastName = lastName, errorMessage = null)
    }
    fun onPhoneNumberChange(phoneNumber: String) {
        uiState = uiState.copy(phoneNumber = phoneNumber, errorMessage = null)
    }
    fun onHomeLocationChange(homeLocation: String) {
        uiState = uiState.copy(homeLocation = homeLocation, errorMessage = null)
    }
    // ----------------------------------------------------

    fun onSignUpClicked() {
        // --- VALIDATION (Updated with a check for names) ---
        if (uiState.firstName.isBlank() || uiState.lastName.isBlank()) {
            uiState = uiState.copy(errorMessage = "First and last name cannot be empty.")
            return
        }
        if (uiState.username.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(uiState.username).matches()) {
            uiState = uiState.copy(errorMessage = "Please enter a valid email address.")
            return
        }
        if (uiState.password.length < 6) {
            uiState = uiState.copy(errorMessage = "Password must be at least 6 characters.")
            return
        }
        if (uiState.password != uiState.confirmPassword) {
            uiState = uiState.copy(errorMessage = "Passwords do not match.")
            return
        }

        uiState = uiState.copy(isLoading = true)

        auth.createUserWithEmailAndPassword(uiState.username, uiState.password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    if (firebaseUser != null) {
                        if (uiState.userType == "Employee") {
                            // --- 3. UPDATE THE USER OBJECT WITH THE NEW DATA --
                            val newUser = User(
                                id = firebaseUser.uid,
                                email = uiState.username,
                                userType = uiState.userType,
                                firstName = uiState.firstName,
                                lastName = uiState.lastName,
                                phoneNumber = uiState.phoneNumber,
                                homeLocation = uiState.homeLocation
                            )
                            // ---------------------------------------------------

                            db.collection("users").document(firebaseUser.uid)
                                .set(newUser)
                                .addOnSuccessListener {
                                    Log.d("SignUpVM", "User profile with all details created.")
                                    uiState =
                                        uiState.copy(isSignUpSuccessful = true, isLoading = false)
                                }
                                .addOnFailureListener { e ->
                                    Log.w("SignUpVM", "Error creating user profile", e)
                                    uiState = uiState.copy(
                                        errorMessage = "Could not save user profile.",
                                        isLoading = false
                                    )
                                }
                        } else if (uiState.userType == "Employer") {
                            // --- Store Employer as Company in "companies" collection ---
                            val newCompany = Company(
                                id = firebaseUser.uid,
                                email = uiState.username,
                                name = "${uiState.firstName},",
                                industry = " ${uiState.lastName}", // or ask company name separately
                                location = uiState.homeLocation,
                                userType = uiState.userType,
                                phoneNumber = uiState.phoneNumber,
                                description = "",
                                logoUrl = ""
                            )
                            db.collection("companies").document(firebaseUser.uid)
                                .set(newCompany)
                                .addOnSuccessListener {
                                    Log.d("SignUpVM", "Company profile created.")
                                    uiState = uiState.copy(isSignUpSuccessful = true, isLoading = false)
                                }
                                .addOnFailureListener { e ->
                                    Log.w("SignUpVM", "Error creating company profile", e)
                                    uiState = uiState.copy(errorMessage = "Could not save company profile.", isLoading = false)
                                }
                        }
                    }
                } else {
                    Log.w("SignUpViewModel", "createUserWithEmail:failure", task.exception)
                    uiState = uiState.copy(
                        errorMessage = task.exception?.message ?: "An unknown error occurred.",
                        isLoading = false
                    )
                }
            }
    }
}