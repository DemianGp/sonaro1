package com.example.sonaronoofi

import android.os.Bundle
import android.widget.Toast // <-- IMPORT FALTANTE
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope // <-- IMPORT FALTANTE
import com.example.sonaronoofi.databinding.ActivityAddUserBinding
import com.example.sonaronoofi.network.ApiClient // <-- IMPORT FALTANTE
import com.example.sonaronoofi.network.SignUpRequest // <-- IMPORT FALTANTE
import kotlinx.coroutines.launch // <-- IMPORT FALTANTE

class AddUserActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddUserBinding // <-- CORRECCIÓN: Declarar binding aquí

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Aquí comienza la lógica para crear el nuevo usuario
        binding.btnCreateUser.setOnClickListener {
            handleCreateUser()
        }
    }

    // Función para manejar la creación y la llamada a la API
    private fun handleCreateUser() {
        // ... (Tu código de Inputs es correcto) ...
        val name = binding.etUserName.text.toString().trim()
        val email = binding.etUserEmail.text.toString().trim()
        val password = binding.etUserPassword.text.toString()
        val isAdmin = binding.switchAdminRole.isChecked

        // ... (Validación) ...

        // 1. Determinar el rol basado en el switch
        val userRole = if (isAdmin) "admin" else "member"

        // 2. Crear el objeto de solicitud (Línea 36)
        val request = SignUpRequest(name, email, password, userRole)

        val authToken = SessionManager.getAuthToken(this) // <-- CORRECCIÓN: 'this' es el contexto

        if (authToken == null) {
            Toast.makeText(this, "Sesión de administrador inválida.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch { // <-- CORRECCIÓN: Ya está importado
            try {
                // 1. Crear el objeto de solicitud (no redundante)
                // Usamos la 'request' creada en la línea 36

                // 2. Llamada a la API (Línea 45)
                val response = ApiClient.authService.signup(request)

                if (response.isSuccessful) {
                    // LÍNEA 59 (Éxito)
                    Toast.makeText(this@AddUserActivity, "Usuario creado con éxito.", Toast.LENGTH_LONG).show()
                    finish()
                    // ...
                } else {
                    // LÍNEA 63 (Error de API)
                    Toast.makeText(this@AddUserActivity, "Error: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                // LÍNEA 66 (Error de red/catch)
                Toast.makeText(this@AddUserActivity, "Error de red: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}

