package com.example.sonaronoofi.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

/**
 * Interfaz de servicio de Retrofit para los endpoints de Imágenes.
 */
interface ImageApiService {

    @GET("image")
    suspend fun getAllImages(@Header("Authorization") authToken: String): Response<List<ImageRecord>>

    @GET("image/{image_id}")
    suspend fun getImage(
        @Header("Authorization") authToken: String,
        @Path("image_id") imageId: Int
    ): Response<ImageRecord>

    @POST("image")
    suspend fun addImage(
        @Header("Authorization") authToken: String,
        @Body image: ImageRecord
    ): Response<ImageRecord>

    @PATCH("image/{image_id}")
    suspend fun editImage(
        @Header("Authorization") authToken: String,
        @Path("image_id") imageId: Int,
        @Body image: ImageRecord
    ): Response<ImageRecord>

    @DELETE("image/{image_id}")
    suspend fun deleteImage(
        @Header("Authorization") authToken: String,
        @Path("image_id") imageId: Int
    ): Response<Unit>

    // --- Función añadida para subir la imagen ---
    @Multipart
    @POST("image") // Corregido para que coincida con la API de Xano
    suspend fun uploadImage(
        @Header("Authorization") authToken: String,
        @Part image: MultipartBody.Part,
        @Part("product_id") productId: RequestBody
    ): Response<ImageRecord> // Corregido para que espere el nuevo modelo de datos
}
