package com.example.finly.data

import com.google.gson.annotations.SerializedName

data class TransactionsResponse(
    val user: UserSummary? = null,
    val transactions: List<DetailedTransaction>? = emptyList(),
    @SerializedName("manual_transactions") val manualTransactions: List<DetailedTransaction>? = emptyList(),
    val summary: TransactionsSummary? = null,
    val hormigaSummary: HormigaSummary? = null,
    val hormigas: List<DetailedTransaction>? = emptyList(),
    @SerializedName("topCategories") val topCategories: List<TopCategory>? = emptyList()
)

data class DetailedTransaction(
    val id: String? = null,
    @SerializedName("period_id") val periodId: String? = null,
    @SerializedName("transaction_uuid") val transactionUuid: String? = null,
    val merchant: String? = null,
    val description: String? = null,
    val category: String? = null,
    val categoryLabel: String? = null,
    val categoryIcon: String? = null,
    val type: String? = null,
    val direction: String? = null,
    val amount: Double? = 0.0,
    val amountFormatted: String? = null,
    val amountDisplay: String? = null,
    val date: String? = null,
    val dateRaw: String? = null,
    val status: String? = null,
    @SerializedName("tipo_movimiento") val tipoMovimiento: String? = null,
    val referencia: String? = null,
    val notas: String? = null
)

data class TransactionsSummary(
    val totalTransactions: Int? = 0,
    val totalExpenses: Double? = 0.0,
    val totalIncome: Double? = 0.0,
    val totalPayments: Double? = 0.0,
    val netBalance: Double? = 0.0,
    val totalExpensesFormatted: String? = null,
    val totalIncomeFormatted: String? = null,
    val netBalanceFormatted: String? = null
)

data class TopCategory(
    val category: String? = null,
    val total: Double? = 0.0,
    val totalFormatted: String? = null
)

data class HormigaSummary(
    val totalHormiga: Double? = 0.0,
    val totalHormigaFormatted: String? = "$0.00",
    val count: Int? = 0,
    val byMerchant: List<MerchantSummary>? = emptyList(),
    val projectionMonthly: Double? = 0.0,
    val projectionYearly: Double? = 0.0
)

data class MerchantSummary(
    val merchant: String? = null,
    val icon: String? = null,
    val count: Int? = 0,
    val total: Double? = 0.0
)
