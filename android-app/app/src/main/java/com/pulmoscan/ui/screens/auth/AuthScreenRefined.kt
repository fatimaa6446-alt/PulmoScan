package com.pulmoscan.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
fun AuthScreenRefined(navController: NavHostController, viewModel: AuthViewModel) {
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
    val agreeTermsState = remember { mutableStateOf(false) }

    // Handle successful signup/login navigation
    LaunchedEffect(authState.value.isSignUpSuccessful, authState.value.isLoggedIn) {
        if (authState.value.isSignUpSuccessful) {
            signupSuccessMessage.value = "Account created successfully! Welcome to PulmoScan"
            kotlinx.coroutines.delay(1500)
            navigateBasedOnRole(authState.value.user?.role, navController)
        } else if (authState.value.isLoggedIn && !authState.value.needsRoleSelection) {
            navigateBasedOnRole(authState.value.user?.role, navController)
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
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Logo with background
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(Primary, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🫁", fontSize = 48.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))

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

            Spacer(modifier = Modifier.height(48.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth(),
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
                            TabButton(
                                label = "Login",
                                isSelected = !isSignUp.value,
                                onClick = {
                                    isSignUp.value = false
                                    viewModel.clearError()
                                }
                            )
                            TabButton(
                                label = "Sign Up",
                                isSelected = isSignUp.value,
                                onClick = {
                                    isSignUp.value = true
                                    viewModel.clearError()
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (isSignUp.value) {
                        // SIGNUP FORM
                        Text(
                            text = "Select Your Role",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF7FC8E0),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        RoleSignupButton(
                            title = "👨‍⚕️ I'm a Doctor",
                            isSelected = selectedRoleState.value == "doctor",
                            accentColor = Color(0xFF00D9D9),
                            onClick = { selectedRoleState.value = "doctor" }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        RoleSignupButton(
                            title = "👤 I'm a Patient",
                            isSelected = selectedRoleState.value == "patient",
                            accentColor = Color(0xFF1DD1A1),
                            onClick = { selectedRoleState.value = "patient" }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        CustomTextField(
                            value = nameState.value,
                            onValueChange = { nameState.value = it },
                            label = "Full Name",
                            placeholder = "John Doe"
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        CustomTextField(
                            value = emailState.value,
                            onValueChange = { emailState.value = it },
                            label = "Email",
                            placeholder = "name@example.com"
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        PasswordTextField(
                            value = passwordState.value,
                            onValueChange = { passwordState.value = it },
                            label = "Password",
                            showPassword = showPassword.value,
                            onShowPasswordToggle = { showPassword.value = !showPassword.value }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        PasswordTextField(
                            value = confirmPasswordState.value,
                            onValueChange = { confirmPasswordState.value = it },
                            label = "Confirm Password",
                            showPassword = showConfirmPassword.value,
                            onShowPasswordToggle = { showConfirmPassword.value = !showConfirmPassword.value },
                            isError = confirmPasswordState.value.isNotEmpty() && passwordState.value != confirmPasswordState.value
                        )

                        if (confirmPasswordState.value.isNotEmpty() && passwordState.value != confirmPasswordState.value) {
                            Text(
                                text = "Passwords do not match",
                                color = Color(0xFFFF6B6B),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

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
                                ),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                "I agree to Terms & Privacy Policy",
                                modifier = Modifier.padding(start = 12.dp),
                                color = Color(0xFF7FC8E0),
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        val isFormValid = nameState.value.isNotEmpty() && 
                            emailState.value.isNotEmpty() && 
                            passwordState.value.isNotEmpty() &&
                            passwordState.value == confirmPasswordState.value &&
                            agreeTermsState.value &&
                            selectedRoleState.value != null

                        PrimaryButton(
                            text = "Create Account",
                            isLoading = authState.value.isLoading,
                            enabled = isFormValid,
                            onClick = {
                                if (isFormValid) {
                                    viewModel.signup(
                                        email = emailState.value,
                                        password = passwordState.value,
                                        name = nameState.value,
                                        role = selectedRoleState.value!!
                                    )
                                }
                            }
                        )

                    } else {
                        // LOGIN FORM
                        CustomTextField(
                            value = emailState.value,
                            onValueChange = { emailState.value = it },
                            label = "Email",
                            placeholder = "name@example.com"
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        PasswordTextField(
                            value = passwordState.value,
                            onValueChange = { passwordState.value = it },
                            label = "Password",
                            showPassword = showPassword.value,
                            onShowPasswordToggle = { showPassword.value = !showPassword.value }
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
                                ),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                "Remember me",
                                modifier = Modifier.padding(start = 12.dp),
                                color = Color(0xFF7FC8E0),
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        PrimaryButton(
                            text = "Login",
                            isLoading = authState.value.isLoading,
                            onClick = {
                                viewModel.login(emailState.value, passwordState.value)
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(
                            onClick = { },
                            modifier = Modifier.fillMaxWidth()
                        ) {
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
private fun TabButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .fillMaxSize(),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Primary else Color.Transparent
        ),
        shape = RoundedCornerShape(10.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (isSelected) 2.dp else 0.dp
        )
    ) {
        Text(
            label,
            color = if (isSelected) DarkBg else Color(0xFF7FC8E0),
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        placeholder = { Text(placeholder, fontSize = 12.sp) },
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        singleLine = true,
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
}

@Composable
private fun PasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    showPassword: Boolean,
    onShowPasswordToggle: () -> Unit,
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        placeholder = { Text("••••••••", fontSize = 12.sp) },
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        singleLine = true,
        isError = isError,
        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onShowPasswordToggle, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = if (showPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = null,
                    tint = Color(0xFF7FC8E0),
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = White,
            unfocusedTextColor = White,
            focusedBorderColor = if (isError) Color(0xFFFF6B6B) else Primary,
            unfocusedBorderColor = if (isError) Color(0xFFFF6B6B) else Color(0xFF2A5F70),
            focusedLabelColor = if (isError) Color(0xFFFF6B6B) else Primary,
            unfocusedLabelColor = Color(0xFF7FC8E0),
            cursorColor = Primary,
            focusedContainerColor = Color(0xFF1A3A45),
            unfocusedContainerColor = Color(0xFF1A3A45)
        ),
        textStyle = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 14.sp)
    )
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
            .height(56.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF1A3A45) else Color(0xFF0F2D3A)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 4.dp else 1.dp
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) {
            androidx.compose.material3.CardDefaults.outlinedCardBorder()
        } else null
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onClick)
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) accentColor else Color(0xFF7FC8E0)
            )
        }
    }
}

@Composable
private fun PrimaryButton(
    text: String,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = enabled && !isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = Primary,
            disabledContainerColor = Color(0xFF5A8A9B)
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = DarkBg,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Text(
                text,
                color = DarkBg,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }
    }
}

private fun navigateBasedOnRole(role: String?, navController: NavHostController) {
    when (role) {
        "doctor" -> navController.navigate("doctor_dashboard_refined") {
            popUpTo("auth") { inclusive = true }
        }
        "patient" -> navController.navigate("patient_dashboard_refined") {
            popUpTo("auth") { inclusive = true }
        }
        else -> {
            // If role is not set, go to role selection
            navController.navigate("role_selection") {
                popUpTo("auth") { inclusive = true }
            }
        }
    }
}
