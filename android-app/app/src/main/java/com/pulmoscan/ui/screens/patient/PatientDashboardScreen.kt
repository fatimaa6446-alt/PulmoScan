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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pulmoscan.ui.theme.DarkBg
import com.pulmoscan.ui.theme.DarkCard
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.Secondary
import com.pulmoscan.ui.theme.White

@Composable
fun PatientDashboardScreen(navController: NavHostController) {
    val selectedTab = remember { mutableStateOf("Lung diseem") }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBg)
                    .padding(vertical = 24.dp, horizontal = 16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Lung disease detection",
                        color = White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Profensoroft 2.0",
                        color = Color(0xFF7FC8E0),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Category Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val tabs = listOf("Poctal", "Cenge", "Usan", "Lung diseem", "Sit")
                tabs.forEach { tab ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (selectedTab.value == tab) Primary
                                else DarkCard
                            )
                            .clickable { selectedTab.value = tab }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tab,
                            color = if (selectedTab.value == tab) Color(0xFF0F2D3A) else White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Lung Disease Results Title
            Text(
                text = "Lung disease results:",
                color = White,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Large Result Number
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column {
                    Text(
                        text = "38, 1313",
                        color = White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mericy: ",
                            color = Color(0xFF7FC8E0),
                            fontSize = 12.sp
                        )
                        Text(
                            text = "10% - ",
                            color = Color(0xFF7FC8E0),
                            fontSize = 12.sp
                        )
                        Text(
                            text = "↑ 101g",
                            color = Primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Disease Labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("Smatingy", "Pigost", "31 laus", "25 noinps").forEach { label ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1A3A45))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            color = Color(0xFF7FC8E0),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Circular Lung Visualization
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer circle (larger)
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .background(Primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    // Inner circle with lung icon
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape)
                            .background(Primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🫁",
                            fontSize = 80.sp
                        )
                    }
                }

                // Corner icons
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "Delete",
                    tint = Color(0xFF7FC8E0),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Quick Action Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButtonDark(
                    icon = Icons.Default.Visibility,
                    title = "View My Reports",
                    subtitle = "All your analyzed scans",
                    onClick = { navController.navigate("patient_reports") }
                )

                QuickActionButtonDark(
                    icon = Icons.Default.Chat,
                    title = "Contact Doctor",
                    subtitle = "Send a message",
                    onClick = { navController.navigate("patient_chat") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Doctor Info Card
            DoctorInfoCardDark()

            Spacer(modifier = Modifier.height(16.dp))

            // Latest Report Card
            LatestReportCardDark()

            Spacer(modifier = Modifier.height(100.dp))
        }

        // Bottom Navigation
        BottomNavBarDark(
            modifier = Modifier.align(Alignment.BottomCenter),
            navController = navController,
            currentRoute = "patient_dashboard"
        )
    }
}

@Composable
private fun QuickActionButtonDark(
    icon: androidx.compose.material.icons.Icons.Default,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Primary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = White
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Text(text = "→", color = Primary, fontSize = 20.sp)
        }
    }
}

@Composable
private fun DoctorInfoCardDark() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Assigned Doctor",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF7FC8E0)
            )
            Text(
                text = "Dr. Sarah Chen",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = White,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = "Pulmonology Specialist",
                fontSize = 12.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "City Medical Center",
                fontSize = 11.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun LatestReportCardDark() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "✓ Latest Report",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Secondary
            )
            Text(
                text = "Normal",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = White,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = "Confidence: 96%",
                fontSize = 12.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Shared 2 days ago",
                fontSize = 11.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(top = 2.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .background(Primary, shape = RoundedCornerShape(8.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "View Full Report",
                    color = DarkBg,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun BottomNavBarDark(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    currentRoute: String
) {
    val tabs = listOf(
        Triple(Icons.Default.Home, "patient_dashboard", "home"),
        Triple(Icons.Default.Description, "patient_reports", "reports"),
        Triple(Icons.Default.Chat, "patient_chat", "chat"),
        Triple(Icons.Default.Person, "patient_profile", "profile")
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { (icon, route, contentDesc) ->
                Icon(
                    imageVector = icon,
                    contentDescription = contentDesc,
                    tint = if (currentRoute == route) Primary else Color(0xFF7FC8E0),
                    modifier = Modifier
                        .size(24.dp)
                        .clickable {
                            if (currentRoute != route) {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.startDestinationId)
                                    launchSingleTop = true
                                }
                            }
                        }
                )
            }
        }
    }
}
