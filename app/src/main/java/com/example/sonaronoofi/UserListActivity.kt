package com.example.sonaronoofi

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sonaronoofi.databinding.ActivityUserListBinding
import com.example.sonaronoofi.network.ApiClient
import com.example.sonaronoofi.network.User
import com.example.sonaronoofi.ui.adapter.UserAdapter
import kotlinx.coroutines.launch

class UserListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserListBinding
    private lateinit var userAdapter: UserAdapter
    private var userList = mutableListOf<User>()
    private var authToken: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }

        authToken = SessionManager.getAuthToken(this)
        if (authToken == null) {
            Toast.makeText(this, "Sesión inválida", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupRecyclerView()
        fetchUsers()

        // Corregido: Añadir la lógica para el botón de agregar usuario
        binding.fabAddUser.setOnClickListener {
            val intent = Intent(this, AddUserActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter(userList) { user ->
            handleDelete(user)
        }
        binding.rvUsers.apply {
            layoutManager = LinearLayoutManager(this@UserListActivity)
            adapter = userAdapter
        }
    }

    private fun fetchUsers() {
        lifecycleScope.launch {
            try {
                val response = ApiClient.authService.getAllUsers("Bearer $authToken")
                if (response.isSuccessful) {
                    response.body()?.let {
                        android.util.Log.d("USER_LIST_DEBUG", "Items received: ${it.size}")
                        userList.addAll(it)
                        userAdapter.notifyDataSetChanged()
                    }
                } else {
                    Toast.makeText(this@UserListActivity, "Error al cargar usuarios", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@UserListActivity, "Error de red: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    private fun handleDelete(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Eliminación")
            .setMessage("¿Estás seguro de que quieres eliminar al usuario '${user.name}'?")
            .setPositiveButton("Eliminar") { _, _ ->
                // Lógica para eliminar el usuario (requiere un endpoint en la API)
                Toast.makeText(this, "Endpoint de eliminar no implementado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
