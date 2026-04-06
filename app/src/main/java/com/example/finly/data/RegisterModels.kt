package com.example.finly.data

data class RegisterRequest (
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val fecha_nacimiento: String,
    val password: String,
    val agent_id: String,
)

data class RegisterResponse(
    val status: String,
    val description: String
)

