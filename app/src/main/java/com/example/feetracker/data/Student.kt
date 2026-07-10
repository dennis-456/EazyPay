package com.example.feetracker.data

data class Student(
    val id: String = "",
    val schoolId: String = "",
    val admissionNumber: String = "", // Used as Unique ID (Adm No, Patient ID, etc.)
    val name: String = "",
    val course: String = "", // Used as Department, Category, etc.
    val phone: String = "",
    val email: String = "",
    val profileImageUrl: String = "",
    val totalFees: Double = 0.0,
    val balance: Double = 0.0,
    val walletBalance: Double = 0.0,
    val guardianName: String = "",
    val department: String = "",
    val year: String = ""
)
