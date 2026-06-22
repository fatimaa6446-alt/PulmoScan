package com.pulmoscan.ui.screens.reports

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pulmoscan.ui.theme.DarkBg
import com.pulmoscan.ui.theme.DarkCard
import com.pulmoscan.ui.theme.Error
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White
import com.pulmoscan.ui.theme.Warning

@Composable
fun ReportsScreenRefined(navController: NavHostController) {
    val searchQuery = remember { mutableStateOf("") }
    val selectedFilter = remember { mutableStateOf("All") }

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
                "Reports",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = White,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery.value,
                onValueChange = { searchQuery.value = it },
                placeholder = { Text("Search reports...", fontSize = 13.sp) },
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

        // Filter Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "High Risk", "Medium Risk", "Normal").forEach { filter ->
                FilterChip(
                    label = filter,
                    isSelected = selectedFilter.value == filter,
                    onClick = { selectedFilter.value = filter }
                )
            }
        }

        // Reports List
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
                ReportCard(
                    profileImage = "👨",
                    name = "John Doe",
                    diagnosis = "Pneumonia Detected",
                    date = "Dec 15, 2024 • 2:30 PM",
                    riskLevel = "High Risk",
                    riskColor = Error,
                    onClick = { navController.navigate("full_report") }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                ReportCard(
                    profileImage = "👩",
                    name = "Sarah Smith",
                    diagnosis = "COVID-19 Suspected",
                    date = "Dec 14, 2024 • 10:15 AM",
                    riskLevel = "Medium Risk",
                    riskColor = Warning,
                    onClick = { }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                ReportCard(
                    profileImage = "👨",
                    name = "Mike Brown",
                    diagnosis = "Normal Result",
                    date = "Dec 13, 2024 • 4:45 PM",
                    riskLevel = "Normal",
                    riskColor = Color(0xFF1DD1A1),
                    onClick = { }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                ReportCard(
                    profileImage = "👩",
                    name = "Emily Davis",
                    diagnosis = "Tuberculosis Detected",
                    date = "Dec 12, 2024 • 9:20 AM",
                    riskLevel = "High Risk",
                    riskColor = Error,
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
private fun FilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(
                color = if (isSelected) Primary.copy(alpha = 0.2f) else Color(0xFF1A4A55),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSelected) Primary else Color(0xFF7FC8E0)
        )
    }
}

@Composable
private fun ReportCard(
    profileImage: String,
    name: String,
    diagnosis: String,
    date: String,
    riskLevel: String,
    riskColor: Color,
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile Image
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Primary.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(profileImage, fontSize = 24.sp)
                }

                // Info Section
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        diagnosis,
                        fontSize = 12.sp,
                        color = Color(0xFF7FC8E0)
                    )
                }

                // Risk Badge
                Box(
                    modifier = Modifier
                        .background(riskColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        riskLevel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = riskColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                date,
                fontSize = 10.sp,
                color = Color(0xFF5A8A9B)
            )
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
            NavBarItem("📋", "Reports", onClick = { })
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
