package com.example.finly.data

import com.google.gson.annotations.SerializedName

data class Suscripcion(
    val id: String? = null,
    val nombre: String,
    val monto: Double,
    val frecuencia: String, // backend: monthly, yearly, weekly, quarterly
    @SerializedName("fecha_cobro") val fechaCobro: String,
    val descripcion: String? = null,
    val categoria: String,
    @SerializedName("payment_method_type") val paymentMethodType: String, // 'credit', 'debit', 'cash'
    @SerializedName("card_id") val cardId: String? = null,
    @SerializedName("account_id") val accountId: String? = null,
    @SerializedName("is_active") val isActive: Boolean = true
)

data class Recordatorio(
    val id: String? = null,
    val titulo: String,
    val descripcion: String? = null,
    val monto: Double? = null,
    val categoria: String? = null,
    val frecuencia: String? = null,
    val fecha: String,
    val tipo: String,
    val completado: Boolean = false
)

data class SaveResponse(
    val status: String,
    val message: String? = null
)
