package it.progmob.cinelog.ui.directors

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import it.progmob.cinelog.R
import it.progmob.cinelog.adapter.DirectorAdapter
import it.progmob.cinelog.databinding.FragmentDirectorsBinding

class DirectorsFragment : Fragment() {

    private var _binding: FragmentDirectorsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DirectorsViewModel by viewModels()
    private lateinit var adapter: DirectorAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDirectorsBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = DirectorAdapter { director ->
            val bundle = Bundle().apply {
                putString("directorName", director.name)
            }
            findNavController().navigate(R.id.action_directors_to_director_contents, bundle)
        }

        binding.rvDirectors.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDirectors.adapter = adapter

        viewModel.directors.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.tvDirectorsEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.searchDirectors.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setSearch(query.orEmpty())
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearch(newText.orEmpty())
                return true
            }
        })

        viewModel.loadDirectors()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}