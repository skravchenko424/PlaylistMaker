package com.example.playlistmaker.presentation.medialibrary.view_model

import com.example.playlistmaker.domain.search.model.Track

sealed interface FavoritesState {
    data class Content(val tracks: List<Track>) : FavoritesState
    data object Empty : FavoritesState
}