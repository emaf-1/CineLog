package it.progmob.cinelog.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import it.progmob.cinelog.R
import it.progmob.cinelog.adapter.ContentAdapter
import it.progmob.cinelog.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var adapter: ContentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ContentAdapter { content ->
            val bundle = Bundle().apply {
                putString("contentId", content.id)
            }
            findNavController().navigate(R.id.action_home_to_detail, bundle)
        }

        binding.rvContents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvContents.adapter = adapter

        viewModel.contents.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setSearch(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearch(newText.orEmpty())
                return true
            }
        })

        val kindAdapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.home_kind_options,
            android.R.layout.simple_spinner_item
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerKind.adapter = kindAdapter
        binding.spinnerKind.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, v: View?, pos: Int, id: Long) {
                val kind = when (pos) {
                    1 -> "f"
                    2 -> "s"
                    else -> "all"
                }
                viewModel.setKindFilter(kind)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        val genreOptions = resources.getStringArray(R.array.home_genre_options)
        val genreAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            genreOptions
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerGenre.adapter = genreAdapter
        binding.spinnerGenre.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, v: View?, pos: Int, id: Long) {
                val genre = if (pos == 0) "all" else genreOptions[pos]
                viewModel.setGenreFilter(genre)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        viewModel.loadContents()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}