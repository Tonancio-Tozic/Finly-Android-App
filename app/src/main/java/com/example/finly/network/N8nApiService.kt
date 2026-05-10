package com.example.finly.network

import com.example.finly.data.*
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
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

    @Headers("Accept: application/json")
    @GET("webhook/transacciones/")
    suspend fun getTransactions(@Query("uuid") uuid: String): TransactionsResponse

    // ── Nuevos endpoints para estados de cuenta ──────
    @GET("webhook/bank-statements")
    suspend fun getBankStatements(@Query("uuid") uuid: String): List<StmtBankAccount>

    @GET("webhook/credit-card-statements")
    suspend fun getCreditCardStatements(@Query("uuid") uuid: String): List<StmtCreditCard>

    @GET("webhook/cash-transactions")
    suspend fun getCashTransactions(@Query("uuid") uuid: String): List<CashTransaction>
}
