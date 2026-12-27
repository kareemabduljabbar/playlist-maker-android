package com.example.playlist_maker_android_poberezhnyidmitry.data.di

import com.example.playlist_maker_android_poberezhnyidmitry.data.NetworkClient
import com.example.playlist_maker_android_poberezhnyidmitry.data.network.ITunesApiService
import com.example.playlist_maker_android_poberezhnyidmitry.data.network.RetrofitNetworkClient
import com.google.gson.GsonBuilder
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

private const val ITUNES_BASE_URL = "https://itunes.apple.com/"

val networkModule = module {
    single {
        Retrofit.Builder()
            .baseUrl(ITUNES_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create()))
            .build()
    }
    single { get<Retrofit>().create(ITunesApiService::class.java) }
    single<NetworkClient> { RetrofitNetworkClient(get()) }
}
