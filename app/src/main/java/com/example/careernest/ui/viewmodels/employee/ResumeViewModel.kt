package com.example.careernest.ui.viewmodels.employee

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.auth.AuthManager
import com.example.careernest.data.model.Resume
import com.example.careernest.data.repository.FakeResumeRepository
import com.example.careernest.data.repository.FirebaseResumeRepository
import com.example.careernest.data.repository.ResumeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

class ResumeViewModel(
    private val repository: ResumeRepository = FakeResumeRepository(),
    private val authManager: AuthManager
) : ViewModel() {

    // One-time event for upload success
    private val _uploadSuccess = MutableStateFlow(false)
    val uploadSuccess: StateFlow<Boolean> = _uploadSuccess.asStateFlow()

    val resume: StateFlow<Resume?> = repository.getResumeFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val currentUserId: String
        get() = authManager.getCurrentUserId() ?: authManager.getPersistentUserId()

    init {
        loadUserResume()
    }

    private fun loadUserResume() {
        viewModelScope.launch {
            try {
                if (repository is FirebaseResumeRepository) {
                    repository.loadUserResume(currentUserId)

                    // If we have a resume but no local file, download it
                    val currentResume = resume.value
                    if (currentResume != null && currentResume.isUploaded &&
                        (currentResume.filePath.isEmpty() || !File(currentResume.filePath).exists())) {
                        // We'll download it when needed (in viewer screen)
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load resume: ${e.message}"
            }
        }
    }

    fun saveResumeFile(context: Context, uri: Uri, fileName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val contentResolver = context.contentResolver
                val inputStream: InputStream? = contentResolver.openInputStream(uri)

                if (inputStream != null) {
                    // Create app internal directory for resumes
                    val resumeDir = File(context.filesDir, "resumes")
                    if (!resumeDir.exists()) {
                        resumeDir.mkdirs()
                    }

                    // Generate unique file name
                    val fileExtension = fileName.substringAfterLast(".", "")
                    val uniqueFileName = "${UUID.randomUUID()}_$fileName"
                    val file = File(resumeDir, uniqueFileName)

                    // Copy file to internal storage
                    val outputStream = FileOutputStream(file)
                    inputStream.copyTo(outputStream)
                    outputStream.close()
                    inputStream.close()

                    // Save resume info to repository
                    val resume = Resume(
                        id = currentUserId, // Use userId as the resume document ID
                        userId = currentUserId,
                        fileName = fileName,
                        filePath = file.absolutePath,
                        fileType = fileExtension.lowercase(),
                        fileSize = file.length(),
                        isUploaded = false
                    )

                    repository.saveResume(resume)
                } else {
                    _errorMessage.value = "Failed to read selected file"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to save resume: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun uploadResumeToCloud() {
        viewModelScope.launch {
            val currentResume = resume.value
            if (currentResume == null) {
                _errorMessage.value = "No resume to upload"
                return@launch
            }

            if (currentResume.isUploaded) {
                _errorMessage.value = "Resume already uploaded"
                return@launch
            }

            _isLoading.value = true
            _errorMessage.value = null

            try {
                // For Base64 method, saveResume will convert file to Base64 and save to Firestore
                repository.saveResume(currentResume)
                _uploadSuccess.value = true
            } catch (e: Exception) {
                _errorMessage.value = "Failed to upload resume: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }

    }

    fun clearUploadSuccess() {
        _uploadSuccess.value = false
    }

    // Downloading resume to local is not supported since file content is not stored in Firestore

    fun deleteResume() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val currentResume = resume.value
                if (currentResume != null) {
                    // Delete local file
                    val localFile = File(currentResume.filePath)
                    if (localFile.exists()) {
                        localFile.delete()
                    }

                    // Delete from Firebase (both Firestore and Storage)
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