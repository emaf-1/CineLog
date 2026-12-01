package it.progmob.cinelog.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import it.progmob.cinelog.R
import it.progmob.cinelog.adapter.ReviewAdapter

class DetailFragment : Fragment() {

    private val viewModel: DetailViewModel by viewModels()
    private lateinit var reviewAdapter: ReviewAdapter
    private lateinit var contentId: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        contentId = arguments?.getString("contentId") ?: return

        reviewAdapter = ReviewAdapter { review ->
            AlertDialog.Builder(requireContext())
                .setTitle("Segnala recensione")
                .setMessage("Vuoi segnalare questa recensione agli amministratori?")
                .setPositiveButton("Segnala") { _, _ ->
                    viewModel.reportReview(contentId, review.id) {
                        Toast.makeText(
                            requireContext(),
                            "Recensione segnalata",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .setNegativeButton("Annulla", null)
                .show()
        }

        val rv = view.findViewById<RecyclerView>(R.id.rv_reviews)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = reviewAdapter
        val progressBar = view.findViewById<ProgressBar>(R.id.detail_progress)

        viewModel.content.observe(viewLifecycleOwner) { content ->
            view.findViewById<TextView>(R.id.detail_title).text = content.title
            view.findViewById<TextView>(R.id.detail_meta).text =
                "${if (content.kind == "f") "Film" else "Serie TV"} · ${content.genre} · ${content.release.take(4)}"
            view.findViewById<TextView>(R.id.detail_director).text =
                "Regia: ${content.director}"
            view.findViewById<TextView>(R.id.detail_synopsis).text = content.synopsis
            view.findViewById<TextView>(R.id.detail_avg_user).text =
                "⭐ Pubblico: ${content.avgUserRating}"
            view.findViewById<TextView>(R.id.detail_avg_critic).text =
                "⭐ Critica: ${content.avgCriticRating}"
        }

        viewModel.reviews.observe(viewLifecycleOwner) { list ->
            reviewAdapter.submitList(list)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        view.findViewById<RadioGroup>(R.id.review_filter)
            .setOnCheckedChangeListener { _, checkedId ->
                val kind = when (checkedId) {
                    R.id.filter_user -> "u"
                    R.id.filter_critic -> "c"
                    else -> "all"
                }
                viewModel.setReviewKindFilter(kind, contentId)
            }

        viewModel.loadContent(contentId)
        viewModel.loadReviews(contentId)

        view.findViewById<FloatingActionButton>(R.id.fab_add_review)
            .setOnClickListener {
                val bundle = Bundle().apply { putString("contentId", contentId) }
                findNavController().navigate(R.id.action_detail_to_write_review, bundle)
            }
    }
}