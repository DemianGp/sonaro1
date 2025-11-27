package com.example.sonaronoofi.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.sonaronoofi.R
import com.example.sonaronoofi.databinding.ItemOrderBinding
import com.example.sonaronoofi.network.Order
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderAdapter(private val orders: List<Order>) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    override fun getItemCount(): Int = orders.size

    inner class OrderViewHolder(private val binding: ItemOrderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(order: Order) {
            binding.tvOrderId.text = order.id.toString()
            binding.tvOrderTotal.text = String.format(Locale.getDefault(), "Total: $%.2f", order.total)
            binding.tvOrderStatus.text = order.status.replaceFirstChar { it.uppercase() }

            // Formatear la fecha desde un timestamp
            try {
                val sdf = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
                val netDate = Date(order.created_at * 1000) // Multiplicar si es un timestamp de segundos
                binding.tvOrderDate.text = sdf.format(netDate)
            } catch (e: Exception) {
                binding.tvOrderDate.text = "Fecha inválida"
            }

            // Cambiar el color del estado
            val statusColor = when (order.status.lowercase()) {
                "paid" -> R.color.status_paid
                "shipped" -> R.color.status_shipped
                "delivered" -> R.color.status_delivered
                "cancelled" -> R.color.status_cancelled
                else -> R.color.status_pending
            }
            binding.tvOrderStatus.background.setTint(ContextCompat.getColor(itemView.context, statusColor))
        }
    }
}
