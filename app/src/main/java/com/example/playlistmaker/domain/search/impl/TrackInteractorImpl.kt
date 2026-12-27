package com.example.playlistmaker.domain.search.impl

import com.example.playlistmaker.domain.search.TrackInteractor
import com.example.playlistmaker.domain.search.TrackRepository
import com.example.playlistmaker.domain.search.model.TrackSearchState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.ExecutorService

class TrackInteractorImpl(
    private val repository: TrackRepository
    ) : TrackInteractor {

    override fun searchTracks(searchText: String, entity: String,): Flow<TrackSearchState> {
        return repository.searchTracks(searchText, entity)
    }
}