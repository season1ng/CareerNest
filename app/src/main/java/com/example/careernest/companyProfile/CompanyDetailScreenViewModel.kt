package com.example.careernest.companyProfile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Company // Your Company data model
import com.example.careernest.data.repository.CompanyRepository // Your repository interface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The state holder for the CompanyDetailScreen.
 * It contains all the information the UI needs to display at any given moment.
 */
data class CompanyDetailUiState(
    // We will hold the entire Company object instead of individual fields.
    // It's nullable because it won't have a value until it's loaded from Firebase.
    val company: Company? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * The ViewModel for the CompanyDetailScreen.
 * Its job is to take a companyId, use the repository to fetch the corresponding
 * data from Firebase, and manage the UI state.
 */
class CompanyViewModel(
    private val companyRepository: CompanyRepository // Dependency
) : ViewModel() {

    // Private, mutable state that only the ViewModel can modify.
    private val _uiState = MutableStateFlow(CompanyDetailUiState())
    // Public, read-only state that the UI can observe for changes.
    val uiState = _uiState.asStateFlow()

    /**
     * This is the main function the UI will call.
     * It launches a coroutine to fetch the company details from the repository
     * using the provided companyId.
     */
    fun loadCompanyDetails(companyId: String) {
        // Set the loading state to true immediately. The UI will show a spinner.
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                // Fetch the company data through the repository layer.
                val companyDetails = companyRepository.getCompanyById(companyId)

                // On success, update the state with the fetched company data
                // and set loading to false.
                _uiState.update {
                    it.copy(company = companyDetails, isLoading = false)
                }
                Log.d("CompanyViewModel", "Successfully loaded company: ${companyDetails?.name}")

            } catch (e: Exception) {
                // On failure, clear any old data, set an error message,
                // and set loading to false.
                _uiState.update {
                    it.copy(
                        company = null,
                        isLoading = false,
                        errorMessage = "Failed to load company details."
                    )
                }
                Log.e("CompanyViewModel", "Error loading company details for ID: $companyId", e)
            }
        }
    }
}


/**
 * A Factory is required to create an instance of CompanyViewModel
 * because its constructor requires a CompanyRepository.
 */
@Suppress("UNCHECKED_CAST")
class CompanyViewModelFactory(
    private val companyRepository: CompanyRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CompanyViewModel::class.java)) {
            return CompanyViewModel(companyRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}