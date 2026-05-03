package com.example.finly.data

import com.google.gson.annotations.SerializedName

data class TransactionsResponse(
    val transactions: List<DetailedTransaction>,
    val totalTransactions: Int,
    val hormigaSummary: HormigaSummary? = null,
    val hormigas: List<DetailedTransaction> = emptyList()
)

data class DetailedTransaction(
    val id: String,
    val merchant: String,
    val description: String,
    val category: String,
    val categoryLabel: String,
    val categoryIcon: String,
    val type: String, // expense, income, payment
    val direction: String,
    val source: String,
    val isHormiga: Boolean,
    val amount: Double,
    val amountFormatted: String,
    val amountDisplay: String,
    val isNegative: Boolean,
    val date: String,
    val dateRaw: String,
    val status: String
)

data class HormigaSummary(
    val totalHormiga: Double,
    val totalHormigaFormatted: String,
    val count: Int,
    val byMerchant: List<MerchantSummary>,
    val projectionMonthly: Double,
    val projectionYearly: Double
)

data class MerchantSummary(
    val merchant: String,
    val icon: String,
    val count: Int,
    val total: Double
)
