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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.feetracker.data.Student
import com.example.feetracker.data.BusinessType
import com.example.feetracker.ui.components.PrimaryButton
import com.example.feetracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailsScreen(
    viewModel: SchoolViewModel,
    studentId: String,
    onRecordPayment: (String) -> Unit
) {
    val students by viewModel.students.collectAsState()
    val student = students.find { it.id == studentId }
    val payments by viewModel.selectedStudentPayments.collectAsState()
    val school by viewModel.currentSchool.collectAsState()
    val businessType = school?.businessType ?: BusinessType.SCHOOL

    LaunchedEffect(studentId) {
        viewModel.selectStudent(studentId)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Profile Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { /* Handled by NavHost back stack */ }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundWhite)
            )
        }
    ) { padding ->
        StudentDetailsContent(
            student = student,
            payments = payments,
            businessType = businessType,
            onRecordPayment = onRecordPayment,
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
fun StudentDetailsContent(
    student: Student?,
    payments: List<Payment>,
    businessType: BusinessType,
    onRecordPayment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (student == null) {
        Box(modifier = modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            Text(businessType.clientLabel + " not found", color = TextSecondary)
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundWhite)
    ) {
        // Top Info Card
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
                val idLabel = when(businessType) {
                    BusinessType.SCHOOL -> "Admission No"
                    BusinessType.HOSPITAL -> "Patient ID"
                    BusinessType.GENERAL -> "Client ID"
                }
                Text("$idLabel: ${student.admissionNumber}", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Current Balance", color = TextSecondary, fontSize = 12.sp)
                            Text("KES ${String.format("%.2f", student.balance)}", 
                                color = if (student.balance > 0) ErrorRed else SuccessGreen, 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 24.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Billing", color = TextSecondary, fontSize = 12.sp)
                            Text("KES ${String.format("%.0f", student.totalFees)}", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            PrimaryButton(
                text = "Record New Payment",
                onClick = { onRecordPayment(student.id) },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Transaction History", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Icon(Icons.Rounded.FilterList, contentDescription = "Filter", tint = EmeraldGreen)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (payments.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        Text("No payments recorded yet", color = TextSecondary)
                    }
                }
            }
            items(payments) { payment ->
                TransactionCard(
                    title = "Fee Payment",
                    amount = payment.amountPaid,
                    date = payment.paymentDate,
                    receipt = payment.receiptNumber
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StudentDetailsPreview() {
    val sampleStudent = Student(
        id = "1",
        name = "John Doe",
        admissionNumber = "ADM001",
        course = "Computer Science",
        totalFees = 2000.0,
        balance = 500.0
    )
    val samplePayments = listOf(
        Payment(id = "p1", studentId = "1", amountPaid = 1000.0, paymentDate = "2023-10-01", receiptNumber = "REC001"),
        Payment(id = "p2", studentId = "1", amountPaid = 500.0, paymentDate = "2023-11-15", receiptNumber = "REC002")
    )
    FeeTrackerTheme {
        Surface {
            StudentDetailsContent(
                student = sampleStudent,
                payments = samplePayments,
                businessType = BusinessType.SCHOOL,
                onRecordPayment = {}
            )
        }
    }
}
