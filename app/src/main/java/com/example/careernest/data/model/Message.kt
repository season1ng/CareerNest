package com.example.careernest.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Represents a single chat message.
 * @ServerTimestamp tells Firebase to automatically set the time on the server.
 * This prevents issues with users having incorrect clock times.
 */
data class Message(
    val senderId: String = "",
    val text: String = "",
    @ServerTimestamp val timestamp: Date? = null
)