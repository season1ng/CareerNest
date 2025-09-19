package com.example.careernest.ui.viewmodels.employee

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class PersonalInfoUiState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val homeLocation: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val emailError: String? = null,
    val isInitialized: Boolean = false
)

class PersonalInformationViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PersonalInfoUiState())
    val uiState: StateFlow<PersonalInfoUiState> = _uiState

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")

    fun updateFirstName(firstName: String) {
        _uiState.value = _uiState.value.copy(firstName = firstName)
    }

    fun updateLastName(lastName: String) {
        _uiState.value = _uiState.value.copy(lastName = lastName)
    }

    fun updateEmail(email: String) {
        val isValid = emailRegex.matches(email)
        _uiState.value = _uiState.value.copy(
            email = email,
            emailError = if (email.isNotEmpty() && !isValid) "Invalid email format" else null
        )
    }

    fun updatePhoneNumber(phoneNumber: String) {
        _uiState.value = _uiState.value.copy(phoneNumber = phoneNumber)
    }

    fun updateHomeLocation(homeLocation: String) {
        _uiState.value = _uiState.value.copy(homeLocation = homeLocation)
    }

    fun initializeFromUser(firstName: String, lastName: String, email: String, phoneNumber: String, homeLocation: String) {
        if (!_uiState.value.isInitialized) {
            _uiState.value = _uiState.value.copy(
                firstName = firstName,
                lastName = lastName,
                email = email,
                phoneNumber = phoneNumber,
                homeLocation = homeLocation,
                isInitialized = true
            )
        }
    }

    fun savePersonalInfo() {
        // Implement save logic here
        // You can save to local storage, send to API, etc.
    }
}