package com.example.finly.data

import com.google.gson.annotations.SerializedName

data class Suscripcion(
    val id: String? = null,
    @SerializedName("subscription_uuid") val subscriptionUuid: String? = null,
    val name: String,
    val amount: Double,
    val currency: String = "MXN",
    val category: String = "suscripciones",
    val frequency: String, // monthly | yearly | weekly | quarterly
    @SerializedName("next_billing_date") val nextBillingDate: String,
    @SerializedName("last_billed_date") val lastBilledDate: String? = null,
    @SerializedName("payment_method") val paymentMethod: String = "card", // card | bank | cash
    @SerializedName("is_active") val isActive: Boolean = true,
    val notes: String? = null
)

data class Recordatorio(
    val id: String? = null,
    @SerializedName("reminder_uuid") val reminderUuid: String? = null,
    @SerializedName("title") val titulo: String? = null,
    @SerializedName("description") val descripcion: String? = null,
    @SerializedName("amount") val monto: String? = null,
    @SerializedName("category") val categoria: String? = null,
    @SerializedName("frequency") val frecuencia: String? = null,
    @SerializedName("reminder_date") val reminderDate: String? = null,
    @SerializedName("next_reminder_date") val nextReminderDate: String? = null,
    @SerializedName("is_paid") val completado: Boolean = false,
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("currency") val currency: String? = "MXN"
)

data class SaveResponse(
    val status: String,
    val message: String? = null,
    val description: String? = null
)
