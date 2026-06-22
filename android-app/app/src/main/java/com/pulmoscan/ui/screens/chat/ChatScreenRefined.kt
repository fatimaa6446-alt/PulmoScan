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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pulmoscan.ui.theme.DarkBg
import com.pulmoscan.ui.theme.DarkCard
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White

@Composable
fun ChatScreenRefined(navController: NavHostController) {
    val searchQuery = remember { mutableStateOf("") }
    val selectedTab = remember { mutableStateOf("Patients") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                "Chat",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = White,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TabButton(
                    label = "Patients",
                    isSelected = selectedTab.value == "Patients",
                    onClick = { selectedTab.value = "Patients" }
                )
                TabButton(
                    label = "Doctors",
                    isSelected = selectedTab.value == "Doctors",
                    onClick = { selectedTab.value = "Doctors" }
                )
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery.value,
                onValueChange = { searchQuery.value = it },
                placeholder = { Text("Search conversations...", fontSize = 13.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                singleLine = true,
                leadingIcon = {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = Color(0xFF7FC8E0),
                        modifier = Modifier.size(20.dp)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = White,
                    unfocusedTextColor = White,
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = Color(0xFF2A5F70),
                    focusedLabelColor = Primary,
                    unfocusedLabelColor = Color(0xFF7FC8E0),
                    cursorColor = Primary,
                    focusedContainerColor = Color(0xFF1A3A45),
                    unfocusedContainerColor = Color(0xFF1A3A45)
                ),
                textStyle = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 13.sp)
            )
        }

        // Conversations List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                ConversationItem(
                    profileImage = "👨‍⚕️",
                    name = "Dr. Ahmed Khan",
                    lastMessage = "Your X-ray analysis is ready. Please...",
                    timestamp = "2:30 PM",
                    onClick = { }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                ConversationItem(
                    profileImage = "👩‍⚕️",
                    name = "Dr. Sarah Miller",
                    lastMessage = "I reviewed your case. Let's discuss...",
                    timestamp = "1:15 PM",
                    onClick = { }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                ConversationItem(
                    profileImage = "👨",
                    name = "John Doe",
                    lastMessage = "Thank you for your consultation today",
                    timestamp = "11:45 AM",
                    onClick = { }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                ConversationItem(
                    profileImage = "👩",
                    name = "Emily Brown",
                    lastMessage = "Can you send the follow-up document?",
                    timestamp = "Yesterday",
                    onClick = { }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                ConversationItem(
                    profileImage = "👨‍⚕️",
                    name = "Dr. Michael Singh",
                    lastMessage = "Appointment scheduled for next week",
                    timestamp = "Dec 13",
                    onClick = { }
                )
                Spacer(modifier = Modifier.height(60.dp))
            }
        }

        // Bottom Navigation
        BottomNavBar(navController)
    }
}

@Composable
private fun TabButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(bottom = 8.dp)
    ) {
        Text(
            label,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) Primary else Color(0xFF7FC8E0)
        )
        if (isSelected) {
            Box(
                modifier = Modifier
                    .height(3.dp)
                    .fillMaxWidth()
                    .background(Primary, RoundedCornerShape(2.dp))
                    .padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun ConversationItem(
    profileImage: String,
    name: String,
    lastMessage: String,
    timestamp: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Avatar
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Primary.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(profileImage, fontSize = 28.sp)
            }

            // Message Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = White
                    )
                    Text(
                        timestamp,
                        fontSize = 10.sp,
                        color = Color(0xFF5A8A9B)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    lastMessage,
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BottomNavBar(navController: NavHostController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0F2D3A))
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavBarItem("🏠", "Home", onClick = { navController.navigate("doctor_dashboard") })
            NavBarItem("⬆️", "Scan", onClick = { navController.navigate("doctor_scan") })
            NavBarItem("📋", "Reports", onClick = { navController.navigate("reports") })
            NavBarItem("💬", "Chat", onClick = { })
            NavBarItem("👤", "Profile", onClick = { })
        }
    }
}

@Composable
private fun NavBarItem(emoji: String, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Text(emoji, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            label,
            fontSize = 10.sp,
            color = Color(0xFF7FC8E0),
            fontWeight = FontWeight.Medium
        )
    }
}
