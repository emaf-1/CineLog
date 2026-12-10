package it.progmob.cinelog.ui.propose

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import it.progmob.cinelog.R
import it.progmob.cinelog.adapter.ProposalAdapter
import it.progmob.cinelog.databinding.FragmentProposeBinding

class ProposeFragment : Fragment() {

    private var _binding: FragmentProposeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProposeViewModel by viewModels()
    private lateinit var adapter: ProposalAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProposeBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val genreAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.propose_genre_options,
            android.R.layout.simple_spinner_item
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerProposeGenre.adapter = genreAdapter

        adapter = ProposalAdapter(isAdminMode = false)
        binding.rvMyProposals.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMyProposals.adapter = adapter

        viewModel.myProposals.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.tvNoProposals.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.btnSubmitProposal.setOnClickListener {
            val title = binding.etProposeTitle.text?.toString()?.trim().orEmpty()
            val release = binding.etProposeRelease.text?.toString()?.trim().orEmpty()
            val director = binding.etProposeDirector.text?.toString()?.trim().orEmpty()
            val poster = binding.etProposePoster.text?.toString()?.trim().orEmpty()
            val synopsis = binding.etProposeSynopsis.text?.toString()?.trim().orEmpty()
            val genre = binding.spinnerProposeGenre.selectedItem.toString()
            val kind = if (binding.rgProposeKind.checkedRadioButtonId == R.id.rb_kind_series) "s" else "f"

            if (title.isBlank() || release.isBlank() || director.isBlank() || synopsis.isBlank()) {
                Toast.makeText(requireContext(), R.string.toast_fill_required_fields, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSubmitProposal.isEnabled = false
            viewModel.submitProposal(title, kind, genre, release, director, poster, synopsis) { success ->
                binding.btnSubmitProposal.isEnabled = true
                if (success) {
                    binding.etProposeTitle.text?.clear()
                    binding.etProposeRelease.text?.clear()
                    binding.etProposeDirector.text?.clear()
                    binding.etProposePoster.text?.clear()
                    binding.etProposeSynopsis.text?.clear()
                    Toast.makeText(requireContext(), R.string.toast_proposal_sent, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), R.string.toast_proposal_error, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.loadMyProposals()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}