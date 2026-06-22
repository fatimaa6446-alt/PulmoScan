package com.pulmoscan.ui.screens.patient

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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

@Composable
fun PatientDashboardScreenRefined(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "👤 Sarah Johnson",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "Patient",
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0)
                )
            }
            IconButton(onClick = { }, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Filled.MoreVert,
                    contentDescription = "Menu",
                    tint = Primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp)
        ) {
            item {
                Text(
                    "Welcome Back, Sarah!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            // Quick Stats Section
            item {
                Text(
                    "📊 QUICK STATS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardStatCard(
                        label = "My Doctors",
                        value = "2",
                        color = Primary,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        label = "Scans Done",
                        value = "5",
                        color = Color(0xFF1DD1A1),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardStatCard(
                        label = "Last Checkup",
                        value = "7d",
                        color = Color(0xFFFF9800),
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        label = "Health Score",
                        value = "85%",
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Recent Appointments Section
            item {
                Text(
                    "📅 RECENT APPOINTMENTS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            item {
                AppointmentCard(
                    doctorName = "Dr. Ahmed Khan",
                    specialization = "Pulmonologist",
                    date = "Dec 20, 2024",
                    time = "2:00 PM",
                    status = "Scheduled",
                    statusColor = Primary,
                    onClick = { navController.navigate("video_call") }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                AppointmentCard(
                    doctorName = "Dr. Sarah Miller",
                    specialization = "Respiratory Specialist",
                    date = "Dec 15, 2024",
                    time = "10:30 AM",
                    status = "Completed",
                    statusColor = Color(0xFF1DD1A1),
                    onClick = { }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                AppointmentCard(
                    doctorName = "Dr. Michael Singh",
                    specialization = "Pulmonologist",
                    date = "Dec 10, 2024",
                    time = "3:15 PM",
                    status = "Completed",
                    statusColor = Color(0xFF1DD1A1),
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
private fun DashboardStatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(110.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                label,
                fontSize = 11.sp,
                color = Color(0xFF7FC8E0),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun AppointmentCard(
    doctorName: String,
    specialization: String,
    date: String,
    time: String,
    status: String,
    statusColor: Color,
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        doctorName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        specialization,
                        fontSize = 12.sp,
                        color = Color(0xFF7FC8E0)
                    )
                }
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        status,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "📅 $date",
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0)
                )
                Text(
                    "🕐 $time",
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0)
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
            NavBarItem("🏠", "Home", onClick = { navController.navigate("patient_dashboard") })
            NavBarItem("⬆️", "Scan", onClick = { navController.navigate("scan") })
            NavBarItem("📋", "Reports", onClick = { navController.navigate("reports") })
            NavBarItem("💬", "Chat", onClick = { navController.navigate("chat") })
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
        Text(emoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            label,
            fontSize = 10.sp,
            color = Color(0xFF7FC8E0),
            fontWeight = FontWeight.Medium
        )
    }
}
