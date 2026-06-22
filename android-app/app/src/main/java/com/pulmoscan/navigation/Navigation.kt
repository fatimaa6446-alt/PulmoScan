package com.pulmoscan.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pulmoscan.ui.screens.auth.AuthScreenRefined
import com.pulmoscan.ui.screens.auth.RoleSelectionScreen
import com.pulmoscan.ui.screens.doctor.DoctorDashboardScreen
import com.pulmoscan.ui.screens.doctor.DoctorDashboardScreenRefined
import com.pulmoscan.ui.screens.doctor.DoctorReportsScreen
import com.pulmoscan.ui.screens.doctor.DoctorChatScreen
import com.pulmoscan.ui.screens.doctor.DoctorProfileScreen
import com.pulmoscan.ui.screens.doctor.DoctorAIScanScreen
import com.pulmoscan.ui.screens.doctor.DoctorAIScanScreenRefined
import com.pulmoscan.ui.screens.doctor.DoctorTelemedicineScreen
import com.pulmoscan.ui.screens.patient.PatientDashboardScreen
import com.pulmoscan.ui.screens.patient.PatientDashboardScreenRefined
import com.pulmoscan.ui.screens.patient.PatientReportsScreen
import com.pulmoscan.ui.screens.patient.PatientChatScreen
import com.pulmoscan.ui.screens.patient.PatientProfileScreen
import com.pulmoscan.ui.screens.patient.ConsultationRequestScreen
import com.pulmoscan.ui.screens.chat.ChatScreen
import com.pulmoscan.ui.screens.chat.ChatScreenRefined
import com.pulmoscan.ui.screens.subscription.SubscriptionScreen
import com.pulmoscan.ui.screens.gradcam.GradCAMVisualizationScreen
import com.pulmoscan.ui.screens.gradcam.GradCAMScreenRefined
import com.pulmoscan.ui.screens.gradcam.AnalysisResultsScreenRefined
import com.pulmoscan.ui.screens.reports.FullReportScreenRefined
import com.pulmoscan.ui.screens.reports.ReportsScreenRefined
import com.pulmoscan.ui.screens.shared.AIProcessingScreenRefined
import com.pulmoscan.ui.screens.splash.SplashScreenRefined
import com.pulmoscan.ui.screens.telemedicine.VideoCallScreenRefined
import com.pulmoscan.ui.viewmodels.AuthViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val authState = authViewModel.uiState.collectAsState()

    val startDestination = if (authState.value.isLoggedIn) {
        when (authState.value.user?.role) {
            "doctor" -> "doctor_dashboard_refined"
            "patient" -> "patient_dashboard_refined"
            else -> "auth"
        }
    } else {
        "splash"
    }

    NavHost(navController = navController, startDestination = startDestination) {
        // Auth screens
        composable("splash") {
            SplashScreenRefined(navController = navController)
        }
        composable("auth") {
            AuthScreenRefined(navController = navController, viewModel = authViewModel)
        }
        composable("role_selection") {
            RoleSelectionScreen(navController = navController, viewModel = authViewModel)
        }

        // Doctor screens
        composable("doctor_dashboard") {
            DoctorDashboardScreen(navController = navController)
        }
        composable("doctor_dashboard_refined") {
            DoctorDashboardScreenRefined(navController = navController)
        }
        composable("doctor_reports") {
            DoctorReportsScreen(navController = navController)
        }
        composable("doctor_reports_refined") {
            ReportsScreenRefined(navController = navController, userRole = "doctor")
        }
        composable("doctor_chat") {
            DoctorChatScreen(navController = navController)
        }
        composable("doctor_chat_refined") {
            ChatScreenRefined(navController = navController, userRole = "doctor")
        }
        composable("doctor_profile") {
            DoctorProfileScreen(navController = navController)
        }
        composable("doctor_scan") {
            DoctorAIScanScreen(navController = navController)
        }
        composable("doctor_scan_refined") {
            DoctorAIScanScreenRefined(navController = navController)
        }
        composable("doctor_telemedicine") {
            DoctorTelemedicineScreen(navController = navController)
        }
        composable("doctor_telemedicine_refined") {
            VideoCallScreenRefined(navController = navController)
        }

        // Patient screens
        composable("patient_dashboard") {
            PatientDashboardScreen(navController = navController)
        }
        composable("patient_dashboard_refined") {
            PatientDashboardScreenRefined(navController = navController)
        }
        composable("patient_reports") {
            PatientReportsScreen(navController = navController)
        }
        composable("patient_reports_refined") {
            ReportsScreenRefined(navController = navController, userRole = "patient")
        }
        composable("patient_chat") {
            PatientChatScreen(navController = navController)
        }
        composable("patient_chat_refined") {
            ChatScreenRefined(navController = navController, userRole = "patient")
        }
        composable("patient_profile") {
            PatientProfileScreen(navController = navController)
        }
        composable("consultation_request") {
            ConsultationRequestScreen(navController = navController)
        }

        // Shared screens
        composable("chat_screen") {
            ChatScreen(navController = navController)
        }
        composable("chat_screen_refined") {
            ChatScreenRefined(navController = navController, userRole = "doctor")
        }
        composable("subscription") {
            SubscriptionScreen(navController = navController)
        }

        // Analysis & Results screens
        composable("ai_processing") {
            AIProcessingScreenRefined(navController = navController)
        }
        composable("analysis_results") {
            AnalysisResultsScreenRefined(navController = navController)
        }
        composable("gradcam") {
            GradCAMScreenRefined(navController = navController)
        }
        composable("full_report") {
            FullReportScreenRefined(navController = navController)
        }
    }
}
