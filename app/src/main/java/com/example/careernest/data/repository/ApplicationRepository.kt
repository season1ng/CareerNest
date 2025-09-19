package com.example.careernest.data.repository

import com.example.careernest.data.model.ApplicationStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.Timestamp
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import android.util.Log
import com.example.careernest.data.model.Application

interface ApplicationRepository {
    suspend fun getApplicationsByUserId(userId: String): List<Application>
    suspend fun getApplicationsByJobId(jobId: String): List<Application>
    suspend fun submitApplication(application: Application)
    suspend fun updateApplicationStatus(applicationId: String, status: ApplicationStatus)
    suspend fun getApplicationById(applicationId: String): Application?
    suspend fun hasUserAppliedToJob(userId: String, jobId: String): Boolean
    suspend fun getApplicationsByJobIds(jobIds: List<String>): List<Application>
}

class FirebaseApplicationRepository(
    private val firestore: FirebaseFirestore
) : ApplicationRepository {

    private val applicationsCollection = firestore.collection("applications")

    override suspend fun getApplicationsByUserId(userId: String): List<Application> {
        return try {
            val snapshot = applicationsCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val application = doc.toObject(Application::class.java)
                application?.apply { id = doc.id }
            }
        } catch (e: Exception) {
            Log.e("FirebaseApplicationRepo", "Error getting applications for user $userId", e)
            emptyList()
        }
    }

    override suspend fun getApplicationsByJobId(jobId: String): List<Application> {
        return try {
            val snapshot = applicationsCollection
                .whereEqualTo("jobId", jobId)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                val application = doc.toObject(Application::class.java)
                application?.apply { id = doc.id }
            }
        } catch (e: Exception) {
            Log.e("FirebaseApplicationRepo", "Error getting applications for job $jobId", e)
            emptyList()
        }
    }

    override suspend fun submitApplication(application: Application) {
        try {
            val applicationToSubmit = application.copy(
                status = ApplicationStatus.PENDING
            )

            if (application.id.isEmpty()) {
                val docRef = applicationsCollection.document()
                applicationToSubmit.id = docRef.id
                docRef.set(applicationToSubmit).await()
            } else {
                applicationsCollection.document(application.id).set(applicationToSubmit).await()
            }
        } catch (e: Exception) {
            Log.e("FirebaseApplicationRepo", "Error submitting application: $application", e)
            throw e
        }
    }

    override suspend fun updateApplicationStatus(applicationId: String, status: ApplicationStatus) {
        try {
            applicationsCollection.document(applicationId)
                .update(
                    mapOf(
                        "status" to status
                    )
                )
                .await()
        } catch (e: Exception) {
            Log.e("FirebaseApplicationRepo", "Error updating application status", e)
            throw e
        }
    }

    override suspend fun getApplicationById(applicationId: String): Application? {
        return try {
            val documentSnapshot = applicationsCollection.document(applicationId).get().await()
            if (documentSnapshot.exists()) {
                val application = documentSnapshot.toObject(Application::class.java)
                application?.apply { id = documentSnapshot.id }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("FirebaseApplicationRepo", "Error getting application by ID $applicationId", e)
            null
        }
    }

    override suspend fun hasUserAppliedToJob(userId: String, jobId: String): Boolean {
        return try {
            val snapshot = applicationsCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("jobId", jobId)
                .limit(1)
                .get()
                .await()

            !snapshot.isEmpty
        } catch (e: Exception) {
            Log.e("FirebaseApplicationRepo", "Error checking if user applied to job", e)
            false
        }
    }

    override suspend fun getApplicationsByJobIds(jobIds: List<String>): List<Application> {
        if (jobIds.isEmpty()) {
            return emptyList()
        }
        // Use a 'whereIn' query to get all applications for the specified jobs in one go
        return applicationsCollection.whereIn("jobId", jobIds)
            .get()
            .await()
            .toObjects(Application::class.java)
    }
}
