package com.example.finly.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finly.data.ChatRequest
import com.example.finly.network.N8nApiService
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ChatViewModel : ViewModel() {

    // 1. Estado de la UI (Lista de mensajes)
    val mensajes = mutableStateListOf<Pair<String, Boolean>>()
    
    // 2. Estado de carga
    var isSending by mutableStateOf(false)
        private set

    // 3. Configuración de Retrofit con Timeouts para IA Local
    private val apiService: N8nApiService by lazy {
        val okHttpClient = OkHttpClient.Builder()
            // Ajustamos para esperar a la laptop (IA lenta)
            .connectTimeout(300, TimeUnit.SECONDS) // 5 min para conectar
            .readTimeout(6000, TimeUnit.SECONDS)  // 100 min para leer respuesta
            .writeTimeout(300, TimeUnit.SECONDS) 
            .build()

        Retrofit.Builder()
            .baseUrl("https://proyecto-financiero-n8n.lol/")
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
                val response = apiService.sendMessage(
                    ChatRequest(texto, sessionId)
                )
                
                val botResponse = response.message ?: "La IA no devolvió texto."
                mensajes.add(botResponse to false)
                
            } catch (e: retrofit2.HttpException) {
                if (e.code() == 502) {
                    mensajes.add("Error 502: La IA en tu laptop está tardando demasiado en responder a n8n. ¡Asegúrate de que Ollama/LocalAI esté activa!" to false)
                } else {
                    mensajes.add("Error del servidor (${e.code()}): Intenta de nuevo." to false)
                }
            } catch (e: Exception) {
                mensajes.add("Error de conexión: ${e.localizedMessage}" to false)
            } finally {
                isSending = false
            }
        }
    }
}
