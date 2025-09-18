package com.example.careernest.data.model

data class Resume(
    val id: String = "",
    val userId: String = "",
    val fileName: String = "",
    val filePath: String = "",
    val cloudUrl: String = "",
    val fileType: String = "", // "pdf", "doc", "docx"
    val uploadDate: Long = System.currentTimeMillis(),
    val fileSize: Long = 0L,
    val isUploaded: Boolean = false
){
    constructor() : this("", "", "", "", "", "", 0L, 0L, false)
}