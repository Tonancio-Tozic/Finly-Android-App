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
                    StmtCreditCard(
                        id = item.id,
                        userId = item.userId ?: "",
                        cardUuid = item.cardUuid ?: "",
                        banco = item.banco ?: "TDC",
                        titular = item.titular,
                        cardNumberLast4 = item.cardNumberLast4,
                        currency = item.currency ?: "MXN",
                        periods = rawItems.filter { it.cardId == item.id }.map { p ->
                            StmtCreditPeriod(
                                id = p.id,
                                periodo = p.periodo,
                                fechaCorte = p.fechaCorte,
                                saldoFinal = p.saldoFinal?.toDoubleOrNull() ?: 0.0
                            )
                        }
                    )
                }

                bankAccounts = accounts
                creditCards = cards
                
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                errorMessage = "Error al cargar tarjetas: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}
