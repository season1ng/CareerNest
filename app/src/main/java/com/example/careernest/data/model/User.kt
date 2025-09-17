package com.example.careernest.data.model

data class User(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val userType : String = "",
    val phoneNumber: String = "",
    val homeLocation: String = "",
    val profilePictureUrl: String = "",
    val pendingApplications: Int = 0,
    val successfulApplications: Int = 0,
    val cancelledApplications: Int = 0
)