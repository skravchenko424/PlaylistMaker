package com.example.playlistmaker.data.search.impl

import com.example.playlistmaker.data.db.dao.TrackDao
import com.example.playlistmaker.data.search.network.NetworkClient
import com.example.playlistmaker.data.search.dto.TrackSearchRequest
import com.example.playlistmaker.data.search.dto.TrackSearchResponse
import com.example.playlistmaker.utils.TimeFormatter
import com.example.playlistmaker.domain.search.TrackRepository
import com.example.playlistmaker.domain.search.model.TrackSearchState
import com.example.playlistmaker.domain.search.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

class TrackRepositoryImpl(
    private val networkClient: NetworkClient,
    private val trackDao: TrackDao,
    private val timeFormatter: TimeFormatter
) : TrackRepository {

    override fun searchTracks(searchText: String, entity: String): Flow<TrackSearchState>  = flow {
        val response = networkClient.doRequest(TrackSearchRequest(searchText, entity))

        when (response.resultCode) {
            200 -> {
                val favoriteIds = trackDao.getFavoriteTrackIds().first().toSet()

                val tracks = (response as TrackSearchResponse).results.map {
                    Track(
                        trackId = it.trackId,
                        trackName = it.trackName,
                        artistName = it.artistName,
                        trackTime = timeFormatter.format(it.trackTimeMillis),
                        artworkUrl100 = it.artworkUrl100,
                        artworkUrl512 = it.artworkUrl100.replace("100x100", "512x512"),
                        collectionName = it.collectionName,
                        releaseDate = it.releaseDate,
                        primaryGenreName = it.primaryGenreName,
                        country = it.country,
                        previewUrl = it.previewUrl,
                        isFavorite = it.trackId in favoriteIds
                    )
                }
                emit(TrackSearchState.Success(tracks))
            }
            else -> emit(TrackSearchState.NetworkError("HTTP ${response.resultCode}"))
        }
    }
}