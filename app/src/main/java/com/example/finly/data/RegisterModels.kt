package com.example.finly.data

/**
 * Modelo para los datos de texto del usuario.
 */
data class RegisterRequest (
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val password: String,
    val agent_id: String
)

data class RegisterResponse(
    val status: String,
    val description: String
)
