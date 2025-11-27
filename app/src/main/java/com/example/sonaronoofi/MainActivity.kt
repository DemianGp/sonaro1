package com.example.sonaronoofi

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sonaronoofi.databinding.ActivityMainBinding
import com.example.sonaronoofi.network.ApiClient
import com.example.sonaronoofi.network.LoginRequest
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = SessionManager.getAuthToken(this)
        if (token != null) {
            goToProductList()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            loginUser()
        }

        binding.btnGoToRegister.setOnClickListener {
            val intent = Intent(this, CrearcuentaActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loginUser() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val loginRequest = LoginRequest(email, password)

        lifecycleScope.launch {
            try {
                val response = ApiClient.authService.login(loginRequest)

                if (response.isSuccessful && response.body() != null) {
                    val token = response.body()!!.authToken
                    SessionManager.saveAuthToken(this@MainActivity, token)
                    Toast.makeText(this@MainActivity, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show()
                    goToProductList()
                } else {
                    Toast.makeText(this@MainActivity, "Credenciales inválidas. Inténtalo de nuevo.", Toast.LENGTH_LONG).show()
                }
            } catch (e: IOException) {
                Toast.makeText(this@MainActivity, "Error de red. Revisa tu conexión.", Toast.LENGTH_LONG).show()
            } catch (e: HttpException) {
                Toast.makeText(this@MainActivity, "Error del servidor. Inténtalo más tarde.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun goToProductList() {
        val intent = Intent(this, ProductListActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
