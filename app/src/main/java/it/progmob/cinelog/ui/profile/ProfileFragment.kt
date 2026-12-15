package it.progmob.cinelog.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.firebase.ui.auth.AuthUI
import it.progmob.cinelog.R
import it.progmob.cinelog.adapter.UserReviewAdapter
import it.progmob.cinelog.databinding.FragmentProfileBinding
import it.progmob.cinelog.ui.auth.WelcomeActivity

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()
    private lateinit var adapter: UserReviewAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel

        adapter = UserReviewAdapter(
            onDelete = { review ->
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.dialog_delete_review_title)
                    .setMessage(R.string.dialog_delete_review_msg)
                    .setPositiveButton(R.string.action_delete) { _, _ ->
                        viewModel.deleteReview(review)
                    }
                    .setNegativeButton(R.string.action_cancel, null)
                    .show()
            }
        )

        binding.rvUserReviews.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUserReviews.adapter = adapter

        viewModel.isGuest.observe(viewLifecycleOwner) { isGuest ->
            if (isGuest) {
                binding.profileName.text = getString(R.string.guest_mode_title)
                binding.profileEmail.text = getString(R.string.guest_mode_subtitle)
                binding.profileRole.text = getString(R.string.role_format, "guest")
                binding.rvUserReviews.visibility = View.GONE
                binding.btnLogout.text = getString(R.string.btn_login_register)
                binding.btnLogout.setOnClickListener {
                    val intent = Intent(requireContext(), WelcomeActivity::class.java).apply {
                        putExtra(WelcomeActivity.EXTRA_START_LOGIN, true)
                    }
                    startActivity(intent)
                    requireActivity().finish()
                }
            } else {
                binding.rvUserReviews.visibility = View.VISIBLE
                binding.btnLogout.text = getString(R.string.logout_button)
                binding.btnLogout.setOnClickListener {
                    AuthUI.getInstance().signOut(requireContext()).addOnCompleteListener {
                        startActivity(Intent(requireContext(), WelcomeActivity::class.java))
                        requireActivity().finish()
                    }
                }
            }
        }

        viewModel.reviews.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        viewModel.loadProfileData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}