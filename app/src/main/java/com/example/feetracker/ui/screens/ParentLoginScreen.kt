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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feetracker.data.SchoolViewModel
import com.example.feetracker.ui.components.PrimaryButton
import com.example.feetracker.ui.theme.*

@Composable
fun ParentLoginScreen(
    viewModel: SchoolViewModel,
    onLoginSuccess: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    ParentLoginContent(
        onLoginSuccess = onLoginSuccess,
        onNavigateBack = onNavigateBack
    )
}

@Composable
fun ParentLoginContent(
    onLoginSuccess: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    var admissionNumber by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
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
            Spacer(modifier = Modifier.height(60.dp))
            
            // Logo in white circle
            Surface(
                modifier = Modifier.size(100.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.People,
                        contentDescription = "Portal",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Parent & Client",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 18.sp
            )
            Text(
                text = "EazyPay Portal",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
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
                    Text("Access Portal", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Text("Enter registered details to view balance", color = TextSecondary, fontSize = 14.sp)
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    OutlinedTextField(
                        value = admissionNumber,
                        onValueChange = { admissionNumber = it },
                        label = { Text("ID / Admission Number") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            unfocusedContainerColor = BackgroundWhite.copy(alpha = 0.5f),
                            focusedContainerColor = BackgroundWhite.copy(alpha = 0.5f)
                        ),
                        leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = EmeraldGreen) }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            unfocusedContainerColor = BackgroundWhite.copy(alpha = 0.5f),
                            focusedContainerColor = BackgroundWhite.copy(alpha = 0.5f)
                        ),
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = EmeraldGreen) }
                    )
                    
                    if (error.isNotEmpty()) {
                        Text(error, color = ErrorRed, modifier = Modifier.padding(top = 8.dp), fontSize = 13.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    PrimaryButton(
                        text = "Access My Account",
                        onClick = {
                            if (admissionNumber.isNotBlank() && phoneNumber.isNotBlank()) {
                                onLoginSuccess(admissionNumber)
                            } else {
                                error = "Please enter both details"
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    TextButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Business Login", color = EmeraldGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ParentLoginPreview() {
    FeeTrackerTheme {
        ParentLoginContent(
            onLoginSuccess = {},
            onNavigateBack = {}
        )
    }
}
