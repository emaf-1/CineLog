package it.progmob.cinelog.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import coil.load
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import it.progmob.cinelog.R
import it.progmob.cinelog.adapter.ReviewAdapter
import it.progmob.cinelog.databinding.FragmentDetailBinding

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DetailViewModel by viewModels()
    private lateinit var reviewAdapter: ReviewAdapter
    private lateinit var contentId: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        contentId = arguments?.getString("contentId") ?: return
        val isLoggedIn = FirebaseAuth.getInstance().currentUser != null

        reviewAdapter = ReviewAdapter(
            onReportClick = if (isLoggedIn) {
                { review ->
                    AlertDialog.Builder(requireContext())
                        .setTitle(R.string.dialog_report_title)
                        .setMessage(R.string.dialog_report_msg)
                        .setPositiveButton(R.string.action_report) { _, _ ->
                            viewModel.reportReview(contentId, review.id) {
                                Toast.makeText(
                                    requireContext(),
                                    R.string.toast_review_reported,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                        .setNegativeButton(R.string.action_cancel, null)
                        .show()
                }
            } else {
                null
            }
        )

        binding.rvReviews.layoutManager = LinearLayoutManager(requireContext())
        binding.rvReviews.adapter = reviewAdapter

        viewModel.content.observe(viewLifecycleOwner) { content ->
            binding.detailTitle.text = content.title
            val kindLabel = if (content.kind == "f") {
                getString(R.string.kind_film)
            } else {
                getString(R.string.kind_series)
            }
            binding.detailMeta.text = "$kindLabel · ${content.genre} · ${content.release.take(4)}"
            binding.detailDirector.text = getString(R.string.director_format, content.director)
            binding.detailSynopsis.text = content.synopsis
            binding.detailAvgUser.text = getString(R.string.avg_user_format, content.avgUserRating)
            binding.detailAvgCritic.text =
                getString(R.string.avg_critic_format, content.avgCriticRating)

            binding.itemPoster.load(content.posterUrl.trim().ifEmpty { null }) {
                placeholder(R.drawable.ic_launcher_background)
                error(R.drawable.ic_launcher_background)
            }
        }
        viewModel.reviews.observe(viewLifecycleOwner) { list ->
            reviewAdapter.submitList(list)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.detailProgress.visibility = if (loading) View.VISIBLE else View.GONE
        }

        binding.reviewFilter.setOnCheckedChangeListener { _, checkedId ->
            val kind = when (checkedId) {
                R.id.filter_user -> "u"
                R.id.filter_critic -> "c"
                else -> "all"
            }
            viewModel.setReviewKindFilter(kind, contentId)
        }

        binding.fabAddReview.visibility = if (isLoggedIn) View.VISIBLE else View.GONE
        binding.fabAddReview.setOnClickListener {
            val bundle = Bundle().apply { putString("contentId", contentId) }
            findNavController().navigate(R.id.action_detail_to_write_review, bundle)
        }

        viewModel.loadContent(contentId)
        viewModel.loadReviews(contentId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


