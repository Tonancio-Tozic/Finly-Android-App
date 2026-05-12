package com.example.finly.data

import com.google.gson.annotations.SerializedName

// Modelo para procesar la respuesta plana de n8n
data class StmtBankFlatItem(
    val id: String,
    // Campos de Cuenta / Tarjeta
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("account_uuid") val accountUuid: String? = null,
    @SerializedName("card_uuid") val cardUuid: String? = null,
    val banco: String? = null,
    val titular: String? = null,
    @SerializedName("account_number") val accountNumber: String? = null,
    @SerializedName("card_number_last4") val cardNumberLast4: String? = null,
    val clabe: String? = null,
    val currency: String? = null,
    // Campos de Periodo
    @SerializedName("account_id") val accountId: String? = null,
    @SerializedName("card_id") val cardId: String? = null,
    @SerializedName("period_uuid") val periodUuid: String? = null,
    val periodo: String? = null,
    @SerializedName("fecha_corte") val fechaCorte: String? = null,
    @SerializedName("saldo_inicial") val saldoInicial: String? = null,
    @SerializedName("saldo_final") val saldoFinal: String? = null,
    @SerializedName("total_cargos") val totalCargos: String? = null,
    @SerializedName("total_abonos") val totalAbonos: String? = null,
    @SerializedName("credit_limit") val creditLimit: Any? = null,
    @SerializedName("available_credit") val availableCredit: Any? = null,
    val limit: Any? = null,
    val available: Any? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

// Modelos estructurados que usa la UI
data class StmtBankAccount(
    val id: String,
    val banco: String,
    val titular: String?,
    val accountNumber: String?,
    val clabe: String?,
    val currency: String,
    val periods: List<StmtBankPeriod> = emptyList()
)

data class StmtBankPeriod(
    val id: String,
    val periodo: String?,
    val fechaCorte: String?,
    val saldoFinal: String?
)

// ── Tarjetas de Crédito ────────────────────────────────────────────
data class StmtCreditCard(
    val id: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("card_uuid") val cardUuid: String,
    val banco: String,
    val titular: String?,
    @SerializedName("card_number_last4") val cardNumberLast4: String?,
    val currency: String,
    val limit: Double = 0.0,
    val available: Double = 0.0,
    val periods: List<StmtCreditPeriod>? = emptyList()
)

data class StmtCreditPeriod(
    val id: String,
    val periodo: String?,
    @SerializedName("fecha_corte") val fechaCorte: String?,
    @SerializedName("saldo_final") val saldoFinal: Double? = 0.0
)

// ── Transacciones en Efectivo (Manuales) ──────────
data class CashTransaction(
    val id: String? = null,
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("transaction_uuid") val transactionUuid: String? = null,
    @SerializedName("transaction_date") val transactionDate: String,
    val amount: Double,
    val description: String,
    val categoria: String,
    @SerializedName("tipo_movimiento") val tipoMovimiento: String,
    val notas: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)
