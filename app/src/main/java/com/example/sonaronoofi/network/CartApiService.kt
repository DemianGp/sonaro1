package com.example.sonaronoofi.network

import com.example.sonaronoofi.network.AddToCartRequest
import com.example.sonaronoofi.network.Cart
import com.example.sonaronoofi.network.CartItem
import com.example.sonaronoofi.network.UpdateCartItemRequest
import retrofit2.Response
import retrofit2.http.*

/**
 * Interfaz de servicio de Retrofit para los endpoints del Carrito.
 */
interface CartApiService {

    /**
     * Obtiene el carrito activo del usuario.
     */
    @GET("cart") // Ruta que creamos en Xano
    suspend fun getCart(
        @Header("Authorization") authToken: String
    ): Response<Cart>

    /**
     * Añade un producto al carrito.
     */
    @POST("cart_item")
    suspend fun addItemToCart(
        @Header("Authorization") authToken: String,
        @Body addToCartRequest: AddToCartRequest
    ): Response<CartItem>

    /**
     * Actualiza la cantidad de un ítem en el carrito.
     */
    @PATCH("cart_item/{cart_item_id}")
    suspend fun updateCartItem(
        @Header("Authorization") authToken: String,
        @Path("cart_item_id") cartItemId: Int,
        @Body updateRequest: UpdateCartItemRequest
    ): Response<CartItem>

    /**
     * Elimina un ítem del carrito.
     */
    @DELETE("cart_item/{cart_item_id}")
    suspend fun deleteCartItem(
        @Header("Authorization") authToken: String,
        @Path("cart_item_id") cartItemId: Int
    ): Response<Unit>
}
