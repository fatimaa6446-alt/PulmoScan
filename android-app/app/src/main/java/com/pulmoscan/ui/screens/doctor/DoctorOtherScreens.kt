package com.pulmoscan.ui.screens.doctor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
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
fun DoctorReportsScreen(navController: NavHostController) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) {
            ScreenHeaderDark("Reports", navController)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Reports Screen", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = White)
            }
        }

        BottomNavBarDarkMinimal(
            modifier = Modifier.align(Alignment.BottomCenter),
            navController = navController,
            currentRoute = "doctor_reports"
        )
    }
}

@Composable
fun DoctorChatScreen(navController: NavHostController) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) {
            ScreenHeaderDark("Chat", navController)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Chat Screen", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = White)
            }
        }

        BottomNavBarDarkMinimal(
            modifier = Modifier.align(Alignment.BottomCenter),
            navController = navController,
            currentRoute = "doctor_chat"
        )
    }
}

@Composable
fun DoctorProfileScreen(navController: NavHostController) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) {
            ScreenHeaderDark("Profile", navController)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Profile Screen", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = White)
            }
        }

        BottomNavBarDarkMinimal(
            modifier = Modifier.align(Alignment.BottomCenter),
            navController = navController,
            currentRoute = "doctor_profile"
        )
    }
}

@Composable
fun DoctorAIScanScreen(navController: NavHostController) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) {
            ScreenHeaderDark("AI Scan", navController)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("AI Scan Screen", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = White)
            }
        }

        BottomNavBarDarkMinimal(
            modifier = Modifier.align(Alignment.BottomCenter),
            navController = navController,
            currentRoute = "doctor_scan"
        )
    }
}

@Composable
fun DoctorTelemedicineScreen(navController: NavHostController) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) {
            ScreenHeaderDark("Telemedicine", navController)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Telemedicine Screen", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = White)
            }
        }

        BottomNavBarDarkMinimal(
            modifier = Modifier.align(Alignment.BottomCenter),
            navController = navController,
            currentRoute = "doctor_telemedicine"
        )
    }
}

@Composable
private fun ScreenHeaderDark(title: String, navController: NavHostController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkCard)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Primary,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { navController.popBackStack() }
            )
            Text(
                text = title,
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            )
        }
    }
}

@Composable
private fun BottomNavBarDarkMinimal(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    currentRoute: String
) {
    val tabs = listOf(
        Triple(Icons.Default.Home, "doctor_dashboard", "home"),
        Triple(Icons.Default.Description, "doctor_reports", "reports"),
        Triple(Icons.Default.Chat, "doctor_chat", "chat"),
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
