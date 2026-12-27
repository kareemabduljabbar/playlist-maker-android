package com.example.playlist_maker_android_poberezhnyidmitry.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

class SearchHistoryPreferences(
    private val dataStore: DataStore<Preferences>,
    private val coroutineScope: CoroutineScope = CoroutineScope(
        CoroutineName("search-history-preferences") + SupervisorJob()
    ),
) {

    private val pendingWrites = mutableListOf<Job>()

    fun addEntry(word: String) {
        if (word.isEmpty()) {
            return
        }

        pendingWrites.removeAll { it.isCompleted }
        pendingWrites.add(
            coroutineScope.launch {
                dataStore.updateData { preferences ->
                    val history = parseHistory(preferences[preferencesKey].orEmpty())
                    val updatedHistory = (listOf(word) + history.filterNot { it == word })
                        .take(MAX_ENTRIES)

                    preferences.toMutablePreferences().apply {
                        this[preferencesKey] = updatedHistory.joinToString(SEPARATOR)
                    }
                }
            }
        )
    }

    suspend fun getEntries(): List<String> {
        pendingWrites.toList().joinAll()
        val preferences = dataStore.data.first()
        return parseHistory(preferences[preferencesKey].orEmpty())
    }

    private fun parseHistory(historyString: String): List<String> {
        return if (historyString.isEmpty()) {
            emptyList()
        } else {
            historyString.split(SEPARATOR)
        }
    }

    private companion object {
        val preferencesKey = stringPreferencesKey("search_history")
        const val MAX_ENTRIES = 10
        const val SEPARATOR = ","
    }
}
