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
    private val users = mutableMapOf<String, MutableStateFlow<User>>(
        "1" to MutableStateFlow(
            User(
                id = "1",
                firstName = "Ahmad",
                lastName = "Rahman",
                email = "ahmad.rahman@email.com",
                phoneNumber = "+60123456789",
                homeLocation = "Kuala Lumpur, Malaysia",
                pendingApplications = 2,
                successfulApplications = 3,
                cancelledApplications = 1,
                jobPreferences = "Software Developer, Full-time, Kuala Lumpur",
                skills = "Kotlin, Java, Android Development, React Native, Firebase",
                experienceLevel = "Mid-level",
                preferredSalaryRange = "RM 4000 - RM 6000",
                availability = "2 weeks notice"
            )
        ),
        "2" to MutableStateFlow(
            User(
                id = "2",
                firstName = "Siti",
                lastName = "Aminah",
                email = "siti.aminah@email.com",
                phoneNumber = "+60187654321",
                homeLocation = "Petaling Jaya, Selangor",
                pendingApplications = 1,
                successfulApplications = 5,
                cancelledApplications = 0,
                jobPreferences = "UI/UX Designer, Remote work, Part-time flexible",
                skills = "Figma, Adobe XD, Photoshop, Illustrator, User Research, Prototyping",
                experienceLevel = "Senior",
                preferredSalaryRange = "RM 5000 - RM 8000",
                availability = "Immediate"
            )
        ),
        "3" to MutableStateFlow(
            User(
                id = "3",
                firstName = "Lim",
                lastName = "Wei Ming",
                email = "lim.weiming@email.com",
                phoneNumber = "+60198765432",
                homeLocation = "Shah Alam, Selangor",
                pendingApplications = 3,
                successfulApplications = 1,
                cancelledApplications = 2,
                jobPreferences = "Data Analyst, Full-time, Selangor",
                skills = "Python, SQL, Excel, Power BI, Data Visualization, Statistics",
                experienceLevel = "Junior",
                preferredSalaryRange = "RM 3000 - RM 4500",
                availability = "1 month notice"
            )
        ),
        "4" to MutableStateFlow(
            User(
                id = "4",
                firstName = "Priya",
                lastName = "Sharma",
                email = "priya.sharma@email.com",
                phoneNumber = "+60156789012",
                homeLocation = "Cyberjaya, Selangor",
                pendingApplications = 1,
                successfulApplications = 7,
                cancelledApplications = 1,
                jobPreferences = "Project Manager, Hybrid work, Full-time",
                skills = "Agile, Scrum, JIRA, Confluence, Risk Management, Team Leadership",
                experienceLevel = "Senior",
                preferredSalaryRange = "RM 6000 - RM 10000",
                availability = "Immediate"
            )
        ),
        "5" to MutableStateFlow(
            User(
                id = "5",
                firstName = "Muhammad",
                lastName = "Ali",
                email = "muhammad.ali@email.com",
                phoneNumber = "+60134567890",
                homeLocation = "Setapak, Kuala Lumpur",
                pendingApplications = 4,
                successfulApplications = 2,
                cancelledApplications = 3,
                jobPreferences = "Marketing Executive, Full-time, Kuala Lumpur",
                skills = "Digital Marketing, Social Media, SEO, Google Ads, Content Creation",
                experienceLevel = "Mid-level",
                preferredSalaryRange = "RM 3500 - RM 5000",
                availability = "2 weeks notice"
            )
        ),
        "6" to MutableStateFlow(
            User(
                id = "6",
                firstName = "Lisa",
                lastName = "Tan",
                email = "lisa.tan@email.com",
                phoneNumber = "+60167890123",
                homeLocation = "Bangsar, Kuala Lumpur",
                pendingApplications = 0,
                successfulApplications = 4,
                cancelledApplications = 1,
                jobPreferences = "Accountant, Full-time, Remote work preferred",
                skills = "QuickBooks, Excel, Financial Analysis, Tax Preparation, Auditing",
                experienceLevel = "Mid-level",
                preferredSalaryRange = "RM 4000 - RM 6000",
                availability = "1 month notice"
            )
        ),
        "7" to MutableStateFlow(
            User(
                id = "7",
                firstName = "Raj",
                lastName = "Kumar",
                email = "raj.kumar@email.com",
                phoneNumber = "+60145678901",
                homeLocation = "Puchong, Selangor",
                pendingApplications = 2,
                successfulApplications = 6,
                cancelledApplications = 2,
                jobPreferences = "Software Engineer, Full-time, Tech company",
                skills = "JavaScript, React, Node.js, Python, AWS, Docker, Git",
                experienceLevel = "Senior",
                preferredSalaryRange = "RM 7000 - RM 12000",
                availability = "Immediate"
            )
        ),
        "8" to MutableStateFlow(
            User(
                id = "8",
                firstName = "Nurul",
                lastName = "Huda",
                email = "nurul.huda@email.com",
                phoneNumber = "+60178901234",
                homeLocation = "Ampang, Selangor",
                pendingApplications = 1,
                successfulApplications = 3,
                cancelledApplications = 0,
                jobPreferences = "HR Executive, Full-time, Selangor area",
                skills = "Recruitment, Employee Relations, Payroll, HR Policies, Training",
                experienceLevel = "Junior",
                preferredSalaryRange = "RM 3000 - RM 4000",
                availability = "2 weeks notice"
            )
        )
    )

    override suspend fun getUser(userId: String): User {
        return users[userId]?.value ?: throw NoSuchElementException("User not found: $userId")
    }

    override suspend fun updateUser(user: User) {
        users[user.id]?.value = user
    }

    override suspend fun createUser(user: User) {
        users[user.id] = MutableStateFlow(user)
    }

    override suspend fun deleteUser(userId: String) {
        users.remove(userId)
    }

    override fun getUserFlow(userId: String): StateFlow<User> {
        return users[userId] ?: throw NoSuchElementException("User not found: $userId")
    }

    // Additional helper method for getting all users (needed for matching)
    suspend fun getAllUsers(): List<User> {
        return users.values.map { it.value }
    }

    suspend fun getUserById(userId: String): User {
        return getUser(userId)
    }
}