package com.example.careernest.ui.viewmodels.employer

import android.os.Parcelable
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Job
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.JobRepository
import kotlinx.android.parcel.Parcelize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Parcelize
data class JobWithApplicantCount(
    val job: Job,
    val applicantCount: Int
) : Parcelable

@Parcelize
data class JobSelectionUiState(
    val jobsWithCounts: List<JobWithApplicantCount> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) : Parcelable

class JobSelectionViewModel(
    private val jobRepository: JobRepository,
    private val applicationRepository: ApplicationRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val uiState: StateFlow<JobSelectionUiState> =
        savedStateHandle.getStateFlow("jobSelectionState", JobSelectionUiState())

    val jobsWithCounts: StateFlow<List<JobWithApplicantCount>> =
        uiState.map { it.jobsWithCounts }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun loadJobsForEmployer(employerId: String) {
        // ** THE CORRECTED LOGIC **
        // The only condition we need is: Is the list of jobs currently empty?
        // On first load, it's empty. On recreation, it will be restored and NOT empty.
        if (uiState.value.jobsWithCounts.isNotEmpty()) {
            return // We have restored state, so don't reload.
        }

        viewModelScope.launch {
            // This now only runs on the very first load.
            updateState { it.copy(isLoading = true) }
            try {
                val jobs = jobRepository.getJobsByCompany(employerId)
                val jobIds = jobs.map { it.id }
                val allApplications = applicationRepository.getApplicationsByJobIds(jobIds)
                val applicationsByJobId = allApplications.groupBy { it.jobId }

                val jobsWithCounts = jobs.map { job ->
                    JobWithApplicantCount(
                        job = job,
                        applicantCount = applicationsByJobId[job.id]?.size ?: 0
                    )
                }.sortedByDescending { it.applicantCount }

                updateState { it.copy(jobsWithCounts = jobsWithCounts, isLoading = false) }
            } catch (e: Exception) {
                updateState { it.copy(isLoading = false, errorMessage = "Failed to load jobs.") }
            }
        }
    }

    private fun updateState(update: (JobSelectionUiState) -> JobSelectionUiState) {
        val currentState = uiState.value
        val newState = update(currentState)
        savedStateHandle["jobSelectionState"] = newState
    }

    fun clearError() {
        updateState { it.copy(errorMessage = null) }
    }
}

class JobSelectionViewModelFactory(
    private val jobRepository: JobRepository,
    private val applicationRepository: ApplicationRepository
) : AbstractSavedStateViewModelFactory() { // <-- MUST extend this

    override fun <T : ViewModel> create(
        key: String,
        modelClass: Class<T>,
        handle: SavedStateHandle // <-- System provides the handle
    ): T {
        if (modelClass.isAssignableFrom(JobSelectionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return JobSelectionViewModel(jobRepository, applicationRepository, handle) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}