package it.progmob.cinelog.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import it.progmob.cinelog.R
import it.progmob.cinelog.model.Review

class UserReviewAdapter(
    private val onEdit: (Review) -> Unit,
    private val onDelete: (Review) -> Unit
) : ListAdapter<Review, UserReviewAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val contentId: TextView = itemView.findViewById(R.id.user_review_content)
        val rating: TextView = itemView.findViewById(R.id.user_review_rating)
        val text: TextView = itemView.findViewById(R.id.user_review_text)
        val btnEdit: ImageButton = itemView.findViewById(R.id.btn_edit_review)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_review)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user_review, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val review = getItem(position)
        holder.contentId.text = review.contentTitle.ifEmpty { review.contentId }
        holder.rating.text = "★ ${review.rating}/10"
        holder.text.text = review.text
        holder.btnEdit.setOnClickListener { onEdit(review) }
        holder.btnDelete.setOnClickListener { onDelete(review) }
    }

    class DiffCallback : DiffUtil.ItemCallback<Review>() {
        override fun areItemsTheSame(oldItem: Review, newItem: Review) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Review, newItem: Review) =
            oldItem == newItem
    }
}