package it.progmob.cinelog.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import it.progmob.cinelog.R
import it.progmob.cinelog.model.Review

class ReviewAdapter(
    private val onReportClick: ((Review) -> Unit)? = null
) : ListAdapter<Review, ReviewAdapter.ReviewViewHolder>(DiffCallback()) {

    inner class ReviewViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val author: TextView = itemView.findViewById(R.id.review_author)
        val kind: TextView = itemView.findViewById(R.id.review_kind)
        val rating: TextView = itemView.findViewById(R.id.review_rating)
        val text: TextView = itemView.findViewById(R.id.review_text)
        val btnReport: TextView = itemView.findViewById(R.id.btn_report_review)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_review, parent, false)
        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        val review = getItem(position)
        holder.author.text = review.userDisplayName
        holder.kind.text = if (review.kind == "c") "Critica" else "Pubblico"
        holder.rating.text = "★ ${review.rating}/10"
        holder.text.text = review.text

        if (onReportClick != null) {
            holder.btnReport.visibility = View.VISIBLE
            holder.btnReport.text = if (review.reported) "Segnalata" else "Segnala"
            holder.btnReport.isEnabled = !review.reported
            holder.btnReport.setOnClickListener {
                onReportClick.invoke(review)
            }
        } else {
            holder.btnReport.visibility = View.GONE
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Review>() {
        override fun areItemsTheSame(oldItem: Review, newItem: Review) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Review, newItem: Review) =
            oldItem == newItem
    }
}