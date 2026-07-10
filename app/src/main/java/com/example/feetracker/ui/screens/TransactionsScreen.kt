package com.example.feetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.feetracker.data.Payment
import com.example.feetracker.data.SchoolViewModel
import com.example.feetracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    viewModel: SchoolViewModel,
    onNavigateBack: () -> Unit
) {
    val payments by viewModel.allPayments.collectAsState()
    val students by viewModel.students.collectAsState()

    TransactionsScreenContent(
        payments = payments,
        getStudentName = { id -> students.find { it.id == id }?.name ?: "Unknown" },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreenContent(
    payments: List<Payment>,
    getStudentName: (String) -> String,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("History & Receipts", fontWeight = FontWeight.Bold) },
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
        ) {
            if (payments.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No transactions found", color = TextSecondary)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Recent Payments", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    
                    items(payments) { payment ->
                        TransactionCard(
                            title = getStudentName(payment.studentId),
                            amount = payment.amountPaid,
                            date = payment.paymentDate,
                            receipt = payment.receiptNumber
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionCard(
    title: String,
    amount: Double,
    date: String,
    receipt: String
) {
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
                color = EmeraldGreen.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = EmeraldGreen)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text(date, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("Receipt: #$receipt", fontSize = 11.sp, color = EmeraldGreen, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "KES ${String.format("%.0f", amount)}", 
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransactionsScreenPreview() {
    FeeTrackerTheme {
        TransactionsScreenContent(
            payments = listOf(
                Payment(studentId = "1", amountPaid = 5000.0, paymentDate = "12 Oct 2023", receiptNumber = "REC001"),
                Payment(studentId = "2", amountPaid = 2500.0, paymentDate = "10 Oct 2023", receiptNumber = "REC002")
            ),
            getStudentName = { "John Doe" },
            onNavigateBack = {}
        )
    }
}
