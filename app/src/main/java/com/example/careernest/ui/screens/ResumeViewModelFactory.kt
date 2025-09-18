package com.example.careernest.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.careernest.auth.AuthManager
import com.example.careernest.data.repository.FirebaseResumeRepository

import android.content.Context
import com.example.careernest.ui.viewmodels.employee.ResumeViewModel

class ResumeViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ResumeViewModel::class.java)) {
            return ResumeViewModel(
                repository = FirebaseResumeRepository(),
                authManager = AuthManager()
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}