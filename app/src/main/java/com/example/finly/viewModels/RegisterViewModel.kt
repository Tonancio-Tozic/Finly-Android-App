package com.example.finly.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finly.data.RegisterRequest
import com.example.finly.network.N8nApiService
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RegisterViewModel: ViewModel(){
    
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var registerSuccess by mutableStateOf(false) // Agregado para saber cuando navegar
    
    private val apiService: N8nApiService by lazy {
        val okHttpClient = OkHttpClient.Builder()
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
    
    fun registrarse(
        nombres: String,
        apellidos: String,
        correo: String,
        fecha_nacimiento: String,
        password: String,
        agent_id: String
    ){
        if (nombres.isBlank() || apellidos.isBlank() || correo.isBlank() || fecha_nacimiento.isBlank() || password.isBlank() || agent_id.isBlank()){
            errorMessage = "Por favor, llena todos los campos."
            return
        }
        
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                val response = apiService.register(
                    RegisterRequest(
                        nombres,
                        apellidos,
                        correo,
                        fecha_nacimiento,
                        password,
                        agent_id
                    )
                )
                
                if (response.status == "ok"){
                    registerSuccess = true
                    errorMessage = "¡Registro exitoso!"
                } else {
                    errorMessage = "Error: ${response.description}"
                }
            } catch (e: Exception){
                errorMessage = "Error de conexión: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}
