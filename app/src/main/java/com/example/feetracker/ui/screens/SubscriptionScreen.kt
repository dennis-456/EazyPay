package com.example.feetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feetracker.data.SchoolViewModel
import com.example.feetracker.ui.components.PrimaryButton
import com.example.feetracker.ui.theme.*

@Composable
fun SubscriptionScreen(viewModel: SchoolViewModel) {
    SubscriptionScreenContent(
        onRenewClick = { viewModel.renewSubscription() },
        onLogoutClick = { viewModel.signOut() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreenContent(
    onRenewClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Subscription", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onLogoutClick) {
                        Icon(Icons.Rounded.Logout, contentDescription = "Logout", tint = ErrorRed)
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "Unlock\nUnlimited Access",
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                lineHeight = 40.sp
            )
            Text(
                "to all your EazyPay Features",
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Feature List
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SubscriptionFeature(Icons.Rounded.Group, "Unlimited Student Management")
                SubscriptionFeature(Icons.Rounded.Sms, "Automatic SMS Notifications")
                SubscriptionFeature(Icons.Rounded.Analytics, "Advanced Financial Reports")
                SubscriptionFeature(Icons.Rounded.Security, "Secure Cloud Data Backup")
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Pricing Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(2.dp, EmeraldGreen)
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Annual Plan", fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("KES 12,000 / Year", color = EmeraldGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("KSh 1,000 / month billed annually", color = TextSecondary, fontSize = 11.sp)
                    }
                    RadioButton(selected = true, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = EmeraldGreen))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Free Trial", fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("7 Days Free", color = TextSecondary, fontSize = 14.sp)
                    }
                    RadioButton(selected = false, onClick = null)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            PrimaryButton(
                text = "Get Started Now",
                onClick = onRenewClick,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SubscriptionFeature(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = CircleShape,
            color = SuccessGreen.copy(alpha = 0.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(text, color = TextPrimary, fontWeight = FontWeight.Medium)
    }
}

@Preview(showBackground = true)
@Composable
fun SubscriptionScreenPreview() {
    FeeTrackerTheme {
        SubscriptionScreenContent(onRenewClick = {}, onLogoutClick = {})
    }
}
