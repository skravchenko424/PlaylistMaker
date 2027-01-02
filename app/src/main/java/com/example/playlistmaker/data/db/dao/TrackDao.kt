package com.example.playlistmaker.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.playlistmaker.data.db.entity.TrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: TrackEntity)

    @Query("DELETE FROM favorite_tracks WHERE trackId = :trackId")
    suspend fun deleteTrack(trackId: String)

    @Query("Select * FROM favorite_tracks order by id desc")
    fun getFavoriteTracks(): Flow<List<TrackEntity>>

    @Query("Select trackId from favorite_tracks")
    fun getFavoriteTrackIds(): Flow<List<String>>
}