package it.progmob.cinelog.ui.review

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import it.progmob.cinelog.R
import it.progmob.cinelog.databinding.FragmentWriteReviewBinding

class WriteReviewFragment : Fragment() {

    private var _binding: FragmentWriteReviewBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WriteReviewViewModel by viewModels()
    private lateinit var contentId: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWriteReviewBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        contentId = arguments?.getString("contentId") ?: return

        binding.btnSubmitReview.setOnClickListener {
            viewModel.publishReview(
                contentId = contentId,
                fallbackUserName = getString(R.string.default_user_name),
                onEmptyText = {
                    Toast.makeText(requireContext(), R.string.toast_empty_review, Toast.LENGTH_SHORT).show()
                },
                onComplete = { success ->
                    if (success) {
                        Toast.makeText(requireContext(), R.string.toast_review_published, Toast.LENGTH_SHORT).show()
                        findNavController().popBackStack()
                    } else {
                        Toast.makeText(requireContext(), R.string.toast_generic_error, Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}