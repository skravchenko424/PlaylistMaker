package com.example.playlistmaker.di

import android.content.Context
import androidx.room.Room
import com.example.playlistmaker.data.db.AppDatabase
import com.example.playlistmaker.data.db.dao.TrackDao
import com.example.playlistmaker.data.medialibrary.FavoritesRepositoryImpl
import com.example.playlistmaker.data.search.network.ITunesAPIService
import com.example.playlistmaker.data.search.network.NetworkClient
import com.example.playlistmaker.data.search.network.RetrofitNetworkClient
import com.example.playlistmaker.domain.medialibrary.FavoritesRepository
import com.example.playlistmaker.utils.TimeFormatter
import com.example.playlistmaker.utils.impl.TimeFormatterImpl
import com.google.gson.Gson
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val dataModule = module {

    single<ITunesAPIService> {
        Retrofit.Builder()
            .baseUrl("https://itunes.apple.com")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ITunesAPIService::class.java)
    }

    single {
        androidContext()
            .getSharedPreferences("playlist_maker_settings", Context.MODE_PRIVATE)
    }

    factory { Gson() }

    single<TimeFormatter> {
        TimeFormatterImpl()
    }

    single<NetworkClient> {
        RetrofitNetworkClient(get())
    }

    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "database.db")
            .build()
    }

    single<TrackDao> {
        get<AppDatabase>().trackDao()
    }

    single<FavoritesRepository> {
        FavoritesRepositoryImpl(get())
    }
}