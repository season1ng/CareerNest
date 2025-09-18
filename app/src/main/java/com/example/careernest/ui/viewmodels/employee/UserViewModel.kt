package com.example.careernest.ui.viewmodels.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.auth.AuthManager
import com.example.careernest.data.model.User
import com.example.careernest.data.repository.FirebaseUserRepository
import com.example.careernest.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class UserViewModel(
    private val userRepository: UserRepository,
    private val authManager: AuthManager
) : ViewModel() {

    private val _user = MutableStateFlow(User())
    private val currentUserId: String = authManager.getCurrentUserId() ?: authManager.getMockUserId()

    val user: StateFlow<User> = userRepository.getUserFlow(currentUserId)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _formState = MutableStateFlow(FormState())
    val formState: StateFlow<FormState> = _formState.asStateFlow()

    init {
        viewModelScope.launch {
            _isLoading.value = true // Indicate initial loading
            userRepository.getUserFlow(currentUserId)
                .onStart { _isLoading.value = true } // Also can be set here
                .catch { e ->
                    _errorMessage.value = "Failed to load user data: ${e.message}"
                    _isLoading.value = false
                }
                .collect { R_user -> // Renamed to avoid confusion with the val user
                    _user.value = R_user // Update internal _user if needed
                    _isLoading.value = false // Data received
                    // If initializing formState based on user data:
                    // initializeForm(R_user.firstName, R_user.lastName, ...)
                }
        }
    }

    fun initializeForm(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        homeLocation: String
    ) {
        _formState.value = FormState(
            firstName = firstName,
            lastName = lastName,
            email = email,
            phoneNumber = phoneNumber,
            homeLocation = homeLocation
        )
    }

    fun updateFormField(fieldName: String, value: String) {
        _formState.value = when (fieldName) {
            "firstName" -> _formState.value.copy(firstName = value)
            "lastName" -> _formState.value.copy(lastName = value)
            "email" -> _formState.value.copy(email = value)
            "phoneNumber" -> _formState.value.copy(phoneNumber = value)
            "homeLocation" -> _formState.value.copy(homeLocation = value)
            else -> _formState.value
        }
    }

    fun updateUser(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        homeLocation: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val currentUserData = user.value
                val updatedUser = currentUserData.copy(
                    id = currentUserId,
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phoneNumber = phoneNumber,
                    homeLocation = homeLocation
                )

                userRepository.updateUser(updatedUser)

                _formState.value = FormState(
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phoneNumber = phoneNumber,
                    homeLocation = homeLocation
                )
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update user: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createUserProfile(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        homeLocation: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val newUser = User(
                    id = currentUserId,
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phoneNumber = phoneNumber,
                    homeLocation = homeLocation,
                    profilePictureUrl = "",
                    pendingApplications = 0,
                    successfulApplications = 0,
                    cancelledApplications = 0
                )

                userRepository.createUser(newUser)

                _formState.value = FormState(
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phoneNumber = phoneNumber,
                    homeLocation = homeLocation
                )
            } catch (e: Exception) {
                _errorMessage.value = "Failed to create user profile: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}

data class FormState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val homeLocation: String = ""
)