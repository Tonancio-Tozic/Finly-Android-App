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
    val titulo: String,
    val fecha: String,
    val tipo: String,
    val completado: Boolean = false
)

data class SaveResponse(
    val status: String,
    val message: String? = null,
    val description: String? = null
)
