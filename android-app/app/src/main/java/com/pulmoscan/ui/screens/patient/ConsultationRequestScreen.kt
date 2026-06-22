package com.pulmoscan.ui.screens.patient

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White

@Composable
fun ConsultationRequestScreen(navController: NavHostController) {
    val doctorName = remember { mutableStateOf("") }
    val consultationReason = remember { mutableStateOf("") }
    val selectedDoctor = remember { mutableStateOf<String?>(null) }
    val isProcessing = remember { mutableStateOf(false) }
    val showPayment = remember { mutableStateOf(false) }
    val consultationFee = remember { mutableStateOf("50") }

    // Available doctors
    val doctors = listOf(
        "Dr. Sarah Chen - Pulmonology" to "$50",
        "Dr. Michael Johnson - Internal Medicine" to "$45",
        "Dr. Emily Davis - Radiology" to "$60"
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
                    text = "Request Consultation",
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
                    .padding(16.dp)
            ) {
                // Step indicator
                Text(
                    text = "Step 1 of 3: Select Doctor",
                    fontSize = 12.sp,
                    color = Primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Available Doctors
                Text(
                    text = "Choose a Doctor",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                doctors.forEach { (doctor, fee) ->
                    DoctorSelectionCard(
                        doctor = doctor,
                        fee = fee,
                        isSelected = selectedDoctor.value == doctor,
                        onSelect = {
                            selectedDoctor.value = doctor
                            consultationFee.value = fee
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (!showPayment.value) {
                    // Reason for Consultation
                    Text(
                        text = "Reason for Consultation",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = consultationReason.value,
                        onValueChange = { consultationReason.value = it },
                        placeholder = { Text("Describe your symptoms or concerns...", color = Color(0xFF5A8A9B)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = White,
                            unfocusedTextColor = White,
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = Color(0xFF3A5A70),
                            cursorColor = Primary
                        ),
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Continue Button
                    Button(
                        onClick = { showPayment.value = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = selectedDoctor.value != null && consultationReason.value.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Continue to Payment", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                } else {
                    // Payment Section
                    Text(
                        text = "Step 2 of 3: Payment",
                        fontSize = 12.sp,
                        color = Primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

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
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Consultation Fee",
                                    fontSize = 14.sp,
                                    color = Color(0xFF7FC8E0)
                                )
                                Text(
                                    text = "$$consultationFee",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                            }

                            Text(
                                text = "Selected Doctor: ${selectedDoctor.value?.split(" - ")?.get(0) ?: ""}",
                                fontSize = 12.sp,
                                color = Color(0xFF7FC8E0),
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }

                    // Freemium Info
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
                                text = "💡 Subscription Benefits",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Text(
                                text = "Upgrade to Premium to get:",
                                fontSize = 11.sp,
                                color = Color(0xFF7FC8E0),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Text(
                                text = "✓ 50% discount on consultations\n✓ Priority appointment scheduling\n✓ Unlimited chat messages\n✓ Video call support",
                                fontSize = 11.sp,
                                color = Color(0xFF7FC8E0)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Payment Method Selection
                    Text(
                        text = "Payment Method",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = White,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    PaymentMethodCard(
                        icon = Icons.Default.AttachMoney,
                        title = "Card Payment",
                        subtitle = "Visa, Mastercard, AmEx",
                        selected = true,
                        onClick = {}
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Pay Button
                    Button(
                        onClick = { isProcessing.value = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isProcessing.value) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                            Text("Processing...", color = Color.White, fontWeight = FontWeight.Bold)
                        } else {
                            Text("Pay $$consultationFee", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }

                    Button(
                        onClick = { showPayment.value = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(top = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF555555)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Back", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun DoctorSelectionCard(
    doctor: String,
    fee: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Primary.copy(alpha = 0.2f) else DarkCard
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) {
            androidx.compose.material3.CardDefaults.outlinedCardBorder()
        } else null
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
                    text = doctor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
            }
            Text(
                text = fee,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Primary else Color(0xFF7FC8E0)
            )
        }
    }
}

@Composable
private fun PaymentMethodCard(
    icon: androidx.compose.material.icons.Icons.Default,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Primary.copy(alpha = 0.2f) else DarkCard
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) Primary else Color(0xFF7FC8E0),
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0)
                )
            }
            if (selected) {
                Text(
                    text = "✓",
                    fontSize = 20.sp,
                    color = Primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
