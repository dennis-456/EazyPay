package com.example.feetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feetracker.data.SchoolViewModel
import com.example.feetracker.data.BusinessType
import com.example.feetracker.ui.components.WalletCard
import com.example.feetracker.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: SchoolViewModel, 
    onNavigateToStudents: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToTransactions: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val students by viewModel.students.collectAsState()
    val allPayments by viewModel.allPayments.collectAsState()
    val school by viewModel.currentSchool.collectAsState()
    val businessType = school?.businessType ?: BusinessType.SCHOOL
    
    val totalCollected = students.sumOf { it.totalFees - it.balance }
    val outstandingBalance = students.sumOf { it.balance }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = true, 
                    onClick = {}, 
                    icon = { Icon(Icons.Rounded.Home, "Home") }, 
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = EmeraldGreen, selectedTextColor = EmeraldGreen, indicatorColor = EmeraldGreen.copy(alpha = 0.1f))
                )
                NavigationBarItem(selected = false, onClick = onNavigateToStudents, icon = { Icon(Icons.Rounded.People, "Students") }, label = { Text("Students") })
                NavigationBarItem(selected = false, onClick = onNavigateToReports, icon = { Icon(Icons.Rounded.BarChart, "Reports") }, label = { Text("Reports") })
                NavigationBarItem(selected = false, onClick = onNavigateToStats, icon = { Icon(Icons.Rounded.Timeline, "Stats") }, label = { Text("Stats") })
                NavigationBarItem(
                    selected = false, 
                    onClick = onNavigateToSettings,
                    icon = { Icon(Icons.Rounded.Settings, "Settings") }, 
                    label = { Text("Settings") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToStudents,
                containerColor = EmeraldGreen,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        DashboardContent(
            schoolName = school?.name ?: "Business Owner",
            businessType = businessType,
            walletBalance = school?.walletBalance?.toString() ?: "0.00",
            outstandingBalance = outstandingBalance,
            recentTransactions = allPayments,
            onNavigateToStudents = onNavigateToStudents,
            onNavigateToReports = onNavigateToReports,
            onNavigateToWallet = onNavigateToWallet,
            onNavigateToTransactions = onNavigateToTransactions,
            onNavigateToStats = onNavigateToStats,
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
fun DashboardContent(
    schoolName: String,
    businessType: BusinessType,
    walletBalance: String,
    outstandingBalance: Double,
    recentTransactions: List<com.example.feetracker.data.Payment> = emptyList(),
    onNavigateToStudents: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToTransactions: () -> Unit,
    onNavigateToStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundWhite)
    ) {
        item {
            // Header with Gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(GreenGradient, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .padding(24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Welcome Back,", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp)
                            Text(schoolName, color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        }
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(schoolName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    WalletCard(
                        balance = walletBalance,
                        feeBalance = String.format("%.0f", outstandingBalance),
                        onPayClick = onNavigateToStudents
                    )
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(80.dp)) // Space for WalletCard overlap
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text("Quick Actions", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickActionItem(Icons.Rounded.Payments, "Pay Fees", onNavigateToStudents)
                    QuickActionItem(Icons.Rounded.AccountBalanceWallet, "Wallet", onNavigateToWallet)
                    QuickActionItem(Icons.Rounded.History, "History", onNavigateToTransactions)
                    QuickActionItem(Icons.Rounded.AutoGraph, "Insights", onNavigateToStats)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Transactions", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    TextButton(onClick = onNavigateToTransactions) {
                        Text("See All", color = EmeraldGreen)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
        
        if (recentTransactions.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No recent transactions", color = TextSecondary, fontSize = 14.sp)
                }
            }
        } else {
            items(recentTransactions.take(5)) { payment ->
                Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                    TransactionItem(
                        title = "${payment.studentName} - ${payment.paymentType}",
                        amount = payment.amountPaid,
                        iconColor = EmeraldGreen
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun QuickActionItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(64.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = EmeraldGreen, modifier = Modifier.size(28.dp))
            }
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun TransactionItem(title: String, amount: Double = 0.0, iconColor: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = iconColor.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (title.contains("Payment") || title.contains("Bill")) Icons.Rounded.Check else Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                if (amount > 0) {
                    Text("KES ${String.format("%.0f", amount)}", fontWeight = FontWeight.Bold, color = EmeraldGreen, fontSize = 14.sp)
                }
                Text("Today, 10:30 AM", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "✔", 
                color = SuccessGreen,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    FeeTrackerTheme {
        DashboardContent(
            schoolName = "Dennis",
            businessType = BusinessType.SCHOOL,
            walletBalance = "520,000",
            outstandingBalance = 45000.0,
            onNavigateToStudents = {},
            onNavigateToReports = {},
            onNavigateToWallet = {},
            onNavigateToTransactions = {},
            onNavigateToStats = {}
        )
    }
}
