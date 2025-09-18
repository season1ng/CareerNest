package com.example.careernest.data.repository

import com.example.careernest.data.model.Application
import com.example.careernest.data.model.ApplicationStatus
import com.example.careernest.data.model.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeApplicationRepository : ApplicationRepository {

    // In-memory storage for applications
    private val applications = mutableListOf<Application>(
        // Sample data for testing
        Application(
            id = "1",
            jobId = "1",
            userId = "user1",
            applicationAnswer = "I am very interested in this position because I have 5 years of experience in software development and am passionate about creating innovative solutions.",
            status = ApplicationStatus.PENDING
        ),
        Application(
            id = "2",
            jobId = "1",
            userId = "user2",
            applicationAnswer = "This role aligns perfectly with my career goals. I have experience with the required technologies and am eager to contribute to your team.",
            status = ApplicationStatus.SUCCESSFUL
        ),
        Application(
            id = "3",
            jobId = "1",
            userId = "user3",
            applicationAnswer = "I believe my background in mobile development and UI/UX design makes me a strong candidate for this position.",
            status = ApplicationStatus.CANCELLED
        ),
        Application(
            id = "4",
            jobId = "2",
            userId = "user4",
            applicationAnswer = "I have extensive experience in project management and would love to lead initiatives at your company.",
            status = ApplicationStatus.PENDING
        )
    )

    override suspend fun getApplicationsByUserId(userId: String): List<Application> {
        delay(200) // simulate network/database delay
        return applications.filter { it.userId == userId }
    }

    override suspend fun getApplicationsByJobId(jobId: String): List<Application> {
        delay(200) // simulate network/database delay
        return applications.filter { it.jobId == jobId }
    }

    override suspend fun submitApplication(application: Application) {
        delay(200)
        val existingIndex = applications.indexOfFirst { it.id == application.id }
        if (existingIndex >= 0) {
            applications[existingIndex] = application.copy(status = ApplicationStatus.PENDING)
        } else {
            val newApp = application.copy(
                id = application.id.ifEmpty { (applications.size + 1).toString() },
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
}

// Extended FakeUserRepository with multiple users for testing
class ExtendedFakeUserRepository : UserRepository {
    private val users = mapOf(
        "user1" to User(
            id = "user1",
            firstName = "John",
            lastName = "Doe",
            email = "john.doe@email.com",
            phoneNumber = "+60 12-345-6789",
            homeLocation = "Kuala Lumpur, Malaysia",
            profilePictureUrl = "",
            pendingApplications = 2,
            successfulApplications = 1,
            cancelledApplications = 0
        ),
        "user2" to User(
            id = "user2",
            firstName = "Jane",
            lastName = "Smith",
            email = "jane.smith@email.com",
            phoneNumber = "+60 12-987-6543",
            homeLocation = "Selangor, Malaysia",
            profilePictureUrl = "",
            pendingApplications = 0,
            successfulApplications = 3,
            cancelledApplications = 1
        ),
        "user3" to User(
            id = "user3",
            firstName = "Michael",
            lastName = "Johnson",
            email = "michael.johnson@email.com",
            phoneNumber = "+60 12-555-1234",
            homeLocation = "Penang, Malaysia",
            profilePictureUrl = "",
            pendingApplications = 1,
            successfulApplications = 2,
            cancelledApplications = 2
        ),
        "user4" to User(
            id = "user4",
            firstName = "Sarah",
            lastName = "Wilson",
            email = "sarah.wilson@email.com",
            phoneNumber = "+60 12-777-8888",
            homeLocation = "Johor Bahru, Malaysia",
            profilePictureUrl = "",
            pendingApplications = 3,
            successfulApplications = 4,
            cancelledApplications = 1
        )
    )

    private val _currentUser = MutableStateFlow(users["user1"] ?: User())

    override suspend fun getUser(userId: String): User {
        delay(100) // simulate network delay
        return users[userId] ?: User()
    }

    override suspend fun updateUser(user: User) {
        delay(100)
        _currentUser.value = user
    }

    override suspend fun createUser(user: User) {
        delay(100)
        _currentUser.value = user
    }

    override suspend fun deleteUser(userId: String) {
        delay(100)
        _currentUser.value = User()
    }

    override fun getUserFlow(userId: String): StateFlow<User> {
        return _currentUser
    }
}