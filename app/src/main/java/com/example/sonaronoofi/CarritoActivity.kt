package com.example.sonaronoofi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sonaronoofi.databinding.ActivityCartBinding
import com.example.sonaronoofi.network.ApiClient
import com.example.sonaronoofi.network.CartItem
import com.example.sonaronoofi.network.UpdateCartItemRequest
import com.example.sonaronoofi.ui.adapter.CartAdapter
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.util.Locale

class CarritoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var cartAdapter: CartAdapter
    private var currentCartItems = mutableListOf<CartItem>()
    private var authToken: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authToken = SessionManager.getAuthToken(this)
        if (authToken == null) {
            Toast.makeText(this, "Sesión expirada. Por favor, inicia sesión.", Toast.LENGTH_LONG).show()
            goToLogin()
            return
        }

        setupRecyclerView()
        fetchCart()

        binding.btnCheckout.setOnClickListener {
            if (currentCartItems.isEmpty()) {
                Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Toast.makeText(this, "El endpoint de Checkout aún no está configurado", Toast.LENGTH_LONG).show()
            // proceedToCheckout() // Descomentar cuando el endpoint de checkout exista
        }
    }

    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(currentCartItems,
            onIncrease = { cartItemId -> updateItemQuantity(cartItemId, 1) },
            onDecrease = { cartItemId -> updateItemQuantity(cartItemId, -1) },
            onRemove = { cartItemId -> removeItem(cartItemId) }
        )
        binding.rvCartItems.layoutManager = LinearLayoutManager(this)
        binding.rvCartItems.adapter = cartAdapter
    }

    private fun getAuthHeader(): String = "Bearer $authToken"

    private fun fetchCart() {
        lifecycleScope.launch {
            binding.progressBarCart.visibility = View.VISIBLE
            try {
                val tokenTest = authToken ?: "INVALID_TOKEN_FOR_TEST" // Si es nulo, usamos algo seguro
                val response = ApiClient.cartService.getCart("Bearer $tokenTest")
                if (response.isSuccessful && response.body() != null) {
                    val cart = response.body()!!
                    val cartItems = cart.items

                    currentCartItems.clear()
                    currentCartItems.addAll(cartItems)
                    cartAdapter.notifyDataSetChanged()

                    val total = cartItems.sumOf { it.product.price * it.quantity }
                    updateSummary(total)
                    
                    binding.btnCheckout.isEnabled = currentCartItems.isNotEmpty()
                } else {
                    Toast.makeText(this@CarritoActivity, "Error al cargar el carrito", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@CarritoActivity, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBarCart.visibility = View.GONE
            }
        }
    }

    private fun updateItemQuantity(cartItemId: Int, change: Int) {
        val item = currentCartItems.find { it.id == cartItemId } ?: return
        val newQuantity = item.quantity + change

        if (newQuantity <= 0) {
            removeItem(cartItemId)
            return
        }

        lifecycleScope.launch {
            try {
                ApiClient.cartService.updateCartItem(getAuthHeader(), cartItemId, UpdateCartItemRequest(newQuantity))
                fetchCart() 
            } catch (e: Exception) {
                Toast.makeText(this@CarritoActivity, "Error al actualizar la cantidad", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun removeItem(cartItemId: Int) {
        lifecycleScope.launch {
            try {
                ApiClient.cartService.deleteCartItem(getAuthHeader(), cartItemId)
                fetchCart()
            } catch (e: Exception) {
                Toast.makeText(this@CarritoActivity, "Error al eliminar el producto", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateSummary(total: Double) {
        binding.tvTotalPrice.text = String.format(Locale.getDefault(), "$%.2f", total)
    }

    private fun goToLogin() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
