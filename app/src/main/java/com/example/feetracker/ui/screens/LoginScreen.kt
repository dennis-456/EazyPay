package com.example.feetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feetracker.data.AuthState
import com.example.feetracker.data.SchoolViewModel
import com.example.feetracker.ui.components.EazyCard
import com.example.feetracker.ui.components.PrimaryButton
import com.example.feetracker.ui.components.SecondaryButton
import com.example.feetracker.ui.theme.*

@Composable
fun LoginScreen(
    viewModel: SchoolViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    onNavigateToParentPortal: () -> Unit
) {
    val authState by viewModel.authState.collectAsState()
    
    LaunchedEffect(authState) {
        if (authState is AuthState.Authenticated) {
            onLoginSuccess()
        }
    }

    LoginScreenContent(
        authState = authState,
        onLogin = { email, password -> viewModel.signIn(email, password) },
        onNavigateToSignUp = onNavigateToSignUp,
        onNavigateToParentPortal = onNavigateToParentPortal
    )
}

@Composable
fun LoginScreenContent(
    authState: AuthState,
    onLogin: (String, String) -> Unit,
    onNavigateToSignUp: () -> Unit,
    onNavigateToParentPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GreenGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(80.dp))
            
            // Logo in white circle
            Surface(
                modifier = Modifier.size(100.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = "Logo",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Welcome to",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 18.sp
            )
            Text(
                text = "EazyPay",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "A secure payment system",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // White Content Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Sign In", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    LoginFields(
                        authState = authState,
                        onLogin = onLogin,
                        onNavigateToSignUp = onNavigateToSignUp,
                        onNavigateToParentPortal = onNavigateToParentPortal
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            TextButton(onClick = onNavigateToSignUp) {
                Text("Create New Account", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun LoginFields(
    authState: AuthState,
    onLogin: (String, String) -> Unit,
    onNavigateToSignUp: () -> Unit,
    onNavigateToParentPortal: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = EmeraldGreen) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldGreen,
                unfocusedBorderColor = Color(0xFFE2E8F0),
                unfocusedContainerColor = BackgroundWhite.copy(alpha = 0.5f),
                focusedContainerColor = BackgroundWhite.copy(alpha = 0.5f)
            ),
            enabled = authState !is AuthState.Loading
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmeraldGreen) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldGreen,
                unfocusedBorderColor = Color(0xFFE2E8F0),
                unfocusedContainerColor = BackgroundWhite.copy(alpha = 0.5f),
                focusedContainerColor = BackgroundWhite.copy(alpha = 0.5f)
            ),
            enabled = authState !is AuthState.Loading
        )
        
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = { /* Forgot Password */ }) {
                Text("Forgot?", color = EmeraldGreen, fontWeight = FontWeight.SemiBold)
            }
        }
        
        if (authState is AuthState.Error) {
            Text(
                text = authState.message,
                color = ErrorRed,
                modifier = Modifier.padding(vertical = 8.dp),
                fontSize = 13.sp
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        PrimaryButton(
            text = "Sign In",
            onClick = { onLogin(email, password) },
            modifier = Modifier.fillMaxWidth(),
            loading = authState is AuthState.Loading
        )

        Spacer(modifier = Modifier.height(16.dp))
        
        TextButton(
            onClick = onNavigateToParentPortal,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Already member? ", color = TextSecondary)
                Text("Sign in here", color = EmeraldGreen, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    FeeTrackerTheme {
        LoginScreenContent(
            authState = AuthState.Initial,
            onLogin = { _, _ -> },
            onNavigateToSignUp = {},
            onNavigateToParentPortal = {}
        )
    }
}
