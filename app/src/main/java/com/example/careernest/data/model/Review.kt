package com.example.careernest.data.model

data class Review(
    val id: String,
    val companyId: String,
    val rating: Float,
    val title: String,
    val content: String,
    val reviewerName: String,
    val date: String,
    val pros: String,
    val cons: String
)