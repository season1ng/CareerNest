package com.example.careernest.chatmodule
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careernest.data.model.Message
import com.example.careernest.chatmodule.ChatViewModel
import com.google.firebase.auth.auth
import com.google.firebase.Firebase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chatViewModel: ChatViewModel // We'll pass this in from the NavGraph
) {
//    val messages by chatViewModel.messages.collectAsState()
//    val currentMessageText by chatViewModel.currentMessageText.collectAsState()

    Column (
        modifier = Modifier.fillMaxSize()
    ){
        MessageList(modifier = Modifier.weight(1f), messageList = chatViewModel.messageList)
        MessageInput(
            onMessageSend =  {
                chatViewModel.sendMessage(it)
            }
        )
    }
}

//@Composable
//fun MessageBubble(message: Message) {
//    val currentUserId = Firebase.auth.currentUser?.uid
//    val isMyMessage = message.senderId == currentUserId
//    val horizontalArrangement = if (isMyMessage) Arrangement.End else Arrangement.Start
//    val bubbleColor = if (isMyMessage) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
//
//    Row(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(horizontal = 8.dp, vertical = 4.dp),
//        horizontalArrangement = horizontalArrangement
//    ) {
//        Box(
//            modifier = Modifier
//                .clip(RoundedCornerShape(16.dp))
//                .background(bubbleColor)
//                .padding(12.dp)
//        ) {
//            Text(text = message.text)
//        }
//    }
//}

@Composable
fun MessageList(modifier: Modifier = Modifier, messageList: List<MessageModel>) {
    LazyColumn (
        modifier = modifier,
        reverseLayout = true
    ){
        items(messageList.reversed()) {
            MessageRow(messageModel = it)
        }
    }
}

@Composable
fun MessageRow(messageModel: MessageModel) {
    val isModel = messageModel.role == "model"

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box (
            modifier = Modifier.fillMaxWidth()
        ){
            Box (
                modifier = Modifier.align(if(isModel) Alignment.BottomStart else Alignment.BottomEnd)
                    .padding(
                        start = if(isModel) 8.dp else 70.dp,
                        end = if(isModel) 70.dp else 8.dp,
                        top = 8.dp,
                        bottom = 8.dp
                    )
                    .background(Color.Red)
                    .padding(16.dp)
            ){
                Text(
                    text = messageModel.message,
                    fontWeight = FontWeight.W500,
                    color = Color.White
                )
            }
        }
    }
}
@Composable
fun MessageInput(
    onMessageSend: (String) -> Unit
) {
    var messsage by remember {
        mutableStateOf("")
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .imePadding(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = messsage,
            onValueChange = { messsage = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text("Type a message...") }
        )
        IconButton(onClick = {}) {
            Icon(imageVector = Icons.Default.Send, contentDescription = "Send"  )
        }

    }
}
//@Composable
//fun MessageInput(
//    value: String,
//    onValueChange: (String) -> Unit,
//    onSendClicked: () -> Unit
//) {
//    Row(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(8.dp),
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        OutlinedTextField(
//            value = value,
//            onValueChange = onValueChange,
//            modifier = Modifier.weight(1f),
//            placeholder = { Text("Type a message...") }
//        )
//        IconButton(onClick = onSendClicked, enabled = value.isNotBlank()) {
//            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
//        }
//    }
//}