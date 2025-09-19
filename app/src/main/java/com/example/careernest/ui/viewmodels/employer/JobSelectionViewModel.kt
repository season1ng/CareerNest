package com.example.careernest.ui.viewmodels.employer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Job
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.JobRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class JobWithApplicantCount(
    val job: Job,
    val applicantCount: Int
)

data class JobSelectionUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class JobSelectionViewModel(
    private val jobRepository: JobRepository,
    private val applicationRepository: ApplicationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JobSelectionUiState())
    val uiState: StateFlow<JobSelectionUiState> = _uiState.asStateFlow()

    private val _jobsWithCounts = MutableStateFlow<List<JobWithApplicantCount>>(emptyList())
    val jobsWithCounts: StateFlow<List<JobWithApplicantCount>> = _jobsWithCounts.asStateFlow()

    fun loadJobsForEmployer(employerId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                // Load all jobs for the employer
                val jobs = jobRepository.getJobs()

                // Get applicant count for each job
                val jobsWithCounts = jobs.map { job ->
                    val applications = applicationRepository.getApplicationsByJobId(job.id)
                    JobWithApplicantCount(
                        job = job,
                        applicantCount = applications.size
                    )
                }.sortedByDescending { it.applicantCount } // Sort by applicant count descending

                _jobsWithCounts.value = jobsWithCounts
                _uiState.value = _uiState.value.copy(isLoading = false)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load jobs: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

class JobSelectionViewModelFactory(
    private val jobRepository: JobRepository,
    private val applicationRepository: ApplicationRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JobSelectionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return JobSelectionViewModel(jobRepository, applicationRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}