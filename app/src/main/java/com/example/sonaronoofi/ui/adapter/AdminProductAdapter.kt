package com.example.sonaronoofi.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sonaronoofi.R
import com.example.sonaronoofi.databinding.ItemAdminProductBinding
import com.example.sonaronoofi.network.Product

class AdminProductAdapter(
    private val products: List<Product>,
    private val onEdit: (Product) -> Unit,
    private val onDelete: (Product) -> Unit
) : RecyclerView.Adapter<AdminProductAdapter.AdminProductViewHolder>() {
    companion object {
        const val XANO_BASE_URL_STORAGE = "https://x8ki-letl-twmt.n7.xano.io"
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminProductViewHolder {
        val binding = ItemAdminProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AdminProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    inner class AdminProductViewHolder(private val binding: ItemAdminProductBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.btnEditProduct.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    onEdit(products[adapterPosition])
                }
            }
            binding.btnDeleteProduct.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    onDelete(products[adapterPosition])
                }
            }
        }

        fun bind(product: Product) {
            binding.tvProductAdminName.text = product.name
            binding.tvProductAdminStock.text = "Stock: ${product.stock}"

            // 1. OBTENER LAS DOS POSIBLES FUENTES
            val xanoPath = product.mainImage?.url?.path  // El path relativo de Xano
            val externalUrl = product.image_url          // La URL https://... de tus datos importados

            // 2. CONSTRUIR LA URL FINAL CON LA LÓGICA 'WHEN'
            val finalImageUrl: String? = when {
                // PRIORIDAD A: Si la URL externa absoluta (de los datos importados) existe, usarla.
                !externalUrl.isNullOrEmpty() -> externalUrl

                // PRIORIDAD B: Si el path relativo de Xano existe (para productos nuevos), construirla.
                xanoPath != null -> AdminProductAdapter.XANO_BASE_URL_STORAGE + xanoPath

                // Si no hay ninguna de las anteriores, la URL es nula.
                else -> null
            }

            // 3. CARGA DE GLIDE
            Glide.with(itemView.context)
                .load(finalImageUrl) // Carga la URL que esté disponible (externa o construida)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(binding.ivProductAdminImage)
        }

    }
}
