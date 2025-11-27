package com.example.sonaronoofi.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sonaronoofi.R
import com.example.sonaronoofi.databinding.ItemProductBinding
import com.example.sonaronoofi.network.Product
import java.util.Locale
const val XANO_BASE_URL_STORAGE = "https://x8ki-letl-twmt.n7.xano.io"
class ProductAdapter(
    private val products: List<Product>,
    private val onAddToCart: (Product) -> Unit,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        holder.bind(product)
    }

    override fun getItemCount(): Int = products.size

    inner class ProductViewHolder(private val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    onItemClick(products[adapterPosition])
                }
            }

            binding.btnAddToCart.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    onAddToCart(products[adapterPosition])
                }
            }
        }

        fun bind(product: Product) {
            binding.tvProductName.text = product.name
            binding.tvProductPrice.text = String.format(Locale.getDefault(), "$%.2f", product.price)

            // 1. Lógica robusta para determinar la URL final (TU CÓDIGO 'WHEN')
            val finalUrl: String? = when {
                // A. Si la URL de Xano (path) está presente, la concatenamos con la URL base
                product.mainImage?.url?.path != null -> XANO_BASE_URL_STORAGE + product.mainImage.url.path

                // B. Si la URL externa legacy (image_url) existe, la usamos directamente
                !product.image_url.isNullOrEmpty() -> product.image_url

                // C. Si no hay ninguna URL válida
                else -> null
            }

            // 2. Cargar la imagen con Glide
            Glide.with(itemView.context)
                .load(finalUrl) // Usar la URL completa y segura
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(binding.ivProductImage)
        }
    }
}
