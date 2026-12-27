package com.example.playlistmaker.data.search.network

import com.example.playlistmaker.data.search.dto.TrackSearchResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface ITunesAPIService {
    @GET("search")
    suspend fun searchTracks(
        @Query("term") searchText: String,
        @Query("entity") entity: String = "song"
    ): TrackSearchResponse
}