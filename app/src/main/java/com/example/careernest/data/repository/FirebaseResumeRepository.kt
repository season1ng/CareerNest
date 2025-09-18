package com.example.careernest.data.repository

import com.example.careernest.data.model.Resume
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import java.io.File

data class ResumeDocument(
    val id: String = "",
    val userId: String = "",
    val fileName: String = "",
    val fileType: String = "",
    val fileSize: Long = 0L,
    val uploadDate: Long = System.currentTimeMillis(),
    val isUploaded: Boolean = false
) {
    constructor() : this("", "", "", "", 0L, 0L, false)

    fun toResume(localPath: String = ""): Resume {
        return Resume(
            id = id,
            userId = userId,
            fileName = fileName,
            filePath = localPath,
            cloudUrl = "", // Not using cloud storage URL
            fileType = fileType,
            uploadDate = uploadDate,
            fileSize = fileSize,
            isUploaded = isUploaded
        )
    }
}

fun Resume.toResumeDocument(): ResumeDocument {
    return ResumeDocument(
        id = id,
        userId = userId,
        fileName = fileName,
        fileType = fileType,
        fileSize = fileSize,
        uploadDate = uploadDate,
        isUploaded = isUploaded
    )
}

class FirebaseResumeRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ResumeRepository {

    private val _resume = MutableStateFlow<Resume?>(null)
    private val resumesCollection = firestore.collection("resumes")

    override suspend fun getResume(): Resume? = _resume.value

    override suspend fun saveResume(resume: Resume) {
        try {
            // Validate required fields
            if (resume.id.isBlank()) {
                throw Exception("Resume ID is empty. Cannot save to Firebase.")
            }
            if (resume.userId.isBlank()) {
                throw Exception("User ID is empty. Cannot save to Firebase.")
            }
            if (resume.fileName.isBlank()) {
                throw Exception("File name is empty. Cannot save to Firebase.")
            }

            // Only save metadata, not file content
            val resumeDoc = resume.toResumeDocument()
            resumesCollection.document(resume.id).set(resumeDoc).await()
            _resume.value = resume.copy(isUploaded = true)

        } catch (e: Exception) {
            // Log the error for debugging (optional: use Log.e if available)
            e.printStackTrace()
            throw Exception("Failed to save resume: ${e.message}")
        }
    }

    override suspend fun deleteResume() {
        try {
            val currentResume = _resume.value
            if (currentResume != null) {
                resumesCollection.document(currentResume.id).delete().await()
                _resume.value = null
            }
        } catch (e: Exception) {
            throw Exception("Failed to delete resume: ${e.message}")
        }
    }

    override fun getResumeFlow(): StateFlow<Resume?> = _resume

    // Load resume for specific user
    suspend fun loadUserResume(userId: String) {
        try {
            val querySnapshot = resumesCollection
                .whereEqualTo("userId", userId)
                .limit(1)
                .get()
                .await()

            if (!querySnapshot.isEmpty) {
                val resumeDoc = querySnapshot.documents[0].toObject(ResumeDocument::class.java)
                resumeDoc?.let { doc ->
                    _resume.value = doc.toResume()
                }
            }
        } catch (e: Exception) {
            throw Exception("Failed to load resume: ${e.message}")
        }
    }

    // Downloading resume content is not supported since file content is not stored in Firestore
    // suspend fun downloadResumeToLocal(localPath: String): Boolean { return false }
}