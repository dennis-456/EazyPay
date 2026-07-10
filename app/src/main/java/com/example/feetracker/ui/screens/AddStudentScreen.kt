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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feetracker.data.SchoolViewModel
import com.example.feetracker.data.BusinessType
import com.example.feetracker.ui.components.PrimaryButton
import com.example.feetracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(viewModel: SchoolViewModel, onStudentAdded: () -> Unit) {
    val school by viewModel.currentSchool.collectAsState()
    val businessType = school?.businessType ?: BusinessType.SCHOOL

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Add New " + businessType.clientLabel, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onStudentAdded) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundWhite)
            )
        }
    ) { padding ->
        AddStudentContent(
            businessType = businessType,
            onAddStudent = { name, admissionNumber, course, phone, fees ->
                viewModel.addStudent(name, admissionNumber, course, phone, fees)
                onStudentAdded()
            },
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
fun AddStudentContent(
    businessType: BusinessType,
    onAddStudent: (String, String, String, String, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var admissionNumber by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var totalFees by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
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
                Text("Information", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text("Enter the details of your new " + businessType.clientLabel.lowercase(), color = TextSecondary, fontSize = 14.sp)
                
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
                    BusinessType.GENERAL -> "Client ID / Account No"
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
                    BusinessType.SCHOOL -> "Course/Class"
                    BusinessType.HOSPITAL -> "Ward/Department"
                    BusinessType.GENERAL -> "Service Category"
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
                    label = { Text("Initial ${businessType.paymentLabel} Amount") }, 
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen),
                    leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null, tint = EmeraldGreen) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        PrimaryButton(
            text = "Register ${businessType.clientLabel}",
            onClick = {
                val fees = totalFees.toDoubleOrNull() ?: 0.0
                if (name.isNotBlank() && admissionNumber.isNotBlank()) {
                    onAddStudent(name, admissionNumber, course, phone, fees)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = name.isNotBlank() && admissionNumber.isNotBlank()
        )
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun AddStudentPreview() {
    FeeTrackerTheme {
        Surface {
            AddStudentContent(
                businessType = BusinessType.SCHOOL,
                onAddStudent = { _, _, _, _, _ -> }
            )
        }
    }
}
