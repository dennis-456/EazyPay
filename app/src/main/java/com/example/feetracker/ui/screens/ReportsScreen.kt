package com.example.feetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.feetracker.data.BusinessType
import com.example.feetracker.ui.components.DonutChart
import com.example.feetracker.ui.components.LineGraph
import com.example.feetracker.ui.theme.*

@Composable
fun ReportsScreen(viewModel: SchoolViewModel) {
    val students by viewModel.students.collectAsState()
    val school by viewModel.currentSchool.collectAsState()
    val businessType = school?.businessType ?: BusinessType.SCHOOL

    val totalFeesExpected = students.sumOf { it.totalFees }
    val totalFeesCollected = students.sumOf { it.totalFees - it.balance }
    val totalOutstanding = students.sumOf { it.balance }

    ReportsContent(
        businessType = businessType,
        totalFeesExpected = totalFeesExpected,
        totalFeesCollected = totalFeesCollected,
        totalOutstanding = totalOutstanding
    )
}

@Composable
fun ReportsContent(
    businessType: BusinessType,
    totalFeesExpected: Double,
    totalFeesCollected: Double,
    totalOutstanding: Double,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundWhite)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("Financial Overview", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
        Text("Real-time summary of collections", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
        
        Spacer(modifier = Modifier.height(24.dp))

        // Donut Chart Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DonutChart(
                    values = listOf(totalFeesCollected.toFloat(), totalOutstanding.toFloat()),
                    colors = listOf(EmeraldGreen, ErrorRed),
                    modifier = Modifier.size(120.dp),
                    thickness = 30f
                )
                Spacer(modifier = Modifier.width(24.dp))
                Column {
                    LegendItem(label = "Collected", value = totalFeesCollected, color = EmeraldGreen)
                    Spacer(modifier = Modifier.height(12.dp))
                    LegendItem(label = "Outstanding", value = totalOutstanding, color = ErrorRed)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Collection Trend", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                LineGraph(
                    data = listOf(10f, 25f, 18f, 40f, 35f, 50f, 45f), // Mock trend data
                    modifier = Modifier.fillMaxWidth().height(150.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Mon", color = TextSecondary, fontSize = 12.sp)
                    Text("Wed", color = TextSecondary, fontSize = 12.sp)
                    Text("Fri", color = TextSecondary, fontSize = 12.sp)
                    Text("Sun", color = TextSecondary, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SummaryStatItem("Total Expected", totalFeesExpected, EmeraldGreen)
        Spacer(modifier = Modifier.height(12.dp))
        SummaryStatItem("Total Collected", totalFeesCollected, EmeraldGreen)
        Spacer(modifier = Modifier.height(12.dp))
        SummaryStatItem("Total Outstanding", totalOutstanding, ErrorRed)
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun LegendItem(label: String, value: Double, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(modifier = Modifier.size(12.dp), shape = RoundedCornerShape(4.dp), color = color) {}
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, color = TextSecondary, fontSize = 12.sp)
            Text("KES ${String.format("%.0f", value)}", fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

@Composable
fun SummaryStatItem(label: String, value: Double, color: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = TextSecondary, fontWeight = FontWeight.Medium)
            Text("KES ${String.format("%.2f", value)}", color = color, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ReportsPreview() {
    FeeTrackerTheme {
        Surface {
            ReportsContent(
                businessType = BusinessType.SCHOOL,
                totalFeesExpected = 500000.0,
                totalFeesCollected = 350000.0,
                totalOutstanding = 150000.0
            )
        }
    }
}
