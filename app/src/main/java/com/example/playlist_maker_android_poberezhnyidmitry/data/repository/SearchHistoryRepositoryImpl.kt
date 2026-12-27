package com.example.playlist_maker_android_poberezhnyidmitry.data.repository

import com.example.playlist_maker_android_poberezhnyidmitry.data.preferences.SearchHistoryPreferences
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.SearchHistoryRepository

class SearchHistoryRepositoryImpl(
    private val searchHistoryPreferences: SearchHistoryPreferences,
) : SearchHistoryRepository {

    override suspend fun getHistory(): List<String> {
        return searchHistoryPreferences.getEntries()
    }

    override fun addToHistory(word: String) {
        searchHistoryPreferences.addEntry(word)
    }
}
