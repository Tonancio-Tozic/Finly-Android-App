package com.example.finly.data

import com.google.gson.annotations.SerializedName

data class Suscripcion(
    val id: String? = null,
    @SerializedName("subscription_uuid") val subscriptionUuid: String? = null,
    @SerializedName("name") val nombre: String,
    @SerializedName("amount") val monto: Double,
    @SerializedName("currency") val currency: String = "MXN",
    @SerializedName("category") val categoria: String = "suscripciones",
    @SerializedName("frequency") val frecuencia: String, // monthly | yearly | weekly | quarterly
    @SerializedName("next_billing_date") val fechaCobro: String,
    @SerializedName("description") val descripcion: String? = null,
    @SerializedName("payment_method") val metodoPago: String = "card", // card | bank | cash
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("notes") val notas: String? = null
)

data class Recordatorio(
    val id: String? = null,
    @SerializedName("reminder_uuid") val reminderUuid: String? = null,
    @SerializedName("title") val titulo: String,
    @SerializedName("description") val descripcion: String? = null,
    @SerializedName("amount") val monto: String? = null, // String para evitar crash con n8n
    @SerializedName("category") val categoria: String? = null,
    @SerializedName("frequency") val frecuencia: String? = null,
    @SerializedName("reminder_date") val reminderDate: String? = null,
    @SerializedName("next_reminder_date") val nextReminderDate: String? = null,
    @SerializedName("is_paid") val completado: Boolean = false,
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("currency") val currency: String? = "MXN",
    @SerializedName("type") val tipo: String? = "recordatorio",
    @SerializedName("reminder_date_old") val fecha: String? = null // Para compatibilidad
)

data class SaveResponse(
    val status: String,
    val message: String? = null,
    val description: String? = null
)
