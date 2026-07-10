package com.example.feetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.feetracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentListScreen(
    viewModel: SchoolViewModel,
    onAddStudent: () -> Unit,
    onEditStudent: (String) -> Unit,
    onStudentClick: (String) -> Unit
) {
    val students by viewModel.students.collectAsState()
    val school by viewModel.currentSchool.collectAsState()
    val businessType = school?.businessType ?: BusinessType.SCHOOL
    
    StudentListContent(
        students = students,
        businessType = businessType,
        onAddStudent = onAddStudent,
        onEditStudent = onEditStudent,
        onDeleteStudent = { viewModel.deleteStudent(it) },
        onStudentClick = onStudentClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentListContent(
    students: List<Student>,
    businessType: BusinessType,
    onAddStudent: () -> Unit,
    onEditStudent: (String) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onStudentClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    
    val filteredStudents = students.filter { 
        it.name.contains(searchQuery, ignoreCase = true) || 
        it.admissionNumber.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(businessType.clientLabel + " Directory", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { /* Back handled by NavHost */ }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundWhite)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddStudent,
                containerColor = EmeraldGreen,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(BackgroundWhite)
        ) {
            // Search Bar
            Box(modifier = Modifier.padding(24.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name or ID...", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldGreen,
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = EmeraldGreen) }
                )
            }
            
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredStudents) { student ->
                    StudentItem(
                        student = student, 
                        businessType = businessType,
                        onClick = { onStudentClick(student.id) },
                        onEdit = { onEditStudent(student.id) },
                        onDelete = { onDeleteStudent(student.id) }
                    )
                }
                
                if (filteredStudents.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No " + businessType.clientLabel.lowercase() + "s found", color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentItem(
    student: Student, 
    businessType: BusinessType, 
    onClick: () -> Unit, 
    onEdit: () -> Unit, 
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                    Text(student.name.take(1).uppercase(), color = EmeraldGreen, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(student.name, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 16.sp)
                Text(student.admissionNumber, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(
                    "Balance: KES ${String.format("%.0f", student.balance)}",
                    color = if (student.balance > 0) ErrorRed else SuccessGreen,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = ErrorRed.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun StudentListPreview() {
    val sampleStudents = listOf(
        Student(id = "1", name = "John Doe", admissionNumber = "ADM001", course = "Computer Science", balance = 500.0),
        Student(id = "2", name = "Jane Smith", admissionNumber = "ADM002", course = "Business Admin", balance = 0.0),
        Student(id = "3", name = "Robert Johnson", admissionNumber = "ADM003", course = "Engineering", balance = 1200.0)
    )
    FeeTrackerTheme {
        Surface {
            StudentListContent(
                students = sampleStudents,
                businessType = BusinessType.SCHOOL,
                onAddStudent = {},
                onEditStudent = {},
                onDeleteStudent = {},
                onStudentClick = {}
            )
        }
    }
}
