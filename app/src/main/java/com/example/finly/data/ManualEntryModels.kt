package com.example.finly.data

import com.google.gson.annotations.SerializedName

data class Suscripcion(
    val id: String? = null,
    val nombre: String,
    val monto: Double,
    val frecuencia: String,
    @SerializedName("fecha_cobro") val fechaCobro: String,
    val descripcion: String? = null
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
