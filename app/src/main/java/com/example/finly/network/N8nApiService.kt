package com.example.finly.network

import com.example.finly.data.*
import retrofit2.http.Body
import retrofit2.http.POST

interface N8nApiService {
    @POST("/webhook/chatAI")
    suspend fun sendMessage(@Body request: ChatRequest): List<ChatResponse>
}