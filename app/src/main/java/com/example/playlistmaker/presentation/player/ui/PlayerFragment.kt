package com.example.playlistmaker.presentation.player.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.os.BundleCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentPlayerBinding
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.presentation.player.view_model.PlayerViewModel
import com.example.playlistmaker.presentation.player.view_model.PlayerViewModel.PlayerState
import org.koin.androidx.viewmodel.ext.android.getViewModel
import org.koin.core.parameter.parametersOf

class PlayerFragment : Fragment() {

    private var _binding: FragmentPlayerBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: PlayerViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentPlayerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val track = BundleCompat.getParcelable(
            requireArguments(),
            ARGS_TRACK,
            Track::class.java
        )

        viewModel = getViewModel {
            parametersOf(track)
        }

        binding.buttonPlay.setOnClickListener {
            viewModel.togglePlayback()
        }

        track?.let {
            fillTrackData(it)
        }

        viewModel.observePlayerState().observe(viewLifecycleOwner) {
            binding.progress.text = it.progress

            when(it) {
                is PlayerState.Playing -> {
                    binding.buttonPlay.setImageResource(R.drawable.ic_pause_button_100)
                }
                is PlayerState.Prepared, is PlayerState.Paused -> {
                    binding.buttonPlay.setImageResource(R.drawable.ic_play_button_100)
                }
                else -> { }
            }
        }

        viewModel.observeIsFavorite().observe(viewLifecycleOwner) { isFavorite ->
            binding.buttonFavorite.setImageResource(
                if (isFavorite) R.drawable.ic_favorite_button_active_51
                else R.drawable.ic_favorite_button_51
            )
        }

        binding.backFromPlayerButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.buttonFavorite.setOnClickListener {
            viewModel.onFavoriteClicked()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onPause() {
        super.onPause()
        viewModel.pausePlayer()
    }

    private fun fillTrackData(track: Track) {
        with(binding){
            songName.text = track.trackName
            artistName.text = track.artistName
            durationValue.text = track.trackTime

            loadAlbumCover(track.artworkUrl512, albumCover)

            setVisibilityWithValue(track.collectionName, albumName, albumNameValue)
            setVisibilityWithValue(track.year, year, yearValue)
            setVisibilityWithValue(track.primaryGenreName, genre, genreValue)
            setVisibilityWithValue(track.country, country, countryValue)
        }
    }

    private fun loadAlbumCover(artworkUrl: String, imageView: ImageView) {
        val roundingRadius = resources.getDimensionPixelSize(R.dimen.track_cover_rounding_big)
        Glide.with(this)
            .load(artworkUrl)
            .placeholder(R.drawable.ic_album_image_placeholder_312)
            .centerCrop()
            .transform(RoundedCorners(roundingRadius))
            .into(imageView)
    }

    private fun <T> setVisibilityWithValue(
        value: T?,
        labelView: View,
        valueView: TextView,
        formatter: ((T) -> String)? = null
    ) {
        if (value != null) {
            labelView.visibility = View.VISIBLE
            valueView.text = if (formatter != null) formatter(value) else value.toString()
            valueView.visibility = View.VISIBLE
        } else {
            labelView.visibility = View.GONE
            valueView.visibility = View.GONE
        }
    }

    companion object {
        val ARGS_TRACK = "track"

        fun createArgs(track: Track?): Bundle =
            bundleOf(ARGS_TRACK to track)
    }
}