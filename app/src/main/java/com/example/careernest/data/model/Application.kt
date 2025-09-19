package com.example.careernest.data.model

data class Application(
    var id: String = "",
    val jobId: String = "",          // reference to Job
    val userId: String = "",         // reference to User
    val applicationAnswer: String = "", // user's answer
    val status: ApplicationStatus = ApplicationStatus.PENDING
)