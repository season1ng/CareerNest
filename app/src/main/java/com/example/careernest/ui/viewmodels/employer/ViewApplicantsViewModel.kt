package com.example.careernest.ui.viewmodels.employer

import android.os.Parcel
import android.os.Parcelable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Application
import com.example.careernest.data.model.ApplicationStatus
import com.example.careernest.data.model.Job
import com.example.careernest.data.model.User
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.UserRepository
import kotlinx.android.parcel.Parcelize
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@Parcelize
data class ApplicationWithUserDetails(
    val application: Application,
    val user: User?,
    val job: Job?
) : Parcelable

@Parcelize
data class ViewApplicantsUiState(
    val applications: List<ApplicationWithUserDetails> = emptyList(),
    val job: Job? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedTab: Int = 0 // 0: All, 1: Pending, 2: Successful, 3: Cancelled
) : Parcelable

class ViewApplicantsViewModel(
    private val applicationRepository: ApplicationRepository,
    private val jobRepository: JobRepository,
    private val userRepository: UserRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // --- The SINGLE SOURCE OF TRUTH for the entire screen ---
    val uiState: StateFlow<ViewApplicantsUiState> =
        savedStateHandle.getStateFlow("viewApplicantsState", ViewApplicantsUiState())

    // --- REMOVED the extra _uiState and _allApplications MutableStateFlows ---

    // The filtered list is now correctly derived from the single uiState Flow
    val filteredApplications: StateFlow<List<ApplicationWithUserDetails>> =
        uiState.map { state ->
            when (state.selectedTab) {
                0 -> state.applications
                1 -> state.applications.filter { it.application.status == ApplicationStatus.PENDING }
                2 -> state.applications.filter { it.application.status == ApplicationStatus.SUCCESSFUL }
                3 -> state.applications.filter { it.application.status == ApplicationStatus.CANCELLED }
                else -> state.applications
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private var loadedJobId: String? = savedStateHandle["loadedJobId"]

    fun loadApplicationsForJob(jobId: String) {
        if (jobId == loadedJobId && uiState.value.applications.isNotEmpty()) {
            return // We have the correct data, do nothing.
        }

        viewModelScope.launch {
            updateState { ViewApplicantsUiState(isLoading = true) }
            loadedJobId = jobId
            savedStateHandle["loadedJobId"] = jobId
            try {
                // Using the efficient N+1 fix from before
                val job = jobRepository.getJobById(jobId)
                val applications = applicationRepository.getApplicationsByJobId(jobId)
                val applicationsWithDetails = if (applications.isNotEmpty()) {
                    val userIds = applications.map { it.userId }.distinct()
                    val users = userRepository.getUsersByIds(userIds)
                    val userMap = users.associateBy { it.id }
                    applications.map { application ->
                        ApplicationWithUserDetails(application, userMap[application.userId], job)
                    }
                } else { emptyList() }

                updateState {
                    it.copy(job = job, applications = applicationsWithDetails, isLoading = false)
                }
            } catch (e: Exception) {
                updateState { it.copy(isLoading = false, errorMessage = "Failed to load applications: ${e.message}") }
            }
        }
    }

    // --- THIS IS THE CORRECTED TAB SELECTION FUNCTION ---
    fun selectTab(tabIndex: Int) {
        // This now reads the current state from the handle, updates the tab,
        // and writes the new state back to the handle.
        updateState { it.copy(selectedTab = tabIndex) }
    }

    fun updateApplicationStatus(applicationId: String, newStatus: ApplicationStatus) {
        viewModelScope.launch {
            try {
                applicationRepository.updateApplicationStatus(applicationId, newStatus)
                val updatedApplications = uiState.value.applications.map { appWithDetails ->
                    if (appWithDetails.application.id == applicationId) {
                        appWithDetails.copy(application = appWithDetails.application.copy(status = newStatus))
                    } else { appWithDetails }
                }
                updateState { it.copy(applications = updatedApplications) }
            } catch (e: Exception) {
                updateState { it.copy(errorMessage = "Failed to update status: ${e.message}") }
            }
        }
    }

    // A single, reusable helper function to update our source of truth
    private fun updateState(update: (ViewApplicantsUiState) -> ViewApplicantsUiState) {
        val currentState = uiState.value
        val newState = update(currentState)
        savedStateHandle["viewApplicantsState"] = newState
    }

    fun clearError() {
        updateState { it.copy(errorMessage = null) }
    }
}