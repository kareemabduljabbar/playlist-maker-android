package com.example.playlist_maker_android_poberezhnyidmitry.data.repository

import com.example.playlist_maker_android_poberezhnyidmitry.data.DatabaseMock
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.PlaylistsRepository
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

class PlaylistsRepositoryImpl(
    private val database: DatabaseMock,
) : PlaylistsRepository {

    override fun getPlaylist(playlistId: Long): Flow<Playlist?> {
        return database.getPlaylist(playlistId)
    }

    override fun getAllPlaylists(): Flow<List<Playlist>> {
        return database.getAllPlaylists()
    }

    override suspend fun addNewPlaylist(name: String, description: String) {
        database.addNewPlaylist(name, description, null)
    }

    override suspend fun deletePlaylistById(id: Long) {
        database.deletePlaylistById(playlistId = id)
    }
}
