package com.example.careernest.ui.viewmodels.jobs

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.careernest.data.repository.CompanyRepository
import com.example.careernest.data.repository.JobRepository

class JobViewModelFactory(
    private val jobRepository: JobRepository,
    private val companyRepository: CompanyRepository,
    // default SavedStateHandle so you can call factory without providing one
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JobViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return JobViewModel(jobRepository, companyRepository, savedStateHandle) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
