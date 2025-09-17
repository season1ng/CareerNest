package com.example.careernest.data.repository

import com.example.careernest.data.model.JobPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface JobPreferencesRepository {
    suspend fun getJobPreferences(): JobPreferences
    suspend fun updateJobPreferences(jobPreferences: JobPreferences)
    fun getJobPreferencesFlow(): StateFlow<JobPreferences>
}

class FakeJobPreferencesRepository : JobPreferencesRepository {
    private val _jobPreferences = MutableStateFlow(JobPreferences())

    override suspend fun getJobPreferences(): JobPreferences = _jobPreferences.value

    override suspend fun updateJobPreferences(jobPreferences: JobPreferences) {
        _jobPreferences.value = jobPreferences
    }

    override fun getJobPreferencesFlow(): StateFlow<JobPreferences> = _jobPreferences
}