package com.example.careernest.chatmodule

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.data.model.Chat
import com.example.careernest.chatmodule.ChatsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsScreen(
    onChatClicked: (chatId: String) -> Unit,
    chatsViewModel: ChatsViewModel = viewModel()
) {
    // Collect the list of chats from the ViewModel
    val chats by chatsViewModel.chats.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Conversations") }) }
    ) { padding ->
        if (chats.isEmpty()) {
            // If it is, show the "empty state" message.
            EmptyChatScreen(modifier = Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(chats) { chat ->
                    ChatItem(chat = chat, onChatClicked = onChatClicked)
                }
            }
        }
    }
}

@Composable
fun EmptyChatScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "You have no conversations yet.\n\nStart a chat by visiting a user's profile.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}


@Composable
fun ChatItem(chat: Chat, onChatClicked: (chatId: String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChatClicked(chat.id) }
            .padding(16.dp)
    ) {
        // TODO: In a real app, you would fetch the other user's name from their UID
        Text("Chat with: ${chat.participants.find { it != /* your current user UID */ "" }}", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(4.dp))
        Text(chat.lastMessage, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
    }
    HorizontalDivider()
}