package com.example.careernest.data.repository

import android.util.Log
import com.example.careernest.data.model.Application
import com.example.careernest.data.model.ApplicationStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

class FakeApplicationRepository : ApplicationRepository {

    // In-memory storage for applications
    private val applications = mutableListOf<Application>()

    override suspend fun getApplicationsByUserId(userId: String): List<Application> {
        delay(200) // simulate network/database delay
        return applications.filter { it.userId == userId }
    }

    override suspend fun submitApplication(application: Application) {
        delay(200)
        val existingIndex = applications.indexOfFirst { it.id == application.id }
        if (existingIndex >= 0) {
            applications[existingIndex] = application.copy(status = ApplicationStatus.PENDING)
        } else {
            val newApp = application.copy(
                id = application.id.ifEmpty { applications.size.toString() },
                status = ApplicationStatus.PENDING
            )
            applications.add(newApp)
        }
    }

    override suspend fun updateApplicationStatus(applicationId: String, status: ApplicationStatus) {
        delay(200)
        val index = applications.indexOfFirst { it.id == applicationId }
        if (index >= 0) {
            val app = applications[index]
            applications[index] = app.copy(status = status)
        }
    }

    override suspend fun getApplicationById(applicationId: String): Application? {
        delay(200)
        return applications.find { it.id == applicationId }
    }

    override suspend fun hasUserAppliedToJob(userId: String, jobId: String): Boolean {
        delay(200)
        return applications.any { it.userId == userId && it.jobId == jobId }
    }

    override suspend fun getApplicationsByJobId(jobId: String): List<Application> {
        delay(200)
        return applications.filter { it.jobId == jobId }
    }

    override suspend fun getApplicationsByJobIds(jobIds: List<String>): List<Application> =
        if (jobIds.isEmpty()) emptyList()
        else applications.filter { it.jobId in jobIds }
}
