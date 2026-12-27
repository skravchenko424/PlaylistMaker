package com.example.playlistmaker.domain.search

import com.example.playlistmaker.domain.search.model.TrackSearchState
import kotlinx.coroutines.flow.Flow

interface TrackInteractor {
    fun searchTracks(searchText: String, entity: String = "song") : Flow<TrackSearchState>
}