package com.example.feetracker.data

import java.util.UUID

data class Fee(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val amount: Double,
    val date: String,
    val isPaid: Boolean = false
)
