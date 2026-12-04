package com.example.finly.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton encargado de proveer la instancia centralizada de Retrofit para toda la aplicación.
 *
 * Ventajas de este enfoque:
 * 1. Mantiene una única instancia de OkHttpClient y Retrofit (Patrón Singleton / Single Source of Truth).
 * 2. Evita la duplicación de código en los ViewModels.
 * 3. Centraliza la URL base de la API, facilitando cambios de entorno (desarrollo, pruebas, producción).
 */
object RetrofitClient {
    private const val BASE_URL = "http://192.168.1.10:5678/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    val apiService: N8nApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(N8nApiService::class.java)
    }
}
