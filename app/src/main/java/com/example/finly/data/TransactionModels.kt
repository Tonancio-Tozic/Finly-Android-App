package com.example.finly.data

data class TransactionsResponse(
    val transactions: List<DetailedTransaction>? = emptyList(),
    val totalTransactions: Int? = 0,
    val hormigaSummary: HormigaSummary? = null,
    val hormigas: List<DetailedTransaction>? = emptyList()
)

data class DetailedTransaction(
    val id: String? = null,
    val merchant: String? = null,
    val description: String? = null,
    val category: String? = null,
    val categoryLabel: String? = null,
    val categoryIcon: String? = null,
    val type: String? = null,
    val direction: String? = null,
    val source: String? = null,
    val isHormiga: Boolean? = false,
    val amount: Double? = 0.0,
    val amountFormatted: String? = null,
    val amountDisplay: String? = null,
    val isNegative: Boolean? = false,
    val date: String? = null,
    val dateRaw: String? = null,
    val status: String? = null
)

data class HormigaSummary(
    val totalHormiga: Double? = 0.0,
    val totalHormigaFormatted: String? = "\$0.00",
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