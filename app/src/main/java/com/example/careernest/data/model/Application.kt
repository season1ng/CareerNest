package com.example.careernest.data.model

enum class ApplicationStatus {
    PENDING, SUCCESSFUL, CANCELLED
}

data class JobApplication(
    val id: String,
    val jobName: String,
    val jobType: String = "Part time",
    val location: String,
    val timeRange: String,
    val salaryRange: String,
    val status: ApplicationStatus
)