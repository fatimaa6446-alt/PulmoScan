package com.pulmoscan.ui.screens.telemedicine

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.pulmoscan.ui.theme.Error
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White

@Composable
fun VideoCallScreenRefined(navController: NavHostController) {
    val isMuted = remember { mutableStateOf(false) }
    val isCameraOn = remember { mutableStateOf(true) }
    val elapsedTime = remember { mutableStateOf("0:04:25") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Main Video Frame
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1A3A45)),
            contentAlignment = Alignment.Center
        ) {
            Text("👨‍⚕️", fontSize = 120.sp)

            // Timer at top
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp)
                    .background(Color(0xFF0F2D3A).copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    "Consultation • ${elapsedTime.value}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = White
                )
            }

            // Self-Video in bottom-right corner
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 120.dp)
                    .size(100.dp)
                    .background(Color(0xFF2A5A70), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🙋", fontSize = 48.sp)
            }

            // Control Buttons at Bottom
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 24.dp, start = 20.dp, end = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mute Button
                VideoControlButton(
                    icon = if (isMuted.value) Icons.Filled.MicOff else Icons.Filled.Mic,
                    label = "Mute",
                    backgroundColor = Color(0xFF1A4A55),
                    onClick = { isMuted.value = !isMuted.value },
                    modifier = Modifier.weight(1f)
                )

                // Camera Button
                VideoControlButton(
                    icon = if (isCameraOn.value) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                    label = "Camera",
                    backgroundColor = Color(0xFF1A4A55),
                    onClick = { isCameraOn.value = !isCameraOn.value },
                    modifier = Modifier.weight(1f)
                )

                // End Call Button (RED)
                VideoControlButton(
                    icon = Icons.Filled.Call,
                    label = "End",
                    backgroundColor = Error,
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.weight(1f)
                )

                // More Button
                VideoControlButton(
                    icon = Icons.Filled.MoreVert,
                    label = "More",
                    backgroundColor = Color(0xFF1A4A55),
                    onClick = { },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun VideoControlButton(
    icon: androidx.compose.material.icons.Icons.Filled,
    label: String,
    backgroundColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(56.dp)
            .background(backgroundColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (backgroundColor == Error) White else Primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                label,
                fontSize = 9.sp,
                color = if (backgroundColor == Error) White else Primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
