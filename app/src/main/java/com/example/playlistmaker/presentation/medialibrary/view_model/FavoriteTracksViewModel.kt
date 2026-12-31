package com.example.playlistmaker.presentation.medialibrary.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.medialibrary.FavoritesInteractor
import kotlinx.coroutines.launch

class FavoriteTracksViewModel(favoritesInteractor: FavoritesInteractor) : ViewModel() {

    private val mutableState = MutableLiveData<FavoritesState>(FavoritesState.Empty)
    val state: LiveData<FavoritesState> = mutableState

    init {
        viewModelScope.launch {
            favoritesInteractor.getFavorites().collect { tracks ->
                mutableState.value = if (tracks.isEmpty()) {
                    FavoritesState.Empty
                } else {
                    FavoritesState.Content(tracks)
                }
            }
        }
    }

}