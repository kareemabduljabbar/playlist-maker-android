package com.example.playlist_maker_android_poberezhnyidmitry.data.repository

import com.example.playlist_maker_android_poberezhnyidmitry.data.database.AppDatabase
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.entity.PlaylistEntity
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.toPlaylist
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.PlaylistsRepository
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Playlist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaylistsRepositoryImpl(
    database: AppDatabase,
) : PlaylistsRepository {

    private val playlistsDao = database.playlistsDao()

    override fun getPlaylist(playlistId: Long): Flow<Playlist?> {
        return playlistsDao.getPlaylistById(playlistId).map { it?.toPlaylist() }
    }

    override fun getAllPlaylists(): Flow<List<Playlist>> {
        return playlistsDao.getAllPlaylists().map { playlists ->
            playlists.map { it.toPlaylist() }
        }
    }

    override suspend fun addNewPlaylist(name: String, description: String) {
        playlistsDao.insertPlaylist(
            PlaylistEntity(
                name = name,
                description = description,
            )
        )
    }

    override suspend fun deletePlaylistById(id: Long) {
        playlistsDao.deletePlaylistById(id)
        playlistsDao.deletePlaylistTracks(id)
    }
}
