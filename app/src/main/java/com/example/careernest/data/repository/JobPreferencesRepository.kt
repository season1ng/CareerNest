package com.example.careernest.data.repository

import com.example.careernest.data.model.JobPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface JobPreferencesRepository {
    suspend fun saveJobPreferences(userId: String, jobPreferences: JobPreferences)
    suspend fun loadJobPreferences(userId: String): JobPreferences?
}

class FakeJobPreferencesRepository : JobPreferencesRepository {
    private val _jobPreferences = MutableStateFlow(JobPreferences())

    override suspend fun saveJobPreferences(userId: String, jobPreferences: JobPreferences) {
        _jobPreferences.value = jobPreferences
    }

    override suspend fun loadJobPreferences(userId: String): JobPreferences? {
        return _jobPreferences.value
    }
}