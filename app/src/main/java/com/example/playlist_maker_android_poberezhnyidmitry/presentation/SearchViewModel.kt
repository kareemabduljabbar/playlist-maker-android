package com.example.playlist_maker_android_poberezhnyidmitry.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.SearchHistoryRepository
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.TracksRepository
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Resource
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
    private var lastSearchRequest: String = ""

    init {
        viewModelScope.launch {
            _searchQuery
                .debounce(SEARCH_DEBOUNCE_DELAY)
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isBlank()) {
                        searchJob?.cancel()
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
        searchJob?.cancel()
        lastSearchRequest = ""
        _searchScreenState.update { SearchState.Initial }
    }

    fun retrySearch() {
        if (lastSearchRequest.isNotBlank()) {
            performSearch(lastSearchRequest)
        }
    }

    private fun performSearch(request: String) {
        searchJob?.cancel()
        lastSearchRequest = request
        searchJob = viewModelScope.launch {
            _searchScreenState.update { SearchState.Searching }
            searchHistoryRepository.addToHistory(request)
            _history.value = searchHistoryRepository.getHistory()
            when (val result = tracksRepository.searchTracks(expression = request)) {
                is Resource.Success -> _searchScreenState.update {
                    SearchState.Success(foundList = result.data.orEmpty())
                }

                is Resource.Error -> _searchScreenState.update {
                    SearchState.Fail(result.message.orEmpty())
                }
            }
        }
    }

    companion object {
        private const val SEARCH_DEBOUNCE_DELAY = 1000L
    }
}
