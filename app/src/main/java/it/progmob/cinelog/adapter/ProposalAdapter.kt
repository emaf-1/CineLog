package it.progmob.cinelog.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import it.progmob.cinelog.databinding.ItemProposalBinding
import it.progmob.cinelog.model.Content

class ProposalAdapter(
    private val isAdminMode: Boolean = false,
    private val onApprove: ((Content) -> Unit)? = null,
    private val onReject: ((Content) -> Unit)? = null
) : ListAdapter<Content, ProposalAdapter.ProposalViewHolder>(DiffCallback()) {

    inner class ProposalViewHolder(val binding: ItemProposalBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProposalViewHolder {
        val binding = ItemProposalBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProposalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProposalViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.content = item
        holder.binding.isAdminMode = isAdminMode
        holder.binding.executePendingBindings()

        if (item.status == "approved") {
            holder.binding.proposalStatus.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            holder.binding.proposalStatus.setTextColor(Color.parseColor("#EF6C00"))
        }

        if (isAdminMode) {
            holder.binding.btnApproveProposal.setOnClickListener { onApprove?.invoke(item) }
            holder.binding.btnRejectProposal.setOnClickListener { onReject?.invoke(item) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Content>() {
        override fun areItemsTheSame(oldItem: Content, newItem: Content) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Content, newItem: Content) =
            oldItem == newItem
    }
}