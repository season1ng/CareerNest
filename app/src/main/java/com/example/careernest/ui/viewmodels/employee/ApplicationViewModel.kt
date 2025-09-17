package com.example.careernest.ui.viewmodels.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.ApplicationStatus
import com.example.careernest.data.model.JobApplication
import com.example.careernest.data.repository.ApplicationRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ApplicationViewModel(
    private val repository: ApplicationRepository = ApplicationRepository()
) : ViewModel() {

    // Holds the index of the currently selected tab (0: Pending, 1: Successful, 2: Cancelled)
    private val _selectedTabIndex = MutableStateFlow(0)
    val selectedTabIndex: StateFlow<Int> = _selectedTabIndex.asStateFlow()

    // Holds the full list of applications from the repository
    private val _applications = MutableStateFlow<List<JobApplication>>(emptyList())

    // A publicly exposed flow that emits the filtered list based on the selected tab
    val filteredApplications: StateFlow<List<JobApplication>> =
        combine(_applications, _selectedTabIndex) { applications, index ->
            when (index) {
                0 -> applications.filter { it.status == ApplicationStatus.PENDING }
                1 -> applications.filter { it.status == ApplicationStatus.SUCCESSFUL }
                2 -> applications.filter { it.status == ApplicationStatus.CANCELLED }
                else -> emptyList()
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        loadApplications()
    }

    private fun loadApplications() {
        viewModelScope.launch {
            repository.getApplications().collect {
                _applications.value = it
            }
        }
    }

    fun selectTab(index: Int) {
        _selectedTabIndex.value = index
    }
}
