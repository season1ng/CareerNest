package com.example.careernest.data.model

data class Review(
    var id: String = "",
    val companyId: String = "",
    val userId: String = "",
    val userDisplayName: String = "",
    val rating: Float = 0f,
    val title: String = "",
    val content: String = "",
    val createdAt: com.google.firebase.Timestamp? = null,
    val isAnonymous: Boolean = false,
    val position: String = "",
    val workDuration: String = ""
) {
    constructor() : this("", "", "", "", 0f, "", "", null, false, "", "")
}