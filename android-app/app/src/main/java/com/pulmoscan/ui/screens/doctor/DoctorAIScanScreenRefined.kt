package com.pulmoscan.ui.screens.doctor

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.pulmoscan.ui.theme.DarkBg
import com.pulmoscan.ui.theme.DarkCard
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White
import com.pulmoscan.ui.viewmodels.ScanViewModel

@Composable
fun DoctorAIScanScreenRefined(navController: NavHostController, scanViewModel: ScanViewModel = viewModel()) {
    val scanState = scanViewModel.uiState.collectAsState()
    val selectedImageUri = scanViewModel.selectedImageUri.collectAsState()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { scanViewModel.selectImage(it) }
    }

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
                    tint = Primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                "Upload New Scan",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = White,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Drag & Drop Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .border(2.dp, Primary, RoundedCornerShape(16.dp))
                    .background(DarkCard, RoundedCornerShape(16.dp))
                    .clickable { }
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text("🫁", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Drag & drop X-ray here",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "or",
                        fontSize = 12.sp,
                        color = Color(0xFF7FC8E0)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "⬆️ Click to Upload",
                        fontSize = 12.sp,
                        color = Primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Browse Files Button
            Button(
                onClick = { filePickerLauncher.launch("image/*") },
                enabled = !scanState.value.isProcessing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A4A55)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "📂 Browse Files",
                    color = Primary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // File Format Info
            Text(
                "Supported formats: JPG, PNG, DICOM. Max file size: 20MB",
                fontSize = 11.sp,
                color = Color(0xFF7FC8E0),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Patient Information Section
            Text(
                "Patient Information",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = White,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Patient Name Field
            OutlinedTextField(
                value = scanState.value.patientName,
                onValueChange = { scanViewModel.updatePatientName(it) },
                label = { Text("Patient Name", fontSize = 12.sp) },
                placeholder = { Text("e.g., John Doe", fontSize = 12.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                singleLine = true,
                enabled = !scanState.value.isProcessing,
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
                textStyle = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 14.sp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Patient Age Field
            OutlinedTextField(
                value = scanState.value.patientAge,
                onValueChange = { scanViewModel.updatePatientAge(it) },
                label = { Text("Patient Age", fontSize = 12.sp) },
                placeholder = { Text("e.g., 45", fontSize = 12.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                singleLine = true,
                enabled = !scanState.value.isProcessing,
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
                textStyle = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 14.sp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Upload & Analyze Button
            Button(
                onClick = {
                    scanViewModel.uploadAndAnalyze()
                    navController.navigate("ai_processing")
                },
                enabled = selectedImageUri.value != null &&
                         scanState.value.patientName.isNotEmpty() &&
                         scanState.value.patientAge.isNotEmpty() &&
                         !scanState.value.isProcessing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                if (scanState.value.isProcessing) {
                    CircularProgressIndicator(
                        color = DarkBg,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        "Upload & Analyze",
                        color = DarkBg,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
            }

            // Error message display
            if (scanState.value.error != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    scanState.value.error!!,
                    color = Color(0xFFFF6B6B),
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
