package com.example.careernest.data.model

data class Review(
    var id: String = "",
    val companyId: String = "",
    val userId: String = "",
    val userDisplayName: String = "",
    val rating: Double = 0.0,
    val title: String = "",
    val content: String = "",
    val createdAt: com.google.firebase.Timestamp? = null,
    val isAnonymous: Boolean = false,
    val position: String = "",
    val workDuration: String = "",
    val reviewerName: String = ""
) {
    constructor() : this("", "", "", "", 0.0, "", "", null, false, "", "", "")
}