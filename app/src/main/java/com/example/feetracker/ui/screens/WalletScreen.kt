package com.example.feetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feetracker.data.SchoolViewModel
import com.example.feetracker.data.BusinessType
import com.example.feetracker.ui.components.LineGraph
import com.example.feetracker.ui.components.WalletCard
import com.example.feetracker.ui.components.PrimaryButton
import com.example.feetracker.ui.theme.*

@Composable
fun WalletScreen(
    viewModel: SchoolViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToStudents: () -> Unit
) {
    val school by viewModel.currentSchool.collectAsState()
    val students by viewModel.students.collectAsState()
    val businessType = school?.businessType ?: BusinessType.SCHOOL
    val outstandingBalance = students.sumOf { it.balance }

    WalletScreenContent(
        businessType = businessType,
        walletBalance = school?.walletBalance?.toString() ?: "0.00",
        feeBalance = String.format("%.2f", outstandingBalance),
        onNavigateBack = onNavigateBack,
        onNavigateToStudents = onNavigateToStudents
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreenContent(
    businessType: BusinessType,
    walletBalance: String,
    feeBalance: String,
    onNavigateBack: () -> Unit,
    onNavigateToStudents: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(businessType.label + " Wallet", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundWhite)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(BackgroundWhite)
                .verticalScroll(scrollState)
                .padding(24.dp)
        ) {
            WalletCard(
                balance = walletBalance,
                feeBalance = feeBalance,
                onPayClick = onNavigateToStudents
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text("Withdrawal Trends", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text("Monthly cash out overview", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    LineGraph(
                        data = listOf(20f, 35f, 25f, 45f, 30f, 60f, 50f),
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        color = RoyalBlue
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Jul", color = TextSecondary, fontSize = 12.sp)
                        Text("Aug", color = TextSecondary, fontSize = 12.sp)
                        Text("Sep", color = TextSecondary, fontSize = 12.sp)
                        Text("Oct", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text("Wallet Actions", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            
            // Illustration & Actions Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Payment Inspired Illustration (Icon Group)
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                        Surface(modifier = Modifier.size(80.dp), shape = CircleShape, color = EmeraldGreen.copy(alpha = 0.1f)) {}
                        Icon(
                            Icons.Rounded.AccountBalance, 
                            contentDescription = null, 
                            modifier = Modifier.size(48.dp), 
                            tint = EmeraldGreen
                        )
                        Icon(
                            Icons.Rounded.AddCircle, 
                            contentDescription = null, 
                            modifier = Modifier.size(24.dp).align(Alignment.BottomEnd), 
                            tint = SuccessGreen
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Secure Funds Management", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Withdrawals are processed within 24 hours.", textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = TextSecondary, fontSize = 13.sp)
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    PrimaryButton(
                        text = "Withdraw to Bank",
                        onClick = { /* TODO */ },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    OutlinedButton(
                        onClick = { /* TODO */ },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldGreen)
                    ) {
                        Text("Download Statement", color = EmeraldGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WalletScreenPreview() {
    FeeTrackerTheme {
        WalletScreenContent(
            businessType = BusinessType.SCHOOL,
            walletBalance = "25000.50",
            feeBalance = "12400.00",
            onNavigateBack = {},
            onNavigateToStudents = {}
        )
    }
}
