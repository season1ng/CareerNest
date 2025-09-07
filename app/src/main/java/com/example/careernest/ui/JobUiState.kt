package com.example.careernest.ui

import com.example.careernest.data.model.Job

data class JobUiState(
    val query: String = "",
    val selectedTypes: Set<String> = emptySet(),
    val remoteOptions: Set<String> = emptySet(),
    val jobs: List<Job> = emptyList(),
    val minSalary: Int? = null,
    val maxSalary: Int? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)