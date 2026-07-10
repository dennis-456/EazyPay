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
import com.example.feetracker.data.Student
import com.example.feetracker.data.BusinessType
import com.example.feetracker.ui.components.PrimaryButton
import com.example.feetracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentPortalScreen(
    viewModel: SchoolViewModel,
    admissionNumber: String,
    onLogout: () -> Unit
) {
    val students by viewModel.students.collectAsState()
    val student = students.find { it.admissionNumber == admissionNumber }
    val school by viewModel.currentSchool.collectAsState()
    val businessType = school?.businessType ?: BusinessType.SCHOOL

    ParentPortalContent(
        student = student,
        businessType = businessType,
        onLogout = onLogout,
        onInitiatePayment = { amount ->
            student?.let { viewModel.initiateMpesaPayment(it.id, it.phone, amount) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentPortalContent(
    student: Student?,
    businessType: BusinessType,
    onLogout: () -> Unit,
    onInitiatePayment: (Double) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (businessType == BusinessType.SCHOOL) "Parent Portal" else "Client Portal", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Rounded.Logout, contentDescription = "Logout", tint = ErrorRed)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundWhite)
            )
        }
    ) { padding ->
        if (student != null) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(BackgroundWhite)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GreenGradient, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier.size(80.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(student.name.take(1).uppercase(), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(student.name, color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                        Text("Admission No: ${student.admissionNumber}", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White,
                            shadowElevation = 4.dp
                        ) {
                            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Outstanding Balance", color = TextSecondary, fontSize = 14.sp)
                                Text("KES ${String.format("%.2f", student.balance)}", color = ErrorRed, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Update, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Last updated: Today", color = TextSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text("Make Fast Payment", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text("Pay via M-Pesa STK Push", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    var amount by remember { mutableStateOf("") }
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount to Pay") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen),
                        leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null, tint = EmeraldGreen) },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    PrimaryButton(
                        text = "Pay Now (M-Pesa)",
                        onClick = {
                            val amt = amount.toDoubleOrNull() ?: 0.0
                            if (amt > 0) {
                                onInitiatePayment(amt)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = amount.isNotBlank()
                    )
                    
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = EmeraldGreen)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun ParentPortalPreview() {
    val sampleStudent = Student(
        id = "1",
        name = "John Doe",
        admissionNumber = "ADM001",
        totalFees = 50000.0,
        balance = 15000.0,
        phone = "0712345678"
    )
    FeeTrackerTheme {
        ParentPortalContent(
            student = sampleStudent,
            businessType = BusinessType.SCHOOL,
            onLogout = {},
            onInitiatePayment = {}
        )
    }
}
