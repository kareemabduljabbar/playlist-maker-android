package com.example.playlist_maker_android_poberezhnyidmitry.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.SearchHistoryRepository
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.TracksRepository
import java.io.IOException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val tracksRepository: TracksRepository,
    private val searchHistoryRepository: SearchHistoryRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _searchScreenState = MutableStateFlow<SearchState>(SearchState.Initial)
    val searchScreenState: StateFlow<SearchState> = _searchScreenState.asStateFlow()

    private val _history = MutableStateFlow<List<String>>(emptyList())
    val history: StateFlow<List<String>> = _history.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            _searchQuery
                .debounce(SEARCH_DEBOUNCE_DELAY)
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isBlank()) {
                        _searchScreenState.update { SearchState.Initial }
                    } else {
                        performSearch(query)
                    }
                }
        }

        viewModelScope.launch {
            _history.value = searchHistoryRepository.getHistory()
        }
    }

    fun updateQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchScreenState.update { SearchState.Initial }
    }

    private fun performSearch(request: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            try {
                _searchScreenState.update { SearchState.Searching }
                searchHistoryRepository.addToHistory(request)
                _history.value = searchHistoryRepository.getHistory()
                val foundTracks = tracksRepository.searchTracks(expression = request)
                _searchScreenState.update { SearchState.Success(foundList = foundTracks) }
            } catch (e: IOException) {
                _searchScreenState.update { SearchState.Fail(e.message.orEmpty()) }
            }
        }
    }

    companion object {
        private const val SEARCH_DEBOUNCE_DELAY = 1000L
    }
}
