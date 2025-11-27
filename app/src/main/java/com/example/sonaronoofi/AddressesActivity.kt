package com.example.sonaronoofi

import android.os.Bundle
import com.example.sonaronoofi.databinding.ActivityAddressesBinding

class AddressesActivity : BaseActivity() {

    private lateinit var binding: ActivityAddressesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddressesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Mis Direcciones"

        // Aquí irá la lógica para obtener y mostrar las direcciones del usuario
    }
}
