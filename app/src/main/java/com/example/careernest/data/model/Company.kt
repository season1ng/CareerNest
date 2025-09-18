package com.example.careernest.data.model

// If you need to add these fields to your Company data class
data class Company(
    val id: String,
    val name: String,
    val description: String,
    val rating: Float = 0.0f,
    val reviewCount: Int = 0,
    val industry: String? = null,
    val specialties: String? = null,
    val logo: String? = null,
    val location: String? = null,
    val website: String? = null,
    val founded: String? = null,
    val employeeCount: String? = null
)