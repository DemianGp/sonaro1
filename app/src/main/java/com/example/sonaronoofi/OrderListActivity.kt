package com.example.sonaronoofi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sonaronoofi.databinding.ActivityOrderListBinding
import com.example.sonaronoofi.network.ApiClient
import com.example.sonaronoofi.ui.adapter.OrderAdapter
import kotlinx.coroutines.launch

class OrderListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderListBinding
    private var authToken: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authToken = SessionManager.getAuthToken(this)
        if (authToken == null) {
            Toast.makeText(this, "Sesión expirada. Por favor, inicia sesión.", Toast.LENGTH_LONG).show()
            goToLogin()
            return
        }

        setupRecyclerView()
        fetchOrders()
    }

    private fun setupRecyclerView() {
        binding.rvOrders.layoutManager = LinearLayoutManager(this)
    }

    private fun getAuthHeader(): String = "Bearer $authToken"

    private fun fetchOrders() {
        lifecycleScope.launch {
            binding.progressBarOrders.visibility = View.VISIBLE
            try {
                val response = ApiClient.orderService.getOrders(getAuthHeader())
                if (response.isSuccessful && response.body() != null) {
                    val orders = response.body()!!
                    if (orders.isNotEmpty()) {
                        binding.rvOrders.adapter = OrderAdapter(orders)
                        binding.rvOrders.visibility = View.VISIBLE
                        binding.tvNoOrders.visibility = View.GONE
                    } else {
                        binding.tvNoOrders.visibility = View.VISIBLE
                        binding.rvOrders.visibility = View.GONE
                    }
                } else {
                    Toast.makeText(this@OrderListActivity, "Error al cargar las órdenes", Toast.LENGTH_SHORT).show()
                    binding.tvNoOrders.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                Toast.makeText(this@OrderListActivity, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
                binding.tvNoOrders.visibility = View.VISIBLE
            } finally {
                binding.progressBarOrders.visibility = View.GONE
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
