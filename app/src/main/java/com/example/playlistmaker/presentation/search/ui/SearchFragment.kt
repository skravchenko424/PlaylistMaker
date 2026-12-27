package com.example.playlistmaker.presentation.search.ui

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentSearchBinding
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.domain.search.model.TrackSearchState
import com.example.playlistmaker.presentation.player.ui.PlayerFragment
import com.example.playlistmaker.presentation.search.view_model.SearchViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel
import kotlin.getValue

class SearchFragment : Fragment() {
    private val viewModel: SearchViewModel by viewModel()

    private lateinit var trackAdapter: TracksAdapter
    private val trackList = mutableListOf<Track>()

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private var isTrackClickAllowed = true

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeState().observe(viewLifecycleOwner) {
            render(it)
        }

        viewModel.observeSearchQuery().observe(viewLifecycleOwner) { query ->
            with(binding.etSearch) {
                if (text.toString() != query) {
                    setText(query)
                    setSelection(query.length)
                }
            }
        }

        binding.ivClear.setOnClickListener {
            binding.etSearch.setText("")
            // ask input edit to hide the keyboard
            binding.etSearch.onEditorAction(EditorInfo.IME_ACTION_DONE)
        }

        binding.etSearch.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus && binding.etSearch.text.isEmpty()) {
                viewModel.retrieveSearchHistory()
            }
            else {
                hideAll()
            }
        }

        binding.etSearch.doOnTextChanged { text, start, before, count ->
            binding.ivClear.visibility = clearButtonVisibility(text)
            viewModel.onSearchQueryChanged(text?.toString() ?: "")

            if (binding.etSearch.hasFocus() && text?.isEmpty() == true)  {
                viewModel.retrieveSearchHistory()
            }
            else {
                hideAll()
            }

            if (binding.etSearch.hasFocus()) {
                val searchText = binding.etSearch.text.toString().trim()
                viewModel.searchDebounce(searchText)
            }
        }

        binding.searchReloadButton.setOnClickListener {
            val searchText = binding.etSearch.text.toString().trim()
            viewModel.searchDebounce(searchText)
        }

        binding.trackListView.layoutManager = LinearLayoutManager(requireContext())
        trackAdapter = TracksAdapter(trackList) { track ->
            handleTrackClick(track)
        }
        binding.trackListView.adapter = trackAdapter

        // Search on Enter key
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                val searchText = binding.etSearch.text.toString().trim()
                viewModel.searchDebounce(searchText)
                true
            }
            false
        }

        binding.clearHistoryButton.setOnClickListener {
            clearSearchHistory()
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()
        isTrackClickAllowed = true
    }

    private fun clearButtonVisibility(s: CharSequence?): Int {
        return if (s.isNullOrEmpty()) {
            View.GONE
        } else {
            View.VISIBLE
        }
    }

    private fun handleTrackClick(track: Track) {
        if ( clickDebounce()) {
            viewModel.addTrackToHistory(track)

            findNavController().navigate(
                R.id.action_searchFragment_to_playerFragment,
                PlayerFragment.createArgs(track)
            )
        }
    }

    private fun clickDebounce() : Boolean {
        val current = isTrackClickAllowed
        if (isTrackClickAllowed) {
            isTrackClickAllowed = false
            viewLifecycleOwner.lifecycleScope.launch {
                delay(ITEM_CLICK_DEBOUNCE_DELAY)
                isTrackClickAllowed = true
            }
        }
        return current
    }

    private fun clearSearchHistory() {
        viewModel.clearSearchHistory()
    }

    private fun hideAll() {
        with(binding) {
            // placeholders
            ivSearchErrorPlaceholder.visibility = View.GONE
            tvSearchErrorText.visibility = View.GONE
            searchReloadButton.visibility = View.GONE

            // search history
            tvHistoryHeader.visibility = View.GONE
            clearHistoryButton.visibility = View.GONE

            // progressbar
            progressBar.visibility = View.GONE
        }

        // track list
        trackList.clear()
        trackAdapter.notifyDataSetChanged()
    }

    private fun renderSearchHistory(historyTracks: List<Track>) {
        hideAll()

        trackList.clear()
        trackList.addAll(historyTracks)
        trackAdapter.notifyDataSetChanged()

        if (historyTracks.isNotEmpty()) {
            binding.tvHistoryHeader.visibility = View.VISIBLE
            binding.clearHistoryButton.visibility = View.VISIBLE
        }
    }

    private fun renderLoading() {
        hideAll()

        binding.progressBar.visibility = View.VISIBLE
    }

    private fun renderFoundTracks(tracks: List<Track>) {
        hideAll()

        if ( tracks.isEmpty() ){
            with(binding) {
                ivSearchErrorPlaceholder.visibility = View.VISIBLE
                ivSearchErrorPlaceholder.setImageResource(R.drawable.ic_nothing_found_placeholder_120)

                tvSearchErrorText.setText(getString(R.string.error_nothing_found))
                tvSearchErrorText.visibility = View.VISIBLE
            }
        }
        else {
            trackList.clear()
            trackList.addAll(tracks)
            trackAdapter.notifyDataSetChanged()
        }
    }

    private fun renderNetworkError(errorMessage: String){
        Log.e("NetworkError", "Ошибка сети: $errorMessage")

        hideAll()

        with(binding) {
            ivSearchErrorPlaceholder.visibility = View.VISIBLE
            ivSearchErrorPlaceholder.setImageResource(R.drawable.ic_network_error_placeholder_120)

            tvSearchErrorText.setText(getString(R.string.error_network_failure))
            tvSearchErrorText.visibility = View.VISIBLE

            searchReloadButton.visibility = View.VISIBLE
        }
    }

    fun render(state: TrackSearchState) {
        when (state) {
            is TrackSearchState.SearchHistory -> renderSearchHistory(state.tracks)
            is TrackSearchState.Loading -> renderLoading()
            is TrackSearchState.Success -> renderFoundTracks(state.tracks)
            is TrackSearchState.NetworkError -> renderNetworkError(state.message)
        }
    }

    companion object {
        private const val ITEM_CLICK_DEBOUNCE_DELAY = 1000L
    }
}