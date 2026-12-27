package com.example.playlist_maker_android_poberezhnyidmitry.data.di

import com.example.playlist_maker_android_poberezhnyidmitry.data.DatabaseMock
import com.example.playlist_maker_android_poberezhnyidmitry.data.repository.PlaylistsRepositoryImpl
import com.example.playlist_maker_android_poberezhnyidmitry.data.repository.SearchHistoryRepositoryImpl
import com.example.playlist_maker_android_poberezhnyidmitry.data.repository.TracksRepositoryImpl
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.PlaylistsRepository
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.SearchHistoryRepository
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.TracksRepository
import org.koin.dsl.module

val repositoryModule = module {
    single { DatabaseMock() }
    single<TracksRepository> {
        TracksRepositoryImpl(get(), get())
    }
    single<PlaylistsRepository> {
        PlaylistsRepositoryImpl(get())
    }
    single<SearchHistoryRepository> {
        SearchHistoryRepositoryImpl(get())
    }
}
