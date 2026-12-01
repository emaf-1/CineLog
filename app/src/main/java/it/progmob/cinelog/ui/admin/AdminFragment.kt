package it.progmob.cinelog.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import it.progmob.cinelog.R
import it.progmob.cinelog.adapter.AdminReviewAdapter
import it.progmob.cinelog.adapter.ProposalAdapter

class AdminFragment : Fragment() {

    private val viewModel: AdminViewModel by viewModels()

    private lateinit var proposalAdapter: ProposalAdapter
    private lateinit var reportedAdapter: AdminReviewAdapter
    private lateinit var hiddenAdapter: AdminReviewAdapter

    private var currentTab = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_admin, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tabLayout = view.findViewById<TabLayout>(R.id.admin_tab_layout)
        val progressBar = view.findViewById<ProgressBar>(R.id.admin_progress)
        val tvEmpty = view.findViewById<TextView>(R.id.tv_admin_empty)
        val rv = view.findViewById<RecyclerView>(R.id.rv_admin)
        rv.layoutManager = LinearLayoutManager(requireContext())

        proposalAdapter = ProposalAdapter(
            isAdminMode = true,
            onApprove = { content ->
                viewModel.approveProposal(content) {
                    Toast.makeText(requireContext(), "Contenuto approvato e pubblicato", Toast.LENGTH_SHORT).show()
                }
            },
            onReject = { content ->
                viewModel.rejectProposal(content) {
                    Toast.makeText(requireContext(), "Proposta rifiutata ed eliminata", Toast.LENGTH_SHORT).show()
                }
            }
        )

        reportedAdapter = AdminReviewAdapter(
            isHiddenTab = false,
            onHide = { review ->
                viewModel.hideReview(review) {
                    Toast.makeText(requireContext(), "Recensione nascosta", Toast.LENGTH_SHORT).show()
                }
            },
            onIgnore = { review ->
                viewModel.ignoreReport(review) {
                    Toast.makeText(requireContext(), "Segnalazione ignorata", Toast.LENGTH_SHORT).show()
                }
            }
        )

        hiddenAdapter = AdminReviewAdapter(
            isHiddenTab = true,
            onRestore = { review ->
                viewModel.restoreReview(review) {
                    Toast.makeText(requireContext(), "Recensione ripristinata", Toast.LENGTH_SHORT).show()
                }
            }
        )

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.pendingProposals.observe(viewLifecycleOwner) { list ->
            if (currentTab == 0) {
                proposalAdapter.submitList(list)
                tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        viewModel.reportedReviews.observe(viewLifecycleOwner) { list ->
            if (currentTab == 1) {
                reportedAdapter.submitList(list)
                tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        viewModel.hiddenReviews.observe(viewLifecycleOwner) { list ->
            if (currentTab == 2) {
                hiddenAdapter.submitList(list)
                tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                currentTab = tab.position
                tvEmpty.visibility = View.GONE
                when (currentTab) {
                    0 -> {
                        rv.adapter = proposalAdapter
                        viewModel.loadPendingProposals()
                    }
                    1 -> {
                        rv.adapter = reportedAdapter
                        viewModel.loadReportedReviews()
                    }
                    2 -> {
                        rv.adapter = hiddenAdapter
                        viewModel.loadHiddenReviews()
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        // Caricamento iniziale tab 0 (Proposte)
        rv.adapter = proposalAdapter
        viewModel.loadPendingProposals()
    }
}