package com.example.sonaronoofi.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Interfaz de servicio de Retrofit para los endpoints de autenticación de la API de Xano.
 */
interface AuthApiService {

    /**
     * Endpoint para registrar un nuevo usuario.
     * @param signUpRequest Objeto con los datos para el registro.
     * @return El token de autenticación en caso de éxito.
     */
    @POST("/api:N0KhwDF0/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    /**
     * Endpoint para iniciar sesión.
     * @param loginRequest Objeto con las credenciales de inicio de sesión.
     * @return El token de autenticación en caso de éxito.
     */
    @POST("/api:N0KhwDF0/auth/signup")
    suspend fun signup(@Body signUpRequest: SignUpRequest): Response<LoginResponse>

    /**
     * Endpoint para obtener el perfil del usuario autenticado actualmente.
     * @param authToken El token JWT para la autorización.
     * @return Los datos del perfil del usuario.
     */
    @GET("/api:N0KhwDF0/auth/me")
    suspend fun getMe(@Header("Authorization") authToken: String): Response<User>

    @GET("/api:N0KhwDF0/auth/users") // Usar la ruta absoluta del grupo Auth
    suspend fun getAllUsers(
        @Header("Authorization") authToken: String
    ): Response<List<User>>
}
