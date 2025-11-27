package com.example.sonaronoofi.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

/**
 * Interfaz de servicio de Retrofit para los endpoints de Órdenes.
 */
interface OrderApiService {

    /**
     * Obtiene el historial de órdenes del usuario autenticado.
     */
    @GET("order")
    suspend fun getOrders(@Header("Authorization") authToken: String): Response<List<Order>>

}
