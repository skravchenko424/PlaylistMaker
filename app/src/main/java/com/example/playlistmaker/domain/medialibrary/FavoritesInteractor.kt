package com.example.playlistmaker.domain.medialibrary

import com.example.playlistmaker.domain.search.model.Track
import kotlinx.coroutines.flow.Flow

interface FavoritesInteractor {
    fun getFavorites(): Flow<List<Track>>
    suspend fun addToFavorites(track: Track)
    suspend fun deleteFavorite(trackId: String)
    fun getFavoriteIds(): Flow<List<String>>
}