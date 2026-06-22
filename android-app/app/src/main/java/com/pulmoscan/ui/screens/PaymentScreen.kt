package com.pulmoscan.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.pulmoscan.ui.theme.DarkBg
import com.pulmoscan.ui.theme.DarkCard
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White
import com.pulmoscan.ui.viewmodels.PaymentViewModel
import com.pulmoscan.services.GooglePlayPaymentService

@Composable
fun PaymentScreen(
    navController: NavHostController,
    viewModel: PaymentViewModel = viewModel()
) {
    val uiState = viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showConfirmation by remember { mutableStateOf(false) }
    var selectedProductId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadUserSubscription()
    }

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
                    text = "Premium Plans",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = White
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Current Subscription Status
                uiState.value.userSubscription?.let { subscription ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A3A3A)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Current Plan",
                                fontSize = 12.sp,
                                color = Color(0xFF7FC8E0),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = subscription.subscriptionType.replaceFirstChar { it.uppercase() },
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (subscription.subscriptionType == "free") Color(0xFFFFD700) else Color(0xFF4CAF50),
                                modifier = Modifier.padding(top = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Scans Used",
                                    fontSize = 12.sp,
                                    color = Color(0xFF7FC8E0)
                                )
                                Text(
                                    text = "${subscription.scansUsed}/${if (subscription.scansLimit == Int.MAX_VALUE) "∞" else subscription.scansLimit}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = White
                                )
                            }

                            if (subscription.subscriptionType != "free") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Expires",
                                        fontSize = 12.sp,
                                        color = Color(0xFF7FC8E0)
                                    )
                                    Text(
                                        text = formatDate(subscription.endDate),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = White
                                    )
                                }

                                if (subscription.isActive && subscription.autoRenew) {
                                    Button(
                                        onClick = { viewModel.cancelSubscription() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp)
                                            .padding(top = 12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF555555)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Cancel Subscription", fontSize = 12.sp, color = White)
                                    }
                                }
                            }
                        }
                    }
                }

                // Premium Features
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Premium Features",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        listOf(
                            "Unlimited X-ray scans",
                            "Advanced AI analysis & explainability",
                            "Priority support",
                            "PDF report generation",
                            "Telemedicine consultations",
                            "Cloud backup & sharing"
                        ).forEach { feature ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Feature",
                                    tint = Color(0xFF4CAF50),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .padding(end = 12.dp)
                                )
                                Text(
                                    text = feature,
                                    fontSize = 12.sp,
                                    color = White
                                )
                            }
                        }
                    }
                }

                // Pricing Cards
                if (uiState.value.isLoading) {
                    CircularProgressIndicator(color = Primary, modifier = Modifier.padding(32.dp))
                } else {
                    uiState.value.products.forEach { product ->
                        PricingCard(
                            product = product,
                            isSelected = uiState.value.userSubscription?.subscriptionType == product.productId,
                            onSelect = {
                                selectedProductId = product.productId
                                showConfirmation = true
                            },
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }

                if (uiState.value.error != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF3A1A1A)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "⚠️ ${uiState.value.error}",
                            fontSize = 12.sp,
                            color = Color(0xFFFF6B6B),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Terms & Privacy
                Text(
                    text = "By upgrading, you agree to auto-renewal. Cancel anytime in settings.",
                    fontSize = 10.sp,
                    color = Color(0xFF7FC8E0),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
        }

        // Purchase Confirmation Dialog
        if (showConfirmation) {
            AlertDialog(
                onDismissRequest = { showConfirmation = false },
                title = { Text("Confirm Purchase") },
                text = {
                    Text("Proceed with this subscription? You can cancel anytime.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            selectedProductId?.let { productId ->
                                viewModel.purchaseProduct(context, productId)
                            }
                            showConfirmation = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) {
                        Text("Confirm")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showConfirmation = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF555555))
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Success Message
        if (uiState.value.purchaseSuccess) {
            LaunchedEffect(Unit) {
                viewModel.resetPurchaseState()
                navController.popBackStack()
            }
        }
    }
}

@Composable
private fun PricingCard(
    product: com.pulmoscan.services.PaymentProduct,
    isSelected: Boolean = false,
    onSelect: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF2A5F70) else DarkCard
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) CardDefaults.outlinedCardBorder() else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = product.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Primary
            )

            Text(
                text = product.description,
                fontSize = 12.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.Baseline
            ) {
                Text(
                    text = product.price,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50)
                )
                Text(
                    text = if (product.name.contains("Yearly")) "/year" else "/month",
                    fontSize = 12.sp,
                    color = Color(0xFF7FC8E0),
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            Button(
                onClick = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) Color(0xFF4CAF50) else Primary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (isSelected) "Current Plan" else "Select",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
