package com.example.smartaccountmanager.data.model

data class CreditCard(
    val id: String = "",
    val userId: String = "",
    val cardHolderName: String = "",
    val cardNumber: String = "",
    val expiryDate: String = "",
    val cardType: String = "",
    val limit: Double = 0.0,
    val spent: Double = 0.0
)
