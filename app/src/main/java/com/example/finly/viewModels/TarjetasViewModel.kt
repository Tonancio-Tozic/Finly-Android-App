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

class TarjetasViewModel(application: Application) : AndroidViewModel(application) {

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    
    var bankAccounts by mutableStateOf<List<StmtBankAccount>>(emptyList())
    var creditCards by mutableStateOf<List<StmtCreditCard>>(emptyList())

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

    fun loadTarjetas() {
        val uid = sessionManager.getUserId() ?: return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // 1. Obtenemos la lista plana unificada
                val rawItems = apiService.getTarjetas(uid)
                
                // 2. Procesamos cuentas bancarias (tienen account_uuid)
                val accounts = rawItems.filter { it.accountUuid != null }.map { item ->
                    StmtBankAccount(
                        id = item.id,
                        banco = item.banco ?: "Banco",
                        titular = item.titular,
                        accountNumber = item.accountNumber,
                        clabe = item.clabe,
                        currency = item.currency ?: "MXN",
                        periods = rawItems.filter { it.accountId == item.id }.map { p ->
                            StmtBankPeriod(
                                id = p.id,
                                periodo = p.periodo,
                                fechaCorte = p.fechaCorte,
                                saldoFinal = p.saldoFinal
                            )
                        }
                    )
                }
                
                // 3. Procesamos tarjetas de crédito (tienen card_uuid)
                val cards = rawItems.filter { it.cardUuid != null }.map { item ->
                    val periodsForThisCard = rawItems.filter { it.cardId == item.id }
                    
                    // Buscamos los valores en la fila de la tarjeta o en cualquiera de sus periodos
                    val limitVal = parseMoney(item.limit ?: item.creditLimit) 
                        ?: periodsForThisCard.firstNotNullOfOrNull { parseMoney(it.limit ?: it.creditLimit) } 
                        ?: 0.0
                        
                    val availVal = parseMoney(item.available ?: item.availableCredit) 
                        ?: periodsForThisCard.firstNotNullOfOrNull { parseMoney(it.available ?: it.availableCredit) } 
                        ?: 0.0

                    StmtCreditCard(
                        id = item.id,
                        userId = item.userId ?: "",
                        cardUuid = item.cardUuid ?: "",
                        banco = item.banco ?: "TDC",
                        titular = item.titular,
                        cardNumberLast4 = item.cardNumberLast4,
                        currency = item.currency ?: "MXN",
                        limit = limitVal,
                        available = availVal,
                        periods = periodsForThisCard
                            .sortedByDescending { it.fechaCorte ?: "" }
                            .map { p ->
                                StmtCreditPeriod(
                                    id = p.id,
                                    periodo = p.periodo,
                                    fechaCorte = p.fechaCorte,
                                    saldoFinal = parseMoney(p.saldoFinal) ?: 0.0
                                )
                            }
                    )
                }

                bankAccounts = accounts
                creditCards = cards
                
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                
                // Manejamos el error de respuesta vacía como "sin tarjetas"
                if (e.message?.contains("End of input") == true) {
                    bankAccounts = emptyList()
                    creditCards = emptyList()
                } else {
                    errorMessage = "Error al cargar tarjetas: ${e.message}"
                }
            } finally {
                isLoading = false
            }
        }
    }

    private fun parseMoney(value: Any?): Double? {
        if (value == null) return null
        return try {
            when (value) {
                is Number -> value.toDouble()
                is String -> value.replace("[$, ]".toRegex(), "").toDoubleOrNull()
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
}
