package com.example.careernest.utils

import java.text.SimpleDateFormat
import java.util.*

object FileUtils {
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
            bytes >= 1024 -> "%.1f KB".format(bytes / 1024.0)
            else -> "$bytes bytes"
        }
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun getAppTypeForFile(fileType: String): String {
        return when (fileType.lowercase()) {
            "pdf" -> "PDF Reader"
            "doc", "docx" -> "Word"
            else -> "External App"
        }
    }
}