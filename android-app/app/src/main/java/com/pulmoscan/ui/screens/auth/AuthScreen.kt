package com.pulmoscan.ui.screens.auth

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
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pulmoscan.ui.theme.DarkBg
import com.pulmoscan.ui.theme.DarkCard
import com.pulmoscan.ui.theme.Primary
import com.pulmoscan.ui.theme.White
import com.pulmoscan.ui.viewmodels.AuthViewModel

@Composable
fun AuthScreen(navController: NavHostController, viewModel: AuthViewModel) {
    val authState = viewModel.uiState.collectAsState()
    val isSignUp = remember { mutableStateOf(false) }
    val showPassword = remember { mutableStateOf(false) }
    val showConfirmPassword = remember { mutableStateOf(false) }
    val signupSuccessMessage = remember { mutableStateOf("") }

    // Login fields
    val emailState = remember { mutableStateOf("") }
    val passwordState = remember { mutableStateOf("") }
    val rememberMeState = remember { mutableStateOf(false) }

    // Signup fields
    val nameState = remember { mutableStateOf("") }
    val confirmPasswordState = remember { mutableStateOf("") }
    val selectedRoleState = remember { mutableStateOf<String?>(null) }
    val specialty = remember { mutableStateOf("") }
    val hospital = remember { mutableStateOf("") }
    val agreeTermsState = remember { mutableStateOf(false) }

    // Handle successful signup
    if (authState.value.isSignUpSuccessful) {
        signupSuccessMessage.value = "Account created successfully! Welcome to PulmoScan"
        // Auto navigate after success message shows
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(1500)
            when (authState.value.user?.role) {
                "doctor" -> navController.navigate("doctor_dashboard") {
                    popUpTo("auth") { inclusive = true }
                }
                "patient" -> navController.navigate("patient_dashboard") {
                    popUpTo("auth") { inclusive = true }
                }
            }
        }
    }

    // Handle successful login
    if (authState.value.isLoggedIn && !authState.value.needsRoleSelection && authState.value.isSignUpSuccessful.not()) {
        when (authState.value.user?.role) {
            "doctor" -> navController.navigate("doctor_dashboard") {
                popUpTo("auth") { inclusive = true }
            }
            "patient" -> navController.navigate("patient_dashboard") {
                popUpTo("auth") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Logo/Icon
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(Primary, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🫁",
                    fontSize = 40.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "PulmoScan",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = White
            )

            Text(
                text = "AI-Powered Lung Health Diagnosis",
                fontSize = 13.sp,
                color = Color(0xFF7FC8E0),
                modifier = Modifier.padding(top = 8.dp),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 0.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(28.dp)) {
                    // Tab switch
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(Color(0xFF0F2D3A), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(0.95f)
                                .height(44.dp),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    isSignUp.value = false
                                    viewModel.clearError()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!isSignUp.value) Primary else Color.Transparent
                                ),
                                shape = RoundedCornerShape(10.dp),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = if (!isSignUp.value) 2.dp else 0.dp
                                )
                            ) {
                                Text(
                                    "Login",
                                    color = if (!isSignUp.value) DarkBg else Color(0xFF7FC8E0),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                            }

                            Button(
                                onClick = {
                                    isSignUp.value = true
                                    viewModel.clearError()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSignUp.value) Primary else Color.Transparent
                                ),
                                shape = RoundedCornerShape(10.dp),
                                elevation = ButtonDefaults.buttonElevation(
                                    defaultElevation = if (isSignUp.value) 2.dp else 0.dp
                                )
                            ) {
                                Text(
                                    "Sign Up",
                                    color = if (isSignUp.value) DarkBg else Color(0xFF7FC8E0),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (isSignUp.value) {
                        // SIGNUP FORM
                        Text(
                            text = "Select Your Role",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7FC8E0),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Role Selection - Doctor
                        RoleSignupButton(
                            title = "Doctor 👨‍⚕️",
                            isSelected = selectedRoleState.value == "doctor",
                            accentColor = Color(0xFF4A90E2),
                            onClick = { selectedRoleState.value = "doctor" }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Role Selection - Patient
                        RoleSignupButton(
                            title = "Patient 👤",
                            isSelected = selectedRoleState.value == "patient",
                            accentColor = Color(0xFF4CAF50),
                            onClick = { selectedRoleState.value = "patient" }
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = nameState.value,
                            onValueChange = { nameState.value = it },
                            label = { Text("Full Name", color = Color(0xFF7FC8E0)) },
                            placeholder = { Text("John Doe", color = Color(0xFF5A8A9B)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = White,
                                unfocusedTextColor = White,
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Color(0xFF3A5A70),
                                cursorColor = Primary
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = emailState.value,
                            onValueChange = { emailState.value = it },
                            label = { Text("Email", color = Color(0xFF7FC8E0)) },
                            placeholder = { Text("you@example.com", color = Color(0xFF5A8A9B)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = White,
                                unfocusedTextColor = White,
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Color(0xFF3A5A70),
                                cursorColor = Primary
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = passwordState.value,
                            onValueChange = { passwordState.value = it },
                            label = { Text("Password", color = Color(0xFF7FC8E0)) },
                            placeholder = { Text("••••••••", color = Color(0xFF5A8A9B)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = if (showPassword.value) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPassword.value = !showPassword.value }) {
                                    Icon(
                                        imageVector = if (showPassword.value) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = null,
                                        tint = Color(0xFF7FC8E0)
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = White,
                                unfocusedTextColor = White,
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Color(0xFF3A5A70),
                                cursorColor = Primary
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = confirmPasswordState.value,
                            onValueChange = { confirmPasswordState.value = it },
                            label = { Text("Confirm Password", color = Color(0xFF7FC8E0)) },
                            placeholder = { Text("••••••••", color = Color(0xFF5A8A9B)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            isError = confirmPasswordState.value.isNotEmpty() && passwordState.value != confirmPasswordState.value,
                            visualTransformation = if (showConfirmPassword.value) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showConfirmPassword.value = !showConfirmPassword.value }) {
                                    Icon(
                                        imageVector = if (showConfirmPassword.value) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = null,
                                        tint = Color(0xFF7FC8E0)
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = White,
                                unfocusedTextColor = White,
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Color(0xFF3A5A70),
                                cursorColor = Primary
                            )
                        )

                        if (confirmPasswordState.value.isNotEmpty() && passwordState.value != confirmPasswordState.value) {
                            Text(
                                text = "Passwords do not match",
                                color = Color(0xFFFF6B6B),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = agreeTermsState.value,
                                onCheckedChange = { agreeTermsState.value = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Primary,
                                    uncheckedColor = Color(0xFF3A5A70)
                                )
                            )
                            Text(
                                "I agree to Terms & Privacy Policy",
                                modifier = Modifier.padding(start = 8.dp),
                                color = Color(0xFF7FC8E0),
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val isFormValid = nameState.value.isNotEmpty() &&
                            emailState.value.isNotEmpty() &&
                            passwordState.value.isNotEmpty() &&
                            passwordState.value == confirmPasswordState.value &&
                            agreeTermsState.value &&
                            selectedRoleState.value != null

                        Button(
                            onClick = {
                                if (isFormValid) {
                                    viewModel.signup(
                                        email = emailState.value,
                                        password = passwordState.value,
                                        name = nameState.value,
                                        role = selectedRoleState.value!!
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            enabled = !authState.value.isLoading && isFormValid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                disabledContainerColor = Color(0xFF5A8A9B)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (authState.value.isLoading) {
                                CircularProgressIndicator(
                                    color = DarkBg,
                                    modifier = Modifier.padding(8.dp)
                                )
                            } else {
                                Text("Create Account", color = DarkBg, fontWeight = FontWeight.Bold)
                            }
                        }

                    } else {
                        // LOGIN FORM
                        OutlinedTextField(
                            value = emailState.value,
                            onValueChange = { emailState.value = it },
                            label = { Text("Email", color = Color(0xFF7FC8E0)) },
                            placeholder = { Text("you@example.com", color = Color(0xFF5A8A9B)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = White,
                                unfocusedTextColor = White,
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Color(0xFF3A5A70),
                                cursorColor = Primary
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = passwordState.value,
                            onValueChange = { passwordState.value = it },
                            label = { Text("Password", color = Color(0xFF7FC8E0)) },
                            placeholder = { Text("••••••••", color = Color(0xFF5A8A9B)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = if (showPassword.value) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPassword.value = !showPassword.value }) {
                                    Icon(
                                        imageVector = if (showPassword.value) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = null,
                                        tint = Color(0xFF7FC8E0)
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = White,
                                unfocusedTextColor = White,
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Color(0xFF3A5A70),
                                cursorColor = Primary
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = rememberMeState.value,
                                onCheckedChange = { rememberMeState.value = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Primary,
                                    uncheckedColor = Color(0xFF3A5A70)
                                )
                            )
                            Text(
                                "Remember me",
                                modifier = Modifier.padding(start = 8.dp),
                                color = Color(0xFF7FC8E0),
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.login(emailState.value, passwordState.value)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            enabled = !authState.value.isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = Primary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (authState.value.isLoading) {
                                CircularProgressIndicator(
                                    color = DarkBg,
                                    modifier = Modifier.padding(8.dp)
                                )
                            } else {
                                Text("Login", color = DarkBg, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(onClick = { }) {
                            Text("Forgot Password?", fontSize = 12.sp, color = Color(0xFF7FC8E0))
                        }
                    }

                    if (signupSuccessMessage.value.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = signupSuccessMessage.value,
                            color = Color(0xFF4CAF50),
                            fontSize = 12.sp
                        )
                    } else if (authState.value.error != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = authState.value.error!!,
                            color = Color(0xFFFF6B6B),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun RoleSignupButton(
    title: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF2A5F70) else Color(0xFF1A2332)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 4.dp else 1.dp
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(accentColor, RoundedCornerShape(1.dp))
                )
            }
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) accentColor else Color(0xFF7FC8E0)
            )
        }
    }
}
