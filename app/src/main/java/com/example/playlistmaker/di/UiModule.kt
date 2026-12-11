package com.example.playlistmaker.di

import com.example.playlistmaker.presentation.medialibrary.view_model.FavoriteTracksViewModel
import com.example.playlistmaker.presentation.medialibrary.view_model.PlaylistsViewModel
import com.example.playlistmaker.presentation.player.view_model.PlayerViewModel
import com.example.playlistmaker.presentation.search.view_model.SearchViewModel
import com.example.playlistmaker.presentation.settings.view_model.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val uiModule = module {
    viewModel{
        (trackUrl: String) ->
        PlayerViewModel(trackUrl, get())
    }
    viewModel{
        SearchViewModel(get(), get())
    }
    viewModel{
        SettingsViewModel(get(), get())
    }
    viewModel {
        FavoriteTracksViewModel()
    }
    viewModel {
        PlaylistsViewModel()
    }
}