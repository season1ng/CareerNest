package com.example.careernest.ui.viewmodels.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.careernest.data.repository.ResumeRepository
import com.example.careernest.data.repository.FakeResumeRepository
import com.example.careernest.data.repository.FirebaseResumeRepository
import com.example.careernest.data.model.Resume
import com.example.careernest.auth.AuthManager

class ResumeViewModel(
    private val repository: ResumeRepository = FakeResumeRepository(),
    private val authManager: AuthManager
) : ViewModel() {


    val resume: StateFlow<Resume?> = repository.getResumeFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val currentUserId: String
        get() = authManager.getCurrentUserId() ?: authManager.getMockUserId()

    init {
        loadUserResume()
    }

    private fun loadUserResume() {
        viewModelScope.launch {
            try {
                if (repository is FirebaseResumeRepository) {
                    repository.loadUserResume(currentUserId)
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load resume: ${e.message}"
            }
        }
    }

//    fun saveDraft(resume: com.example.careernest.data.model.Resume) {
//        // Save draft locally without uploading to Firebase
//        resume.value = resume.copy(
//            id = if (resume.id.isBlank()) currentUserId else resume.id,
//            userId = currentUserId,
//            isUploaded = false // Mark as draft, not uploaded
//        )
//    }

    fun saveResumeDetails(resume: com.example.careernest.data.model.Resume) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // Ensure the resume has proper IDs
                val updatedResume = resume.copy(
                    id = if (resume.id.isBlank()) currentUserId else resume.id,
                    userId = currentUserId,
                    lastModified = System.currentTimeMillis()
                )
                repository.saveResume(updatedResume)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to save resume details: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }




    // Downloading resume to local is not supported since file content is not stored in Firestore

    fun deleteResume() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val currentResume = resume.value
                if (currentResume != null) {
                    repository.deleteResume()
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to delete resume: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}