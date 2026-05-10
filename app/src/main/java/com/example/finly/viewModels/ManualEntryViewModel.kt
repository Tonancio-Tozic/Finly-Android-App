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

class ManualEntryViewModel(application: Application) : AndroidViewModel(application) {

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var successMessage by mutableStateOf<String?>(null)

    var gastos by mutableStateOf<List<CashTransaction>>(emptyList())
    var ingresos by mutableStateOf<List<CashTransaction>>(emptyList())
    var suscripciones by mutableStateOf<List<Suscripcion>>(emptyList())
    var recordatorios by mutableStateOf<List<Recordatorio>>(emptyList())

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

    fun loadAll() {
        val uuid = sessionManager.getUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            try {
                val cash = apiService.getCashTransactions(uuid)
                gastos = cash.filter { it.tipoMovimiento == "gasto" }
                ingresos = cash.filter { it.tipoMovimiento == "ingreso" }
                
                suscripciones = apiService.getSubscriptions(uuid)
                recordatorios = apiService.getReminders(uuid)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = "Error al cargar: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun saveCashTransaction(amount: Double, desc: String, cat: String, date: String, type: String, onComplete: () -> Unit) {
        val uuid = sessionManager.getUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            try {
                // CashTransaction requires many fields, we might need a simpler Save request model or adjust the API
                // For now assuming the API can take a partial object if we adjust the model
                val tx = CashTransaction(
                    id = 0, 
                    userId = 0, 
                    transactionUuid = "", 
                    transactionDate = date,
                    amount = amount,
                    description = desc,
                    categoria = cat,
                    tipoMovimiento = type,
                    notas = null,
                    createdAt = ""
                )
                apiService.saveCashTransaction(uuid, tx)
                successMessage = "Registrado correctamente"
                loadAll()
                onComplete()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = "Error al guardar: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun saveSubscription(nombre: String, monto: Double, frecuencia: String, fecha: String, desc: String, onComplete: () -> Unit) {
        val uuid = sessionManager.getUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            try {
                val sub = Suscripcion(nombre = nombre, monto = monto, frecuencia = frecuencia, fechaCobro = fecha, descripcion = desc)
                apiService.saveSubscription(uuid, sub)
                successMessage = "Suscripción guardada"
                loadAll()
                onComplete()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = "Error al guardar: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun saveReminder(titulo: String, fecha: String, tipo: String, onComplete: () -> Unit) {
        val uuid = sessionManager.getUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            try {
                val rem = Recordatorio(titulo = titulo, fecha = fecha, tipo = tipo)
                apiService.saveReminder(uuid, rem)
                successMessage = "Recordatorio guardado"
                loadAll()
                onComplete()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = "Error al guardar: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}
