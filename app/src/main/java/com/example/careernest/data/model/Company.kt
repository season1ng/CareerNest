package com.example.careernest.data.model

data class Company(
    val id: String,
    val name: String,
    val rating: Float, // e.g., 4.2
    val reviewCount: Int,
    val description: String,
    val logoUrl: String? = null
)