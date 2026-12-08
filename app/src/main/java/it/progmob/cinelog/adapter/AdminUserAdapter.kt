package it.progmob.cinelog.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import it.progmob.cinelog.R
import it.progmob.cinelog.databinding.ItemAdminUserBinding
import it.progmob.cinelog.model.User

class AdminUserAdapter(
    private val onToggleRole: (User) -> Unit
) : ListAdapter<User, AdminUserAdapter.UserViewHolder>(DiffCallback()) {

    inner class UserViewHolder(val binding: ItemAdminUserBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemAdminUserBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = getItem(position)
        val ctx = holder.itemView.context

        holder.binding.adminUserName.text = user.displayName.ifBlank {
            ctx.getString(R.string.default_user_name)
        }
        holder.binding.adminUserEmail.text = user.email
        holder.binding.adminUserRole.text = ctx.getString(R.string.role_format, user.role)

        when (user.role) {
            "admin" -> {
                holder.binding.adminUserRole.setTextColor(Color.parseColor("#B71C1C"))
                holder.binding.btnToggleRole.visibility = View.GONE
            }
            "critica" -> {
                holder.binding.adminUserRole.setTextColor(Color.parseColor("#1565C0"))
                holder.binding.btnToggleRole.visibility = View.VISIBLE
                holder.binding.btnToggleRole.text = ctx.getString(R.string.btn_demote_user)
                holder.binding.btnToggleRole.setOnClickListener { onToggleRole(user) }
            }
            else -> {
                holder.binding.adminUserRole.setTextColor(Color.parseColor("#2E7D32"))
                holder.binding.btnToggleRole.visibility = View.VISIBLE
                holder.binding.btnToggleRole.text = ctx.getString(R.string.btn_promote_critic)
                holder.binding.btnToggleRole.setOnClickListener { onToggleRole(user) }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User) = oldItem.uid == newItem.uid
        override fun areContentsTheSame(oldItem: User, newItem: User) = oldItem == newItem
    }
}