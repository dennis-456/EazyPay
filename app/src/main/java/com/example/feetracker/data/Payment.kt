package com.example.feetracker.data

data class Payment(
    val id: String = "",
    val schoolId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val paymentType: String = "Fee Payment",
    val amountPaid: Double = 0.0,
    val paymentDate: String = "",
    val receiptNumber: String = "",
    val status: String = "COMPLETED", // PENDING, COMPLETED, FAILED, REFUNDED
    val method: String = "M-Pesa", // M-Pesa, Manual, Cash, Bank
    val transactionCode: String = "",
    val receiptUrl: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
