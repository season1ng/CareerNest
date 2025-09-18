package com.example.careernest.ui.viewmodels.employer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Company
import com.example.careernest.data.model.Review
import com.example.careernest.data.repository.CompanyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// This class will hold all the state needed for your EditProfileScreen.
// Putting it here keeps it co-located with the ViewModel that manages it.
data class EditProfileUiState(
    val name: String = "",
    val description: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false
)

class CompanyViewModel(private val repository: CompanyRepository) : ViewModel() {

    // --- Original state for displaying profiles (Keep this for other screens) ---
    private val _company = MutableStateFlow<Company?>(null)
    val company: StateFlow<Company?> = _company

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()


    // --- 2. ADD THIS NEW STATE FOR THE EDIT SCREEN ---
    // This state is separate and is used ONLY by your EditProfileScreen.
    private val _editProfileUiState = MutableStateFlow(EditProfileUiState())
    val editProfileUiState: StateFlow<EditProfileUiState> = _editProfileUiState.asStateFlow()

    private var companyIdForEdit: String? = null // To remember which company we are editing

    // --- Original functions (Keep these) ---
    fun loadCompany(id: String) = viewModelScope.launch {
        _company.value = repository.getCompanyById(id)
    }

    fun addOrUpdateCompany(company: Company) = viewModelScope.launch {
        if (_company.value == null) repository.addCompany(company)
        else repository.updateCompany(company)
        loadCompany(company.id)
    }

    fun loadReviews(companyId: String) {
        viewModelScope.launch {
            try {
                val reviewList = repository.getReviewsForCompany(companyId)
                _reviews.value = reviewList
                println("ViewModel: Loaded ${reviewList.size} reviews")
            } catch (e: Exception) {
                println("ViewModel: Error loading reviews: ${e.message}")
                _reviews.value = emptyList()
            }
        }
    }



    fun loadProfileForEditing(companyId: String) {
        companyIdForEdit = companyId
        _editProfileUiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val companyToEdit = repository.getCompanyById(companyId)
            companyToEdit?.let { company ->
                _editProfileUiState.update {
                    it.copy(
                        name = company.name,
                        description = company.description,
                        isLoading = false
                    )
                }
            }
        }
    }

    /**
     * Called by the UI when the user types in the name field.
     */
    fun onNameChange(newName: String) {
        _editProfileUiState.update { it.copy(name = newName) }
    }

    /**
     * Called by the UI when the user types in the description field.
     */
    fun onDescriptionChange(newDescription: String) {
        _editProfileUiState.update { it.copy(description = newDescription) }
    }

    /**
     * Saves the changes from the edit screen.
     */
    fun saveProfile() {
        val currentUiState = _editProfileUiState.value
        val companyId = companyIdForEdit ?: return // Safety check

        viewModelScope.launch {
            _editProfileUiState.update { it.copy(isSaving = true) }

            // We need the original rating and review count, so we fetch the original company again
            val originalCompany = repository.getCompanyById(companyId)

            val updatedCompany = Company(
                id = companyId,
                name = currentUiState.name,
                description = currentUiState.description,
                rating = originalCompany?.rating ?: 0.0f,
                reviewCount = originalCompany?.reviewCount ?: 0
            )

            repository.updateCompany(updatedCompany) // Directly call repository function
            _editProfileUiState.update { it.copy(isSaving = false) }
        }
    }
}
