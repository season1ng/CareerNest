package com.example.careernest.ui.viewmodels.employer

import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.careernest.data.repository.ApplicationRepository
import com.example.careernest.data.repository.JobRepository
import com.example.careernest.data.repository.UserRepository

class ViewApplicantsViewModelFactory(
    private val applicationRepository: ApplicationRepository,
    private val jobRepository: JobRepository,
    private val userRepository: UserRepository
) : AbstractSavedStateViewModelFactory() { // <-- STEP 1: Extend this class

    override fun <T : ViewModel> create(
        key: String,
        modelClass: Class<T>,
        handle: SavedStateHandle // <-- STEP 2: The system PROVIDES the handle here
    ): T {
        if (modelClass.isAssignableFrom(ViewApplicantsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            // STEP 3: Pass the system's handle to your ViewModel
            return ViewApplicantsViewModel(
                applicationRepository,
                jobRepository,
                userRepository,
                handle
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}