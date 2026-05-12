package com.example.finly.data

import com.google.gson.annotations.SerializedName

data class Suscripcion(
    val id: String? = null,
    @SerializedName("subscription_uuid") val subscriptionUuid: String? = null,
    @SerializedName("name") val nombre: String,
    @SerializedName("amount") val monto: Double,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("category") val categoria: String,
    @SerializedName("frequency") val frecuencia: String, // monthly, yearly, etc.
    @SerializedName("next_billing_date") val fechaCobro: String,
    @SerializedName("description") val descripcion: String? = null,
    @SerializedName("payment_method_type") val paymentMethodType: String, // 'credit', 'debit', 'cash'
    @SerializedName("card_id") val cardId: String? = null,
    @SerializedName("account_id") val accountId: String? = null,
    @SerializedName("is_active") val isActive: Boolean = true
)

data class Recordatorio(
    val id: String? = null,
    @SerializedName("reminder_uuid") val reminderUuid: String? = null,
    @SerializedName("title") val titulo: String,
    @SerializedName("description") val descripcion: String? = null,
    @SerializedName("amount") val monto: Double? = null,
    @SerializedName("category") val categoria: String? = null,
    @SerializedName("frequency") val frecuencia: String? = null,
    @SerializedName("reminder_date") val fecha: String,
    @SerializedName("type") val tipo: String = "recordatorio",
    @SerializedName("is_paid") val completado: Boolean = false,
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("currency") val currency: String? = "MXN"
)

data class SaveResponse(
    val status: String,
    val message: String? = null,
    val description: String? = null
)
