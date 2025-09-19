package com.example.careernest.ui.viewmodels.employer

import androidx.lifecycle.SavedStateHandle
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

class CompanyViewModel(private val repository: CompanyRepository, private val savedStateHandle: SavedStateHandle) : ViewModel() {

    // --- Original state for displaying profiles (Keep this for other screens) ---
    private val _company = MutableStateFlow<Company?>(null)
    val company: StateFlow<Company?> = _company

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    private val _originalCompany = MutableStateFlow<Company?>(null)
    // --- State for the edit screen ---
    private val _editProfileUiState = MutableStateFlow(
        // ** THE "READ" STEP **
        // Initialize state by READING from the SavedStateHandle.
        // If a value exists, use it. Otherwise, use a default empty string.
        EditProfileUiState(
            name = savedStateHandle.get<String>("name") ?: "",
            description = savedStateHandle.get<String>("description") ?: "",
            industry = savedStateHandle.get<String>("industry") ?: "",
            location = savedStateHandle.get<String>("location") ?: "",
            founded = savedStateHandle.get<String>("founded") ?: "",
            employeeCount = savedStateHandle.get<String>("employeeCount") ?: "",
            specialties = savedStateHandle.get<String>("specialties") ?: ""
        )
    )
    val editProfileUiState = _editProfileUiState.asStateFlow()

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
        viewModelScope.launch {
            // Only load from repo if the fields are empty (i.e., not restored from saved state)
            if (_editProfileUiState.value.name.isEmpty()) {
                _editProfileUiState.value = _editProfileUiState.value.copy(isLoading = true)
                try {
                    val company = repository.getCompanyById(companyId)
                    _originalCompany.value = company
                    company?.let {
                        onNameChange(it.name)
                        onDescriptionChange(it.description)
                        onIndustryChange(it.industry ?: "")
                        onLocationChange(it.location ?: "")
                        onFoundedChange(it.founded.toString() ?: "")
                        onEmployeeCountChange(it.employeeCount.toString() ?: "")
                        onSpecialtiesChange(it.specialties ?: "")
                    }
                } catch (e: Exception) {
                    _editProfileUiState.value = _editProfileUiState.value.copy(errorMessage = "Failed to load profile.")
                } finally {
                    _editProfileUiState.value = _editProfileUiState.value.copy(isLoading = false)
                }
            }
        }
    }

    // --- UI Change Functions ---
    fun onNameChange(newName: String) {
        savedStateHandle["name"] = newName
        _editProfileUiState.update { it.copy(name = newName) }
    }

    fun onDescriptionChange(newDescription: String) {
        savedStateHandle["description"] = newDescription
        _editProfileUiState.update { it.copy(description = newDescription) }
    }

    fun onIndustryChange(newIndustry: String) {
        savedStateHandle["industry"] = newIndustry
        _editProfileUiState.update { it.copy(industry = newIndustry) }
    }

    fun onLocationChange(newLocation: String) {
        savedStateHandle["location"] = newLocation
        _editProfileUiState.update { it.copy(location = newLocation) }
    }

    fun onFoundedChange(newFounded: String) {
        savedStateHandle["founded"] = newFounded
        _editProfileUiState.update { it.copy(founded = newFounded) }
    }

    fun onEmployeeCountChange(newEmployeeCount: String) {
        savedStateHandle["employeeCount"] = newEmployeeCount
        _editProfileUiState.update { it.copy(employeeCount = newEmployeeCount) }
    }

    fun onSpecialtiesChange(newSpecialties: String) {
        savedStateHandle["specialties"] = newSpecialties
        _editProfileUiState.update { it.copy(specialties = newSpecialties) }
    }

    // --- Updated saveProfile to handle all fields ---
    fun saveProfile(onSaveComplete: () -> Unit) {
        val currentState = _editProfileUiState.value
        val originalData = _originalCompany.value

        if (currentState.isSaving || originalData == null) {
            return
        }
        viewModelScope.launch {
            _editProfileUiState.update { it.copy(isSaving = true) }
            try {
                val updatedCompany = originalData.copy(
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

                onSaveComplete()
                // ✅ also update local states so UI refreshes instantly}

            } catch (e: Exception) {
                _editProfileUiState.update {
                    it.copy(errorMessage = "Failed to save: ${e.message}")
                }
            } finally {
                _editProfileUiState.update { it.copy(isSaving = false) }
            }
        }
    }

    // --- Helper function to clear any error messages ---
    fun clearError() {
        _editProfileUiState.update { it.copy(errorMessage = null) }
    }
}