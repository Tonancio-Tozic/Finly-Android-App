package com.example.finly.data

import com.google.gson.annotations.SerializedName

data class DashboardData(
    @SerializedName("user") val user: UserSummary,
    @SerializedName("financial_profile") val financialProfile: FinancialProfile,
    @SerializedName("bank_accounts") val bankAccounts: List<BankAccount>,
    @SerializedName("credit_cards") val creditCards: List<CreditCard>,
    @SerializedName("summary") val summary: FinanceSummary? = null
)

data class UserSummary(
    val id: String,
    val name: String? = null,
    val email: String? = null
)

data class FinancialProfile(
    @SerializedName("profile_type") val profileType: String,
    @SerializedName("monthly_income") val monthlyIncome: Double,
    @SerializedName("spending_style") val spendingStyle: String,
    @SerializedName("risk_level") val riskLevel: String
)

data class FinanceSummary(
    @SerializedName("total_income") val totalIncome: Double,
    @SerializedName("total_expenses") val totalExpenses: Double,
    val net: Double
)

data class BankAccount(
    val id: String,
    val name: String,
    val balance: Double,
    val currency: String,
    val transactions: List<Transaction>
)

data class CreditCard(
    val id: String,
    val name: String,
    val balance: Double,
    @SerializedName("credit_limit") val limit: Double,
    @SerializedName("available_credit") val available: Double,
    @SerializedName("due_date") val dueDate: String?,
    val transactions: List<Transaction>
)

data class Transaction(
    val id: String,
    val merchant: String? = null,
    val description: String,
    val category: String,
    val categoryLabel: String? = null,
    val categoryIcon: String? = null,
    val type: String,
    val direction: String,
    val amount: Double,
    val amountDisplay: String? = null,
    val date: String? = null,
    @SerializedName("transaction_date") val transactionDate: String? = null
)
