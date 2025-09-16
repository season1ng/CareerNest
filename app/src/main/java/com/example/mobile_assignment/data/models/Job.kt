package com.example.mobile_assignment.data.models

data class Job(
    val id: String = "",
    val title: String = "",
    val company: String = "",
    val location: String = "",
    val description: String = "",
    val jobType: String = "",
    val benefits: String = "",
    val contactMethod: String = "",
    val locationMap: String = "",
    val appliedCount: Int = 0,
    val daysAgo: String = ""
)
