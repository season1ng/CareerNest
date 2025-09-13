package com.example.careernest.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.JobRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JobViewModel(
    private val jobRepository: JobRepository,
    private val companyRepository: CompanyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JobUiState())
    val uiState: StateFlow<JobUiState> = _uiState.asStateFlow()

    init {
        // Load initial data
        loadInitialJobs()
        loadInitialCompanies() // Load both so switching is instant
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
                _uiState.value = _uiState.value.copy(isLoading = false)
                // Handle error - you might want to add error state
            }
        }
    }

    private fun loadInitialCompanies() {
        viewModelScope.launch {
            try {
                val companies = companyRepository.searchCompanies("")
                _uiState.value = _uiState.value.copy(companies = companies)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun onSearchModeChange(mode: SearchMode) {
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
                val companies = companyRepository.searchCompanies(query)
                _uiState.value = _uiState.value.copy(companies = companies)
            } catch (e: Exception) {
                // Handle error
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
        _uiState.value = _uiState.value.copy(maxSalary = maxSalary)

        if (_uiState.value.searchMode == SearchMode.JOB) {
            if (_uiState.value.query.isNotEmpty()) {
                searchJobs(_uiState.value.query)
            } else {
                searchJobs("")
            }
        }
    }
}

