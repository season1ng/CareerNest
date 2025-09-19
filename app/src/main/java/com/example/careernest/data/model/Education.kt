package com.example.careernest.data.model

data class Education(
    val id: String = "",
    val degree: String = "", // Also serves as courseOrQualification
    val institution: String = "",
    val location: String = "",
    val department: String = "", // Also serves as courseHighlights
    val startYear: String = "",
    val endYear: String = "" // Also serves as expectedFinish
) {
    constructor() : this("", "", "", "", "", "", "")
    
    // Convenience properties for backward compatibility
    val courseOrQualification: String get() = degree
    val expectedFinish: String get() = endYear
    val courseHighlights: String get() = department
}