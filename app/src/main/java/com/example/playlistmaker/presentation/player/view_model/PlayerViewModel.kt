package com.example.playlistmaker.presentation.player.view_model

import android.media.MediaPlayer
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.medialibrary.FavoritesInteractor
import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.utils.TimeFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PlayerViewModel(
    private val track: Track,
    private val favoritesInteractor: FavoritesInteractor,
    private val timeFormatter: TimeFormatter
) : ViewModel() {

    sealed class PlayerState(val progress: String) {
        class Default : PlayerState("0:00")
        class Prepared : PlayerState("0:00")
        class Playing(progress: String) : PlayerState(progress)
        class Paused(progress: String) : PlayerState(progress)
    }

    private val playerStateLiveData = MutableLiveData<PlayerState>(PlayerState.Default())
    fun observePlayerState(): LiveData<PlayerState> = playerStateLiveData

    private val isFavoriteLiveData = MutableLiveData(false)
    fun observeIsFavorite(): LiveData<Boolean> = isFavoriteLiveData

    private val mediaPlayer = MediaPlayer()

    private var timerJob: Job? = null

    init {
        preparePlayer()
        loadFavoriteStatus()
    }

    override fun onCleared() {
        super.onCleared()
        releasePlayer()
    }

    fun togglePlayback() {
        when(playerStateLiveData.value) {
            is PlayerState.Playing -> {
                pausePlayer()
            }
            is PlayerState.Prepared, is PlayerState.Paused -> {
                startPlayer()
            }
            else -> { }
        }
    }

    fun onFavoriteClicked() {
        val targetFavorite = !track.isFavorite
        track.isFavorite = targetFavorite
        isFavoriteLiveData.value = targetFavorite

        viewModelScope.launch {
            if (targetFavorite) {
                favoritesInteractor.addToFavorites(track)
            } else {
                favoritesInteractor.deleteFavorite(track.trackId)
            }
        }
    }

    private fun loadFavoriteStatus() {
        viewModelScope.launch {
            val isFavorite = favoritesInteractor.getFavoriteIds().first()
                .contains(track.trackId)
            track.isFavorite = isFavorite
            isFavoriteLiveData.value = isFavorite
        }
    }

    private fun preparePlayer() {
        if (track.previewUrl.isNullOrEmpty()) {
            Log.e("PlayerActivity", "URL is null or empty")
            return
        }

        mediaPlayer.setDataSource(track.previewUrl)

        mediaPlayer.prepareAsync()
        mediaPlayer.setOnPreparedListener {
            playerStateLiveData.postValue(PlayerState.Prepared())
        }
        mediaPlayer.setOnCompletionListener {
            timerJob?.cancel()
            mediaPlayer.seekTo(0)
            playerStateLiveData.postValue(PlayerState.Prepared())
        }
    }

    fun startPlayer() {
        mediaPlayer.start()
        playerStateLiveData.postValue(PlayerState.Playing(getCurrentPlayerPosition()))
        startTimer()
    }

    fun pausePlayer() {
        mediaPlayer.pause()
        timerJob?.cancel()
        playerStateLiveData.postValue(PlayerState.Paused(getCurrentPlayerPosition()))
    }

    private fun releasePlayer() {
        mediaPlayer.stop()
        mediaPlayer.release()
        playerStateLiveData.value = PlayerState.Default()
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (mediaPlayer.isPlaying) {
                delay(PROGRESS_UPDATE_DELAY)
                playerStateLiveData.postValue(PlayerState.Playing(getCurrentPlayerPosition()))
            }
        }
    }

    private fun getCurrentPlayerPosition(): String {
        val elapsedTime = mediaPlayer.currentPosition
        return timeFormatter.format(elapsedTime.toLong())
    }

    companion object {
        private const val PROGRESS_UPDATE_DELAY = 300L
    }
}