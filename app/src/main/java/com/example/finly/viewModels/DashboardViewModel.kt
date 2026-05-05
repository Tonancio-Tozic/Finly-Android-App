package com.example.finly.viewModels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finly.data.DashboardData
import com.example.finly.network.N8nApiService
import com.example.finly.utils.SessionManager
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var dashboardData by mutableStateOf<DashboardData?>(null)

    private val sessionManager = SessionManager(application)

    private val apiService: N8nApiService by lazy {
        val okHttpClient = okhttp3.OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://proyecto-financiero-n8n.lol/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(N8nApiService::class.java)
    }

    fun loadDashboardData() {
        val uid = sessionManager.getUserId()

        if (uid == null) {
            errorMessage = "No se encontró una sesión activa."
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // Actualizado: Ahora recibimos el objeto directo DashboardData
                val response = apiService.getDashboardData(uid)
                dashboardData = response
                
                // Guardamos el nombre en la sesión para usarlo en otras pantallas
                response.user.name?.let {
                    sessionManager.saveUserName(it)
                }
            } catch (e: Exception) {
                errorMessage = "Error al sincronizar datos: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}