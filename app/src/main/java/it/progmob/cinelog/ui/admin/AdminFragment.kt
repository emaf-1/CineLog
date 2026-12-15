package it.progmob.cinelog.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import it.progmob.cinelog.R
import it.progmob.cinelog.adapter.AdminReviewAdapter
import it.progmob.cinelog.adapter.AdminUserAdapter
import it.progmob.cinelog.adapter.ProposalAdapter
import it.progmob.cinelog.databinding.FragmentAdminBinding

class AdminFragment : Fragment() {

    private var _binding: FragmentAdminBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AdminViewModel by viewModels()

    private lateinit var proposalAdapter: ProposalAdapter
    private lateinit var reportedAdapter: AdminReviewAdapter
    private lateinit var hiddenAdapter: AdminReviewAdapter
    private lateinit var userAdapter: AdminUserAdapter

    private var currentTab = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel
        binding.rvAdmin.layoutManager = LinearLayoutManager(requireContext())

        proposalAdapter = ProposalAdapter(
            isAdminMode = true,
            onApprove = { content ->
                viewModel.approveProposal(content) {
                    Toast.makeText(requireContext(), R.string.toast_proposal_approved, Toast.LENGTH_SHORT).show()
                }
            },
            onReject = { content ->
                viewModel.rejectProposal(content) {
                    Toast.makeText(requireContext(), R.string.toast_proposal_rejected, Toast.LENGTH_SHORT).show()
                }
            }
        )

        reportedAdapter = AdminReviewAdapter(
            isHiddenTab = false,
            onHide = { review ->
                viewModel.hideReview(review) {
                    Toast.makeText(requireContext(), R.string.toast_review_hidden, Toast.LENGTH_SHORT).show()
                }
            },
            onIgnore = { review ->
                viewModel.ignoreReport(review) {
                    Toast.makeText(requireContext(), R.string.toast_report_ignored, Toast.LENGTH_SHORT).show()
                }
            }
        )

        hiddenAdapter = AdminReviewAdapter(
            isHiddenTab = true,
            onRestore = { review ->
                viewModel.restoreReview(review) {
                    Toast.makeText(requireContext(), R.string.toast_review_restored, Toast.LENGTH_SHORT).show()
                }
            }
        )

        userAdapter = AdminUserAdapter { user ->
            viewModel.toggleUserRole(user) { newRole ->
                Toast.makeText(
                    requireContext(),
                    getString(R.string.toast_role_updated, user.displayName, newRole),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.adminProgress.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.pendingProposals.observe(viewLifecycleOwner) { list ->
            if (currentTab == 0) {
                proposalAdapter.submitList(list)
                binding.tvAdminEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        viewModel.reportedReviews.observe(viewLifecycleOwner) { list ->
            if (currentTab == 1) {
                reportedAdapter.submitList(list)
                binding.tvAdminEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        viewModel.hiddenReviews.observe(viewLifecycleOwner) { list ->
            if (currentTab == 2) {
                hiddenAdapter.submitList(list)
                binding.tvAdminEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        viewModel.users.observe(viewLifecycleOwner) { list ->
            if (currentTab == 3) {
                userAdapter.submitList(list)
                binding.tvAdminEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        binding.adminTabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                currentTab = tab.position
                binding.tvAdminEmpty.visibility = View.GONE
                when (currentTab) {
                    0 -> {
                        binding.rvAdmin.adapter = proposalAdapter
                        viewModel.loadPendingProposals()
                    }
                    1 -> {
                        binding.rvAdmin.adapter = reportedAdapter
                        viewModel.loadReportedReviews()
                    }
                    2 -> {
                        binding.rvAdmin.adapter = hiddenAdapter
                        viewModel.loadHiddenReviews()
                    }
                    3 -> {
                        binding.rvAdmin.adapter = userAdapter
                        viewModel.loadUsers()
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        binding.rvAdmin.adapter = proposalAdapter
        viewModel.loadPendingProposals()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}