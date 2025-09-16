package com.example.mobile_assignment.data.models

data class Candidate(
    val id: String = "",
    val name: String = "",
    val position: String = "",
    val experience: String = "",
    val skills: String = "",
    val location: String = "",
    val matchPercentage: Int = 0,
    val profileImage: String? = null
)
