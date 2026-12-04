package com.example.finly.viewModels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finly.data.LoginRequest
import com.example.finly.network.N8nApiService
import com.example.finly.network.RetrofitClient
import com.example.finly.utils.SessionManager
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var loginSuccess by mutableStateOf(false)
    
    private val sessionManager = SessionManager(application)

    private val apiService: N8nApiService = RetrofitClient.apiService

    fun iniciarSesion(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Por favor, llena todos los campos."
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = apiService.login(LoginRequest(email, password))
                
                val status = response.status.lowercase()
                if (status == "success" || status == "ok") {
                    // GUARDAMOS EL UUID (el valor largo) en lugar del ID numérico
                    sessionManager.saveUserId(response.uid) 
                    loginSuccess = true
                } else {
                    errorMessage = "Credenciales incorrectas."
                }
            } catch (e: Exception) {
                errorMessage = "Error de conexión: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}
