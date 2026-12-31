package com.example.playlistmaker.data.medialibrary

import com.example.playlistmaker.data.db.dao.TrackDao
import com.example.playlistmaker.data.db.entity.TrackEntity
import com.example.playlistmaker.domain.medialibrary.FavoritesRepository
import com.example.playlistmaker.domain.search.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritesRepositoryImpl(private val trackDao: TrackDao) : FavoritesRepository {
    override fun getFavorites(): Flow<List<Track>> =
        trackDao.getFavoriteTracks().map { entities ->
            entities.map { entity ->
                entityToTrack(entity).copy(isFavorite = true)
            }
        }

    override suspend fun addToFavorites(track: Track) =
        trackDao.insertTrack(trackToEntity(track))

    override suspend fun deleteFavorite(trackId: String) =
        trackDao.deleteTrack(trackId)

    fun entityToTrack(e: TrackEntity): Track {
        return Track(e.trackId, e.trackName, e.artistName, e.trackTime, e.artworkUrl100,
            e.artworkUrl512, e.collectionName, e.releaseDate, e.primaryGenreName, e.country, e.previewUrl)
    }

    fun trackToEntity(t: Track): TrackEntity {
        return TrackEntity(0, t.trackId, t.trackName, t.artistName, t.trackTime, t.artworkUrl100,
            t.artworkUrl512, t.collectionName, t.releaseDate, t.primaryGenreName, t.country, t.previewUrl)
    }

    override fun getFavoriteIds(): Flow<List<String>> =
        trackDao.getFavoriteTrackIds()
}