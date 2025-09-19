package com.example.careernest.data.model

data class PersonalInfo(
    val fullName: String = "",
    val title: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val profile: String = ""
) {
    constructor() : this("", "", "", "", "", "")
}

data class WorkExperience(
    val position: String = "",
    val company: String = "",
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val responsibilities: List<String> = emptyList()
) {
    constructor() : this("", "", "", "", "", emptyList())
}

data class AdditionalExpertise(
    val skill: String = "",
    val experience: String = ""
) {
    constructor() : this("", "")
}

data class Resume(
    val id: String = "",
    val userId: String = "",
    // Resume content only
    val personalInfo: PersonalInfo = PersonalInfo(),
    val education: List<Education> = emptyList(),
    val workExperience: List<WorkExperience> = emptyList(),
    val coreSkills: List<String> = emptyList(),
    val additionalExpertise: List<AdditionalExpertise> = emptyList(),
    val lastModified: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", PersonalInfo(), emptyList(), emptyList(), emptyList(), emptyList(), 0L)
}