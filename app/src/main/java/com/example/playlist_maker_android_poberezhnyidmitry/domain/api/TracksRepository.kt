package com.example.playlist_maker_android_poberezhnyidmitry.domain.api

import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Track
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Resource
import kotlinx.coroutines.flow.Flow

interface TracksRepository {

    suspend fun searchTracks(expression: String): Resource<List<Track>>

    fun getTrackByNameAndArtist(track: Track): Flow<Track?>

    fun getFavoriteTracks(): Flow<List<Track>>

    suspend fun insertTrackToPlaylist(track: Track, playlistId: Long)

    suspend fun deleteTrackFromPlaylist(track: Track, playlistId: Long)

    suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean)
}
