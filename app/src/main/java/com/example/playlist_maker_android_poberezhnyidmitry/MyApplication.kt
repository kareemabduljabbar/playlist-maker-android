package com.example.playlist_maker_android_poberezhnyidmitry

import android.app.Application
import com.example.playlist_maker_android_poberezhnyidmitry.data.di.networkModule
import com.example.playlist_maker_android_poberezhnyidmitry.data.di.repositoryModule
import com.example.playlist_maker_android_poberezhnyidmitry.presentation.PlaylistViewModel
import com.example.playlist_maker_android_poberezhnyidmitry.presentation.PlaylistsViewModel
import com.example.playlist_maker_android_poberezhnyidmitry.presentation.SearchViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            val viewModelModule = module {
                viewModel { SearchViewModel(get(), get()) }
                viewModel { PlaylistsViewModel(get(), get()) }
                viewModel { (playlistId: Long) -> PlaylistViewModel(get(), playlistId) }
            }
            modules(networkModule, repositoryModule, viewModelModule)
        }
    }
}
