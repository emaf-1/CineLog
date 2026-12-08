package it.progmob.cinelog.ui.propose

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import it.progmob.cinelog.R
import it.progmob.cinelog.adapter.ProposalAdapter

class ProposeFragment : Fragment() {

    private val viewModel: ProposeViewModel by viewModels()
    private lateinit var adapter: ProposalAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_propose, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etTitle = view.findViewById<TextInputEditText>(R.id.et_propose_title)
        val rgKind = view.findViewById<RadioGroup>(R.id.rg_propose_kind)
        val spinnerGenre = view.findViewById<Spinner>(R.id.spinner_propose_genre)
        val etRelease = view.findViewById<TextInputEditText>(R.id.et_propose_release)
        val etDirector = view.findViewById<TextInputEditText>(R.id.et_propose_director)
        val etPoster = view.findViewById<TextInputEditText>(R.id.et_propose_poster)
        val etSynopsis = view.findViewById<TextInputEditText>(R.id.et_propose_synopsis)
        val btnSubmit = view.findViewById<Button>(R.id.btn_submit_proposal)
        val progressBar = view.findViewById<ProgressBar>(R.id.propose_progress)
        val tvEmpty = view.findViewById<TextView>(R.id.tv_no_proposals)
        val rv = view.findViewById<RecyclerView>(R.id.rv_my_proposals)

        val genres = listOf(
            "Avventura", "Azione", "Commedia",  "Crime", "Documentario", "Dramma", "Fantascienza", "Fantasy", "Giallo", "Horror", "Sentimentale", "Storico", "Thriller"
        )
        val genreAdapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_item, genres
        )
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGenre.adapter = genreAdapter

        adapter = ProposalAdapter(isAdminMode = false)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        viewModel.myProposals.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        btnSubmit.setOnClickListener {
            val title = etTitle.text?.toString()?.trim().orEmpty()
            val release = etRelease.text?.toString()?.trim().orEmpty()
            val director = etDirector.text?.toString()?.trim().orEmpty()
            val poster = etPoster.text?.toString()?.trim().orEmpty()
            val synopsis = etSynopsis.text?.toString()?.trim().orEmpty()
            val genre = spinnerGenre.selectedItem.toString()
            val kind = if (rgKind.checkedRadioButtonId == R.id.rb_kind_series) "s" else "f"

            if (title.isBlank() || release.isBlank() || director.isBlank() || synopsis.isBlank()) {
                Toast.makeText(requireContext(), "Compila tutti i campi obbligatori (*)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSubmit.isEnabled = false
            viewModel.submitProposal(title, kind, genre, release, director, poster, synopsis) { success ->
                btnSubmit.isEnabled = true
                if (success) {
                    etTitle.text?.clear()
                    etRelease.text?.clear()
                    etDirector.text?.clear()
                    etPoster.text?.clear()
                    etSynopsis.text?.clear()
                    Toast.makeText(requireContext(), "Proposta inviata!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Errore durante l'invio", Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.loadMyProposals()
    }
}