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

// Updated EditProfileUiState to include all Company model fields
data class EditProfileUiState(
    val name: String = "",
    val description: String = "",
    val industry: String = "",
    val location: String = "",
    val website: String = "",
    val founded: String = "",
    val employeeCount: String = "",
    val specialties: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

class CompanyViewModel(private val repository: CompanyRepository) : ViewModel() {

    // --- Original state for displaying profiles (Keep this for other screens) ---
    private val _company = MutableStateFlow<Company?>(null)
    val company: StateFlow<Company?> = _company

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    // --- State for the edit screen ---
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
                val reviewList = repository.getCompanyReviews(companyId)
                _reviews.value = reviewList
                println("ViewModel: Loaded ${reviewList.size} reviews")
            } catch (e: Exception) {
                println("ViewModel: Error loading reviews: ${e.message}")
                _reviews.value = emptyList()
            }
        }
    }

    // --- Updated loadProfileForEditing to include all fields ---
    fun loadProfileForEditing(companyId: String) {
        companyIdForEdit = companyId
        _editProfileUiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val companyToEdit = repository.getCompanyById(companyId)
                companyToEdit?.let { company ->
                    _editProfileUiState.update {
                        it.copy(
                            name = company.name,
                            description = company.description,
                            industry = company.industry ?: "",
                            location = company.location ?: "",
                            founded = company.founded ?: "",
                            employeeCount = company.employeeCount ?: "",
                            specialties = company.specialties ?: "",
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _editProfileUiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Failed to load profile: ${e.message}"
                    )
                }
            }
        }
    }

    // --- UI Change Functions ---
    fun onNameChange(newName: String) {
        _editProfileUiState.update { it.copy(name = newName) }
    }

    fun onDescriptionChange(newDescription: String) {
        _editProfileUiState.update { it.copy(description = newDescription) }
    }

    fun onIndustryChange(newIndustry: String) {
        _editProfileUiState.update { it.copy(industry = newIndustry) }
    }

    fun onLocationChange(newLocation: String) {
        _editProfileUiState.update { it.copy(location = newLocation) }
    }

    fun onFoundedChange(newFounded: String) {
        _editProfileUiState.update { it.copy(founded = newFounded) }
    }

    fun onEmployeeCountChange(newEmployeeCount: String) {
        _editProfileUiState.update { it.copy(employeeCount = newEmployeeCount) }
    }

    fun onSpecialtiesChange(newSpecialties: String) {
        _editProfileUiState.update { it.copy(specialties = newSpecialties) }
    }

    // --- Updated saveProfile to handle all fields ---
    fun saveProfile() {
        val currentState = _editProfileUiState.value
        val companyId = companyIdForEdit ?: return

        viewModelScope.launch {
            try {
                _editProfileUiState.update { it.copy(isSaving = true) }

                val updatedCompany = Company(
                    id = companyId,
                    name = currentState.name,
                    description = currentState.description,
                    industry = currentState.industry,
                    location = currentState.location,
                    founded = currentState.founded,
                    employeeCount = currentState.employeeCount,
                    specialties = currentState.specialties,
                    userType = "Employer"
                )

                repository.updateCompany(updatedCompany)  // ✅ Firestore update

                // ✅ also update local states so UI refreshes instantly
                _company.value = updatedCompany
                _editProfileUiState.update { it.copy(isSaving = false) }

            } catch (e: Exception) {
                _editProfileUiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "Failed to save: ${e.message}"
                    )
                }
            }
        }
    }

    // --- Helper function to clear any error messages ---
    fun clearError() {
        _editProfileUiState.update { it.copy(errorMessage = null) }
    }
}