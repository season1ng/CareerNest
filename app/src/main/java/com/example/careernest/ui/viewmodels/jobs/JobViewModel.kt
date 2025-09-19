package com.example.careernest.ui.viewmodels.jobs

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Application
import com.example.careernest.data.model.ApplicationStatus
import com.example.careernest.data.model.Company
import com.example.careernest.data.model.Job
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.UserRepository
import com.example.careernest.ui.JobUiState
import com.example.careernest.ui.screens.jobs.SearchMode
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class JobViewModel(
    private val jobRepository: JobRepository,
    private val companyRepository: CompanyRepository,
    private val applicationRepository: ApplicationRepository,
    private val userRepository: UserRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        JobUiState(
            searchMode = savedStateHandle.get<SearchMode>("search_mode") ?: SearchMode.JOB,
            query = savedStateHandle.get<String>("query") ?: "",
            selectedTypes = savedStateHandle.get<Set<String>>("selected_types") ?: emptySet(),
            remoteOptions = savedStateHandle.get<Set<String>>("remote_options") ?: emptySet(),
            minSalary = savedStateHandle.get<Int>("min_salary"),
            maxSalary = savedStateHandle.get<Int>("max_salary"),
            selectedJob = savedStateHandle.get<Job>("selected_job"),
            errorMessage = savedStateHandle.get<String>("error_message")
        )
    )
    val uiState: StateFlow<JobUiState> = _uiState.asStateFlow()

    init {
        // More robust initial load logic
        viewModelScope.launch {
            // Check if we need to load a specific job detail first (e.g., from deep link)
            val initialJobId = savedStateHandle.get<String>("jobId")
            if (initialJobId != null && _uiState.value.selectedJob?.id != initialJobId) {
                // Only load if ID is provided and not already loaded/restored
                loadJobDetail(initialJobId)
            } else if (_uiState.value.selectedJob == null) {
                // If no specific job requested or not yet loaded, proceed with list loading
                _uiState.value = _uiState.value.copy(isLoading = true)
                try {
                    when (_uiState.value.searchMode) {
                        SearchMode.JOB -> {
                            if (_uiState.value.query.isNotBlank() || _uiState.value.selectedTypes.isNotEmpty() ||
                                _uiState.value.remoteOptions.isNotEmpty() || _uiState.value.minSalary != null || _uiState.value.maxSalary != null) {
                                searchJobs(_uiState.value.query)
                            } else {
                                // Only call loadInitialJobs if no search/filters are active
                                val jobs = jobRepository.getJobs()
                                _uiState.value = _uiState.value.copy(jobs = jobs)
                            }
                        }
                        SearchMode.COMPANY -> {
                            if (_uiState.value.query.isNotBlank()) {
                                searchCompanies(_uiState.value.query)
                            } else {
                                val companies = companyRepository.searchCompanies("") // Load all companies
                                _uiState.value = _uiState.value.copy(companies = companies)
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("JobViewModel", "Error loading initial data", e)
                    _uiState.value = _uiState.value.copy(errorMessage = "Failed to load initial data.")
                } finally {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            }
        }
    }

    fun loadJobDetail(jobId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, selectedJob = null, errorMessage = null)
            try {
                val job = jobRepository.getJobById(jobId)
                _uiState.value = _uiState.value.copy(
                    selectedJob = job,
                    isLoading = false,
                    errorMessage = if (job == null) "Job not found." else null
                )
                // Save the fetched job to SavedStateHandle for recreation
                savedStateHandle["selected_job"] = job
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error loading job detail for ID: $jobId", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    selectedJob = null,
                    errorMessage = "Failed to load job details. Please try again."
                )
                savedStateHandle["selected_job"] = null
                savedStateHandle["error_message"] = "Failed to load job details. Please try again."
            }
        }
    }

    private fun loadInitialJobs() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val jobs = jobRepository.getJobs()
                _uiState.value = _uiState.value.copy(
                    jobs = jobs,
                    isLoading = false
                )
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error loading initial jobs", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load jobs."
                )
                // Handle error - you might want to add error state
            }
        }
    }

    fun loadCompanyById(companyId: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val company = companyRepository.getCompanyById(companyId)
                val currentCompanies = _uiState.value.companies.toMutableList()

                // Add company if not already in list
                if (currentCompanies.none { it.id == companyId }) {
                    if (company != null) {
                        currentCompanies.add(company)
                    }
                }

                _uiState.value = _uiState.value.copy(
                    companies = currentCompanies,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
                Log.e("JobViewModel", "Error loading company", e)
            }
        }
    }

    fun loadJobsByCompany(companyId: String) {
        viewModelScope.launch {
            try {
                val allJobs = jobRepository.getJobs()
                val companyJobs = allJobs.filter { it.companyId == companyId }
                _uiState.value = _uiState.value.copy(jobs = companyJobs)
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error loading company jobs", e)
            }
        }
    }

    private fun loadInitialCompanies() {
        viewModelScope.launch {
            // Add this line to tell the UI we are loading
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val companies = companyRepository.searchCompanies("")
                _uiState.value = _uiState.value.copy(companies = companies)
            } catch (e: Exception) {
                // Add better error handling
                Log.e("JobViewModel", "Error loading initial companies", e)
                _uiState.value = _uiState.value.copy(errorMessage = "Failed to load companies.")
            } finally {
                // Add this line to ensure the loading indicator is hidden when done
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun onSearchModeChange(mode: SearchMode) {
        savedStateHandle["search_mode"] = mode  // Add this line
        savedStateHandle["query"] = ""          // Add this line
        savedStateHandle["selected_types"] = emptySet<String>()  // Add this line
        savedStateHandle["remote_options"] = emptySet<String>()  // Add this line
        savedStateHandle["min_salary"] = null   // Add this line
        savedStateHandle["max_salary"] = null   // Add this line
        // Clear query and filters when switching modes
        _uiState.value = _uiState.value.copy(
            searchMode = mode,
            query = "",
            selectedTypes = emptySet(),
            remoteOptions = emptySet(),
            minSalary = null,
            maxSalary = null,
            jobs = emptyList(), // Clear job results
            companies = emptyList()
        )

        // Ensure data is loaded for the selected mode
        when (mode) {
            SearchMode.JOB -> {
                if (_uiState.value.jobs.isEmpty()) {
                    loadInitialJobs()
                }
            }
            SearchMode.COMPANY -> {
                if (_uiState.value.companies.isEmpty()) {
                    loadInitialCompanies()
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        savedStateHandle["query"] = query
        _uiState.value = _uiState.value.copy(query = query)

        // Use current searchMode from uiState
        when (_uiState.value.searchMode) {
            SearchMode.JOB -> {
                if (query.isNotEmpty()) {
                    searchJobs(query)
                } else {
                    // Show all jobs when query is empty
                    loadInitialJobs()
                }
            }
            SearchMode.COMPANY -> {
                if (query.isNotEmpty()) {
                    searchCompanies(query)
                } else {
                    // Show all companies when query is empty
                    loadInitialCompanies()
                }
            }
        }
    }

    private fun searchJobs(query: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val jobs = jobRepository.searchJobs(
                    query = query,
                    types = _uiState.value.selectedTypes,
                    remoteOptions = _uiState.value.remoteOptions,
                    minSalary = _uiState.value.minSalary,
                    maxSalary = _uiState.value.maxSalary
                )
                _uiState.value = _uiState.value.copy(
                    jobs = jobs,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    private fun searchCompanies(query: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
                val companies = companyRepository.searchCompanies(query)
                _uiState.value = _uiState.value.copy(
                    companies = companies,
                    isLoading = false
                )
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error searching companies", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to search companies. Please try again."
                )
            }
        }
    }

    // Filter methods (only apply to job search)
    fun onTypeChange(type: String, checked: Boolean) {
        val newTypes = if (checked) {
            _uiState.value.selectedTypes + type
        } else {
            _uiState.value.selectedTypes - type
        }
        savedStateHandle["selected_types"] = newTypes
        _uiState.value = _uiState.value.copy(selectedTypes = newTypes)

        // Re-apply search with current query and new filters
        if (_uiState.value.searchMode == SearchMode.JOB) {
            if (_uiState.value.query.isNotEmpty()) {
                searchJobs(_uiState.value.query)
            } else {
                searchJobs("")  // Apply filters to all jobs
            }
        }
    }

    fun onRemoteOptionsChange(option: String, checked: Boolean) {
        val newOptions = if (checked) {
            _uiState.value.remoteOptions + option
        } else {
            _uiState.value.remoteOptions - option
        }
        savedStateHandle["remote_options"] = newOptions
        _uiState.value = _uiState.value.copy(remoteOptions = newOptions)

        if (_uiState.value.searchMode == SearchMode.JOB) {
            if (_uiState.value.query.isNotEmpty()) {
                searchJobs(_uiState.value.query)
            } else {
                searchJobs("")
            }
        }
    }

    fun minSalaryChange(salary: String) {
        val minSalary = salary.toIntOrNull()
        savedStateHandle["min_salary"] = minSalary
        _uiState.value = _uiState.value.copy(minSalary = minSalary)

        if (_uiState.value.searchMode == SearchMode.JOB) {
            if (_uiState.value.query.isNotEmpty()) {
                searchJobs(_uiState.value.query)
            } else {
                searchJobs("")
            }
        }
    }

    fun maxSalaryChange(salary: String) {
        val maxSalary = salary.toIntOrNull()
        savedStateHandle["max_salary"] = maxSalary
        _uiState.value = _uiState.value.copy(maxSalary = maxSalary)

        if (_uiState.value.searchMode == SearchMode.JOB) {
            if (_uiState.value.query.isNotEmpty()) {
                searchJobs(_uiState.value.query)
            } else {
                searchJobs("")
            }
        }
    }

    fun submitApplication(job: Job, userId: String, answer: String) {
        viewModelScope.launch {
            try {
                val application = Application(
                    id = UUID.randomUUID().toString(),
                    jobId = job.id,
                    userId = userId,
                    applicationAnswer = answer,
                    status = ApplicationStatus.PENDING
                )
                applicationRepository.submitApplication(application)
                userRepository.incrementPendingApplications(userId)
                jobRepository.incrementApplicationCount(job.id)
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    fun selectJob(job: Job) {
        _uiState.value = _uiState.value.copy(selectedJob = job)
    }

    //USED FOR ADD SAMPLE DATA
    fun addSampleJobsForTesting() {
        viewModelScope.launch {
            val sampleJob1 = Job(
                companyLogo = "microsoft_logo",
                companyName = "Microsoft",
                title = "Technical Support Engineer",
                type = "Full Time",
                options = "On-site",
                location = "Menara Shell - KL Sentral",
                workHours = 8,
                minSalary = 5000,
                maxSalary = 6000
            )
            val sampleJob2 = Job(
                companyLogo = "google_logo",
                companyName = "Google",
                title = "Android Developer",
                type = "Full Time",
                options = "Remote",
                location = "Singapore",
                workHours = 8,
                minSalary = 6000,
                maxSalary = 8000
            )
            try {
                jobRepository.addJob(sampleJob1)
                jobRepository.addJob(sampleJob2)
                Log.d("JobViewModel", "Sample jobs added successfully")
                // After adding, you might want to refresh the job list
                loadInitialJobs()
            } catch (e: Exception) {
                Log.e("JobViewModel", "Failed to add sample jobs", e)
            }
        }
    }

    fun addSampleCompaniesForTesting() {
        viewModelScope.launch {
            val sampleCompany = Company(
                id = "1",
                name = "Microsoft",
                rating = 4.2,
                reviewCount = 1205,
                description = "Technology company focused on software, services, devices and solutions."
            )
            try {
                companyRepository.addCompany(sampleCompany)
                Log.d("JobViewModel", "Sample companies added successfully")
                // After adding, you might want to refresh the job list
                loadInitialJobs()
            } catch (e: Exception) {
                Log.e("JobViewModel", "Failed to add sample companies", e)
            }
        }
    }

    fun postJob(job: Job) {
        viewModelScope.launch {
            try {
                jobRepository.addJob(job)
                loadInitialJobs() // refresh after adding
            } catch (e: Exception) {
                Log.e("JobViewModel", "Failed to post job", e)
                _uiState.value = _uiState.value.copy(errorMessage = "Failed to post job.")
            }
        }
    }

    fun loadJobsForCompany(companyId: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val jobs = jobRepository.getJobsByCompany(companyId)
                _uiState.value = _uiState.value.copy(
                    jobs = jobs,
                    isLoading = false
                )
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error loading jobs for company: $companyId", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load company jobs."
                )
            }
        }
    }

    fun loadCompanyNameAndLogo(companyId: String, onResult: (String, String) -> Unit) {
        viewModelScope.launch {
            try {
                val company = companyRepository.getCompanyById(companyId)
                if (company != null) {
                    onResult(company.name, company.logoUrl ?: "default_logo")
                } else {
                    onResult("Unknown Company", "default_logo")
                }
            } catch (e: Exception) {
                Log.e("JobViewModel", "Error loading company name/logo", e)
                onResult("Unknown Company", "default_logo")
            }
        }
    }
}

