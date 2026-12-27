package com.example.playlist_maker_android_poberezhnyidmitry.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.AppDatabase
import com.example.playlist_maker_android_poberezhnyidmitry.data.preferences.SearchHistoryPreferences
import com.example.playlist_maker_android_poberezhnyidmitry.data.preferences.searchHistoryDataStore
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            get<Context>(),
            AppDatabase::class.java,
            "playlists_maker.db",
        ).build()
    }
    single<DataStore<Preferences>> {
        get<Context>().searchHistoryDataStore
    }
    single {
        SearchHistoryPreferences(get())
    }
}
