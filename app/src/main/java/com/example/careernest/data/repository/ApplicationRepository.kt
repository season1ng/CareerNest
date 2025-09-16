package com.example.careernest.data.repository

import com.example.careernest.data.model.JobApplication
import com.example.careernest.data.model.ApplicationStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class ApplicationRepository {
    private val applications = listOf(
        JobApplication(
            id = "1",
            jobName = "Barista",
            location = "Kuala Lumpur",
            timeRange = "9:00 AM - 5:00 PM",
            salaryRange = "RM1.8K - 2.5K",
            status = ApplicationStatus.PENDING
        ),
        JobApplication(
            id = "2",
            jobName = "Graphic Designer",
            location = "Petaling Jaya",
            timeRange = "10:00 AM - 6:00 PM",
            salaryRange = "RM3.0K - 4.5K",
            status = ApplicationStatus.SUCCESSFUL
        ),
        JobApplication(
            id = "3",
            jobName = "Retail Assistant",
            location = "Sungai Buloh",
            timeRange = "1:00 PM - 9:00 PM",
            salaryRange = "RM1.5K - 2.0K",
            status = ApplicationStatus.CANCELLED
        )
    )

    fun getApplications(): Flow<List<JobApplication>> {
        return flowOf(applications)
    }
}