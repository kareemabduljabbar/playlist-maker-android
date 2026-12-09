package com.example.playlist_maker_android_poberezhnyidmitry.domain.api

import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistsRepository {

    fun getPlaylist(playlistId: Long): Flow<Playlist?>

    fun getAllPlaylists(): Flow<List<Playlist>>

    suspend fun addNewPlaylist(name: String, description: String)

    suspend fun deletePlaylistById(id: Long)
}
