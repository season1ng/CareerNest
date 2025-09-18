package com.example.careernest.ui.viewmodels.employee

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.auth.AuthManager
import com.example.careernest.data.model.JobPreferences
import com.example.careernest.data.repository.FirebaseJobPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class JobPreferencesViewModel(
    context: Context
) : ViewModel() {
    private val repository = FirebaseJobPreferencesRepository()
    private val authManager = AuthManager()
    private val userId = authManager.getCurrentUserId() ?: authManager.getMockUserId()

    private val _jobPreferences = MutableStateFlow(JobPreferences())
    val jobPreferences: StateFlow<JobPreferences> = _jobPreferences

    init {
        loadJobPreferences()
    }

    fun loadJobPreferences() {
        viewModelScope.launch {
            val prefs = repository.loadJobPreferences(userId)
            if (prefs != null) {
                _jobPreferences.value = prefs
            }
        }
    }

    fun saveJobPreferences(jobPreferences: JobPreferences) {
        viewModelScope.launch {
            repository.saveJobPreferences(userId, jobPreferences)
            _jobPreferences.value = jobPreferences
        }
    }
}