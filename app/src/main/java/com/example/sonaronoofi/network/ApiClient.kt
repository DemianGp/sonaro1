package com.example.sonaronoofi.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    // Corregido: La URL base debe terminar con una barra diagonal (/)
    private const val BASE_URL = "https://x8ki-letl-twmt.n7.xano.io/api:qBMJbg_i/"

    // 1. Crear un interceptor de logging
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY // Nivel BODY para ver toda la información
    }

    // 2. Crear un cliente OkHttp y añadir el interceptor
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    // 3. Modificar Retrofit para que use nuestro cliente OkHttp personalizado
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient) // <-- Añadir el cliente OkHttp
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // --- El resto de los servicios no cambia ---
    val authService: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }
    val productService: ProductApiService by lazy {
        retrofit.create(ProductApiService::class.java)
    }
    val cartService: CartApiService by lazy {
        retrofit.create(CartApiService::class.java)
    }
    val orderService: OrderApiService by lazy {
        retrofit.create(OrderApiService::class.java)
    }
    val imageService: ImageApiService by lazy {
        retrofit.create(ImageApiService::class.java)
    }

    fun getClient(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
