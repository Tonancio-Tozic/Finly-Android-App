package com.example.finly.viewModels

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finly.network.N8nApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var registerSuccess by mutableStateOf(false)

    private val apiService: N8nApiService by lazy {
        val okHttpClient = okhttp3.OkHttpClient.Builder()
            .connectTimeout(120, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://proyecto-financiero-n8n.lol/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(N8nApiService::class.java)
    }

    private suspend fun getFilePart(uri: Uri): MultipartBody.Part? = withContext(Dispatchers.IO) {
        val context = getApplication<Application>().applicationContext
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()

            if (bytes != null) {
                val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
                val requestFile = RequestBody.create(MediaType.parse(mimeType), bytes)
                
                // Creamos la parte con el nombre exacto que n8n espera
                MultipartBody.Part.createFormData("statement_file", uri.lastPathSegment ?: "document.pdf", requestFile)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    fun registrarse(
        nombres: String,
        apellidos: String,
        correo: String,
        password: String,
        personalityName: String,
        fileUris: List<Uri> = emptyList()
    ){
        if (nombres.isBlank() || apellidos.isBlank() || correo.isBlank() || password.isBlank()){
            errorMessage = "Por favor, llena los campos básicos."
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                val personalityId = when(personalityName) {
                    "Serio" -> "1"
                    "Amigable" -> "2"
                    "Sarcástico" -> "3"
                    "Coach" -> "4"
                    else -> "1"
                }

                // Creamos las partes de texto
                val namePart = MultipartBody.Part.createFormData("name", nombres)
                val lastPart = MultipartBody.Part.createFormData("last_name", apellidos)
                val emailPart = MultipartBody.Part.createFormData("email", correo)
                val passPart = MultipartBody.Part.createFormData("password_hash", password)
                val aiPart = MultipartBody.Part.createFormData("id_ai_personality", personalityId)

                // Tomamos solo el primer archivo para asegurar que n8n lo reciba bajo la llave statement_file
                val filePart = if (fileUris.isNotEmpty()) getFilePart(fileUris[0]) else null

                val response = apiService.register(
                    name = namePart,
                    last_name = lastPart,
                    email = emailPart,
                    password_hash = passPart,
                    id_ai_personality = aiPart,
                    statement_file = filePart
                )

                val status = response.status?.lowercase() ?: "error"
                if (status == "ok" || status == "success"){
                    registerSuccess = true
                    errorMessage = "¡Registro exitoso!"
                } else {
                    errorMessage = "Error: ${response.description ?: "Respuesta fallida"}"
                }
            } catch (e: Exception){
                errorMessage = "Error de conexión: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}
