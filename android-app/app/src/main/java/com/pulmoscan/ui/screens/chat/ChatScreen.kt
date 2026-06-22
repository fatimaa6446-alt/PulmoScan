package com.pulmoscan.ui.screens.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pulmoscan.ui.theme.DarkBg
import com.pulmoscan.ui.theme.DarkCard
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White

data class ChatMessage(
    val id: String,
    val senderId: String,
    val senderName: String,
    val content: String,
    val timestamp: String,
    val isCurrentUser: Boolean
)

@Composable
fun ChatScreen(navController: NavHostController, recipientName: String = "Dr. Sarah Chen") {
    val messageInput = remember { mutableStateOf("") }
    val messages = remember {
        mutableStateOf(
            listOf(
                ChatMessage(
                    "1",
                    "doctor",
                    "Dr. Sarah Chen",
                    "Hello! How are you feeling today?",
                    "10:30 AM",
                    false
                ),
                ChatMessage(
                    "2",
                    "patient",
                    "You",
                    "Hi Dr. Chen, I've been having some shortness of breath",
                    "10:32 AM",
                    true
                ),
                ChatMessage(
                    "3",
                    "doctor",
                    "Dr. Sarah Chen",
                    "I see. When did this start? Have you noticed any triggers?",
                    "10:33 AM",
                    false
                ),
                ChatMessage(
                    "4",
                    "patient",
                    "You",
                    "Started about 3 days ago. It gets worse with physical activity",
                    "10:34 AM",
                    true
                ),
                ChatMessage(
                    "5",
                    "doctor",
                    "Dr. Sarah Chen",
                    "I recommend getting an X-ray done. Let me send you a referral",
                    "10:35 AM",
                    false
                )
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCard)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Primary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipientName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                    Text(
                        text = "Online",
                        fontSize = 12.sp,
                        color = Color(0xFF4CAF50)
                    )
                }
            }

            // Messages List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                reverseLayout = false
            ) {
                items(messages.value) { message ->
                    ChatMessageBubble(message)
                }
            }

            // Input Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCard)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = { }) {
                        Icon(
                            imageVector = Icons.Default.AttachFile,
                            contentDescription = "Attach",
                            tint = Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    OutlinedTextField(
                        value = messageInput.value,
                        onValueChange = { messageInput.value = it },
                        placeholder = { Text("Type a message...", color = Color(0xFF5A8A9B)) },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = White,
                            unfocusedTextColor = White,
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = Color(0xFF3A5A70),
                            cursorColor = Primary
                        )
                    )

                    IconButton(
                        onClick = {
                            if (messageInput.value.isNotEmpty()) {
                                val newMessage = ChatMessage(
                                    id = "${messages.value.size + 1}",
                                    senderId = "patient",
                                    senderName = "You",
                                    content = messageInput.value,
                                    timestamp = "now",
                                    isCurrentUser = true
                                )
                                messages.value = messages.value + newMessage
                                messageInput.value = ""
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send",
                            tint = Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = if (message.isCurrentUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = if (message.isCurrentUser) Primary else DarkCard,
                    shape = RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 12.dp,
                        bottomStart = if (message.isCurrentUser) 12.dp else 0.dp,
                        bottomEnd = if (message.isCurrentUser) 0.dp else 12.dp
                    )
                )
                .padding(12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Column {
                Text(
                    text = message.senderName,
                    fontSize = 10.sp,
                    color = if (message.isCurrentUser) Color.Black else Color(0xFF7FC8E0),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = message.content,
                    fontSize = 14.sp,
                    color = if (message.isCurrentUser) Color.Black else White,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = message.timestamp,
                    fontSize = 10.sp,
                    color = if (message.isCurrentUser) Color.Black.copy(alpha = 0.7f) else Color(0xFF7FC8E0).copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
