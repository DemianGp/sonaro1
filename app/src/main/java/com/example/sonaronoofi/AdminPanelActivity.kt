package com.example.sonaronoofi

import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sonaronoofi.databinding.ActivityAdminPanelBinding
import com.example.sonaronoofi.network.ApiClient
import com.example.sonaronoofi.network.Product
import com.example.sonaronoofi.ui.adapter.AdminProductAdapter
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class AdminPanelActivity : BaseActivity() {

    private lateinit var binding: ActivityAdminPanelBinding
    private var authToken: String? = null
    private var selectedImageUris = mutableListOf<Uri>()
    private lateinit var adminProductAdapter: AdminProductAdapter
    private var productList = mutableListOf<Product>()
    private var editingProduct: Product? = null

    private val selectImagesLauncher = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            selectedImageUris.clear()
            selectedImageUris.addAll(uris)
            binding.ivImagePreview.setImageURI(selectedImageUris.first())
            Toast.makeText(this, "${selectedImageUris.size} imágenes seleccionadas", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminPanelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Panel de Administración"
        authToken = SessionManager.getAuthToken(this)
        if (authToken == null) {
            Toast.makeText(this, "Sesión inválida", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupRecyclerView()
        setupClickListeners()
        fetchProducts()
    }

    private fun setupRecyclerView() {
        adminProductAdapter = AdminProductAdapter(
            productList,
            onEdit = { product -> handleEdit(product) },
            onDelete = { product -> handleDelete(product) }
        )
        binding.rvAdminProducts.apply {
            layoutManager = LinearLayoutManager(this@AdminPanelActivity)
            adapter = adminProductAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnSelectImage.setOnClickListener { 
            selectImagesLauncher.launch("image/*")
        }
        binding.btnPerformAddOrUpdate.setOnClickListener { handleAddOrUpdateProduct() }
    }

    private fun fetchProducts() {
        lifecycleScope.launch {
            try {
                val response = ApiClient.productService.getProducts("Bearer $authToken")
                if (response.isSuccessful) {
                    response.body()?.let {
                        productList.clear()
                        productList.addAll(it)
                        adminProductAdapter.notifyDataSetChanged()
                    }
                } else {
                    Toast.makeText(this@AdminPanelActivity, "Error al cargar los productos", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AdminPanelActivity, "Error de red: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun handleAddOrUpdateProduct() {
        if (editingProduct == null) {
            handleAddProduct()
        } else {
            handleUpdateProduct(editingProduct!!)
        }
    }

    private fun handleAddProduct() {
        val name = binding.etAddName.text.toString().trim()
        val description = binding.etAddDescription.text.toString().trim()
        val price = binding.etAddPrice.text.toString().toDoubleOrNull()
        val stock = binding.etAddStock.text.toString().toIntOrNull()
        val brand = binding.etAddBrand.text.toString().trim()
        val category = binding.etAddCategory.text.toString().trim()

        if (name.isEmpty() || description.isEmpty() || price == null || stock == null || selectedImageUris.isEmpty()) {
            Toast.makeText(this, "Por favor, rellena todos los campos y selecciona al menos una imagen", Toast.LENGTH_SHORT).show()
            return
        }

        val newProduct = Product(
            id = 0,
            created_at = null,
            name = name,
            description = description,
            price = price!!,
            stock = stock!!,
            brand = brand,
            category = category,
            // CAMPOS FALTANTES QUE CAUSAN EL ERROR "MISSING PARAM":
            subcategory = null, // <--- Debe estar aquí
            model = null,      // <--- Debe estar aquí
            color = null,      // <--- Debe estar aquí
            image_url = null,  // <--- Debe estar aquí
            mainImage = null   // <--- Debe estar aquí
        )

        lifecycleScope.launch {
            try {
                val response = ApiClient.productService.createProduct("Bearer $authToken", newProduct)
                if (response.isSuccessful && response.body() != null) {
                    val createdProduct = response.body()!!
                    Toast.makeText(this@AdminPanelActivity, "Producto '${createdProduct.name}' creado", Toast.LENGTH_SHORT).show()
                    uploadImagesForProduct(createdProduct.id)
                } else {
                    Toast.makeText(this@AdminPanelActivity, "Error al crear: ${response.errorBody()?.string()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AdminPanelActivity, "Error de red: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun handleUpdateProduct(productToUpdate: Product) {
        val name = binding.etAddName.text.toString().trim()
        val description = binding.etAddDescription.text.toString().trim()
        val price = binding.etAddPrice.text.toString().toDoubleOrNull()
        val stock = binding.etAddStock.text.toString().toIntOrNull()
        val brand = binding.etAddBrand.text.toString().trim()
        val category = binding.etAddCategory.text.toString().trim()

        val updatedProduct = Product(
            id = productToUpdate.id,
            created_at = productToUpdate.created_at,
            name = name, // <-- Usa el Input del formulario
            description = description,
            price = price ?: productToUpdate.price, // <-- Actualiza si hay un nuevo valor
            stock = stock ?: productToUpdate.stock,
            brand = brand,
            category = category,
            subcategory = productToUpdate.subcategory, // <-- Copia el valor original
            model = productToUpdate.model,
            color = productToUpdate.color,
            image_url = productToUpdate.image_url,
            mainImage = productToUpdate.mainImage // <-- Copia la imagen original de Xano
        )

        lifecycleScope.launch {
            try {
                val response = ApiClient.productService.updateProduct("Bearer $authToken", updatedProduct.id, updatedProduct)
                if (response.isSuccessful) {
                    Toast.makeText(this@AdminPanelActivity, "Producto actualizado", Toast.LENGTH_SHORT).show()
                    if (selectedImageUris.isNotEmpty()) {
                        uploadImagesForProduct(updatedProduct.id)
                    } else {
                        fetchProducts()
                        clearAddForm()
                    }
                } else {
                    Toast.makeText(this@AdminPanelActivity, "Error al actualizar: ${response.errorBody()?.string()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AdminPanelActivity, "Error de red: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun uploadImagesForProduct(productId: Int) {
        lifecycleScope.launch {
            val uploadTasks = selectedImageUris.map { uri ->
                async {
                    // Usamos contentResolver.openInputStream para acceder a los datos binarios
                    contentResolver.openInputStream(uri)?.use { inputStream ->
                        // 1. Obtener el nombre del archivo (simplificado para el envío Multipart)
                        val fileName = "image_${System.currentTimeMillis()}.jpg"

                        // 2. Crear el RequestBody a partir de los bytes
                        val requestBody = inputStream.readBytes().toRequestBody("image/jpeg".toMediaTypeOrNull())

                        // 3. Crear la parte Multipart con el nombre del archivo
                        val body = MultipartBody.Part.createFormData("image", fileName, requestBody)

                        // 4. Crear la parte Multipart para el ID del producto
                        val productIdBody = productId.toString().toRequestBody("text/plain".toMediaTypeOrNull())

                        // 5. Enviar a Xano
                        try {
                            return@async ApiClient.imageService.uploadImage("Bearer $authToken", body, productIdBody)
                        } catch (e: Exception) {
                            return@async null // Retorna null en caso de fallo de red/API
                        }
                    }
                    return@async null // Retorna null si el InputStream es nulo
                }
            }

            val results = awaitAll(*uploadTasks.toTypedArray())

            val successfulUploads = results.count { it != null && it.isSuccessful }
            Toast.makeText(this@AdminPanelActivity, "$successfulUploads imágenes subidas con éxito", Toast.LENGTH_LONG).show()

            // Refrescar y limpiar
            fetchProducts()
            clearAddForm()
        }
    }



    private fun handleEdit(product: Product) {
        editingProduct = product
        binding.etAddName.setText(product.name)
        binding.etAddDescription.setText(product.description)
        binding.etAddPrice.setText(product.price.toString())
        binding.etAddStock.setText(product.stock.toString())
        binding.etAddBrand.setText(product.brand)
        binding.etAddCategory.setText(product.category)
        binding.btnPerformAddOrUpdate.text = "Modificar Producto"
    }

    private fun handleDelete(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Eliminación")
            .setMessage("¿Estás seguro de que quieres eliminar el producto '${product.name}'? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                performDelete(product.id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun performDelete(productId: Int) {
        lifecycleScope.launch {
            try {
                val response = ApiClient.productService.deleteProduct("Bearer $authToken", productId)
                if (response.isSuccessful) {
                    Toast.makeText(this@AdminPanelActivity, "Producto eliminado", Toast.LENGTH_LONG).show()
                    fetchProducts()
                } else {
                    Toast.makeText(this@AdminPanelActivity, "Error al eliminar: ${response.code()} - ${response.message()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AdminPanelActivity, "Error de red: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun clearAddForm() {
        editingProduct = null
        binding.etAddName.text?.clear()
        binding.etAddDescription.text?.clear()
        binding.etAddPrice.text?.clear()
        binding.etAddStock.text?.clear()
        binding.etAddBrand.text?.clear()
        binding.etAddCategory.text?.clear()
        binding.ivImagePreview.setImageURI(null)
        selectedImageUris.clear()
        binding.btnPerformAddOrUpdate.text = "Crear Producto"
    }
}
