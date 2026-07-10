package com.example.feetracker.data

data class School(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val logoUrl: String = "",
    val subscriptionEndDate: Long = 0,
    val gracePeriodEndDate: Long = 0,
    val isSubscriptionActive: Boolean = false,
    val isReadOnly: Boolean = false,
    val plan: SubscriptionPlan = SubscriptionPlan.STARTER,
    val autoRenew: Boolean = true,
    val mpesaShortCode: String = "",
    val mpesaConsumerKey: String = "",
    val mpesaConsumerSecret: String = "",
    val walletBalance: Double = 0.0,
    val businessType: BusinessType = BusinessType.SCHOOL
)
