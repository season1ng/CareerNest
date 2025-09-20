package com.example.careernest.chatmodule

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.careernest.Constants
import com.example.careernest.data.model.Message
import com.google.ai.client.generativeai.GenerativeModel
import com.google.firebase.auth.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

//class ChatViewModel(
//    savedStateHandle: SavedStateHandle
//) : ViewModel() {
//    private val db = Firebase.firestore
//    private val currentUserId = Firebase.auth.currentUser?.uid
//    // Retrieve the chatId passed from the NavGraph
//    private val chatId: String = savedStateHandle.get<String>("chatId")!!
//
//    private val _messages = MutableStateFlow<List<Message>>(emptyList())
//    val messages = _messages.asStateFlow()
//
//    private val _currentMessageText = MutableStateFlow("")
//    val currentMessageText = _currentMessageText.asStateFlow()
//
//    init {
//        listenForMessages()
//    }
//
//    fun onMessageChange(newText: String) {
//        _currentMessageText.value = newText
//    }

//    fun sendMessage() {
//        if (currentUserId == null || _currentMessageText.value.isBlank()) return
//
//        val message = Message(
//            senderId = currentUserId,
//            text = _currentMessageText.value
//        )
//
//        // Clear the input field
//        _currentMessageText.value = ""
//
//        // Add message to the 'messages' subcollection
//        db.collection("chats").document(chatId)
//            .collection("messages")
//            .add(message)
//            .addOnSuccessListener {
//                // Also, update the 'lastMessage' in the parent chat document
//                db.collection("chats").document(chatId)
//                    .update("lastMessage", message.text, "lastMessageTimestamp", Date())
//            }
//private fun listenForMessages() {
//    db.collection("chats").document(chatId)
//        .collection("messages")
//        .orderBy("timestamp", Query.Direction.DESCENDING) // Get newest messages first
//        .limit(50) // Only load the last 50 messages initially
//        .addSnapshotListener { querySnapshot, error ->
//            if (error != null) {
//                Log.e("ChatVM", "Listen failed.", error)
//                return@addSnapshotListener
//            }
//            if (querySnapshot != null) {
//                _messages.value = querySnapshot.toObjects(Message::class.java)
//            }
//        }
//}
//    }

class ChatViewModel : ViewModel() {

    val messageList by lazy {
        mutableStateListOf<MessageModel>()
    }
    val generativeModel : GenerativeModel = GenerativeModel(
        modelName = "gemini-pro",
        apiKey = Constants.apiKey
    )
    fun sendMessage(question : String) {
        viewModelScope.launch {
            val chat = generativeModel.startChat()
            messageList.add(MessageModel(question, "user"))
            val response = chat.sendMessage(question)
            messageList.add(MessageModel(response.text.toString(), "model"))
        }
    }

}