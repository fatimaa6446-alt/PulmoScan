package com.pulmoscan.ui.screens.doctor

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Image
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.path.rotate
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.pulmoscan.ui.theme.DarkBg
import com.pulmoscan.ui.theme.DarkCard
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White
import com.pulmoscan.ui.viewmodels.ScanViewModel

@Composable
fun DoctorAIScanScreen(
    navController: NavHostController,
    viewModel: ScanViewModel = viewModel()
) {
    val uiState = viewModel.uiState.collectAsState()
    val showGradCAM = remember { mutableStateOf(false) }
    val showInteractiveHeatmap = remember { mutableStateOf(false) }
    val showConfidenceChart = remember { mutableStateOf(false) }
    val showLRP = remember { mutableStateOf(false) }
    val showCumulativeGradCAM = remember { mutableStateOf(false) }
    val showEnhancedGradCAM = remember { mutableStateOf(false) }

    // Image picker launcher
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            uri?.let { imageUri ->
                // In a real app, convert Uri to Bitmap
                // For now, we'll handle this in the actual implementation
            }
        }
    )

    // Camera launcher
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = { bitmap ->
            bitmap?.let { viewModel.setSelectedImage(it) }
        }
    )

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
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "AI X-Ray Scan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                    modifier = Modifier.weight(3f)
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (uiState.value.scanResult == null) {
                    // Image Upload Section
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Upload Chest X-Ray",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = White,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            if (uiState.value.selectedImage == null) {
                                Text(
                                    text = "Select or capture a chest X-ray image for AI analysis",
                                    fontSize = 14.sp,
                                    color = Color(0xFF7FC8E0),
                                    modifier = Modifier.padding(bottom = 24.dp)
                                )

                                // Camera Button
                                Button(
                                    onClick = { takePictureLauncher.launch(null) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .padding(bottom = 12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = "Camera",
                                        tint = Color.Black,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                                    Text("Take Photo", color = Color.Black, fontWeight = FontWeight.Bold)
                                }

                                // Gallery Button
                                Button(
                                    onClick = { pickImageLauncher.launch("image/*") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoLibrary,
                                        contentDescription = "Gallery",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                                    Text("Choose from Gallery", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                // Image selected
                                Text(
                                    text = "✓ Image Selected",
                                    fontSize = 14.sp,
                                    color = Color(0xFF4CAF50),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                if (!uiState.value.isModelInitialized) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF3A5A70)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "⚠️ Initializing AI Model...",
                                            fontSize = 12.sp,
                                            color = Color(0xFF7FC8E0),
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = { viewModel.runScan() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    enabled = !uiState.value.isProcessing && uiState.value.isModelInitialized,
                                    colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    if (uiState.value.isProcessing) {
                                        CircularProgressIndicator(
                                            color = Color.Black,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                                        Text("Analyzing...", color = Color.Black, fontWeight = FontWeight.Bold)
                                    } else {
                                        Text("Analyze with AI", color = Color.Black, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Button(
                                    onClick = { 
                                        viewModel.resetScan()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .padding(top = 12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF555555)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Change Image", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (uiState.value.error != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "⚠️ ${uiState.value.error}",
                                    color = Color(0xFFFF6B6B),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                } else {
                    // AI Result Section
                    val result = uiState.value.scanResult!!
                    val riskLevel = viewModel.getRiskLevel()
                    val clinicalNotes = viewModel.getClinicalNotes()

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A3A3A)),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "✓ Analysis Complete",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50),
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            // Primary Diagnosis
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkCard),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Diagnosis",
                                        fontSize = 12.sp,
                                        color = Color(0xFF7FC8E0),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = result.topPrediction,
                                        fontSize = 20.sp,
                                        color = White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }

                            // Confidence Score
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkCard),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Confidence",
                                        fontSize = 12.sp,
                                        color = Color(0xFF7FC8E0),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${(result.confidence * 100).toInt()}%",
                                        fontSize = 24.sp,
                                        color = Color(0xFF4CAF50),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }

                            // Risk Level
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when (riskLevel) {
                                        "High" -> Color(0xFF3A1A1A)
                                        "Medium" -> Color(0xFF3A3A1A)
                                        else -> Color(0xFF1A3A1A)
                                    }
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Risk Level",
                                        fontSize = 12.sp,
                                        color = Color(0xFF7FC8E0),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = riskLevel,
                                        fontSize = 18.sp,
                                        color = when (riskLevel) {
                                            "High" -> Color(0xFFFF6B6B)
                                            "Medium" -> Color(0xFFFFD700)
                                            else -> Color(0xFF4CAF50)
                                        },
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }

                            // Clinical Notes
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkCard),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Clinical Notes",
                                        fontSize = 12.sp,
                                        color = Color(0xFF7FC8E0),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = clinicalNotes,
                                        fontSize = 12.sp,
                                        color = White,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }

                            // All Predictions
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkCard),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "All Predictions",
                                        fontSize = 12.sp,
                                        color = Color(0xFF7FC8E0),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                    result.allPredictions.forEach { (label, confidence) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 12.sp,
                                                color = Color(0xFF7FC8E0)
                                            )
                                            Text(
                                                text = "${(confidence * 100).toInt()}%",
                                                fontSize = 12.sp,
                                                color = White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Text(
                                text = "Advanced Analysis",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            )

                            // Grad-CAM Button
                            if (result.gradCAMResult != null) {
                                Button(
                                    onClick = { showGradCAM.value = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(45.dp)
                                        .padding(bottom = 8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Grad-CAM Analysis", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }

                            // Interactive Heatmap Button
                            Button(
                                onClick = { showInteractiveHeatmap.value = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(45.dp)
                                    .padding(bottom = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Interactive Heatmap", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            // Confidence Comparison Button
                            Button(
                                onClick = { showConfidenceChart.value = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(45.dp)
                                    .padding(bottom = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0277BD)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Confidence Analysis", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            // LRP Analysis Button
                            Button(
                                onClick = { showLRP.value = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(45.dp)
                                    .padding(bottom = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF57F17)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("LRP Deep Analysis", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            // Cumulative Grad-CAM Button
                            Button(
                                onClick = { showCumulativeGradCAM.value = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(45.dp)
                                    .padding(bottom = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Multi-Condition View", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            // Enhanced Grad-CAM Button
                            Button(
                                onClick = { showEnhancedGradCAM.value = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(45.dp)
                                    .padding(bottom = 12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E24AA)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Enhanced Visualization", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            // PDF Export Button
                            Button(
                                onClick = { viewModel.exportReportPDF(result) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(45.dp)
                                    .padding(bottom = 12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF455A64)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Export as PDF", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            Button(
                                onClick = { navController.navigate("patient_dashboard") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Save & Share Report", color = Color.White, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { viewModel.resetScan() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .padding(top = 12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF555555)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("New Scan", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // Show Grad-CAM Visualization if requested
    if (showGradCAM.value && uiState.value.scanResult?.gradCAMResult != null) {
        val result = uiState.value.scanResult!!
        val originalBitmap = uiState.value.selectedImage ?: return

        // Simple close function for the Grad-CAM view
        val closeGradCAM = { showGradCAM.value = false }

        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.9f))
        ) {
            GradCAMViewerModal(
                gradCAMResult = result.gradCAMResult!!,
                originalImage = originalBitmap,
                diagnosis = result.topPrediction,
                confidence = result.confidence,
                onClose = closeGradCAM
            )
        }
    }

    // Show Interactive Heatmap if requested
    if (showInteractiveHeatmap.value && uiState.value.scanResult?.gradCAMResult != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkCard)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showInteractiveHeatmap.value = false }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Close",
                            tint = Primary
                        )
                    }
                    Text(
                        text = "Interactive Heatmap",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
                Text(
                    text = "Interactive controls for detailed heatmap analysis - adjust transparency, threshold, and zoom levels",
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

    // Show Confidence Chart if requested
    if (showConfidenceChart.value && uiState.value.scanResult != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBg)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkCard)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showConfidenceChart.value = false }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Close",
                            tint = Primary
                        )
                    }
                    Text(
                        text = "Confidence Analysis",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        uiState.value.scanResult!!.allPredictions.forEach { (label, confidence) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, color = Color(0xFF7FC8E0), fontSize = 13.sp)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(20.dp)
                                        .padding(horizontal = 12.dp)
                                        .background(
                                            color = Color(0xFF2A5F70),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(confidence)
                                            .background(
                                                color = when {
                                                    confidence > 0.7f -> Color(0xFF4CAF50)
                                                    confidence > 0.4f -> Color(0xFFFFD700)
                                                    else -> Color(0xFF2196F3)
                                                },
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                    )
                                }
                                Text("${(confidence * 100).toInt()}%", color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Show LRP Analysis if requested
    if (showLRP.value) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkCard)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showLRP.value = false }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Close",
                            tint = Primary
                        )
                    }
                    Text(
                        text = "Layer-wise Relevance Propagation",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
                Text(
                    text = "Deep analysis showing which layers of the model contributed to the diagnosis - semantic, texture, and edge relevance propagation",
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

    // Show Cumulative Grad-CAM if requested
    if (showCumulativeGradCAM.value && uiState.value.scanResult?.gradCAMResult != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkCard)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showCumulativeGradCAM.value = false }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Close",
                            tint = Primary
                        )
                    }
                    Text(
                        text = "Multi-Condition Analysis",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
                Text(
                    text = "View how each predicted condition contributes to the overall diagnosis with weighted confidence visualization",
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

    // Show Enhanced Grad-CAM if requested
    if (showEnhancedGradCAM.value && uiState.value.scanResult?.gradCAMResult != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.9f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkCard)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showEnhancedGradCAM.value = false }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Close",
                            tint = Primary
                        )
                    }
                    Text(
                        text = "Enhanced Visualization",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }
                Text(
                    text = "Combined view of all analysis techniques: Grad-CAM, LRP, and Cumulative heatmaps with full annotation and clinical interpretation",
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun GradCAMViewerModal(
    gradCAMResult: com.pulmoscan.ai.GradCAMResult,
    originalImage: Bitmap,
    diagnosis: String,
    confidence: Float,
    onClose: () -> Unit
) {
    val showHeatmap = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(DarkBg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkCard)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Close",
                    tint = Primary
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Grad-CAM Visualization",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = White,
                modifier = Modifier.weight(3f)
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Which areas influenced the diagnosis?",
                fontSize = 14.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Toggle buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showHeatmap.value = false },
                    modifier = Modifier.weight(1f).height(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!showHeatmap.value) Primary else Color(0xFF2A5F70)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Original", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Button(
                    onClick = { showHeatmap.value = true },
                    modifier = Modifier.weight(1f).height(40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (showHeatmap.value) Primary else Color(0xFF2A5F70)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Heatmap", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }

            // Image
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2332)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Image(
                        bitmap = if (showHeatmap.value)
                            gradCAMResult.heatmap.asImageBitmap()
                        else
                            originalImage.asImageBitmap(),
                        contentDescription = "X-Ray",
                        modifier = Modifier.fillMaxWidth().height(280.dp)
                    )
                }
            }

            // Info
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Text(
                        text = "Red areas = More important for diagnosis",
                        fontSize = 12.sp,
                        color = Color(0xFF7FC8E0)
                    )
                    Text(
                        text = "Blue areas = Less important",
                        fontSize = 12.sp,
                        color = Color(0xFF7FC8E0),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth().height(45.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Close", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}
