package com.example.careernest.ui.viewmodels.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.ApplicationStatus
import com.example.careernest.data.model.Application
import com.example.careernest.data.model.Job
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.JobRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class ApplicationViewModel(
    private val applicationRepository: ApplicationRepository,
    private val jobRepository: JobRepository,
    private val userId: String
) : ViewModel() {

    private val _selectedTabIndex = MutableStateFlow(0)
    val selectedTabIndex: StateFlow<Int> = _selectedTabIndex.asStateFlow()

    private val _applications = MutableStateFlow<List<Application>>(emptyList())
    private val _jobsForApplications = MutableStateFlow<Map<String, Job>>(emptyMap())

    val applications: StateFlow<List<Application>> = _applications.asStateFlow()
    val jobsForApplications: StateFlow<Map<String, Job>> = _jobsForApplications.asStateFlow()

    val filteredApplications: StateFlow<List<Application>> =
        combine(_applications, _selectedTabIndex) { applications, index ->
            when (index) {
                0 -> applications.filter { it.status == ApplicationStatus.PENDING }
                1 -> applications.filter { it.status == ApplicationStatus.SUCCESSFUL }
                2 -> applications.filter { it.status == ApplicationStatus.CANCELLED }
                else -> emptyList()
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        loadApplicationsAndJobs()
    }

    private fun loadApplicationsAndJobs() {
        viewModelScope.launch {
            try {
                // 1. Get all applications for the user
                val apps = applicationRepository.getApplicationsByUserId(userId)
                _applications.value = apps

                // 2. Fetch all corresponding job details and store them in a Map for efficient lookup
                val jobsMap = apps.mapNotNull { application ->
                    jobRepository.getJobById(application.jobId)
                }.associateBy { it.id } // Use the job's ID as the key for the map

                _jobsForApplications.value = jobsMap

            } catch (e: Exception) {
                // handle error
            }
        }
    }

    fun selectTab(index: Int) {
        _selectedTabIndex.value = index
    }
}

