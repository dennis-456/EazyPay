package com.example.feetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.feetracker.data.AuthState
import com.example.feetracker.data.UserRole
import com.example.feetracker.data.SchoolViewModel
import com.example.feetracker.ui.screens.LoginScreen
import com.example.feetracker.ui.screens.LoginScreenContent
import com.example.feetracker.ui.screens.ParentLoginScreen
import com.example.feetracker.ui.screens.ParentPortalScreen
import com.example.feetracker.ui.screens.SubscriptionScreen
import com.example.feetracker.ui.screens.SignUpScreen
import com.example.feetracker.ui.screens.DashboardScreen
import com.example.feetracker.ui.screens.ReportsScreen
import com.example.feetracker.ui.screens.StudentListScreen
import com.example.feetracker.ui.screens.AddStudentScreen
import com.example.feetracker.ui.screens.StudentDetailsScreen
import com.example.feetracker.ui.screens.EditStudentScreen
import com.example.feetracker.ui.screens.RecordPaymentScreen
import com.example.feetracker.ui.screens.WalletScreen
import com.example.feetracker.ui.screens.TransactionsScreen
import com.example.feetracker.ui.screens.StatsScreen
import com.example.feetracker.ui.screens.SettingsScreen
import com.example.feetracker.ui.screens.OwnerDashboardScreen
import com.example.feetracker.ui.theme.FeeTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FeeTrackerTheme {
                SchoolApp()
            }
        }
    }
}

@Composable
fun SchoolApp(viewModel: SchoolViewModel = viewModel()) {
    val navController = rememberNavController()
    val authState by viewModel.authState.collectAsState()

    SchoolAppContent(
        authState = authState,
        navController = navController
    ) { modifier ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = modifier
        ) {
            composable("login") {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {
                        val state = viewModel.authState.value
                        if (state is AuthState.Authenticated && state.role == UserRole.SUPER_ADMIN) {
                            navController.navigate("owner_dashboard") {
                                popUpTo("login") { inclusive = true }
                            }
                        } else {
                            navController.navigate("dashboard") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    },
                    onNavigateToSignUp = { navController.navigate("signup") },
                    onNavigateToParentPortal = { navController.navigate("parent_login") }
                )
            }
            composable("owner_dashboard") {
                OwnerDashboardScreen(
                    viewModel = viewModel,
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    }
                )
            }
            composable("parent_login") {
                ParentLoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = { admission ->
                        navController.navigate("parent_portal/$admission")
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                "parent_portal/{admission}",
                arguments = listOf(navArgument("admission") { type = NavType.StringType })
            ) { backStackEntry ->
                val admission = backStackEntry.arguments?.getString("admission") ?: ""
                ParentPortalScreen(
                    viewModel = viewModel,
                    admissionNumber = admission,
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    }
                )
            }
            composable("subscription") {
                SubscriptionScreen(viewModel = viewModel)
            }
            composable("signup") {
                SignUpScreen(
                    viewModel = viewModel,
                    onSignUpSuccess = {
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }
            composable("dashboard") {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToStudents = { navController.navigate("student_list") },
                    onNavigateToReports = { navController.navigate("reports") },
                    onNavigateToWallet = { navController.navigate("wallet") },
                    onNavigateToTransactions = { navController.navigate("transactions") },
                    onNavigateToStats = { navController.navigate("stats") },
                    onNavigateToSettings = { navController.navigate("settings") },
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    }
                )
            }
            composable("settings") {
                SettingsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    }
                )
            }
            composable("stats") {
                StatsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("wallet") {
                WalletScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToStudents = { navController.navigate("student_list") }
                )
            }
            composable("transactions") {
                TransactionsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("reports") {
                ReportsScreen(viewModel = viewModel)
            }
            composable("student_list") {
                StudentListScreen(
                    viewModel = viewModel,
                    onAddStudent = { navController.navigate("add_student") },
                    onEditStudent = { studentId ->
                        navController.navigate("edit_student/$studentId")
                    },
                    onStudentClick = { studentId ->
                        navController.navigate("student_details/$studentId")
                    }
                )
            }
            composable(
                route = "edit_student/{studentId}",
                arguments = listOf(navArgument("studentId") { type = NavType.StringType })
            ) { backStackEntry ->
                val studentId = backStackEntry.arguments?.getString("studentId") ?: ""
                EditStudentScreen(
                    viewModel = viewModel,
                    studentId = studentId,
                    onStudentUpdated = { navController.popBackStack() },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("add_student") {
                AddStudentScreen(
                    viewModel = viewModel,
                    onStudentAdded = { navController.popBackStack() }
                )
            }
            composable(
                route = "student_details/{studentId}",
                arguments = listOf(navArgument("studentId") { type = NavType.StringType })
            ) { backStackEntry ->
                val studentId = backStackEntry.arguments?.getString("studentId") ?: ""
                StudentDetailsScreen(
                    viewModel = viewModel,
                    studentId = studentId,
                    onRecordPayment = { id -> navController.navigate("record_payment/$id") }
                )
            }
            composable(
                route = "record_payment/{studentId}",
                arguments = listOf(navArgument("studentId") { type = NavType.StringType })
            ) { backStackEntry ->
                val studentId = backStackEntry.arguments?.getString("studentId") ?: ""
                RecordPaymentScreen(
                    viewModel = viewModel,
                    studentId = studentId,
                    onPaymentRecorded = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun SchoolAppContent(
    authState: AuthState,
    navController: NavHostController,
    content: @Composable (Modifier) -> Unit
) {
    LaunchedEffect(authState) {
        if (authState is AuthState.SubscriptionExpired) {
            navController.navigate("subscription") {
                popUpTo(0)
            }
        }
    }

    Scaffold { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}

@Preview(showBackground = true)
@Composable
fun SchoolAppPreview() {
    FeeTrackerTheme {
        Surface {
            LoginScreenContent(
                authState = AuthState.Initial,
                onLogin = { _, _ -> },
                onNavigateToSignUp = {},
                onNavigateToParentPortal = {},
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
