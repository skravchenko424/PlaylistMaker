package com.example.playlistmaker.domain.medialibrary.impl

import com.example.playlistmaker.domain.medialibrary.FavoritesInteractor
import com.example.playlistmaker.domain.medialibrary.FavoritesRepository
import com.example.playlistmaker.domain.search.model.Track
import kotlinx.coroutines.flow.Flow

class FavoritesInteractorImpl(
    private val favoritesRepository: FavoritesRepository
) : FavoritesInteractor {
    override fun getFavorites(): Flow<List<Track>> {
        return favoritesRepository.getFavorites()
    }

    override suspend fun addToFavorites(track: Track) {
        favoritesRepository.addToFavorites(track)
    }

    override suspend fun deleteFavorite(trackId: String) {
        favoritesRepository.deleteFavorite(trackId)
    }

    override fun getFavoriteIds(): Flow<List<String>> {
        return favoritesRepository.getFavoriteIds()
    }
}