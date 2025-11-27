package com.example.sonaronoofi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sonaronoofi.databinding.ActivityProductListBinding
import com.example.sonaronoofi.network.AddToCartRequest
import com.example.sonaronoofi.network.ApiClient
import com.example.sonaronoofi.network.Product
import com.example.sonaronoofi.ui.adapter.ProductAdapter
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ProductListActivity : BaseActivity() { // Corregido para heredar de BaseActivity

    private lateinit var binding: ActivityProductListBinding
    private var authToken: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authToken = SessionManager.getAuthToken(this)
        if (authToken == null) {
            Toast.makeText(this, "Sesión expirada. Por favor, inicia sesión.", Toast.LENGTH_LONG).show()
            goToLogin()
            return
        }

        fetchProducts()
        fetchUserRoleAndSetupAdminFeatures()
    }

    private fun getAuthHeader(): String = "Bearer $authToken"

    private fun fetchProducts() {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            try {
                val response = ApiClient.productService.getProducts(getAuthHeader())
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body() != null) {
                    val products = response.body()!!
                    if (products.isNotEmpty()) {
                        binding.rvProducts.layoutManager = LinearLayoutManager(this@ProductListActivity)
                        binding.rvProducts.adapter = ProductAdapter(
                            products,
                            onAddToCart = { product -> addToCart(product) },
                            onItemClick = { product -> openProductDetail(product) }
                        )
                    } else {
                        Toast.makeText(this@ProductListActivity, "No hay productos disponibles", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    if (response.code() == 401 || response.code() == 403) {
                        Toast.makeText(this@ProductListActivity, "Sesión inválida. Vuelve a iniciar sesión.", Toast.LENGTH_LONG).show()
                        goToLogin()
                    } else {
                        Toast.makeText(
                            this@ProductListActivity,
                            "Error al cargar los productos: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: IOException) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@ProductListActivity, "Error de red. Revisa tu conexión.", Toast.LENGTH_LONG).show()
            } catch (e: HttpException) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@ProductListActivity, "Error inesperado del servidor.", Toast.LENGTH_LONG).show()
            }
        }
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
                        Toast.makeText(this@ProductListActivity, "'${product.name}' añadido al carrito", Toast.LENGTH_SHORT).show()
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                        Toast.makeText(this@ProductListActivity, "Error: $errorBody", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(this@ProductListActivity, "Error al obtener el carrito", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProductListActivity, "Error de red al añadir al carrito", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun openProductDetail(product: Product) {
        val intent = Intent(this, ProductDetailActivity::class.java).apply {
            putExtra(ProductDetailActivity.EXTRA_PRODUCT_ID, product.id)
        }
        startActivity(intent)
    }

    private fun fetchUserRoleAndSetupAdminFeatures() {
        lifecycleScope.launch {
            try {
                val response = ApiClient.authService.getMe(getAuthHeader())
                if (response.isSuccessful) {
                    val user = response.body()
                    if (user?.role == "admin") {
                        binding.fabAddProduct.visibility = View.VISIBLE
                        binding.fabAddProduct.setOnClickListener {
                            val intent = Intent(this@ProductListActivity, AdminPanelActivity::class.java)
                            startActivity(intent)
                        }
                    }
                }
            } catch (e: Exception) {
                // No mostramos errores, ya que esta es una función de "mejora progresiva"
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
