package com.example.careernest.data.model

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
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
    val cancelledApplications: Int = 0,
    val jobPreferences: String? = null, // e.g., "Software Developer, Remote Work, Full-time"
    val skills: String? = null, // e.g., "Kotlin, Java, Android Development, UI/UX Design"
    val experienceLevel: String? = null, // e.g., "Junior", "Mid-level", "Senior"
    val preferredSalaryRange: String? = null, // e.g., "RM 3000 - RM 5000"
    val availability: String? = null // e.g., "Immediate", "2 weeks notice", "1 month notice"
) : Parcelable