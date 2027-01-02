package com.example.playlistmaker.di

import com.example.playlistmaker.domain.search.model.Track
import com.example.playlistmaker.presentation.medialibrary.view_model.FavoriteTracksViewModel
import com.example.playlistmaker.presentation.medialibrary.view_model.PlaylistsViewModel
import com.example.playlistmaker.presentation.player.view_model.PlayerViewModel
import com.example.playlistmaker.presentation.search.view_model.SearchViewModel
import com.example.playlistmaker.presentation.settings.view_model.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val uiModule = module {
    viewModel{
        (track: Track) ->
        PlayerViewModel(track, get(), get())
    }
    viewModel{
        SearchViewModel(get(), get())
    }
    viewModel{
        SettingsViewModel(get(), get())
    }
    viewModel {
        FavoriteTracksViewModel(get())
    }
    viewModel {
        PlaylistsViewModel()
    }
}