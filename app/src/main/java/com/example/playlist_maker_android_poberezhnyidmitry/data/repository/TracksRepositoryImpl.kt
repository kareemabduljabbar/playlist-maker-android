package com.example.playlist_maker_android_poberezhnyidmitry.data.repository

import com.example.playlist_maker_android_poberezhnyidmitry.data.DatabaseMock
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.TracksRepository
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class TracksRepositoryImpl(
    private val database: DatabaseMock,
) : TracksRepository {

    override suspend fun searchTracks(expression: String): List<Track> {
        return database.searchTracks(expression)
    }

    override fun getTrackByNameAndArtist(track: Track): Flow<Track?> {
        return database.getTrackByNameAndArtist(track)
    }

    override fun getFavoriteTracks(): Flow<List<Track>> {
        return database.getFavoriteTracks()
    }

    override suspend fun insertTrackToPlaylist(track: Track, playlistId: Long) {
        val storedTrack = database.getTrackByNameAndArtist(track).firstOrNull()
        if (storedTrack == null) {
            database.insertTrack(track)
            database.addTrackToPlaylist(track.id, playlistId)
        } else {
            database.addTrackToPlaylist(storedTrack.id, playlistId)
        }
    }

    override suspend fun deleteTrackFromPlaylist(track: Track, playlistId: Long) {
        database.removeTrackFromPlaylist(track.id, playlistId)
    }

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        val storedTrack = database.getTrackByNameAndArtist(track).firstOrNull() ?: track
        database.insertTrack(storedTrack.copy(favorite = isFavorite))
    }
}
