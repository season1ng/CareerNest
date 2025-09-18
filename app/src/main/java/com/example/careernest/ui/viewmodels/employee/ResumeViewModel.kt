package com.example.careernest.ui.viewmodels.employee

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.data.model.Resume
import com.example.careernest.data.repository.FakeResumeRepository
import com.example.careernest.data.repository.ResumeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

class ResumeViewModel(
    private val repository: ResumeRepository = FakeResumeRepository()
) : ViewModel() {

    val resume: StateFlow<Resume?> = repository.getResumeFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun saveResumeFile(context: Context, uri: Uri, fileName: String) {
        viewModelScope.launch {
            _isLoading.value = true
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
                        id = UUID.randomUUID().toString(),
                        fileName = fileName,
                        filePath = file.absolutePath,
                        fileType = fileExtension.lowercase(),
                        fileSize = file.length()
                    )

                    repository.saveResume(resume)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteResume() {
        viewModelScope.launch {
            val currentResume = resume.value
            if (currentResume != null) {
                // Delete physical file
                val file = File(currentResume.filePath)
                if (file.exists()) {
                    file.delete()
                }
                // Delete from repository
                repository.deleteResume()
            }
        }
    }
}