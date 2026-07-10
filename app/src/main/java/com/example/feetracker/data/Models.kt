package com.example.feetracker.data

enum class SubscriptionPlan(val price: Double, val maxStudents: Int) {
    STARTER(2500.0, 300),
    GROWTH(5000.0, 1000),
    ENTERPRISE(0.0, Int.MAX_VALUE)
}

enum class BusinessType(val label: String, val clientLabel: String, val paymentLabel: String) {
    SCHOOL("School", "Student", "Fees"),
    HOSPITAL("Hospital", "Patient", "Medical Bill"),
    GENERAL("Business", "Client", "Service Fee")
}

enum class UserRole {
    SUPER_ADMIN,
    SCHOOL_ADMIN,
    FINANCE_OFFICER,
    TEACHER,
    PARENT,
    STUDENT
}

data class AppUser(
    val id: String = "",
    val schoolId: String = "",
    val email: String = "",
    val name: String = "",
    val role: UserRole = UserRole.SCHOOL_ADMIN,
    val phone: String = ""
)

data class Invoice(
    val id: String = "",
    val schoolId: String = "",
    val amount: Double = 0.0,
    val date: Long = System.currentTimeMillis(),
    val dueDate: Long = 0,
    val status: String = "PENDING", // PENDING, PAID, OVERDUE
    val plan: SubscriptionPlan = SubscriptionPlan.STARTER
)
