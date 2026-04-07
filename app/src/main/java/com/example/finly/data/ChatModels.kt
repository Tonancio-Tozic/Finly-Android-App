package com.example.finly.data

data class ChatRequest(
    val message: String,
    val sessionId: String,
)
data class ChatResponse(
    val action: String,
    val message: String,
)





