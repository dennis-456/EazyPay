package com.example.feetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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

@Composable
fun EditStudentScreen(
    viewModel: SchoolViewModel,
    studentId: String,
    onStudentUpdated: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val students by viewModel.students.collectAsState()
    val student = students.find { it.id == studentId }
    val school by viewModel.currentSchool.collectAsState()
    val businessType = school?.businessType ?: BusinessType.SCHOOL

    if (student == null) {
        Box(modifier = Modifier.fillMaxSize().background(BackgroundWhite), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = EmeraldGreen)
        }
        return
    }

    EditStudentContent(
        student = student,
        businessType = businessType,
        onUpdateStudent = { updatedStudent ->
            viewModel.updateStudent(updatedStudent)
            onStudentUpdated()
        },
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStudentContent(
    student: Student,
    businessType: BusinessType,
    onUpdateStudent: (Student) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf(student.name) }
    var admissionNumber by remember { mutableStateOf(student.admissionNumber) }
    var course by remember { mutableStateOf(student.course) }
    var phone by remember { mutableStateOf(student.phone) }
    var totalFees by remember { mutableStateOf(student.totalFees.toString()) }

    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Update Profile", fontWeight = FontWeight.Bold) },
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
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Edit Details", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text("Modify the information for ${student.name}", color = TextSecondary, fontSize = 14.sp)
                    
                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedTextField(
                        value = name, 
                        onValueChange = { name = it }, 
                        label = { Text("Full Name") }, 
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen),
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = EmeraldGreen) }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    val idLabel = when(businessType) {
                        BusinessType.SCHOOL -> "Admission Number"
                        BusinessType.HOSPITAL -> "Patient ID"
                        BusinessType.GENERAL -> "Client ID"
                    }
                    OutlinedTextField(
                        value = admissionNumber, 
                        onValueChange = { admissionNumber = it }, 
                        label = { Text(idLabel) }, 
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen),
                        leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = EmeraldGreen) }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    val categoryLabel = when(businessType) {
                        BusinessType.SCHOOL -> "Course"
                        BusinessType.HOSPITAL -> "Ward"
                        BusinessType.GENERAL -> "Category"
                    }
                    OutlinedTextField(
                        value = course, 
                        onValueChange = { course = it }, 
                        label = { Text(categoryLabel) }, 
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen),
                        leadingIcon = { Icon(Icons.Rounded.Category, contentDescription = null, tint = EmeraldGreen) }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = phone, 
                        onValueChange = { phone = it }, 
                        label = { Text("Phone Number") }, 
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen),
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = EmeraldGreen) }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = totalFees, 
                        onValueChange = { totalFees = it }, 
                        label = { Text("Total ${businessType.paymentLabel} Amount") }, 
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen),
                        leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null, tint = EmeraldGreen) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            PrimaryButton(
                text = "Save Changes",
                onClick = {
                    val updatedStudent = student.copy(
                        name = name,
                        admissionNumber = admissionNumber,
                        course = course,
                        phone = phone,
                        totalFees = totalFees.toDoubleOrNull() ?: student.totalFees
                    )
                    onUpdateStudent(updatedStudent)
                },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditStudentPreview() {
    val sampleStudent = Student(
        id = "1",
        name = "John Doe",
        admissionNumber = "ADM001",
        course = "Computer Science",
        phone = "0712345678",
        totalFees = 50000.0,
        balance = 500.0
    )
    FeeTrackerTheme {
        EditStudentContent(
            student = sampleStudent,
            businessType = BusinessType.SCHOOL,
            onUpdateStudent = {},
            onNavigateBack = {}
        )
    }
}
