package com.example.sonaronoofi.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sonaronoofi.R
import com.example.sonaronoofi.databinding.ItemCartBinding
import com.example.sonaronoofi.network.CartItem
import java.util.Locale

class CartAdapter(
    private var cartItems: MutableList<CartItem>,
    private val onIncrease: (Int) -> Unit,
    private val onDecrease: (Int) -> Unit,
    private val onRemove: (Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartItems[position]
        holder.bind(item)
    }

    override fun getItemCount(): Int = cartItems.size

    fun updateItems(newItems: List<CartItem>) {
        cartItems.clear()
        cartItems.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class CartViewHolder(private val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.btnIncreaseQuantity.setOnClickListener {
                onIncrease(cartItems[adapterPosition].id)
            }
            binding.btnDecreaseQuantity.setOnClickListener {
                onDecrease(cartItems[adapterPosition].id)
            }
            binding.ibRemoveItem.setOnClickListener {
                onRemove(cartItems[adapterPosition].id)
            }
        }

        fun bind(cartItem: CartItem) {
            binding.tvCartProductName.text = cartItem.product.name
            binding.tvQuantity.text = cartItem.quantity.toString()
            binding.tvCartProductPrice.text = String.format(Locale.getDefault(), "$%.2f", cartItem.product.price)

            // Corrección: acceso a la imagen según nuevo modelo
            val imageUrl = cartItem.product.mainImage?.url?.path
            Glide.with(itemView.context)
                .load(imageUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(binding.ivCartProductImage)
        }
    }
}
