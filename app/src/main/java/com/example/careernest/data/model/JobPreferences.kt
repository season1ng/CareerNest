package com.example.careernest.data.model

data class JobPreferences(
    val availability: String = "",
    val preferredWorkTypes: Set<String> = emptySet(),
    val preferredLocations: String = "",
    val salaryType: String = "Monthly", // Annual, Monthly, Hourly
    val salaryExpectation: String = "",
    val classificationsOfInterest: Set<String> = emptySet()
)