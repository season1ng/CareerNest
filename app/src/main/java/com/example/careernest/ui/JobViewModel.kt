package com.example.careernest.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Job
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.ui.screens.SearchMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JobViewModel(
    private val jobRepository: JobRepository,
    private val companyRepository: CompanyRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        JobUiState(
            searchMode = savedStateHandle.get<SearchMode>("search_mode") ?: SearchMode.JOB,
            query = savedStateHandle.get<String>("query") ?: "",
            selectedTypes = savedStateHandle.get<Set<String>>("selected_types") ?: emptySet(),
            remoteOptions = savedStateHandle.get<Set<String>>("remote_options") ?: emptySet(),
            minSalary = savedStateHandle.get<Int>("min_salary"),
            maxSalary = savedStateHandle.get<Int>("max_salary")
        )
    )
    val uiState: StateFlow<JobUiState> = _uiState.asStateFlow()

    init {
        // Load initial data based on restored state
        when (_uiState.value.searchMode) {
            SearchMode.JOB -> {
                loadInitialJobs()
                if (_uiState.value.query.isNotEmpty()) {
                    searchJobs(_uiState.value.query)
                }
            }
            SearchMode.COMPANY -> {
                loadInitialCompanies()
                if (_uiState.value.query.isNotEmpty()) {
                    searchCompanies(_uiState.value.query)
                }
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

    fun getJobById(jobId: String): Job? {
        return _uiState.value.jobs.find { it.id == jobId }
    }
}

