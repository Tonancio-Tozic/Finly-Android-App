package com.example.finly.network

import com.example.finly.data.*
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface N8nApiService {
    @POST("webhook/chatAI")
    suspend fun sendMessage(@Body request: ChatRequest): ChatResponse

    @POST("webhook/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @Multipart
    @POST("webhook/users") 
    suspend fun register(
        @Part name: MultipartBody.Part,
        @Part last_name: MultipartBody.Part,
        @Part email: MultipartBody.Part,
        @Part password_hash: MultipartBody.Part,
        @Part id_ai_personality: MultipartBody.Part,
        @Part statement_file: MultipartBody.Part? = null
    ): RegisterResponse

    @GET("webhook/dashboard-summary")
    suspend fun getDashboardData(@Query("uuid") uuid: String): DashboardData

    @GET("webhook/transacciones")
    suspend fun getTransactions(@Query("uuid") uuid: String): TransactionsResponse

    @GET("webhook/bancos")
    suspend fun getBancos(@Query("uuid") uuid: String): List<StmtBankFlatItem>

    @GET("webhook/tarjetas")
    suspend fun getTarjetas(@Query("uuid") uuid: String): List<StmtBankFlatItem>

    @POST("webhook/movimientos")
    suspend fun saveCashTransaction(@Query("uuid") uuid: String, @Body transaction: CashTransaction): SaveResponse

    @GET("webhook/subscripciones")
    suspend fun getSubscriptions(@Query("uuid") uuid: String): List<Suscripcion>

    @POST("webhook/subscripciones")
    suspend fun saveSubscription(@Query("uuid") uuid: String, @Body subscription: Suscripcion): SaveResponse

    @GET("webhook/recordatorios")
    suspend fun getReminders(@Query("uuid") uuid: String): List<Recordatorio>

    @POST("webhook/recordatorios")
    suspend fun saveReminder(@Query("uuid") uuid: String, @Body reminder: Recordatorio): SaveResponse

    @POST("webhook/bank-accounts")
    suspend fun saveBankAccount(@Query("uuid") uuid: String, @Body account: BankAccount): SaveResponse

    @POST("webhook/credit-cards")
    suspend fun saveCreditCard(@Query("uuid") uuid: String, @Body card: CreditCard): SaveResponse

    @Multipart
    @POST("webhook/cuentas-debito")
    suspend fun uploadStatement(
        @Query("uuid") uuid: String,
        @Part file: MultipartBody.Part
    ): SaveResponse

    @Multipart
    @POST("webhook/tarjetas-credito")
    suspend fun uploadCreditCardStatement(
        @Query("uuid") uuid: String,
        @Part file: MultipartBody.Part
    ): SaveResponse
}
