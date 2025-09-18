package com.example.careernest.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Represents a conversation between two or more users.
 */
data class Chat(
    val id: String = "",
    val participants: List<String> = emptyList(), // List of user UIDs
    val lastMessage: String = "",
    @ServerTimestamp val lastMessageTimestamp: Date? = null
)