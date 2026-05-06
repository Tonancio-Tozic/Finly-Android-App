package com.example.finly.viewModels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finly.data.TransactionsResponse
import com.example.finly.network.N8nApiService
import com.example.finly.utils.SessionManager
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class TransactionsViewModel(application: Application) : AndroidViewModel(application) {

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var transactionsData by mutableStateOf<TransactionsResponse?>(null)

    private val sessionManager = SessionManager(application)

    private val apiService: N8nApiService by lazy {
        val okHttpClient = okhttp3.OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()

        Retrofit.Builder()
            .baseUrl("https://proyecto-financiero-n8n.lol/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(N8nApiService::class.java)
    }

    fun loadTransactions() {
        val rawUuid = sessionManager.getUserId()
        if (rawUuid.isNullOrBlank()) {
            errorMessage = "No hay sesión activa o UUID vacío."
            return
        }
        val uuid = rawUuid.trim()

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = apiService.getTransactions(uuid)
                transactionsData = response
            } catch (e: Exception) {
                // Incluimos el UUID en el error para que puedas compararlo con Postman
                errorMessage = "Error API (UUID: ${uuid.take(5)}...): ${e.localizedMessage}"
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
}