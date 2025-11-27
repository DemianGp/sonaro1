package com.example.sonaronoofi.network

import retrofit2.Response
import retrofit2.http.*

/**
 * Interfaz de servicio de Retrofit para los endpoints de Productos.
 */
interface ProductApiService {

    @GET("producto")
    suspend fun getProducts(@Header("Authorization") authToken: String): Response<List<Product>>

    @GET("producto/{producto_id}")
    suspend fun getProductById(
        @Header("Authorization") authToken: String,
        @Path("producto_id") productId: Int
    ): Response<Product>

    // --- Funciones añadidas para el panel de administración ---

    @POST("producto")
    suspend fun createProduct(
        @Header("Authorization") authToken: String,
        @Body product: Product
    ): Response<Product>

    @PATCH("producto/{producto_id}")
    suspend fun updateProduct(
        @Header("Authorization") authToken: String,
        @Path("producto_id") productId: Int,
        @Body product: Product
    ): Response<Product>

    @DELETE("producto/{producto_id}")
    suspend fun deleteProduct(
        @Header("Authorization") authToken: String,
        @Path("producto_id") productId: Int
    ): Response<Unit>
}
