package com.example.sonaronoofi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sonaronoofi.databinding.ActivityPerfilBinding
import com.example.sonaronoofi.network.ApiClient
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class PerfilActivity : BaseActivity() { // Hereda de BaseActivity para tener el footer

    private lateinit var binding: ActivityPerfilBinding
    private var authToken: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authToken = SessionManager.getAuthToken(this)

        if (authToken == null) {
            Toast.makeText(this, "Sesión expirada. Por favor, inicia sesión de nuevo.", Toast.LENGTH_LONG).show()
            goToLogin()
            return
        }

        fetchUserProfile(authToken!!)

        binding.btnMisPedidos.setOnClickListener {
            val intent = Intent(this, OrderListActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener {
            SessionManager.clearAuthToken(this)
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            goToLogin()
        }
    }

    private fun fetchUserProfile(token: String) {
        lifecycleScope.launch {
            try {
                val authHeader = "Bearer $token"
                val response = ApiClient.authService.getMe(authHeader)

                if (response.isSuccessful && response.body() != null) {
                    val user = response.body()!!
                    binding.tvNombre.text = user.name
                    binding.tvEmail.text = user.email

                    // Lógica para mostrar botones de administrador
                    if (user.role == "admin") {
                        binding.btnAdminPanel.visibility = View.VISIBLE
                        binding.btnAdminPanel.setOnClickListener { 
                            val intent = Intent(this@PerfilActivity, AdminPanelActivity::class.java)
                            startActivity(intent)
                        }

                        binding.btnVerUsuarios.visibility = View.VISIBLE
                        binding.btnVerUsuarios.setOnClickListener { 
                            // Corregido: Navegar a la pantalla de lista de usuarios
                            val intent = Intent(this@PerfilActivity, UserListActivity::class.java)
                            startActivity(intent)
                        }
                    }

                } else {
                    Toast.makeText(this@PerfilActivity, "No se pudo obtener el perfil. Intenta iniciar sesión de nuevo.", Toast.LENGTH_LONG).show()
                    SessionManager.clearAuthToken(this@PerfilActivity)
                    goToLogin()
                }
            } catch (e: IOException) {
                Toast.makeText(this@PerfilActivity, "Error de red. Revisa tu conexión.", Toast.LENGTH_LONG).show()
            } catch (e: HttpException) {
                Toast.makeText(this@PerfilActivity, "Error del servidor. Inténtalo más tarde.", Toast.LENGTH_LONG).show()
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
