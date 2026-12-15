package it.progmob.cinelog.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import it.progmob.cinelog.R
import it.progmob.cinelog.databinding.ItemContentBinding
import it.progmob.cinelog.model.Content

class ContentAdapter(
    private val onClick: (Content) -> Unit
) : ListAdapter<Content, ContentAdapter.ContentViewHolder>(DiffCallback()) {

    inner class ContentViewHolder(val binding: ItemContentBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContentViewHolder {
        val binding = ItemContentBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ContentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContentViewHolder, position: Int) {
        val content = getItem(position)
        holder.binding.content = content
        holder.binding.executePendingBindings()

        holder.binding.itemPoster.load(content.posterUrl.ifBlank { null }) {
            placeholder(R.drawable.ic_poster_placeholder)
            error(R.drawable.ic_poster_placeholder)
        }
        holder.itemView.setOnClickListener { onClick(content) }
    }

    class DiffCallback : DiffUtil.ItemCallback<Content>() {
        override fun areItemsTheSame(oldItem: Content, newItem: Content) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Content, newItem: Content) =
            oldItem == newItem
    }
}