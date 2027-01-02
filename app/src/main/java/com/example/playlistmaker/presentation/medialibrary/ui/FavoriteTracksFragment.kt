package com.example.playlistmaker.presentation.medialibrary.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentFavoriteTracksBinding
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.presentation.medialibrary.view_model.FavoriteTracksViewModel
import com.example.playlistmaker.presentation.medialibrary.view_model.FavoritesState
import com.example.playlistmaker.presentation.player.ui.PlayerFragment
import com.example.playlistmaker.presentation.search.ui.TracksAdapter
import org.koin.androidx.viewmodel.ext.android.viewModel

class FavoriteTracksFragment : Fragment() {

    private val viewModel: FavoriteTracksViewModel by viewModel()

    private lateinit var trackAdapter: TracksAdapter
    private val trackList = mutableListOf<Track>()

    private var _binding: FragmentFavoriteTracksBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        _binding = FragmentFavoriteTracksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.trackListView.layoutManager = LinearLayoutManager(requireContext())
        trackAdapter = TracksAdapter(trackList) { track ->
            findNavController().navigate(
                R.id.action_mediaLibraryFragment_to_playerFragment,
                PlayerFragment.createArgs(track)
            )
        }

        binding.trackListView.adapter = trackAdapter

        viewModel.state.observe(viewLifecycleOwner) { state -> render(state) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun render(state: FavoritesState) {
        when (state) {
            is FavoritesState.Content -> {
                trackList.clear()
                trackList.addAll(state.tracks)
                trackAdapter.notifyDataSetChanged()

                binding.trackListView.isVisible = true
                binding.favouritePlaceholderLayout.isVisible = false
            }
            FavoritesState.Empty -> {
                trackList.clear()
                trackAdapter.notifyDataSetChanged()

                binding.trackListView.isVisible = false
                binding.favouritePlaceholderLayout.isVisible = true
            }
        }
    }

    companion object {
        fun newInstance() = FavoriteTracksFragment()
    }
}