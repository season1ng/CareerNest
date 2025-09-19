package com.example.careernest.ui

import com.example.careernest.data.model.Job
import com.example.careernest.data.model.Company
import com.example.careernest.ui.screens.jobs.SearchMode

data class JobUiState(
    val query: String = "",
    val jobs: List<Job> = emptyList(),
    val companies: List<Company> = emptyList(), // Add this line
    val selectedTypes: Set<String> = emptySet(),
    val remoteOptions: Set<String> = emptySet(),
    val minSalary: Int? = null,
    val maxSalary: Int? = null,
    val isLoading: Boolean = false,
    val searchMode: SearchMode = SearchMode.JOB,
    val selectedJob: Job? = null,
    val errorMessage: String? = null
)