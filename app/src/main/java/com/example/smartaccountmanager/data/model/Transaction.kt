package com.example.smartaccountmanager.data.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Transaction(
    val id: String = "",
    val userId: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val category: String = "",
    val amount: Double = 0.0,
    val date: Date = Date(),
    val note: String = "",
    @ServerTimestamp val timestamp: Date? = null
)

enum class TransactionType {
    INCOME, EXPENSE
}

data class Category(
    val id: String = "",
    val name: String = "",
    val icon: Int = 0, // Placeholder for icon resource
    val type: TransactionType = TransactionType.EXPENSE
)

object Categories {
    val incomeCategories = listOf("Salary", "Investment", "Gift", "Other")
    val expenseCategories = listOf("Food", "Travel", "Bills", "Shopping", "Entertainment", "Health", "Other")
}
