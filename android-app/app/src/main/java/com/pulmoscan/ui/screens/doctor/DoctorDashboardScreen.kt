package com.pulmoscan.ui.screens.doctor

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.pulmoscan.ui.theme.White

@Composable
fun DoctorDashboardScreen(navController: NavHostController) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) {
            HeaderSection()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WelcomeSection()

                Spacer(modifier = Modifier.height(20.dp))

                QuickActionsSection(navController)

                Spacer(modifier = Modifier.height(20.dp))

                StatsSection()

                Spacer(modifier = Modifier.height(20.dp))

                PatientsListSection()

                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        BottomNavBarDark(
            modifier = Modifier.align(Alignment.BottomCenter),
            navController = navController,
            currentRoute = "doctor_dashboard"
        )
    }
}

@Composable
private fun HeaderSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkBg)
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Welcome",
                color = Color(0xFF7FC8E0),
                fontSize = 14.sp,
                alpha = 0.9f
            )
            Text(
                text = "Dr. Sarah Chen",
                color = White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Pulmonology Specialist",
                color = Color(0xFF7FC8E0),
                fontSize = 12.sp,
                alpha = 0.75f,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun WelcomeSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Today's Summary",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = White
            )
            Text(
                text = "You have 5 pending reports and 2 patient consultations",
                fontSize = 12.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun QuickActionsSection(navController: NavHostController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = { navController.navigate("doctor_scan") },
            modifier = Modifier
                .weight(1f)
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "New Scan",
                modifier = Modifier.size(20.dp),
                tint = Color.Black
            )
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text("New Scan", color = Color.Black, fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = { navController.navigate("doctor_telemedicine") },
            modifier = Modifier
                .weight(1f)
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.VideoCall,
                contentDescription = "Telemedicine",
                modifier = Modifier.size(20.dp),
                tint = Color.White
            )
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text("Consult", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatsSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard("5", "Reports", "Pending")
        StatCard("12", "Patients", "Assigned")
        StatCard("8", "Messages", "Unread")
    }
}

@Composable
private fun StatCard(number: String, title: String, subtitle: String) {
    Card(
        modifier = Modifier.weight(1f),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = number,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Primary
            )
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = White,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun PatientsListSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Recent Patients",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = White,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        PatientListItem("John Anderson", "Pending Review", "2 hours ago")
        Spacer(modifier = Modifier.height(8.dp))
        PatientListItem("Jane Smith", "Consultation", "5 hours ago")
        Spacer(modifier = Modifier.height(8.dp))
        PatientListItem("Mike Johnson", "Follow-up", "1 day ago")
    }
}

@Composable
private fun PatientListItem(name: String, status: String, time: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = White
                )
                Text(
                    text = status,
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Text(
                text = time,
                fontSize = 10.sp,
                color = Color(0xFF7FC8E0)
            )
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
        Triple(Icons.Default.Home, "doctor_dashboard", "home"),
        Triple(Icons.Default.Description, "doctor_reports", "reports"),
        Triple(Icons.Default.Chat, "doctor_chat", "chat"),
        Triple(Icons.Default.VideoCall, "doctor_telemedicine", "telemedicine"),
        Triple(Icons.Default.Person, "doctor_profile", "profile")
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
