package com.example.careernest.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.careernest.auth.AuthManager
import com.example.careernest.data.repository.FirebaseJobPreferencesRepository
import com.example.careernest.data.repository.JobPreferencesRepository
import com.example.careernest.ui.viewmodels.employee.JobPreferencesViewModel

class JobPreferencesViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JobPreferencesViewModel::class.java)) {
            return JobPreferencesViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
