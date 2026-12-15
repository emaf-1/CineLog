package it.progmob.cinelog.ui.detail

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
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
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel
        contentId = arguments?.getString("contentId") ?: return
        val isLoggedIn = FirebaseAuth.getInstance().currentUser != null

        setupToolbarMenu()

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
            //da cancellare se funzionano
            //binding.detailMeta.text = "$kindLabel · ${content.genre} · ${content.release.take(4)}"
            //binding.detailDirector.text = getString(R.string.director_format, content.director)
            //binding.detailSynopsis.text = content.synopsis
            //binding.detailAvgUser.text = getString(R.string.avg_user_format, content.avgUserRating)
            //binding.detailAvgCritic.text = getString(R.string.avg_critic_format, content.avgCriticRating)

            binding.itemPoster.load(content.posterUrl.trim().ifBlank { null }) {
                placeholder(R.drawable.ic_poster_placeholder)
                error(R.drawable.ic_poster_placeholder)
            }
        }

        viewModel.reviews.observe(viewLifecycleOwner) { list ->
            reviewAdapter.submitList(list)
        }

        viewModel.content.observe(viewLifecycleOwner) { content ->
            binding.itemPoster.load(content.posterUrl.trim().ifBlank { null }) {
                placeholder(R.drawable.ic_poster_placeholder)
                error(R.drawable.ic_poster_placeholder)
            }
        }

        viewModel.reviews.observe(viewLifecycleOwner) { list ->
            reviewAdapter.submitList(list)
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

    private fun setupToolbarMenu() {
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_detail, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_share -> {
                        shareCurrentContent()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun shareCurrentContent() {
        val content = viewModel.content.value ?: return
        val year = content.release.take(4).ifBlank { "N/D" }
        val shareText = getString(
            R.string.share_content_body,
            content.title,
            year,
            content.director,
            content.avgUserRating,
            content.avgCriticRating,
            content.synopsis
        )

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_content_subject, content.title))
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        val chooser = Intent.createChooser(sendIntent, getString(R.string.share_chooser_title))
        startActivity(chooser)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}