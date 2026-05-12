package com.example.finly.viewModels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finly.data.*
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
    
    // Listas específicas para la pantalla de tarjetas
    var tarjetasRaw by mutableStateOf<List<StmtBankFlatItem>>(emptyList())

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
                val response = apiService.getDashboardData(uid)
                dashboardData = response
                
                response.user.name?.let {
                    sessionManager.saveUserName(it)
                }
                
                // Aprovechamos para cargar la lista de tarjetas/bancos unificada si estamos en esa vista
                try {
                    tarjetasRaw = apiService.getTarjetas(uid)
                } catch (e: Exception) {
                    // Si el servidor devuelve vacío (End of input), simplemente dejamos la lista vacía
                    if (e.message?.contains("End of input") == true) {
                        tarjetasRaw = emptyList()
                    } else {
                        throw e
                    }
                }
                
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                
                // Error crítico: El servidor devolvió vacío para el objeto DashboardData
                if (e.message?.contains("End of input") == true) {
                    errorMessage = "No hay datos registrados. Comienza subiendo un estado de cuenta."
                } else {
                    errorMessage = "Error al sincronizar datos: ${e.message}"
                }
            } finally {
                isLoading = false
            }
        }
    }
}
