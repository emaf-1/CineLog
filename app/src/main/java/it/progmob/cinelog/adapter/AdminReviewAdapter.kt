package it.progmob.cinelog.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import it.progmob.cinelog.R
import it.progmob.cinelog.model.Review

class AdminReviewAdapter(
    private val isHiddenTab: Boolean,
    private val onHide: ((Review) -> Unit)? = null,
    private val onIgnore: ((Review) -> Unit)? = null,
    private val onRestore: ((Review) -> Unit)? = null
) : ListAdapter<Review, AdminReviewAdapter.AdminReviewViewHolder>(DiffCallback()) {

    inner class AdminReviewViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val content: TextView = itemView.findViewById(R.id.admin_review_content)
        val author: TextView = itemView.findViewById(R.id.admin_review_author)
        val text: TextView = itemView.findViewById(R.id.admin_review_text)
        val reportedActions: LinearLayout = itemView.findViewById(R.id.layout_reported_actions)
        val hiddenActions: LinearLayout = itemView.findViewById(R.id.layout_hidden_actions)
        val btnIgnore: Button = itemView.findViewById(R.id.btn_ignore_report)
        val btnHide: Button = itemView.findViewById(R.id.btn_hide_review)
        val btnRestore: Button = itemView.findViewById(R.id.btn_restore_review)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminReviewViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_review, parent, false)
        return AdminReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminReviewViewHolder, position: Int) {
        val review = getItem(position)
        val title = review.contentTitle.ifBlank { "ID Film: ${review.contentId}" }
        holder.content.text = "$title · ★ ${review.rating}/10"
        holder.author.text = "Utente: ${review.userDisplayName} (${review.userId})"
        holder.text.text = review.text

        if (isHiddenTab) {
            holder.reportedActions.visibility = View.GONE
            holder.hiddenActions.visibility = View.VISIBLE
            holder.btnRestore.setOnClickListener { onRestore?.invoke(review) }
        } else {
            holder.reportedActions.visibility = View.VISIBLE
            holder.hiddenActions.visibility = View.GONE
            holder.btnIgnore.setOnClickListener { onIgnore?.invoke(review) }
            holder.btnHide.setOnClickListener { onHide?.invoke(review) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Review>() {
        override fun areItemsTheSame(oldItem: Review, newItem: Review) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Review, newItem: Review) =
            oldItem == newItem
    }
}