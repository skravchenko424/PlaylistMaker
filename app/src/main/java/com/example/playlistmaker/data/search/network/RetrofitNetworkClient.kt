package com.example.playlistmaker.data.search.network

import com.example.playlistmaker.data.search.dto.Response
import com.example.playlistmaker.data.search.dto.TrackSearchRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class RetrofitNetworkClient(
    private val itunesService: ITunesAPIService
)  : NetworkClient {

    override suspend fun doRequest(dto: Any): Response {
        if (dto !is TrackSearchRequest) {
            return Response().apply { resultCode = 400 }
        }

        return try {
            val response = itunesService.searchTracks(dto.searchText)
            response.apply { resultCode = 200 }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Response().apply { resultCode = 500 }
        }
    }
}