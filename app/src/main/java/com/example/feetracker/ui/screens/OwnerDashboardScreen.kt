package com.example.feetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.feetracker.data.School
import com.example.feetracker.data.SubscriptionPlan
import com.example.feetracker.data.SchoolViewModel
import com.example.feetracker.data.BusinessType
import com.example.feetracker.ui.components.DonutChart
import com.example.feetracker.ui.components.LineGraph
import com.example.feetracker.ui.components.PrimaryButton
import com.example.feetracker.ui.theme.*

@Composable
fun OwnerDashboardScreen(
    viewModel: SchoolViewModel,
    onLogout: () -> Unit
) {
    val schools by viewModel.schools.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.fetchAllSchools()
    }

    OwnerDashboardContent(
        schools = schools,
        onLogout = {
            viewModel.signOut()
            onLogout()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDashboardContent(
    schools: List<School>,
    onLogout: () -> Unit
) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "Schools", "Hospitals", "Businesses", "Withdraw")
    
    val totalRevenue = schools.sumOf { it.plan.price }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Owner Central", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Logout", tint = ErrorRed)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundWhite)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(BackgroundWhite)) {
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                edgePadding = 16.dp,
                containerColor = BackgroundWhite,
                contentColor = EmeraldGreen,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = EmeraldGreen
                    )
                },
                divider = {}
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { 
                            Text(
                                title, 
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTabIndex == index) EmeraldGreen else TextSecondary
                            ) 
                        }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTabIndex) {
                    0 -> OwnerOverview(totalRevenue, schools)
                    1 -> BusinessList(schools.filter { it.businessType == BusinessType.SCHOOL })
                    2 -> BusinessList(schools.filter { it.businessType == BusinessType.HOSPITAL })
                    3 -> BusinessList(schools.filter { it.businessType == BusinessType.GENERAL })
                    4 -> WithdrawScreen()
                }
            }
        }
    }
}

@Composable
fun OwnerOverview(totalRevenue: Double, schools: List<School>) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp)
    ) {
        // Revenue Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Total Platform Revenue", color = TextSecondary, fontSize = 14.sp)
                Text("KES ${String.format("%.0f", totalRevenue)}", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                Spacer(modifier = Modifier.height(16.dp))
                LineGraph(
                    data = listOf(40f, 55f, 45f, 70f, 60f, 90f, 85f),
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    color = EmeraldGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text("Market Distribution", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(16.dp))
        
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
                val distribution = BusinessType.entries.map { type ->
                    schools.count { it.businessType == type }.toFloat()
                }
                DonutChart(
                    values = if (distribution.all { it == 0f }) listOf(1f) else distribution,
                    colors = listOf(EmeraldGreen, RoyalBlue, SuccessGreen),
                    modifier = Modifier.size(100.dp),
                    thickness = 25f
                )
                Spacer(modifier = Modifier.width(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MarketLegendItem("Schools", schools.count { it.businessType == BusinessType.SCHOOL }, EmeraldGreen)
                    MarketLegendItem("Hospitals", schools.count { it.businessType == BusinessType.HOSPITAL }, RoyalBlue)
                    MarketLegendItem("Retail", schools.count { it.businessType == BusinessType.GENERAL }, SuccessGreen)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OwnerStatCard("Total Clients", schools.size.toString(), Icons.Rounded.BusinessCenter, Modifier.weight(1f))
            OwnerStatCard("Pending Tasks", "12", Icons.Rounded.AssignmentLate, Modifier.weight(1f))
        }
        
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun MarketLegendItem(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(modifier = Modifier.size(8.dp), shape = CircleShape, color = color) {}
        Spacer(modifier = Modifier.width(8.dp))
        Text("$label: ", color = TextSecondary, fontSize = 12.sp)
        Text("$count", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 12.sp)
    }
}

@Composable
fun OwnerStatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, color = TextSecondary, fontSize = 12.sp)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

@Composable
fun BusinessList(businesses: List<School>) {
    if (businesses.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No registered businesses yet.", color = TextSecondary)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(businesses) { business ->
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
                        Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = EmeraldGreen.copy(alpha = 0.1f)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(business.name.take(1).uppercase(), color = EmeraldGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(business.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("${business.plan.name} Plan", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("KES ${business.plan.price}", fontWeight = FontWeight.Bold, color = EmeraldGreen)
                            val status = if (business.isSubscriptionActive) "Active" else "Expired"
                            Text(status, color = if (business.isSubscriptionActive) SuccessGreen else ErrorRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WithdrawScreen() {
    var amount by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp)
    ) {
        Text("Payouts", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Text("Transfer platform earnings to your account.", color = TextSecondary)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount to Payout (KES)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreen),
                    leadingIcon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = EmeraldGreen) }
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                PrimaryButton(
                    text = "Request Transfer",
                    onClick = { /* TODO */ },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Payout Illustration Info
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = EmeraldGreen.copy(alpha = 0.05f)
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = EmeraldGreen)
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    "Payments are processed to your linked M-Pesa or Bank account within 24 hours.",
                    fontSize = 12.sp,
                    color = TextPrimary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OwnerDashboardPreview() {
    val sampleSchools = listOf(
        School(id = "1", name = "Greenwood Academy", plan = SubscriptionPlan.GROWTH, isSubscriptionActive = true, businessType = BusinessType.SCHOOL),
        School(id = "2", name = "St. Mary's Hospital", plan = SubscriptionPlan.ENTERPRISE, isSubscriptionActive = true, businessType = BusinessType.HOSPITAL),
        School(id = "3", name = "Quick Mart Ltd", plan = SubscriptionPlan.STARTER, isSubscriptionActive = false, businessType = BusinessType.GENERAL)
    )
    FeeTrackerTheme {
        OwnerDashboardContent(
            schools = sampleSchools,
            onLogout = {}
        )
    }
}
