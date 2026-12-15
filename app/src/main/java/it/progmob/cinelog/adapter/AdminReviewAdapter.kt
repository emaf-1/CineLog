package it.progmob.cinelog.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import it.progmob.cinelog.R
import it.progmob.cinelog.databinding.ItemAdminReviewBinding
import it.progmob.cinelog.model.Review

class AdminReviewAdapter(
    private val isHiddenTab: Boolean,
    private val onHide: ((Review) -> Unit)? = null,
    private val onIgnore: ((Review) -> Unit)? = null,
    private val onRestore: ((Review) -> Unit)? = null
) : ListAdapter<Review, AdminReviewAdapter.AdminReviewViewHolder>(DiffCallback()) {

    inner class AdminReviewViewHolder(val binding: ItemAdminReviewBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminReviewViewHolder {
        val binding = ItemAdminReviewBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AdminReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminReviewViewHolder, position: Int) {
        val review = getItem(position)
        val ctx = holder.itemView.context

        holder.binding.review = review
        holder.binding.isHiddenTab = isHiddenTab
        holder.binding.executePendingBindings()

        val title = review.contentTitle.ifBlank {
            ctx.getString(R.string.admin_review_id_fallback, review.contentId)
        }
        holder.binding.adminReviewContent.text =
            ctx.getString(R.string.admin_review_title_format, title, review.rating)

        if (isHiddenTab) {
            holder.binding.btnRestoreReview.setOnClickListener { onRestore?.invoke(review) }
        } else {
            holder.binding.btnIgnoreReport.setOnClickListener { onIgnore?.invoke(review) }
            holder.binding.btnHideReview.setOnClickListener { onHide?.invoke(review) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Review>() {
        override fun areItemsTheSame(oldItem: Review, newItem: Review) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Review, newItem: Review) =
            oldItem == newItem
    }
}