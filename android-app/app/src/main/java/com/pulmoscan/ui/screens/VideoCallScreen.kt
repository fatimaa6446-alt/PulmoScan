package com.pulmoscan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.pulmoscan.ui.theme.DarkBg
import com.pulmoscan.ui.theme.DarkCard
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White
import com.pulmoscan.ui.viewmodels.VideoCallViewModel
import com.pulmoscan.services.TwilioVideoCallService

@Composable
fun VideoCallScreen(
    navController: NavHostController,
    sessionId: String,
    recipientName: String,
    viewModel: VideoCallViewModel = viewModel()
) {
    val callState = viewModel.callState.collectAsState()
    var callDuration by remember { mutableStateOf(0L) }

    // Timer for call duration
    LaunchedEffect(callState.value.isCallActive) {
        if (callState.value.isCallActive) {
            while (callState.value.isCallActive) {
                kotlinx.coroutines.delay(1000)
                callDuration++
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Video backgrounds (placeholder)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // Remote video placeholder
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1A1A1A)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = "Remote video",
                        tint = Color(0xFF555555),
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        recipientName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
            }

            // Local video preview (top-right corner)
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .background(Color(0xFF2A2A2A), RoundedCornerShape(8.dp))
                    .border(2.dp, Color(0xFF4CAF50), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Videocam,
                    contentDescription = "Your video",
                    tint = Color(0xFF555555),
                    modifier = Modifier.size(40.dp)
                )
            }

            // Top Bar - Call Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(16.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        recipientName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                    Text(
                        formatDuration(callDuration),
                        fontSize = 12.sp,
                        color = Color(0xFF4CAF50)
                    )
                }

                IconButton(
                    onClick = { navController.popBackStack() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Minimize",
                        tint = White
                    )
                }
            }

            // Bottom Control Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(16.dp)
                    .align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Microphone Toggle
                IconButton(
                    onClick = { viewModel.toggleMicrophone(!callState.value.isMicEnabled) },
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            color = if (callState.value.isMicEnabled) Color(0xFF2A5F70) else Color(0xFFD32F2F),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (callState.value.isMicEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                        contentDescription = "Microphone",
                        tint = White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Video Toggle
                IconButton(
                    onClick = { viewModel.toggleVideo(!callState.value.isVideoEnabled) },
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            color = if (callState.value.isVideoEnabled) Color(0xFF2A5F70) else Color(0xFFD32F2F),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (callState.value.isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                        contentDescription = "Video",
                        tint = White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Speaker Toggle
                IconButton(
                    onClick = {},
                    modifier = Modifier
                        .size(56.dp)
                        .background(color = Color(0xFF2A5F70), shape = CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Speaker",
                        tint = White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // End Call Button
                IconButton(
                    onClick = {
                        viewModel.endCall(sessionId)
                        navController.popBackStack()
                    },
                    modifier = Modifier
                        .size(56.dp)
                        .background(color = Color(0xFFD32F2F), shape = CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "End Call",
                        tint = White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Call Status
            if (callState.value.error != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.Center),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF3A1A1A)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "⚠️ ${callState.value.error}",
                        fontSize = 12.sp,
                        color = Color(0xFFFF6B6B),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun IncomingCallScreen(
    navController: NavHostController,
    callerId: String,
    callerName: String,
    sessionId: String,
    viewModel: VideoCallViewModel = viewModel()
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.Black, Color(0xFF1A1A1A))
                    )
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Videocam,
                contentDescription = "Incoming call",
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "$callerName is calling...",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = White
            )

            Text(
                text = "Telemedicine Consultation",
                fontSize = 12.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(60.dp))

            // Accept and Reject Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Reject Button
                IconButton(
                    onClick = {
                        viewModel.rejectCall(sessionId)
                        navController.popBackStack()
                    },
                    modifier = Modifier
                        .size(70.dp)
                        .weight(1f)
                        .background(color = Color(0xFFD32F2F), shape = CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "Reject",
                        tint = White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Accept Button
                IconButton(
                    onClick = {
                        viewModel.acceptCall(sessionId)
                        navController.navigate("video_call/$sessionId/$callerName")
                    },
                    modifier = Modifier
                        .size(70.dp)
                        .weight(1f)
                        .background(color = Color(0xFF4CAF50), shape = CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Accept",
                        tint = White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    }
}

private fun formatDuration(seconds: Long): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return String.format("%02d:%02d", minutes, secs)
}
