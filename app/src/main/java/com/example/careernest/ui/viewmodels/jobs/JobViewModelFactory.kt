package com.example.careernest.ui.viewmodels.jobs

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.UserRepository

class JobViewModelFactory(
    private val jobRepository: JobRepository,
    private val companyRepository: CompanyRepository,
    private val applicationRepository: ApplicationRepository,
    private val userRepository: UserRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JobViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return JobViewModel(jobRepository, companyRepository, applicationRepository, userRepository, savedStateHandle) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}