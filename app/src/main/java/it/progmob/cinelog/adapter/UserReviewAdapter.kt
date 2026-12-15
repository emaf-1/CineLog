package it.progmob.cinelog.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import it.progmob.cinelog.databinding.ItemUserReviewBinding
import it.progmob.cinelog.model.Review

class UserReviewAdapter(
    private val onDelete: (Review) -> Unit
) : ListAdapter<Review, UserReviewAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(val binding: ItemUserReviewBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemUserReviewBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val review = getItem(position)
        holder.binding.review = review
        holder.binding.executePendingBindings()
        holder.binding.btnDeleteReview.setOnClickListener { onDelete(review) }
    }

    class DiffCallback : DiffUtil.ItemCallback<Review>() {
        override fun areItemsTheSame(oldItem: Review, newItem: Review) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Review, newItem: Review) =
            oldItem == newItem
    }
}