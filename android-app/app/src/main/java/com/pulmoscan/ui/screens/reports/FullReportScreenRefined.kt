package com.pulmoscan.ui.screens.reports

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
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
import com.pulmoscan.ui.theme.Error
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White

@Composable
fun FullReportScreenRefined(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    "Full Report",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            IconButton(onClick = { }) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = "Share",
                    tint = Primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Doctor/Patient Profile Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile Image
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Primary.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👨‍⚕️", fontSize = 32.sp)
                    }

                    // Profile Info
                    Column {
                        Text(
                            "Dr. Ahmed Khan",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Pulmonologist • 12 Years Experience",
                            fontSize = 11.sp,
                            color = Color(0xFF7FC8E0)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "MD • Royal Medical Institute",
                            fontSize = 10.sp,
                            color = Color(0xFF5A8A9B)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Diagnosis Section
            ReportSection(
                title = "Diagnosis",
                content = "Pneumonia Detected",
                contentColor = Error
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Risk Level Section
            ReportSection(
                title = "Risk Level",
                content = "🔴 High Risk",
                contentColor = Error
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Detailed Findings Section
            Column {
                Text(
                    "Detailed Findings",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                ReportBulletPoint("Infiltration in right lower lung zone")
                Spacer(modifier = Modifier.height(10.dp))

                ReportBulletPoint("Consolidation patterns detected")
                Spacer(modifier = Modifier.height(10.dp))

                ReportBulletPoint("High probability of pneumonia")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Recommendations Section
            Column {
                Text(
                    "Recommendations",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                ReportBulletPoint("Immediate antibiotic treatment recommended")
                Spacer(modifier = Modifier.height(10.dp))

                ReportBulletPoint("Follow-up X-ray in 7-10 days")
                Spacer(modifier = Modifier.height(10.dp))

                ReportBulletPoint("Monitor oxygen saturation levels")
                Spacer(modifier = Modifier.height(10.dp))

                ReportBulletPoint("Consult respiratory specialist if symptoms persist")
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Share Report Button
            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = "Share",
                    tint = DarkBg,
                    modifier = Modifier
                        .size(18.dp)
                        .padding(end = 8.dp)
                )
                Text(
                    "Share Report",
                    color = DarkBg,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun ReportSection(
    title: String,
    content: String,
    contentColor: Color
) {
    Column {
        Text(
            title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF7FC8E0),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkCard, RoundedCornerShape(12.dp))
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                content,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun ReportBulletPoint(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "•",
            fontSize = 16.sp,
            color = Primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text,
            fontSize = 12.sp,
            color = Color(0xFF7FC8E0),
            lineHeight = 18.sp
        )
    }
}
