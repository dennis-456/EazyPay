package com.example.feetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feetracker.data.AuthState
import com.example.feetracker.data.SchoolViewModel
import com.example.feetracker.data.BusinessType
import com.example.feetracker.ui.components.PrimaryButton
import com.example.feetracker.ui.theme.*

@Composable
fun SignUpScreen(
    viewModel: SchoolViewModel,
    onSignUpSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        if (authState is AuthState.Authenticated) {
            onSignUpSuccess()
        }
    }

    SignUpContent(
        authState = authState,
        onSignUp = { email, password, businessType -> 
            viewModel.signUp(email, password, businessType) 
        },
        onNavigateToLogin = onNavigateToLogin
    )
}

@Composable
fun SignUpContent(
    authState: AuthState,
    onSignUp: (String, String, BusinessType) -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedBusinessType by remember { mutableStateOf(BusinessType.SCHOOL) }
    var localError by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GreenGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            
            // Logo in white circle
            Surface(
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = "Sign Up",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Join EazyPay",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Smart business management starts here",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Registration Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Register", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            unfocusedContainerColor = BackgroundWhite.copy(alpha = 0.5f),
                            focusedContainerColor = BackgroundWhite.copy(alpha = 0.5f)
                        ),
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = EmeraldGreen) },
                        enabled = authState !is AuthState.Loading
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Create Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            unfocusedContainerColor = BackgroundWhite.copy(alpha = 0.5f),
                            focusedContainerColor = BackgroundWhite.copy(alpha = 0.5f)
                        ),
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmeraldGreen) },
                        enabled = authState !is AuthState.Loading
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            unfocusedContainerColor = BackgroundWhite.copy(alpha = 0.5f),
                            focusedContainerColor = BackgroundWhite.copy(alpha = 0.5f)
                        ),
                        leadingIcon = { Icon(Icons.Rounded.LockClock, contentDescription = null, tint = EmeraldGreen) },
                        enabled = authState !is AuthState.Loading
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Text("I am a:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), 
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BusinessType.entries.forEach { type ->
                            FilterChip(
                                selected = selectedBusinessType == type,
                                onClick = { selectedBusinessType = type },
                                label = { Text(type.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    val errorMessage = if (authState is AuthState.Error) authState.message else localError
                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = ErrorRed,
                            modifier = Modifier.padding(top = 8.dp),
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    PrimaryButton(
                        text = "Create Account",
                        onClick = {
                            if (password != confirmPassword) {
                                localError = "Passwords do not match"
                            } else {
                                localError = ""
                                onSignUp(email, password, selectedBusinessType)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        loading = authState is AuthState.Loading,
                        enabled = email.isNotBlank() && password.isNotBlank() && confirmPassword.isNotBlank()
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    TextButton(
                        onClick = onNavigateToLogin,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Row {
                            Text("Already member? ", color = TextSecondary)
                            Text("Sign In", color = EmeraldGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    FeeTrackerTheme {
        Surface {
            SignUpContent(
                authState = AuthState.Initial,
                onSignUp = { _, _, _ -> },
                onNavigateToLogin = {}
            )
        }
    }
}
