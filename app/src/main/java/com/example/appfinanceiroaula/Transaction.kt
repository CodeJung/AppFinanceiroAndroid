package com.example.appfinanceiroaula

data class Transaction(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val amount: Double,
    val date: String,
    val type: TransactionType,
    val category: TransactionCategory = TransactionCategory.OTHER
)

enum class TransactionType { INCOME, EXPENSE }

enum class TransactionCategory {
    SHOPPING, FOOD, TRANSFER, SALARY, INVESTMENT, BILL, OTHER
}
