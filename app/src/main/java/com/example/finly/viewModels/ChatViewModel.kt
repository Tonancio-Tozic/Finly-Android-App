package com.example.finly.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finly.data.ChatRequest

import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import com.example.finly.network.N8nApiService


class ChatViewModel : ViewModel() {

    // 1. Estado de la UI (Lista de mensajes)
    val mensajes = mutableStateListOf<Pair<String, Boolean>>()
    // 2. Estado de carga que solo puede modificarse internamente
    var isSending by mutableStateOf(false)
        private set


    // 3. Configuración de Retrofit (Privada para que nadie la toque desde fuera)
    private val apiService: N8nApiService by lazy {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(600, TimeUnit.SECONDS)
            .readTimeout(600, TimeUnit.SECONDS)
            .writeTimeout(600, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("http://192.168.3.168:5678/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(N8nApiService::class.java)
    }

    // 4. Función para enviar mensaje
    fun enviarMensaje(texto: String, sessionId: String) {
        if (texto.isBlank()) return

        mensajes.add(texto to true)
        isSending = true

        viewModelScope.launch {
            try {
                // Peticion a n8n
                val responseList = apiService.sendMessage(
                    ChatRequest(
                        texto,
                        sessionId
                    )
                )
                val botResponse = responseList.firstOrNull()?.output ?: "Sin respuesta de la IA"
                mensajes.add(botResponse to false)
            } catch (e: Exception) {
                mensajes.add("Error: ${e.localizedMessage}" to false)
            } finally {
                isSending = false
            }
        }
    }
}