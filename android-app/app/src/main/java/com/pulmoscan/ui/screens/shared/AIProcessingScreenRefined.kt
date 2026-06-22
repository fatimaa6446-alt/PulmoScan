package com.pulmoscan.ui.screens.shared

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
import androidx.compose.material3.CircularProgressIndicator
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
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.Success
import com.pulmoscan.ui.theme.White

@Composable
fun AIProcessingScreenRefined(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Title
        Text(
            "AI Processing",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = White
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Subtitle
        Text(
            "Analyzing X-ray Image",
            fontSize = 16.sp,
            color = Color(0xFF7FC8E0),
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Description
        Text(
            "Our AI model is analyzing your chest X-ray. This may take a few moments.",
            fontSize = 13.sp,
            color = Color(0xFF7FC8E0),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Circular Progress with Lung Icon
        Box(
            modifier = Modifier.size(180.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(180.dp),
                color = Primary,
                strokeWidth = 4.dp,
                progress = 0.78f
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.size(140.dp)
            ) {
                Text("🫁", fontSize = 56.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "78%",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Primary
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Processing Steps Checklist
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProcessingStepItem(
                step = "Image Quality Check",
                status = "Completed",
                statusColor = Success,
                isSpinner = false
            )

            ProcessingStepItem(
                step = "Lung Segmentation",
                status = "Completed",
                statusColor = Success,
                isSpinner = false
            )

            ProcessingStepItem(
                step = "Disease Detection",
                status = "Processing",
                statusColor = Primary,
                isSpinner = true
            )

            ProcessingStepItem(
                step = "Report Generation",
                status = "Pending",
                statusColor = Color(0xFF5A8A9B),
                isSpinner = false
            )
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}

@Composable
private fun ProcessingStepItem(
    step: String,
    status: String,
    statusColor: Color,
    isSpinner: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Checkbox/Icon
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        color = statusColor.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (status == "Completed") {
                    Text("✓", fontSize = 16.sp, color = statusColor, fontWeight = FontWeight.Bold)
                } else if (isSpinner) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = statusColor,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("◯", fontSize = 16.sp, color = statusColor.copy(alpha = 0.5f))
                }
            }

            // Step Text
            Text(
                step,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = White
            )
        }

        // Status Text
        Text(
            status,
            fontSize = 12.sp,
            color = statusColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}
