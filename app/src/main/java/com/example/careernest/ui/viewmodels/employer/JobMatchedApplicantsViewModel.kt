package com.example.careernest.ui.viewmodels.employer

import android.os.Parcelable
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Application
import com.example.careernest.data.model.Job
import com.example.careernest.data.model.User
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.UserRepository
import kotlinx.android.parcel.Parcelize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Parcelize
data class MatchedApplicationWithUserDetails(
    val application: Application,
    val user: User?,
    val matchScore: Int
) : Parcelable

@Parcelize
data class JobMatchedApplicantsUiState(
    val job: Job? = null,
    val matchedApplicants: List<MatchedApplicationWithUserDetails> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) : Parcelable

class JobMatchedApplicantsViewModel(
    private val applicationRepository: ApplicationRepository,
    private val jobRepository: JobRepository,
    private val userRepository: UserRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    val uiState: StateFlow<JobMatchedApplicantsUiState> =
        savedStateHandle.getStateFlow("matchedApplicantsState", JobMatchedApplicantsUiState())

    // The list of applicants is now derived directly from the single uiState Flow
    val matchedApplicants: StateFlow<List<MatchedApplicationWithUserDetails>> =
        uiState.map { it.matchedApplicants }
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private var loadedJobId: String? = savedStateHandle["loadedJobId"]

    fun loadMatchedApplicantsForJob(jobId: String) {
        // Only load if the requested jobId is DIFFERENT from the one we've already loaded.
        if (jobId == loadedJobId && uiState.value.matchedApplicants.isNotEmpty()) {
            return
        }

        viewModelScope.launch {
            // Immediately clear old data and show a loading state.
            updateState { JobMatchedApplicantsUiState(isLoading = true) }
            loadedJobId = jobId
            savedStateHandle["loadedJobId"] = jobId

            try {
                // EFFICIENT DATA LOADING (N+1 FIX)
                val job = jobRepository.getJobById(jobId)
                val applications = applicationRepository.getApplicationsByJobId(jobId)

                val applicantsWithDetails = if (applications.isNotEmpty()) {
                    val userIds = applications.map { it.userId }.distinct()
                    // Fetch all users in ONE query
                    val users = userRepository.getUsersByIds(userIds)
                    val userMap = users.associateBy { it.id }

                    // Map and calculate scores in memory (fast)
                    applications.map { application ->
                        val user = userMap[application.userId]
                        val matchScore = calculateMatchScore(job, user)
                        MatchedApplicationWithUserDetails(application, user, matchScore)
                    }.sortedByDescending { it.matchScore } // Sort after mapping
                } else {
                    emptyList()
                }

                updateState {
                    it.copy(
                        job = job,
                        matchedApplicants = applicantsWithDetails,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                updateState {
                    it.copy(isLoading = false, errorMessage = "Failed to load matched applicants: ${e.message}")
                }
            }
        }
    }

    private fun calculateMatchScore(job: Job?, user: User?): Int {
        if (job == null || user == null) return 0

        var score = 0
        var totalCriteria = 0

        // Match based on job type preference
        if (!user.jobPreferences.isNullOrEmpty()) {
            totalCriteria++
            val jobPrefs = user.jobPreferences!!.lowercase()
            val jobType = job.type.lowercase()
            val jobTitle = job.title.lowercase()

            if (jobPrefs.contains(jobType) || jobPrefs.contains(jobTitle) ||
                jobTitle.contains(jobPrefs) || jobType.contains(jobPrefs)) {
                score += 30
            }
        }

        // Match based on location
        if (!user.homeLocation.isNullOrEmpty()) {
            totalCriteria++
            val userLocation = user.homeLocation!!.lowercase()
            val jobLocation = job.location.lowercase()

            if (userLocation.contains(jobLocation) || jobLocation.contains(userLocation)) {
                score += 25
            } else if (extractCity(userLocation) == extractCity(jobLocation)) {
                score += 15
            }
        }

        // Match based on skills (if available)
        if (!user.skills.isNullOrEmpty()) {
            totalCriteria++
            val userSkills = user.skills!!.lowercase()
            val jobTitle = job.title.lowercase()
            val jobDescription = job.description.lowercase()

            // Check if any skills mentioned in job title or description
            val skillWords = userSkills.split(",", ";", "\n").map { it.trim() }
            val skillMatches = skillWords.count { skill ->
                skill.isNotEmpty() && (jobTitle.contains(skill) || jobDescription.contains(skill))
            }

            if (skillMatches > 0) {
                score += minOf(25, skillMatches * 5) // Max 25 points for skills
            }
        }

        // Match based on experience level (using application history as proxy)
        totalCriteria++
        val totalApplications = user.pendingApplications + user.successfulApplications + user.cancelledApplications
        val successRate = if (totalApplications > 0) {
            (user.successfulApplications.toFloat() / totalApplications) * 100
        } else {
            50f // Neutral score for new users
        }

        when {
            successRate >= 70 -> score += 20
            successRate >= 50 -> score += 15
            successRate >= 30 -> score += 10
            else -> score += 5
        }

        // Calculate final percentage
        return if (totalCriteria > 0) {
            minOf(100, (score * 100) / (totalCriteria * 25)) // Normalize to percentage
        } else {
            50 // Default score if no criteria available
        }
    }
    private fun updateState(update: (JobMatchedApplicantsUiState) -> JobMatchedApplicantsUiState) {
        val currentState = uiState.value
        val newState = update(currentState)
        savedStateHandle["matchedApplicantsState"] = newState
    }

    private fun extractCity(location: String): String {
        // Simple city extraction - take the first part before comma
        return location.split(",").firstOrNull()?.trim()?.lowercase() ?: location
    }

    fun clearError() {
        updateState { it.copy(errorMessage = null) }
    }
}

class JobMatchedApplicantsViewModelFactory(
    private val applicationRepository: ApplicationRepository,
    private val jobRepository: JobRepository,
    private val userRepository: UserRepository
) : AbstractSavedStateViewModelFactory() { // <-- MUST extend this class

    override fun <T : ViewModel> create(
        key: String,
        modelClass: Class<T>,
        handle: SavedStateHandle // <-- The system PROVIDES the handle here
    ): T {
        if (modelClass.isAssignableFrom(JobMatchedApplicantsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            // Pass the system-provided handle to your ViewModel
            return JobMatchedApplicantsViewModel(
                applicationRepository,
                jobRepository,
                userRepository,
                handle // <-- Pass the handle
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}