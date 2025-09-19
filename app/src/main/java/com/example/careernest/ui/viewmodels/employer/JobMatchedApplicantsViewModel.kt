package com.example.careernest.ui.viewmodels.employer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Application
import com.example.careernest.data.model.Job
import com.example.careernest.data.model.User
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MatchedApplicationWithUserDetails(
    val application: Application,
    val user: User?,
    val matchScore: Int
)

data class JobMatchedApplicantsUiState(
    val job: Job? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class JobMatchedApplicantsViewModel(
    private val applicationRepository: ApplicationRepository,
    private val jobRepository: JobRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JobMatchedApplicantsUiState())
    val uiState: StateFlow<JobMatchedApplicantsUiState> = _uiState.asStateFlow()

    private val _matchedApplicants = MutableStateFlow<List<MatchedApplicationWithUserDetails>>(emptyList())
    val matchedApplicants: StateFlow<List<MatchedApplicationWithUserDetails>> = _matchedApplicants.asStateFlow()

    fun loadMatchedApplicantsForJob(jobId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                // Load job details
                val job = jobRepository.getJobById(jobId)
                _uiState.value = _uiState.value.copy(job = job)

                // Load applications for the job
                val applications = applicationRepository.getApplicationsByJobId(jobId)

                // Load user details and calculate match scores
                val matchedApplicantsWithDetails = applications.mapNotNull { application ->
                    try {
                        val user = userRepository.getUser(application.userId)
                        val matchScore = calculateMatchScore(job, user)
                        MatchedApplicationWithUserDetails(
                            application = application,
                            user = user,
                            matchScore = matchScore
                        )
                    } catch (e: Exception) {
                        // If user not found, skip this application
                        null
                    }
                }.sortedByDescending { it.matchScore } // Sort by match score descending (best matches first)

                _matchedApplicants.value = matchedApplicantsWithDetails
                _uiState.value = _uiState.value.copy(isLoading = false)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load matched applicants: ${e.message}"
                )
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

    private fun extractCity(location: String): String {
        // Simple city extraction - take the first part before comma
        return location.split(",").firstOrNull()?.trim()?.lowercase() ?: location
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

class JobMatchedApplicantsViewModelFactory(
    private val applicationRepository: ApplicationRepository,
    private val jobRepository: JobRepository,
    private val userRepository: UserRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JobMatchedApplicantsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return JobMatchedApplicantsViewModel(
                applicationRepository,
                jobRepository,
                userRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}