package com.example.sonaronoofi

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sonaronoofi.databinding.ActivityIniciarBinding
import com.example.sonaronoofi.network.ApiClient
import com.example.sonaronoofi.network.LoginRequest
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class IniciarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIniciarBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIniciarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.button2.setOnClickListener {
            binding.etEmailLogin.error = null
            binding.etPasswordLogin.error = null

            val email = binding.etEmailLogin.text.toString().trim()
            val password = binding.etPasswordLogin.text.toString().trim()

            if (email.isEmpty()) {
                binding.etEmailLogin.error = "El email no puede estar vacío"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.etPasswordLogin.error = "La contraseña no puede estar vacía"
                return@setOnClickListener
            }

            val loginRequest = LoginRequest(email, password)

            lifecycleScope.launch {
                try {
                    val response = ApiClient.authService.login(loginRequest)

                    if (response.isSuccessful && response.body() != null) {
                        val authToken = response.body()!!.authToken
                        SessionManager.saveAuthToken(this@IniciarActivity, authToken)
                        
                        Toast.makeText(this@IniciarActivity, "¡Inicio de sesión correcto!", Toast.LENGTH_LONG).show()

                        val intent = Intent(this@IniciarActivity, PerfilActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()

                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Credenciales incorrectas"
                        binding.etPasswordLogin.error = errorBody
                        Toast.makeText(this@IniciarActivity, "Error: $errorBody", Toast.LENGTH_LONG).show()
                    }
                } catch (e: IOException) {
                    binding.etEmailLogin.error = "Revisa tu conexión a internet"
                    Toast.makeText(this@IniciarActivity, "Error de red. Revisa tu conexión.", Toast.LENGTH_LONG).show()
                } catch (e: HttpException) {
                    binding.etEmailLogin.error = "Error inesperado del servidor"
                    Toast.makeText(this@IniciarActivity, "Error inesperado del servidor.", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    // Bloque "atrapa-todo" para cualquier otro error
                    Log.e("IniciarActivity", "Error inesperado durante el login", e)
                    binding.etEmailLogin.error = "Error inesperado: ${e.message}"
                    Toast.makeText(this@IniciarActivity, "Ocurrió un error inesperado: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        binding.tvSignUpLink.setOnClickListener {
            val intent = Intent(this, CrearcuentaActivity::class.java)
            startActivity(intent)
        }
    }
}
