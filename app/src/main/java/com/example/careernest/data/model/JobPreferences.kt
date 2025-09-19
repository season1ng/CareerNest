package com.example.careernest.data.model

data class JobPreferences(
    val availability: String = "",
    val preferredWorkTypes: List<String> = emptyList(),
    val preferredLocations: String = "",
    val salaryType: String = "Monthly", // Annual, Monthly, Hourly
    val salaryExpectation: String = "",
    val classificationsOfInterest: List<String> = emptyList()
)