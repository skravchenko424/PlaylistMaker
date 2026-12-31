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

    sealed class PlayerState(val progress: String, val isFavorite: Boolean) {

        class Default() : PlayerState("0:00", false)
        class Prepared(isFavorite: Boolean) : PlayerState("0:00", isFavorite)
        class Playing(progress: String, isFavorite: Boolean) : PlayerState(progress, isFavorite)
        class Paused(progress: String, isFavorite: Boolean) : PlayerState(progress, isFavorite)
    }

    private val playerStateLiveData = MutableLiveData<PlayerState>(PlayerState.Default())
    fun observePlayerState(): LiveData<PlayerState> = playerStateLiveData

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
        track.isFavorite = !track.isFavorite

        viewModelScope.launch {
            val isFavorite = favoritesInteractor.getFavoriteIds().first()
                .contains(track.trackId)
            if (isFavorite) {
                favoritesInteractor.deleteFavorite(track.trackId)
            } else {
                favoritesInteractor.addToFavorites(track)
            }
        }
    }

    private fun loadFavoriteStatus() {
        viewModelScope.launch {
            favoritesInteractor.getFavorites().collect { favorites ->
                    val isFavorite = favorites.any { it.trackId == track.trackId }
                    track.isFavorite = isFavorite
                    updateFavoriteState(isFavorite)
                }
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
            playerStateLiveData.postValue(PlayerState.Prepared(track.isFavorite))
        }
        mediaPlayer.setOnCompletionListener {
            timerJob?.cancel()
            mediaPlayer.seekTo(0)
            playerStateLiveData.postValue(PlayerState.Prepared(track.isFavorite))
        }
    }

    fun startPlayer() {
        mediaPlayer.start()
        playerStateLiveData.postValue(PlayerState.Playing(getCurrentPlayerPosition(), track.isFavorite))
        startTimer()
    }

    fun pausePlayer() {
        mediaPlayer.pause()
        timerJob?.cancel()
        playerStateLiveData.postValue(PlayerState.Paused(getCurrentPlayerPosition(), track.isFavorite))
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
                playerStateLiveData.postValue(PlayerState.Playing(getCurrentPlayerPosition(), track.isFavorite))
            }
        }
    }

    private fun getCurrentPlayerPosition(): String {
        val elapsedTime = mediaPlayer.currentPosition
        return timeFormatter.format(elapsedTime.toLong())
    }

    private fun updateFavoriteState(isFavorite: Boolean) {
        playerStateLiveData.value = when (val current = playerStateLiveData.value) {
            is PlayerState.Default -> PlayerState.Default()
            is PlayerState.Prepared -> PlayerState.Prepared(isFavorite)
            is PlayerState.Playing -> PlayerState.Playing(current.progress, isFavorite)
            is PlayerState.Paused -> PlayerState.Paused(current.progress, isFavorite)
            null -> PlayerState.Default()
        }
    }

    companion object {
        private const val PROGRESS_UPDATE_DELAY = 300L
    }
}