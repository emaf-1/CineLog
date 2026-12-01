package it.progmob.cinelog.adapter

import android.graphics.Color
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
import it.progmob.cinelog.model.Content

class ProposalAdapter(
    private val isAdminMode: Boolean = false,
    private val onApprove: ((Content) -> Unit)? = null,
    private val onReject: ((Content) -> Unit)? = null
) : ListAdapter<Content, ProposalAdapter.ProposalViewHolder>(DiffCallback()) {

    inner class ProposalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.proposal_title)
        val status: TextView = itemView.findViewById(R.id.proposal_status)
        val meta: TextView = itemView.findViewById(R.id.proposal_meta)
        val director: TextView = itemView.findViewById(R.id.proposal_director)
        val synopsis: TextView = itemView.findViewById(R.id.proposal_synopsis)
        val adminActions: LinearLayout = itemView.findViewById(R.id.admin_proposal_actions)
        val btnApprove: Button = itemView.findViewById(R.id.btn_approve_proposal)
        val btnReject: Button = itemView.findViewById(R.id.btn_reject_proposal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProposalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_proposal, parent, false)
        return ProposalViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProposalViewHolder, position: Int) {
        val item = getItem(position)
        holder.title.text = item.title
        val kindLabel = if (item.kind == "f") "Film" else "Serie TV"
        holder.meta.text = "$kindLabel · ${item.genre} · ${item.release}"
        holder.director.text = "Regia: ${item.director}"
        holder.synopsis.text = item.synopsis

        if (item.status == "approved") {
            holder.status.text = "Approvato"
            holder.status.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            holder.status.text = "In attesa"
            holder.status.setTextColor(Color.parseColor("#EF6C00"))
        }

        if (isAdminMode) {
            holder.adminActions.visibility = View.VISIBLE
            holder.btnApprove.setOnClickListener { onApprove?.invoke(item) }
            holder.btnReject.setOnClickListener { onReject?.invoke(item) }
        } else {
            holder.adminActions.visibility = View.GONE
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Content>() {
        override fun areItemsTheSame(oldItem: Content, newItem: Content) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Content, newItem: Content) =
            oldItem == newItem
    }
}