package com.example.playlist_maker_android_poberezhnyidmitry.data.repository

import com.example.playlist_maker_android_poberezhnyidmitry.data.DatabaseMock
import com.example.playlist_maker_android_poberezhnyidmitry.data.NetworkClient
import com.example.playlist_maker_android_poberezhnyidmitry.data.dto.TrackDto
import com.example.playlist_maker_android_poberezhnyidmitry.data.dto.TracksSearchRequest
import com.example.playlist_maker_android_poberezhnyidmitry.data.dto.TracksSearchResponse
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.TracksRepository
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Resource
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.Locale

class TracksRepositoryImpl(
    private val networkClient: NetworkClient,
    private val database: DatabaseMock,
) : TracksRepository {

    override suspend fun searchTracks(expression: String): Resource<List<Track>> {
        val response = networkClient.doRequest(TracksSearchRequest(expression))
        return when (response.resultCode) {
            200 -> {
                if (response is TracksSearchResponse) {
                    Resource.Success(response.results.orEmpty().map { it.toTrack() })
                } else {
                    Resource.Error(response.errorMessage)
                }
            }

            else -> Resource.Error(response.errorMessage)
        }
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

    private fun TrackDto.toTrack(): Track {
        return Track(
            id = id ?: 0L,
            trackName = trackName.orEmpty(),
            artistName = artistName.orEmpty(),
            trackTime = formatTrackTime(trackTimeMillis),
            image = artworkUrl100.orEmpty(),
            favorite = false,
        )
    }

    private fun formatTrackTime(trackTimeMillis: Long?): String {
        val totalSeconds = (trackTimeMillis ?: 0L) / 1000
        return String.format(
            Locale.US,
            "%02d:%02d",
            totalSeconds / 60,
            totalSeconds % 60,
        )
    }
}
