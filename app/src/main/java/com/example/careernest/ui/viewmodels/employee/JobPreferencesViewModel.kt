package com.example.careernest.ui.viewmodels.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.JobPreferences
import com.example.careernest.data.repository.FakeJobPreferencesRepository
import com.example.careernest.data.repository.JobPreferencesRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class JobPreferencesViewModel(
    private val repository: JobPreferencesRepository = FakeJobPreferencesRepository()
) : ViewModel() {

    val jobPreferences: StateFlow<JobPreferences> = repository.getJobPreferencesFlow()

    init {
        loadJobPreferences()
    }

    private fun loadJobPreferences() {
        viewModelScope.launch {
            // Data is already loaded through StateFlow
        }
    }

    fun updateJobPreferences(
        availability: String,
        preferredWorkTypes: Set<String>,
        preferredLocations: String,
        salaryType: String,
        salaryExpectation: String,
        classificationsOfInterest: Set<String>
    ) {
        viewModelScope.launch {
            val updatedPreferences = JobPreferences(
                availability = availability,
                preferredWorkTypes = preferredWorkTypes,
                preferredLocations = preferredLocations,
                salaryType = salaryType,
                salaryExpectation = salaryExpectation,
                classificationsOfInterest = classificationsOfInterest
            )
            repository.updateJobPreferences(updatedPreferences)
        }
    }
}