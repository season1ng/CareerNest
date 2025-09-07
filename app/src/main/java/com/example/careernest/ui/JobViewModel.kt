package com.example.careernest.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.repository.FakeJobRepository
import com.example.careernest.data.repository.JobRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class JobViewModel(
    private val repository: JobRepository = FakeJobRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(JobUiState())
    val uiState: StateFlow<JobUiState> = _uiState

    init { loadJobs() }

    private fun loadJobs() {
        viewModelScope.launch {
            _uiState.value = JobUiState(isLoading = true)
            try {
                val jobs = repository.getJobs()
                _uiState.value = JobUiState(jobs = jobs)
            } catch (e: Exception) {
                _uiState.value = JobUiState(errorMessage = e.message)
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.value = _uiState.value.copy(query = newQuery)
        applyFilters()
    }

    fun onTypeChange(type: String, isSelected: Boolean) {
        val updatedTypes = _uiState.value.selectedTypes.toMutableSet()
        if (isSelected) updatedTypes.add(type) else updatedTypes.remove(type)

        _uiState.value = _uiState.value.copy(selectedTypes = updatedTypes)
        applyFilters()
    }

    fun onRemoteOptionsChange(option: String, isSelected: Boolean) {
        val updatedOptions = _uiState.value.remoteOptions.toMutableSet()
        if (isSelected) updatedOptions.add(option) else updatedOptions.remove(option)

        _uiState.value = _uiState.value.copy(remoteOptions = updatedOptions)
        applyFilters()
    }

    fun minSalaryChange(minSalary: String) {
        _uiState.value = _uiState.value.copy(minSalary = minSalary.toIntOrNull())
        applyFilters()
    }

    fun maxSalaryChange(maxSalary: String) {
        _uiState.value = _uiState.value.copy(maxSalary = maxSalary.toIntOrNull())
        applyFilters()
    }

    private fun applyFilters() {
        viewModelScope.launch { //for firebase later on
            val state = _uiState.value
            try {
                val filtered = repository.searchJobs(
                    state.query,
                    state.selectedTypes,
                    state.remoteOptions,
                    state.minSalary,
                    state.maxSalary
                )
                _uiState.value = state.copy(jobs = filtered, isLoading = false)
            } catch (e: Exception) {
                _uiState.value = state.copy(errorMessage = e.message, isLoading = false)
            }
        }
    }
}