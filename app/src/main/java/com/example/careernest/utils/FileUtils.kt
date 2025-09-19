package com.example.careernest.utils

import java.text.SimpleDateFormat
import java.util.*

object FileUtils {
    // File upload-related functions removed - formatFileSize, getAppTypeForFile
    
    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}