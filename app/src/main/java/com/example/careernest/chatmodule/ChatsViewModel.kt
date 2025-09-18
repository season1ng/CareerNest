package com.example.careernest.chatmodule

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.careernest.data.model.Chat
import com.google.firebase.auth.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
class ChatsViewModel : ViewModel() {
    private val db = Firebase.firestore
    private val currentUserId = Firebase.auth.currentUser?.uid

    private val _chats = MutableStateFlow<List<Chat>>(emptyList())
    val chats = _chats.asStateFlow()

    init {
        listenForChats()
    }

    private fun listenForChats() {
        if (currentUserId == null) return

        // Query for chats where the current user is a participant
        db.collection("chats")
            .whereArrayContains("participants", currentUserId)
            .orderBy("lastMessageTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { querySnapshot, error ->
                if (error != null) {
                    Log.e("ChatsVM", "Listen failed.", error)
                    return@addSnapshotListener
                }
                if (querySnapshot != null) {
                    _chats.value = querySnapshot.toObjects(Chat::class.java)
                }
            }
    }
}