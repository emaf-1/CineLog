package it.progmob.cinelog.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.firebase.ui.auth.AuthUI
import it.progmob.cinelog.R
import it.progmob.cinelog.adapter.UserReviewAdapter
import it.progmob.cinelog.ui.auth.WelcomeActivity

class ProfileFragment : Fragment() {

    private val viewModel: ProfileViewModel by viewModels()
    private lateinit var adapter: UserReviewAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Adapter recensioni
        adapter = UserReviewAdapter(
            onEdit = { review ->
                // navigazione a edit — la aggiungiamo dopo
                Toast.makeText(requireContext(), "Modifica in arrivo", Toast.LENGTH_SHORT).show()
            },
            onDelete = { review ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Elimina recensione")
                    .setMessage("Sei sicuro di voler eliminare questa recensione?")
                    .setPositiveButton("Elimina") { _, _ ->
                        viewModel.deleteReview(review) {
                            viewModel.loadUserReviews()
                        }
                    }
                    .setNegativeButton("Annulla", null)
                    .show()
            }
        )

        val rv = view.findViewById<RecyclerView>(R.id.rv_user_reviews)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        // Osserva utente
        viewModel.user.observe(viewLifecycleOwner) { user ->
            view.findViewById<TextView>(R.id.profile_name).text = user.displayName
            view.findViewById<TextView>(R.id.profile_email).text = user.email
            view.findViewById<TextView>(R.id.profile_role).text = "Ruolo: ${user.role}"
        }

        // Osserva recensioni
        viewModel.reviews.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        // Logout
        view.findViewById<Button>(R.id.btn_logout).setOnClickListener {
            AuthUI.getInstance().signOut(requireContext()).addOnCompleteListener {
                startActivity(Intent(requireContext(), WelcomeActivity::class.java))
                requireActivity().finish()
            }
        }

        viewModel.loadUser()
        viewModel.loadUserReviews()
    }
}