package com.pulmoscan.ui.screens.gradcam

import android.graphics.Bitmap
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pulmoscan.ai.GradCAMResult
import com.pulmoscan.ui.theme.DarkBg
import com.pulmoscan.ui.theme.DarkCard
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White

@Composable
fun InteractiveHeatmapScreen(
    navController: NavHostController,
    gradCAMResult: GradCAMResult,
    originalImage: Bitmap,
    diagnosis: String,
    confidence: Float
) {
    val overlayAlpha = remember { mutableStateOf(0.4f) }
    val threshold = remember { mutableStateOf(0.5f) }
    val zoom = remember { mutableStateOf(1.0f) }
    val showHeatmapOnly = remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCard)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Primary
                    )
                }
                Text(
                    text = "Interactive Grad-CAM",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Image Display
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2332)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Image(
                            bitmap = if (showHeatmapOnly.value)
                                gradCAMResult.heatmap.asImageBitmap()
                            else
                                gradCAMResult.overlayImage.asImageBitmap(),
                            contentDescription = "Interactive Heatmap",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                        )
                    }
                }

                // Control Panel
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Control Panel",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Overlay Alpha Slider
                        Text(
                            text = "Overlay Transparency: ${(overlayAlpha.value * 100).toInt()}%",
                            fontSize = 12.sp,
                            color = White,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Slider(
                            value = overlayAlpha.value,
                            onValueChange = { overlayAlpha.value = it },
                            valueRange = 0.0f..1.0f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = Primary,
                                activeTrackColor = Primary,
                                inactiveTrackColor = Color(0xFF3A5A70)
                            )
                        )

                        // Importance Threshold Slider
                        Text(
                            text = "Importance Threshold: ${(threshold.value * 100).toInt()}%",
                            fontSize = 12.sp,
                            color = White,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Slider(
                            value = threshold.value,
                            onValueChange = { threshold.value = it },
                            valueRange = 0.0f..1.0f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = Primary,
                                activeTrackColor = Primary,
                                inactiveTrackColor = Color(0xFF3A5A70)
                            )
                        )

                        // Zoom Slider
                        Text(
                            text = "Zoom: ${String.format("%.1f", zoom.value)}x",
                            fontSize = 12.sp,
                            color = White,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Slider(
                            value = zoom.value,
                            onValueChange = { zoom.value = it },
                            valueRange = 0.5f..3.0f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = Primary,
                                activeTrackColor = Primary,
                                inactiveTrackColor = Color(0xFF3A5A70)
                            )
                        )

                        // Toggle Button
                        Button(
                            onClick = { showHeatmapOnly.value = !showHeatmapOnly.value },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (showHeatmapOnly.value) Primary else Color(0xFF2A5F70)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                if (showHeatmapOnly.value) "Show Overlay" else "Show Heatmap Only",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Analysis Section
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Analysis",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Text(
                            text = "Diagnosis: $diagnosis",
                            fontSize = 12.sp,
                            color = White,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        Text(
                            text = "Confidence: ${(confidence * 100).toInt()}%",
                            fontSize = 12.sp,
                            color = Color(0xFF7FC8E0),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        Text(
                            text = "Current Threshold: ${(threshold.value * 100).toInt()}% importance",
                            fontSize = 11.sp,
                            color = Color(0xFF7FC8E0)
                        )
                    }
                }

                // Instructions
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A3A3A)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "📖 How to Use Interactive Controls",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Text(
                            text = "• Transparency: Adjust overlay blend (0% = heatmap only, 100% = original)\n" +
                                "• Threshold: Show only regions above importance level\n" +
                                "• Zoom: Magnify specific areas for detail inspection\n" +
                                "• Toggle: Switch between overlay and pure heatmap view",
                            fontSize = 11.sp,
                            color = Color(0xFF7FC8E0),
                            lineHeight = 16.sp
                        )
                    }
                }

                // Color Reference
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Color Reference",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Color(0xFF0000FF) to "Cold",
                                Color(0xFF00FF00) to "Neutral",
                                Color(0xFFFFFF00) to "Warm",
                                Color(0xFFFF0000) to "Hot"
                            ).forEach { (color, label) ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(24.dp)
                                            .background(color, RoundedCornerShape(4.dp))
                                    )
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        color = Color(0xFF7FC8E0),
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Close", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
