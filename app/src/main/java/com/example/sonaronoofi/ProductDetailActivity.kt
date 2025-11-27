package com.example.sonaronoofi

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.sonaronoofi.R
import com.example.sonaronoofi.databinding.ActivityProductDetailBinding
import com.example.sonaronoofi.network.AddToCartRequest
import com.example.sonaronoofi.network.ApiClient
import com.example.sonaronoofi.network.Product
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.util.Locale

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private var authToken: String? = null
    private var currentProduct: Product? = null

    companion object {
        const val EXTRA_PRODUCT_ID = "extra_product_id"
        // <--- AÑADIR AQUÍ:
        const val XANO_BASE_URL_STORAGE = "https://x8ki-letl-twmt.n7.xano.io"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }

        authToken = SessionManager.getAuthToken(this)
        if (authToken == null) {
            Toast.makeText(this, "Sesión expirada. Por favor, inicia sesión.", Toast.LENGTH_LONG).show()
            goToLogin()
            return
        }

        val productId = intent.getIntExtra(EXTRA_PRODUCT_ID, -1)

        if (productId == -1) {
            Toast.makeText(this, "Producto no encontrado", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        fetchProductDetails(productId)

        binding.fabAddToCart.setOnClickListener {
            currentProduct?.let {
                addToCart(it)
            }
        }
    }

    private fun getAuthHeader(): String = "Bearer $authToken"

    private fun fetchProductDetails(productId: Int) {
        lifecycleScope.launch {
            try {
                val response = ApiClient.productService.getProductById(getAuthHeader(), productId)
                if (response.isSuccessful && response.body() != null) {
                    currentProduct = response.body()
                    displayProductDetails(currentProduct!!)
                } else {
                    Toast.makeText(this@ProductDetailActivity, "Error al cargar el producto", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProductDetailActivity, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayProductDetails(product: Product) {
        // ... (Asignación de texto y precio) ...

        // --- LÓGICA CORREGIDA PARA LA IMAGEN ---
        val xanoPath = product.mainImage?.url?.path
        val externalUrl = product.image_url



        val finalImageUrl: String? = when {
            // Prioridad 1: Si hay una URL externa absoluta (legado), usarla.
            !externalUrl.isNullOrEmpty() -> externalUrl

            // Prioridad 2: Si hay un path de Xano, construir la URL completa.
            xanoPath != null -> XANO_BASE_URL_STORAGE + xanoPath

            else -> null
        }
        binding.collapsingToolbar.title = product.name
        binding.tvProductDetailName.text = product.name
        binding.tvProductDetailDescription.text = product.description

        // El precio requiere formato:
        binding.tvProductDetailPrice.text = String.format(Locale.getDefault(), "$%.2f", product.price)
        Glide.with(this)
            .load(finalImageUrl) // <-- Usar la URL completa y segura
            // ... (otros parámetros de Glide)
            .into(binding.ivProductDetailImage)
    }

    private fun addToCart(product: Product) {
        if (authToken == null) {
            Toast.makeText(this, "Necesitas iniciar sesión para añadir productos", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val cartResponse = ApiClient.cartService.getCart(getAuthHeader())
                if (cartResponse.isSuccessful && cartResponse.body() != null) {
                    val cartId = cartResponse.body()!!.id
                    val request = AddToCartRequest(cart_id = cartId, product_id = product.id, quantity = 1)
                    val response = ApiClient.cartService.addItemToCart(getAuthHeader(), request)

                    if (response.isSuccessful) {
                        Snackbar.make(binding.root, "'${product.name}' añadido al carrito", Snackbar.LENGTH_SHORT).show()
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                        Snackbar.make(binding.root, "Error: $errorBody", Snackbar.LENGTH_LONG).show()
                    }
                } else {
                    Snackbar.make(binding.root, "Error al obtener el carrito", Snackbar.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Error de red al añadir al carrito", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun goToLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
