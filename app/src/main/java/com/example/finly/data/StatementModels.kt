package com.example.finly.data

import com.google.gson.annotations.SerializedName

// ── Transacciones en Efectivo (Manuales) ──────────
data class CashTransaction(
    val id: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("transaction_uuid") val transactionUuid: String,
    @SerializedName("transaction_date") val transactionDate: String, // YYYY-MM-DD
    val amount: Double,
    val description: String,
    val categoria: String,
    @SerializedName("tipo_movimiento") val tipoMovimiento: String, // 'gasto' o 'ingreso'
    val notas: String?,
    @SerializedName("created_at") val createdAt: String
)

// ── Cuentas Bancarias (Débito/Ahorro) ─────────────
data class StmtBankAccount(
    val id: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("account_uuid") val accountUuid: String,
    val banco: String,
    val titular: String?,
    @SerializedName("account_number") val accountNumber: String?,
    val clabe: String?,
    val currency: String,
    @SerializedName("created_at") val createdAt: String,
    val periods: List<StmtBankPeriod>? = emptyList()
)

data class StmtBankPeriod(
    val id: Long,
    @SerializedName("account_id") val accountId: Long,
    @SerializedName("period_uuid") val periodUuid: String,
    val periodo: String?,
    @SerializedName("fecha_corte") val fechaCorte: String?,
    @SerializedName("saldo_inicial") val saldoInicial: Double?,
    @SerializedName("saldo_final") val saldoFinal: Double?,
    @SerializedName("total_cargos") val totalCargos: Double?,
    @SerializedName("total_abonos") val totalAbonos: Double?,
    @SerializedName("created_at") val createdAt: String? = null
)

data class StmtBankTransaction(
    val id: Long,
    @SerializedName("period_id") val periodId: Long,
    @SerializedName("transaction_uuid") val transactionUuid: String,
    @SerializedName("transaction_date") val transactionDate: String,
    val amount: Double,
    val direction: String, // 'credit' o 'debit'
    val description: String,
    val referencia: String?,
    @SerializedName("created_at") val createdAt: String? = null
)

// ── Tarjetas de Crédito ────────────────────────────
data class StmtCreditCard(
    val id: Long,
    @SerializedName("user_id") val userId: Long,
    @SerializedName("card_uuid") val cardUuid: String,
    val banco: String,
    val titular: String?,
    @SerializedName("card_number_last4") val cardNumberLast4: String?,
    val currency: String,
    @SerializedName("created_at") val createdAt: String,
    val periods: List<StmtCreditPeriod>? = emptyList()
)

data class StmtCreditPeriod(
    val id: Long,
    @SerializedName("card_id") val cardId: Long,
    @SerializedName("period_uuid") val periodUuid: String,
    val periodo: String?,
    @SerializedName("fecha_corte") val fechaCorte: String?,
    @SerializedName("credit_limit") val creditLimit: Double?,
    @SerializedName("available_credit") val availableCredit: Double?,
    @SerializedName("minimum_payment") val minimumPayment: Double?,
    @SerializedName("payment_no_interest") val paymentNoInterest: Double?,
    @SerializedName("total_cargos") val totalCargos: Double?,
    @SerializedName("total_abonos") val totalAbonos: Double?,
    @SerializedName("created_at") val createdAt: String? = null
)

data class StmtCreditTransaction(
    val id: Long,
    @SerializedName("period_id") val periodId: Long,
    @SerializedName("transaction_uuid") val transactionUuid: String,
    @SerializedName("transaction_date") val transactionDate: String,
    val amount: Double,
    val direction: String, // 'charge', 'payment', 'refund'
    val description: String,
    val referencia: String?,
    @SerializedName("created_at") val createdAt: String? = null
)
