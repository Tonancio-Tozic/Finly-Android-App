package com.example.finly.viewModels

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finly.data.*
import com.example.finly.network.N8nApiService
import com.example.finly.utils.SessionManager
import kotlinx.coroutines.launch
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ManualEntryViewModel(application: Application) : AndroidViewModel(application) {

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var successMessage by mutableStateOf<String?>(null)

    // Permitimos que la UI modifique el errorMessage para validaciones rápidas
    fun setManualError(msg: String?) {
        errorMessage = msg
    }

    var gastos by mutableStateOf<List<DetailedTransaction>>(emptyList())
    var ingresos by mutableStateOf<List<DetailedTransaction>>(emptyList())
    var suscripciones by mutableStateOf<List<Suscripcion>>(emptyList())
    var recordatorios by mutableStateOf<List<Recordatorio>>(emptyList())

    // Listas para métodos de pago
    var misCuentas by mutableStateOf<List<StmtBankAccount>>(emptyList())
    var misTarjetas by mutableStateOf<List<StmtCreditCard>>(emptyList())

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
            errorMessage = null
            try {
                val transactionsResponse = apiService.getTransactions(uuid)
                
                // Ahora tomamos todo de una sola lista unificada como acordamos
                // Pero por seguridad sumamos manual_transactions por si n8n aun no los junta
                val all = (transactionsResponse.transactions ?: emptyList()) + 
                          (transactionsResponse.manualTransactions ?: emptyList())
                
                // Filtramos solo transacciones válidas
                val validTransactions = all.filter { 
                    val hasAmount = it.amount != null && it.amount != 0.0
                    val isNotNaN = it.amountFormatted?.contains("NaN") != true
                    hasAmount && isNotNaN
                }

                gastos = validTransactions.filter { 
                    it.type == "expense" || it.tipoMovimiento == "gasto" || it.direction == "debit" 
                }
                ingresos = validTransactions.filter { 
                    it.type == "income" || it.tipoMovimiento == "ingreso" || it.direction == "credit"
                }
                
                // Estos endpoints podrían no estar listos en n8n, los envolvemos para que no rompan la carga
                try {
                    suscripciones = apiService.getSubscriptions(uuid)
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                }
                
                try {
                    recordatorios = apiService.getReminders(uuid)
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    if (e.message?.contains("End of input") == true) recordatorios = emptyList()
                }

                // Cargar métodos de pago para suscripciones
                try {
                    val rawItems = apiService.getTarjetas(uuid)
                    misCuentas = rawItems.filter { it.accountUuid != null }.map { item ->
                        StmtBankAccount(
                            id = item.id,
                            banco = item.banco ?: "Banco",
                            titular = item.titular,
                            accountNumber = item.accountNumber,
                            clabe = item.clabe,
                            currency = item.currency ?: "MXN"
                        )
                    }
                    misTarjetas = rawItems.filter { it.cardUuid != null }.map { item ->
                        StmtCreditCard(
                            id = item.id,
                            userId = item.userId ?: "",
                            cardUuid = item.cardUuid ?: "",
                            banco = item.banco ?: "Tarjeta",
                            titular = item.titular,
                            cardNumberLast4 = item.cardNumberLast4,
                            currency = item.currency ?: "MXN"
                        )
                    }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                }

            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                
                if (e.message?.contains("End of input") == true) {
                    // Si todo está vacío, no mostramos error, solo listas vacías
                    gastos = emptyList()
                    ingresos = emptyList()
                } else {
                    errorMessage = "Error al cargar: ${e.message}"
                }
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
                // Mapeamos los campos exactos de tu tabla SQL
                val tx = CashTransaction(
                    id = null, 
                    userId = null, 
                    transactionUuid = null, 
                    transactionDate = date,
                    amount = amount,
                    description = desc,
                    categoria = cat,
                    tipoMovimiento = type, // 'gasto' o 'ingreso'
                    notas = null,
                    createdAt = null
                )
                // Usamos el nuevo endpoint centralizado
                apiService.saveCashTransaction(uuid, tx)
                successMessage = "Registrado correctamente"
                loadAll() // Refrescamos las listas
                onComplete()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = "Error al guardar: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun saveSubscription(
        nombre: String,
        monto: Double,
        frecuencia: String,
        fecha: String,
        desc: String,
        categoria: String,
        paymentMethodType: String,
        cardId: String? = null,
        accountId: String? = null,
        isActive: Boolean = true,
        onComplete: () -> Unit
    ) {
        val uuid = sessionManager.getUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            try {
                val sub = Suscripcion(
                    nombre = nombre,
                    monto = monto,
                    frecuencia = frecuencia,
                    fechaCobro = fecha,
                    descripcion = desc,
                    categoria = categoria,
                    paymentMethodType = paymentMethodType,
                    cardId = cardId,
                    accountId = accountId,
                    isActive = isActive
                )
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

    fun saveReminder(
        titulo: String,
        descripcion: String,
        monto: Double?,
        categoria: String,
        frecuencia: String,
        fecha: String,
        tipo: String,
        onComplete: () -> Unit
    ) {
        val uuid = sessionManager.getUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            try {
                val rem = Recordatorio(
                    titulo = titulo,
                    descripcion = descripcion,
                    monto = monto,
                    categoria = categoria,
                    frecuencia = frecuencia,
                    fecha = fecha,
                    tipo = tipo
                )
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

    fun saveTarjeta(titular: String, banco: String, numero: String, clabe: String, tipo: String, onComplete: () -> Unit) {
        val uuid = sessionManager.getUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            try {
                if (tipo.lowercase().contains("debito") || tipo.lowercase().contains("débito")) {
                    val account = BankAccount(id = "", name = banco, balance = 0.0, currency = "MXN", transactions = emptyList())
                    apiService.saveBankAccount(uuid, account)
                } else {
                    val card = CreditCard(id = "", name = banco, balance = 0.0, limit = 0.0, available = 0.0, dueDate = null, transactions = emptyList())
                    apiService.saveCreditCard(uuid, card)
                }
                successMessage = "Tarjeta guardada"
                onComplete()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = "Error al guardar: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun uploadStatements(uris: List<Uri>, isCreditCard: Boolean = false, onComplete: () -> Unit) {
        val uuid = sessionManager.getUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null
            try {
                uris.forEach { uri ->
                    val inputStream = getApplication<Application>().contentResolver.openInputStream(uri)
                    val bytes = inputStream?.readBytes()
                    inputStream?.close()

                    if (bytes != null) {
                        val fileName = getFileName(uri)
                        val mimeType = getApplication<Application>().contentResolver.getType(uri) ?: "application/octet-stream"
                        val requestFile = RequestBody.create(MediaType.parse(mimeType), bytes)
                        val part = MultipartBody.Part.createFormData("file", fileName, requestFile)
                        
                        if (isCreditCard) {
                            apiService.uploadCreditCardStatement(uuid, part)
                        } else {
                            apiService.uploadStatement(uuid, part)
                        }
                    }
                }
                successMessage = "Estados cargados correctamente"
                onComplete()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = "Error al subir: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // Nueva función para limpiar el estado al abrir el diálogo
    fun resetUploadState() {
        successMessage = null
        errorMessage = null
        isLoading = false
    }

    private fun getFileName(uri: Uri): String {
        var name = "statement.pdf"
        val cursor = getApplication<Application>().contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) name = it.getString(nameIndex)
            }
        }
        return name
    }
}
