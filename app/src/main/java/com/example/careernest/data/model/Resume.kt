package com.example.careernest.data.model

data class Resume(
    val id: String = "",
    val fileName: String = "",
    val filePath: String = "",
    val fileType: String = "", // "pdf", "doc", "docx"
    val uploadDate: Long = System.currentTimeMillis(),
    val fileSize: Long = 0L
)