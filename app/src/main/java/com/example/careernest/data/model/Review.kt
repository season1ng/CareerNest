package com.example.careernest.data.model

data class Review(
    val id: String = "",
    val companyId: String = "",   // Links review to a company
    val rating: Float = 0f,
    val title: String = "",
    val content: String = "",
    val reviewerName: String = "",
    val date: String = "",
    val pros: String = "",
    val cons: String = ""
)
