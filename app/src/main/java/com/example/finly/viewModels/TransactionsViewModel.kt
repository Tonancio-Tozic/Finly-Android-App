package com.example.finly.viewModels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finly.data.TransactionsResponse
import com.example.finly.network.N8nApiService
import com.example.finly.network.RetrofitClient
import com.example.finly.utils.SessionManager
import kotlinx.coroutines.launch

class TransactionsViewModel(application: Application) : AndroidViewModel(application) {

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var transactionsData by mutableStateOf<TransactionsResponse?>(null)

    private val sessionManager = SessionManager(application)

    private val apiService: N8nApiService = RetrofitClient.apiService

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
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = "Error API: ${e.localizedMessage}"
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
}