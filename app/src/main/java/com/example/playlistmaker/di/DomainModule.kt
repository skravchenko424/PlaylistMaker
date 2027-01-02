package com.example.playlistmaker.di

import com.example.playlistmaker.data.search.impl.SearchHistoryRepositoryImpl
import com.example.playlistmaker.data.search.impl.TrackRepositoryImpl
import com.example.playlistmaker.data.settings.impl.ThemePreferenceRepositoryImpl
import com.example.playlistmaker.data.sharing.impl.ExternalNavigatorImpl
import com.example.playlistmaker.domain.medialibrary.FavoritesInteractor
import com.example.playlistmaker.domain.medialibrary.impl.FavoritesInteractorImpl
import com.example.playlistmaker.domain.search.SearchHistoryInteractor
import com.example.playlistmaker.domain.search.SearchHistoryRepository
import com.example.playlistmaker.domain.search.TrackInteractor
import com.example.playlistmaker.domain.search.TrackRepository
import com.example.playlistmaker.domain.search.impl.SearchHistoryInteractorImpl
import com.example.playlistmaker.domain.search.impl.TrackInteractorImpl
import com.example.playlistmaker.domain.settings.ThemePreferenceInteractor
import com.example.playlistmaker.domain.settings.ThemePreferenceRepository
import com.example.playlistmaker.domain.settings.impl.ThemePreferenceInteractorImpl
import com.example.playlistmaker.domain.sharing.ExternalNavigator
import com.example.playlistmaker.domain.sharing.SharingInteractor
import com.example.playlistmaker.domain.sharing.impl.SharingInteractorImpl
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val domainModule = module {

    single<TrackRepository> {
        TrackRepositoryImpl(get(), get(), get())
    }
    single<TrackInteractor> {
        TrackInteractorImpl(get())
    }
    single<SearchHistoryRepository> {
        SearchHistoryRepositoryImpl(get(), get())
    }
    single<SearchHistoryInteractor> {
        SearchHistoryInteractorImpl(get())
    }
    single<ThemePreferenceRepository> {
        ThemePreferenceRepositoryImpl(get())
    }
    single<ThemePreferenceInteractor> {
        ThemePreferenceInteractorImpl(get())
    }
    single<ExternalNavigator> {
        ExternalNavigatorImpl(androidContext())
    }
    single<SharingInteractor> {
        SharingInteractorImpl(get())
    }
    single<FavoritesInteractor> {
        FavoritesInteractorImpl(get())
    }
}