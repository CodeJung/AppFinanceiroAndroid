package com.example.appfinanceiroaula

import android.content.Context
import android.content.SharedPreferences

object BankRepository {

    private const val PREFS_NAME = "bank_prefs"
    private const val KEY_BALANCE = "balance"
    private const val DEFAULT_BALANCE = 15000.0

    private val _transactions = mutableListOf<Transaction>()
    val transactions: List<Transaction> get() = _transactions.toList()

    private lateinit var prefs: SharedPreferences
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_BALANCE)) {
            prefs.edit().putFloat(KEY_BALANCE, DEFAULT_BALANCE.toFloat()).apply()
        }
        loadSampleTransactions()
        initialized = true
    }

    var balance: Double
        get() = prefs.getFloat(KEY_BALANCE, DEFAULT_BALANCE.toFloat()).toDouble()
        private set(value) = prefs.edit().putFloat(KEY_BALANCE, value.toFloat()).apply()

    fun deposit(amount: Double, description: String = "Depósito") {
        balance += amount
        _transactions.add(0, Transaction(
            title = description,
            amount = amount,
            date = getCurrentDate(),
            type = TransactionType.INCOME,
            category = TransactionCategory.TRANSFER
        ))
    }

    fun withdraw(amount: Double, description: String = "Retirada"): Boolean {
        if (amount > balance) return false
        balance -= amount
        _transactions.add(0, Transaction(
            title = description,
            amount = amount,
            date = getCurrentDate(),
            type = TransactionType.EXPENSE,
            category = TransactionCategory.TRANSFER
        ))
        return true
    }

    fun transfer(to: String, amount: Double): Boolean {
        if (amount > balance) return false
        balance -= amount
        _transactions.add(0, Transaction(
            title = "Pix para $to",
            amount = amount,
            date = getCurrentDate(),
            type = TransactionType.EXPENSE,
            category = TransactionCategory.TRANSFER
        ))
        return true
    }

    fun getTotalIncome(): Double =
        _transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }

    fun getTotalExpense(): Double =
        _transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

    fun getSpendingPercent(): Float {
        val total = getTotalIncome()
        val spent = getTotalExpense()
        return if (total == 0.0) 0f else ((spent / total) * 100).toFloat().coerceIn(0f, 100f)
    }

    private fun loadSampleTransactions() {
        if (_transactions.isNotEmpty()) return
        _transactions.addAll(listOf(
            Transaction(title = "Salário", amount = 8500.0, date = "01 Mai 2026", type = TransactionType.INCOME, category = TransactionCategory.SALARY),
            Transaction(title = "Freelance App", amount = 2400.0, date = "05 Mai 2026", type = TransactionType.INCOME, category = TransactionCategory.SALARY),
            Transaction(title = "Aluguel", amount = 1800.0, date = "05 Mai 2026", type = TransactionType.EXPENSE, category = TransactionCategory.BILL),
            Transaction(title = "Supermercado", amount = 450.0, date = "08 Mai 2026", type = TransactionType.EXPENSE, category = TransactionCategory.SHOPPING),
            Transaction(title = "Restaurante", amount = 89.90, date = "10 Mai 2026", type = TransactionType.EXPENSE, category = TransactionCategory.FOOD),
            Transaction(title = "Netflix", amount = 44.90, date = "12 Mai 2026", type = TransactionType.EXPENSE, category = TransactionCategory.BILL),
            Transaction(title = "Investimento CDB", amount = 1000.0, date = "15 Mai 2026", type = TransactionType.EXPENSE, category = TransactionCategory.INVESTMENT),
            Transaction(title = "Rendimento CDB", amount = 120.50, date = "20 Mai 2026", type = TransactionType.INCOME, category = TransactionCategory.INVESTMENT),
            Transaction(title = "Farmácia", amount = 67.30, date = "22 Mai 2026", type = TransactionType.EXPENSE, category = TransactionCategory.SHOPPING),
            Transaction(title = "Pix recebido", amount = 350.0, date = "25 Mai 2026", type = TransactionType.INCOME, category = TransactionCategory.TRANSFER),
        ))
    }

    fun getCurrentDate(): String {
        val cal = java.util.Calendar.getInstance()
        val months = arrayOf("Jan","Fev","Mar","Abr","Mai","Jun","Jul","Ago","Set","Out","Nov","Dez")
        return "${cal.get(java.util.Calendar.DAY_OF_MONTH)} ${months[cal.get(java.util.Calendar.MONTH)]} ${cal.get(java.util.Calendar.YEAR)}"
    }

    fun formatCurrency(value: Double): String {
        return "R$ %,.2f".format(value)
            .replace(",", "X").replace(".", ",").replace("X", ".")
    }
}
