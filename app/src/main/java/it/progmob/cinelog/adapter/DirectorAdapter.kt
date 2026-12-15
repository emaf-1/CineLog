package it.progmob.cinelog.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import it.progmob.cinelog.R
import it.progmob.cinelog.databinding.ItemDirectorBinding

data class DirectorSummary(
    val name: String,
    val titlesCount: Int
)

class DirectorAdapter(
    private val onDirectorClick: (DirectorSummary) -> Unit
) : ListAdapter<DirectorSummary, DirectorAdapter.DirectorViewHolder>(DiffCallback()) {

    inner class DirectorViewHolder(val binding: ItemDirectorBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DirectorViewHolder {
        val binding = ItemDirectorBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DirectorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DirectorViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.director = item
        holder.binding.executePendingBindings()

        holder.binding.directorCount.text = holder.itemView.context.resources.getQuantityString(
            R.plurals.director_titles_count,
            item.titlesCount,
            item.titlesCount
        )
        holder.itemView.setOnClickListener { onDirectorClick(item) }
    }

    class DiffCallback : DiffUtil.ItemCallback<DirectorSummary>() {
        override fun areItemsTheSame(oldItem: DirectorSummary, newItem: DirectorSummary) =
            oldItem.name.equals(newItem.name, ignoreCase = true)
        override fun areContentsTheSame(oldItem: DirectorSummary, newItem: DirectorSummary) =
            oldItem == newItem
    }
}