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
import com.example.feetracker.data.Student
import com.example.feetracker.data.BusinessType
import com.example.feetracker.ui.components.DonutChart
import com.example.feetracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: SchoolViewModel,
    onNavigateBack: () -> Unit
) {
    val students by viewModel.students.collectAsState()
    val school by viewModel.currentSchool.collectAsState()
    val businessType = school?.businessType ?: BusinessType.SCHOOL

    StatsContent(
        students = students,
        businessType = businessType,
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsContent(
    students: List<Student>,
    businessType: BusinessType,
    onNavigateBack: () -> Unit
) {
    val studentsPerCourse = students.groupBy { it.course }
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(businessType.clientLabel + " Statistics", fontWeight = FontWeight.Bold) },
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
            val breakdownLabel = when(businessType) {
                BusinessType.SCHOOL -> "Enrollment by Course"
                BusinessType.HOSPITAL -> "Patients by Department"
                BusinessType.GENERAL -> "Clients by Category"
            }
            Text(breakdownLabel, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(24.dp))

            if (studentsPerCourse.isNotEmpty()) {
                // Enrollment Donut Chart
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
                        val chartColors = listOf(EmeraldGreen, RoyalBlue, SuccessGreen, WarningAmber, Color(0xFF8B5CF6))
                        DonutChart(
                            values = studentsPerCourse.values.map { it.size.toFloat() },
                            colors = chartColors,
                            modifier = Modifier.size(160.dp),
                            thickness = 35f
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            studentsPerCourse.keys.toList().take(5).forEachIndexed { index, course ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(modifier = Modifier.size(10.dp), shape = CircleShape, color = chartColors[index % chartColors.size]) {}
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (course.isEmpty()) "Uncategorized" else course, color = TextSecondary, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text("${studentsPerCourse[course]?.size} students", fontWeight = FontWeight.Bold, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text("No data available", color = TextSecondary)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Text("Detailed Breakdown", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(16.dp))

            studentsPerCourse.forEach { (course, studentList) ->
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = EmeraldGreen.copy(alpha = 0.1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(if (course.isEmpty()) "Uncategorized" else course, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text("${studentList.size} " + businessType.clientLabel.lowercase() + "s", fontSize = 12.sp, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        val percentage = (studentList.size.toFloat() / students.size * 100).toInt()
                        Text("$percentage%", color = EmeraldGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatsScreenPreview() {
    val sampleStudents = listOf(
        Student(id = "1", name = "John Doe", admissionNumber = "ADM001", course = "Computer Science", balance = 500.0),
        Student(id = "2", name = "Jane Smith", admissionNumber = "ADM002", course = "Business Admin", balance = 0.0),
        Student(id = "3", name = "Robert Johnson", admissionNumber = "ADM003", course = "Engineering", balance = 1200.0),
        Student(id = "4", name = "Alice Brown", admissionNumber = "ADM004", course = "Computer Science", balance = 0.0)
    )
    FeeTrackerTheme {
        Surface {
            StatsContent(
                students = sampleStudents,
                businessType = BusinessType.SCHOOL,
                onNavigateBack = {}
            )
        }
    }
}
