@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.feetracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feetracker.data.AuthState
import com.example.feetracker.data.SchoolViewModel
import com.example.feetracker.data.BusinessType
import com.example.feetracker.ui.components.PrimaryButton
import com.example.feetracker.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RecordPaymentScreen(
    viewModel: SchoolViewModel,
    studentId: String,
    onPaymentRecorded: () -> Unit
) {
    val authState by viewModel.authState.collectAsState()
    val school by viewModel.currentSchool.collectAsState()
    val businessType = school?.businessType ?: BusinessType.SCHOOL

    // Observe authState to navigate back on success if it was initiated from this screen
    var paymentInitiated by remember { mutableStateOf(false) }

    LaunchedEffect(authState) {
        if (paymentInitiated && authState is AuthState.Authenticated) {
            onPaymentRecorded()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Record Payment", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onPaymentRecorded) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundWhite)
            )
        }
    ) { padding ->
        RecordPaymentContent(
            authState = authState,
            businessType = businessType,
            onRecordPayment = { amount, receipt ->
                val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
                viewModel.recordPayment(studentId, amount, date, receipt)
                onPaymentRecorded()
            },
            onMpesaPayment = { phone, amount ->
                paymentInitiated = true
                viewModel.initiateMpesaPayment(studentId, phone, amount)
            },
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
fun RecordPaymentContent(
    authState: AuthState,
    businessType: BusinessType,
    onRecordPayment: (Double, String) -> Unit,
    onMpesaPayment: (String, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var amount by remember { mutableStateOf("") }
    var receiptNumber by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("MPesa") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundWhite)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Large Amount Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Amount to Pay", color = TextSecondary, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("KES ", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                    BasicTextField(
                        value = amount,
                        onValueChange = { input ->
                            val sanitized = input.replace(",", "").filter { it.isDigit() || it == '.' }
                            amount = sanitized
                        },
                        textStyle = MaterialTheme.typography.displayLarge.copy(
                            textAlign = TextAlign.Center,
                            color = TextPrimary
                        ),
                        modifier = Modifier.width(IntrinsicSize.Min)
                    )
                }
                if (amount.isEmpty()) {
                    Text("0", style = MaterialTheme.typography.displayLarge, color = Color(0xFFE2E8F0))
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            "Select Payment Method", 
            modifier = Modifier.fillMaxWidth(), 
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Payment Methods Grid
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PaymentMethodItem(
                title = "M-Pesa",
                icon = Icons.Rounded.Smartphone,
                selected = paymentMethod == "MPesa",
                onClick = { paymentMethod = "MPesa" }
            )
            PaymentMethodItem(
                title = "Airtel Money",
                icon = Icons.Rounded.PhoneAndroid,
                selected = paymentMethod == "Airtel",
                onClick = { paymentMethod = "Airtel" }
            )
            PaymentMethodItem(
                title = "Bank Transfer",
                icon = Icons.Rounded.AccountBalance,
                selected = paymentMethod == "Bank",
                onClick = { paymentMethod = "Bank" }
            )
            PaymentMethodItem(
                title = "Credit/Debit Card",
                icon = Icons.Rounded.CreditCard,
                selected = paymentMethod == "Card",
                onClick = { paymentMethod = "Card" }
            )
            PaymentMethodItem(
                title = "Manual Receipt",
                icon = Icons.Rounded.Receipt,
                selected = paymentMethod == "Manual",
                onClick = { paymentMethod = "Manual" }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (paymentMethod == "MPesa" || paymentMethod == "Airtel") {
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                placeholder = { Text("2547XXXXXXXX") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen),
                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = EmeraldGreen) }
            )
        } else if (paymentMethod == "Manual") {
            OutlinedTextField(
                value = receiptNumber,
                onValueChange = { receiptNumber = it },
                label = { Text("Receipt Number") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen)
            )
        }

        if (authState is AuthState.Error) {
            Text(
                text = authState.message,
                color = ErrorRed,
                modifier = Modifier.padding(top = 16.dp),
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        PrimaryButton(
            text = if (paymentMethod == "Manual") "Submit Payment" else "Continue to Pay",
            onClick = {
                val amt = amount.toDoubleOrNull() ?: 0.0
                if (amt > 0) {
                    if (paymentMethod == "Manual") {
                        onRecordPayment(amt, receiptNumber)
                    } else {
                        onMpesaPayment(phone, amt)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            loading = authState is AuthState.Loading,
            enabled = amount.isNotBlank() && (if (paymentMethod == "Manual") receiptNumber.isNotBlank() else phone.isNotBlank())
        )
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun PaymentMethodItem(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) EmeraldGreen.copy(alpha = 0.05f) else Color.White,
        border = if (selected) BorderStroke(2.dp, EmeraldGreen) else BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = if (selected) EmeraldGreen else Color(0xFFF1F5F9)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) Color.White else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                title, 
                fontWeight = FontWeight.SemiBold, 
                color = if (selected) EmeraldGreen else TextPrimary,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = EmeraldGreen)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RecordPaymentPreview() {
    FeeTrackerTheme {
        RecordPaymentContent(
            authState = AuthState.Initial,
            businessType = BusinessType.SCHOOL,
            onRecordPayment = { _, _ -> },
            onMpesaPayment = { _, _ -> }
        )
    }
}
