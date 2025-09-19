package com.example.careernest.ui.viewmodels.employer

import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.careernest.data.repository.CompanyRepository

class CompanyViewModelFactory(
    private val repository: CompanyRepository
) : AbstractSavedStateViewModelFactory() { // <-- MUST extend this

    override fun <T : ViewModel> create(
        key: String,
        modelClass: Class<T>,
        handle: SavedStateHandle // <-- The system provides the handle
    ): T {
        if (modelClass.isAssignableFrom(CompanyViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            // Pass the system-provided handle to your ViewModel
            return CompanyViewModel(repository, handle) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}