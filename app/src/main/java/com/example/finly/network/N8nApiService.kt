package com.example.finly.network

import com.example.finly.data.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface N8nApiService {
    @POST("/webhook/chatAI")
    suspend fun sendMessage(@Body request: ChatRequest): ChatResponse

    // Corregido: Ahora acepta el objeto LoginRequest directamente en el Body
    @POST("/webhook/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("/webhook/register/")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    /*@GET("/webhook/tarjetas")
    suspend fun getTarjetas(@Body request: TarjetasRequest): List<Tarjeta>*/
}
