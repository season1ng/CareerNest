package com.example.careernest.data.model

import com.google.firebase.firestore.DocumentId

data class Company(
    @DocumentId
    var id: String = "",

    val name: String = "",
    val rating: Double = 0.0,
    val email: String = "",
    val reviewCount: Int = 0,
    val description: String = "",
    val specialties: String = "",
    val logoUrl: String = "",
    val location: String = "",
    val industry: String = "",
    val userType: String = "",
    val phoneNumber: String = "",
    val founded: String = "",
    val employeeCount: String = ""
)