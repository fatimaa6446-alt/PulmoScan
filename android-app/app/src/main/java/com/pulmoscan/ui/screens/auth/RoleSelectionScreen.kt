package com.pulmoscan.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.navigation.NavHostController
import com.pulmoscan.ui.theme.DarkBg
import com.pulmoscan.ui.theme.DarkCard
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White
import com.pulmoscan.ui.viewmodels.AuthViewModel

@Composable
fun RoleSelectionScreen(navController: NavHostController, viewModel: AuthViewModel) {
    val authState = viewModel.uiState.collectAsState()
    val selectedRole = remember { mutableStateOf<String?>(null) }

    // Handle role selection completion
    if (authState.value.isLoggedIn && !authState.value.needsRoleSelection) {
        when (authState.value.user?.role) {
            "doctor" -> navController.navigate("doctor_dashboard") {
                popUpTo("role_selection") { inclusive = true }
            }
            "patient" -> navController.navigate("patient_dashboard") {
                popUpTo("role_selection") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Welcome to PulmoScan",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "Choose your role to get started",
                fontSize = 16.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(bottom = 40.dp)
            )

            // Doctor Card
            RoleCard(
                title = "I'm a Doctor 👨‍⚕️",
                description = "Diagnose and manage patient scans",
                features = listOf(
                    "Upload and analyze X-ray scans",
                    "View AI predictions with Grad-CAM",
                    "Consult with patients via chat",
                    "Access telemedicine platform"
                ),
                isSelected = selectedRole.value == "doctor",
                onSelect = { selectedRole.value = "doctor" },
                accentColor = Color(0xFF4A90E2)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Patient Card
            RoleCard(
                title = "I'm a Patient 👤",
                description = "Consult with doctors and view reports",
                features = listOf(
                    "View reports shared by doctors",
                    "Request consultation from doctors",
                    "Chat with healthcare professionals",
                    "Access telemedicine services"
                ),
                isSelected = selectedRole.value == "patient",
                onSelect = { selectedRole.value = "patient" },
                accentColor = Color(0xFF4CAF50)
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    selectedRole.value?.let { role ->
                        viewModel.setUserRole(role)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !authState.value.isLoading && selectedRole.value != null,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (authState.value.isLoading) {
                    CircularProgressIndicator(
                        color = DarkBg,
                        modifier = Modifier.padding(8.dp)
                    )
                } else {
                    Text("Continue", color = DarkBg, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            if (authState.value.error != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = authState.value.error!!,
                    color = Color(0xFFFF6B6B),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "You can change your role later in settings",
                fontSize = 12.sp,
                color = Color(0xFF5A8A9B)
            )
        }
    }
}

@Composable
private fun RoleCard(
    title: String,
    description: String,
    features: List<String>,
    isSelected: Boolean,
    onSelect: () -> Unit,
    accentColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) DarkCard else Color(0xFF1A2332)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) {
            androidx.compose.material3.CardDefaults.outlinedCardBorder().apply {
                // Styled border for selected state
            }
        } else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(accentColor, RoundedCornerShape(2.dp))
                        .padding(bottom = 12.dp)
                )
            }

            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Text(
                text = description,
                fontSize = 13.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            features.forEach { feature ->
                FeatureItem(feature, accentColor)
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun FeatureItem(text: String, accentColor: Color) {
    Text(
        text = "✓ $text",
        fontSize = 12.sp,
        color = Color(0xFF7FC8E0),
        modifier = Modifier.padding(vertical = 2.dp)
    )
}
