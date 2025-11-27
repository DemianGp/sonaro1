package com.example.sonaronoofi

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sonaronoofi.databinding.ActivityCrearcuentaBinding
import com.example.sonaronoofi.network.ApiClient
import com.example.sonaronoofi.network.SignUpRequest
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class CrearcuentaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCrearcuentaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCrearcuentaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegistrarse.setOnClickListener {
            val name = binding.etNombreSignUp.text.toString().trim()
            val email = binding.etEmailSignUp.text.toString().trim()
            val password = binding.etContrasenaSignUp.text.toString().trim()
            val confirmPassword = binding.etConfirmaContrasenaSignUp.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor, rellena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Por defecto, los usuarios que se registran desde aquí son 'user'
            val signUpRequest = SignUpRequest(name, email, password, "user")

            lifecycleScope.launch {
                try {
                    val response = ApiClient.authService.signup(signUpRequest)
                    if (response.isSuccessful && response.body() != null) {
                        
                        // --- Inicio de sesión automático ---
                        val token = response.body()!!.authToken
                        SessionManager.saveAuthToken(this@CrearcuentaActivity, token)
                        Toast.makeText(this@CrearcuentaActivity, "¡Bienvenido, $name!", Toast.LENGTH_LONG).show()
                        
                        // Redirigir a la lista de productos
                        val intent = Intent(this@CrearcuentaActivity, ProductListActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                        // --------------------------------
                        
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                        Toast.makeText(this@CrearcuentaActivity, "Error en el registro: $errorBody", Toast.LENGTH_LONG).show()
                    }
                } catch (e: IOException) {
                    Toast.makeText(this@CrearcuentaActivity, "Error de red. Revisa tu conexión.", Toast.LENGTH_LONG).show()
                } catch (e: HttpException) {
                    Toast.makeText(this@CrearcuentaActivity, "Error inesperado del servidor.", Toast.LENGTH_LONG).show()
                }
            }
        }

        binding.tvLoginLink.setOnClickListener {
            finish()
        }
    }
}
