package it.progmob.cinelog.ui.directors

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import it.progmob.cinelog.R
import it.progmob.cinelog.adapter.ContentAdapter
import it.progmob.cinelog.databinding.FragmentDirectorContentsBinding

class DirectorContentsFragment : Fragment() {

    private var _binding: FragmentDirectorContentsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DirectorsViewModel by viewModels()
    private lateinit var adapter: ContentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDirectorContentsBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val directorName = arguments?.getString("directorName").orEmpty()
        binding.tvDirectorHeader.text = getString(R.string.director_filmography_title, directorName)

        adapter = ContentAdapter { content ->
            val bundle = Bundle().apply {
                putString("contentId", content.id)
            }
            findNavController().navigate(R.id.action_director_contents_to_detail, bundle)
        }

        binding.rvDirectorContents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDirectorContents.adapter = adapter

        viewModel.directorContents.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.tvDirectorContentsEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.loadContentsByDirector(directorName)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}