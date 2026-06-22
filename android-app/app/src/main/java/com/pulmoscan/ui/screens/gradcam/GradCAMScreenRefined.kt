package com.pulmoscan.ui.screens.gradcam

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
fun GradCAMScreenRefined(navController: NavHostController) {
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Primary
                )
            }
            Text(
                "AI Prediction Results",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = White,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Patient Info
            Text(
                "Patient: John Doe",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF7FC8E0)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Scan Time: 2:30 PM",
                fontSize = 12.sp,
                color = Color(0xFF5A8A9B)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Primary Prediction
            Text(
                "🎯 PRIMARY PREDICTION",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Disease: Pneumonia",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Confidence: 92.5%",
                                fontSize = 12.sp,
                                color = Color(0xFF7FC8E0)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF44336).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "🔴 HIGH",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF44336)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // All Predictions
            Text(
                "📊 ALL PREDICTIONS",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            PredictionBar("Pneumonia", "92.5%", 0.925f, Color(0xFFF44336))
            Spacer(modifier = Modifier.height(12.dp))
            PredictionBar("COVID-19", "15%", 0.15f, Color(0xFFFF9800))
            Spacer(modifier = Modifier.height(12.dp))
            PredictionBar("Lung Opacity", "2%", 0.02f, Color(0xFF00D9D9))
            Spacer(modifier = Modifier.height(12.dp))
            PredictionBar("Normal", "5%", 0.05f, Color(0xFF1DD1A1))

            Spacer(modifier = Modifier.height(24.dp))

            // Grad-CAM Visualization
            Text(
                "🔍 VISUALIZATION (Grad-CAM)",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Original X-ray image placeholder
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .background(Color(0xFF0F2D3A), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "📷 Original X-Ray (224x224)",
                                fontSize = 12.sp,
                                color = Color(0xFF7FC8E0)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "+",
                            fontSize = 14.sp,
                            color = Color(0xFF7FC8E0)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Heatmap overlay placeholder
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .background(Color(0xFF0F2D3A), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "🟠 Heatmap Overlay",
                                    fontSize = 12.sp,
                                    color = Color(0xFF7FC8E0)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Red = High activation",
                                    fontSize = 10.sp,
                                    color = Color(0xFF5A8A9B)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Clinical Notes
            Text(
                "📝 CLINICAL NOTES",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Text(
                    "Consolidation in left lower lobe. Recommend chest CT for confirmation. Suggest immediate follow-up and antibiotics.",
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(16.dp),
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons
            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "SAVE REPORT",
                    color = DarkBg,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DD1A1)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "SHARE WITH PATIENT",
                    color = DarkBg,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun PredictionBar(
    label: String,
    percentage: String,
    confidence: Float,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = White,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    percentage,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = confidence,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = color,
                trackColor = Color(0xFF0F2D3A),
                shape = RoundedCornerShape(3.dp)
            )
        }
    }
}
