package com.example.sonaronoofi.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sonaronoofi.databinding.ItemUserBinding
import com.example.sonaronoofi.network.User

class UserAdapter(
    private val users: List<User>,
    private val onDelete: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(users[position])
    }

    override fun getItemCount(): Int = users.size

    inner class UserViewHolder(private val binding: ItemUserBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.btnDeleteUser.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) {
                    onDelete(users[adapterPosition])
                }
            }
        }

        fun bind(user: User) {
            binding.tvUserName.text = user.name
            binding.tvUserEmail.text = user.email
            binding.chipUserRole.text = user.role?.replaceFirstChar { it.uppercase() } ?: "N/A"
        }
    }
}
