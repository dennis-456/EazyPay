package com.example.feetracker.network

import com.google.gson.annotations.SerializedName

data class MpesaAuthResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("expires_in") val expiresIn: String
)

data class StkPushRequest(
    @SerializedName("BusinessShortCode") val businessShortCode: String,
    @SerializedName("Password") val password: String,
    @SerializedName("Timestamp") val timestamp: String,
    @SerializedName("TransactionType") val transactionType: String = "CustomerPayBillOnline",
    @SerializedName("Amount") val amount: Int,
    @SerializedName("PartyA") val partyA: String,
    @SerializedName("PartyB") val partyB: String,
    @SerializedName("PhoneNumber") val phoneNumber: String,
    @SerializedName("CallBackURL") val callBackURL: String,
    @SerializedName("AccountReference") val accountReference: String,
    @SerializedName("TransactionDesc") val transactionDesc: String
)

data class StkPushResponse(
    @SerializedName("MerchantRequestID") val merchantRequestId: String?,
    @SerializedName("CheckoutRequestID") val checkoutRequestId: String?,
    @SerializedName("ResponseCode") val responseCode: String?,
    @SerializedName("ResponseDescription") val responseDescription: String?,
    @SerializedName("CustomerMessage") val customerMessage: String?,
    @SerializedName("errorMessage") val errorMessage: String?
)
