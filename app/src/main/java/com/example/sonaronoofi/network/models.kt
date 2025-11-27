package com.example.sonaronoofi.network

import com.google.gson.annotations.SerializedName

// --- Autenticación ---

data class SignUpRequest(
    val name: String,
    val email: String,
    val password: String,
    // AÑADIR ESTO:
    val role: String? = null // Permitir enviar el rol opcionalmente
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val authToken: String
)

data class User(
    val id: Int,
    val created_at: Long?, // <--- CRÍTICO: Debe ser Long? (nullable)
    val name: String,
    val email: String,
    val role: String?,     // <--- Debe ser String?
    val password: String?, // <--- Debe ser String?
    val account_id: Int?
)

data class UpdateUserRoleRequest(
    val role: String
)

// --- Producto y sus componentes ---

data class Product(
    val id: Int,
    val created_at: Long?,
    val name: String,
    val description: String,
    val price: Double,
    val stock: Int,
    val brand: String,
    val category: String,
    val subcategory: String?,
    val model: String?,
    val color: String?,
    val image_url: String?, // Campo para la imagen principal
    @SerializedName("main_image") // Nombre de la relación en Xano
    val mainImage: ImageRecord?
)

// Representa un registro de la tabla 'image'
data class ImageRecord(
    val id: Int,
    val created_at: Long,
    val product_id: Int?,
    val url: XanoImage?,      // El campo 'url' es un objeto complejo de Xano
    val alt_text: String?
)

// Representa el objeto que Xano devuelve para un campo de tipo 'image'
data class XanoImage(
    val path: String?,
    val name: String?,
    val type: String?,
    val size: Int?,
    val mime: String?,
    val meta: ImageMeta?,
    val url: String?          // <-- Esta es la URL final que usaremos
)

data class ImageMeta(
    val width: Int?,
    val height: Int?
)


// --- Carrito de Compras ---

data class Cart(
    val id: Int,
    val created_at: Long,
    val user_id: Int,
    val status: String,
    @SerializedName("_cart_items") // Campo de relación en Xano
    val items: List<CartItem>
)

data class CartItem(
    val id: Int,
    val created_at: Long,
    val cart_id: Int,
    val product_id: Int,
    val quantity: Int,
    val price_snapshot: Double,
    @SerializedName("product_details") // Campo de relación en Xano
    val product: Product // El producto completo anidado
)

data class AddToCartRequest(
    val cart_id: Int,
    val product_id: Int,
    val quantity: Int
)

data class UpdateCartItemRequest(
    val quantity: Int
)

// --- Órdenes ---

data class Order(
    val id: Int,
    val created_at: Long,
    val user_id: Int,
    val total: Double,
    val status: String,
    val shipping_address_id: Int?,
    val billing_address_id: Int?,
    val transaction_id: String?,
    @SerializedName("_order_items") // Campo de relación en Xano
    val items: List<OrderItem>
)

data class OrderItem(
    val id: Int,
    val created_at: Long,
    val order_id: Int,
    val producto_id: Int, 
    val quantity: Int,
    val price_snapshot: Double
)

// --- Direcciones ---

data class ShippingAddress(
    val id: Int,
    val created_at: Long,
    val user_id: Int,
    val address_line1: String,
    val address_line2: String?,
    val city: String,
    val state: String,
    val postal_code: String,
    val country: String,
    val is_default: Boolean
)
