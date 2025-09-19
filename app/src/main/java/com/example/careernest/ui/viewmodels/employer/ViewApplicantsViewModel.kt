package com.example.careernest.ui.viewmodels.employer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Application
import com.example.careernest.data.model.ApplicationStatus
import com.example.careernest.data.model.Job
import com.example.careernest.data.model.User
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.UserRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ApplicationWithUserDetails(
    val application: Application,
    val user: User?,
    val job: Job?
)

data class ViewApplicantsUiState(
    val applications: List<ApplicationWithUserDetails> = emptyList(),
    val job: Job? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedTab: Int = 0 // 0: All, 1: Pending, 2: Successful, 3: Cancelled
)

class ViewApplicantsViewModel(
    private val applicationRepository: ApplicationRepository,
    private val jobRepository: JobRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ViewApplicantsUiState())
    val uiState: StateFlow<ViewApplicantsUiState> = _uiState.asStateFlow()

    private val _allApplications = MutableStateFlow<List<ApplicationWithUserDetails>>(emptyList())

    val filteredApplications: StateFlow<List<ApplicationWithUserDetails>> =
        combine(_allApplications, _uiState) { applications, state ->
            when (state.selectedTab) {
                0 -> applications // All applications
                1 -> applications.filter { it.application.status == ApplicationStatus.PENDING }
                2 -> applications.filter { it.application.status == ApplicationStatus.SUCCESSFUL }
                3 -> applications.filter { it.application.status == ApplicationStatus.CANCELLED }
                else -> applications
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun loadApplicationsForJob(jobId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                // Load job details
                val job = jobRepository.getJobById(jobId)

                // Get all applications for this job
                val allApplications = applicationRepository.getApplicationsByJobId(jobId)

                // Load user details for each application
                val applicationsWithDetails = allApplications.map { application ->
                    val user = userRepository.getUser(application.userId)
                    ApplicationWithUserDetails(
                        application = application,
                        user = user,
                        job = job
                    )
                }

                _allApplications.value = applicationsWithDetails
                _uiState.value = _uiState.value.copy(
                    job = job,
                    isLoading = false
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load applications: ${e.message}"
                )
            }
        }
    }

    fun selectTab(tabIndex: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tabIndex)
    }

    fun updateApplicationStatus(applicationId: String, newStatus: ApplicationStatus) {
        viewModelScope.launch {
            try {
                applicationRepository.updateApplicationStatus(applicationId, newStatus)

                // Update the local state
                val updatedApplications = _allApplications.value.map { appWithDetails ->
                    if (appWithDetails.application.id == applicationId) {
                        appWithDetails.copy(
                            application = appWithDetails.application.copy(status = newStatus)
                        )
                    } else {
                        appWithDetails
                    }
                }
                _allApplications.value = updatedApplications

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to update application status: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}