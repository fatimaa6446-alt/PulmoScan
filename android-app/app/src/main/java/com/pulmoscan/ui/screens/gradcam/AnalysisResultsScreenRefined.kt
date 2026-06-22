package com.pulmoscan.ui.screens.gradcam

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
fun AnalysisResultsScreenRefined(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Large X-ray Image Placeholder
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A3A45)),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "🫁",
                        fontSize = 120.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Diagnosis Title (Red)
            Text(
                "Pneumonia Detected",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Error
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Risk Badge
            Box(
                modifier = Modifier
                    .background(Error.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    "🔴 High Risk",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Error
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Confidence Score Section
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Confidence Score",
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0),
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "89%",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Error
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Findings Section
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Findings",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = White,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                FindingBulletPoint("Infiltration in right lower lung zone")
                Spacer(modifier = Modifier.height(12.dp))

                FindingBulletPoint("Consolidation patterns detected")
                Spacer(modifier = Modifier.height(12.dp))

                FindingBulletPoint("High probability of pneumonia")
            }

            Spacer(modifier = Modifier.height(32.dp))

            // View Full Report Button
            Button(
                onClick = { navController.navigate("full_report") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    "View Full Report",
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
private fun FindingBulletPoint(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "•",
            fontSize = 16.sp,
            color = Error,
            fontWeight = FontWeight.Bold
        )
        Text(
            text,
            fontSize = 13.sp,
            color = Color(0xFF7FC8E0),
            lineHeight = 18.sp
        )
    }
}
