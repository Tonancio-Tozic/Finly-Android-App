package com.example.finly.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finly.data.ChatRequest
import com.example.finly.network.N8nApiService
import com.example.finly.network.RetrofitClient
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    val mensajes = mutableStateListOf<Pair<String, Boolean>>()

    var isSending by mutableStateOf(false)
        private set

    private val apiService: N8nApiService = RetrofitClient.apiService

    fun enviarMensaje(texto: String, sessionId: String) {
        if (texto.isBlank()) return

        mensajes.add(texto to true)
        isSending = true

        viewModelScope.launch {
            try {
                val response = apiService.sendMessage(
                    ChatRequest(texto, sessionId)
                )

                val botResponse = when {
                    response.message.isNotBlank() -> response.message
                    response.action.isNotBlank()  -> response.action
                    else -> "No obtuve respuesta. Intenta de nuevo."
                }
                mensajes.add(botResponse to false)

            } catch (e: retrofit2.HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val msg = when (e.code()) {
                    502  -> "El servidor está tardando demasiado. Verifica que n8n esté activo."
                    503  -> "Servicio no disponible. Intenta más tarde."
                    404  -> "Endpoint no encontrado. Verifica la URL del webhook."
                    else -> "Error del servidor (${e.code()}): ${errorBody ?: "Sin detalle"}"
                }
                mensajes.add(msg to false)

            } catch (e: JsonSyntaxException) {
                mensajes.add(
                    "La IA devolvió una respuesta vacía o mal formada. Intenta de nuevo." to false
                )

            } catch (e: java.net.SocketTimeoutException) {
                mensajes.add(
                    "Tiempo de espera agotado. La IA tardó demasiado en responder." to false
                )

            } catch (e: java.net.UnknownHostException) {
                mensajes.add(
                    "Sin conexión a internet. Verifica tu red." to false
                )

            } catch (e: Exception) {
                mensajes.add(
                    "Error inesperado: ${e.localizedMessage}" to false
                )
            } finally {
                isSending = false
            }
        }
    }
}