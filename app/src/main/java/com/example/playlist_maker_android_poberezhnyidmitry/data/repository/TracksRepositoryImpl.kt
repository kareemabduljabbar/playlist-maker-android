package com.example.playlist_maker_android_poberezhnyidmitry.data.repository

import com.example.playlist_maker_android_poberezhnyidmitry.data.NetworkClient
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.AppDatabase
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.entity.PlaylistTrackEntity
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.toEntity
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.toTrack
import com.example.playlist_maker_android_poberezhnyidmitry.data.dto.TrackDto
import com.example.playlist_maker_android_poberezhnyidmitry.data.dto.TracksSearchRequest
import com.example.playlist_maker_android_poberezhnyidmitry.data.dto.TracksSearchResponse
import com.example.playlist_maker_android_poberezhnyidmitry.domain.api.TracksRepository
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Resource
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.util.Locale

class TracksRepositoryImpl(
    private val networkClient: NetworkClient,
    database: AppDatabase,
) : TracksRepository {

    private val tracksDao = database.tracksDao()
    private val playlistsDao = database.playlistsDao()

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
        return tracksDao.getTrackByNameAndArtist(track.trackName, track.artistName)
            .map { it?.toTrack() }
    }

    override fun getFavoriteTracks(): Flow<List<Track>> {
        return tracksDao.getFavoriteTracks().map { tracks ->
            tracks.map { it.toTrack() }
        }
    }

    override suspend fun insertTrackToPlaylist(track: Track, playlistId: Long) {
        val storedTrack = tracksDao
            .getTrackByNameAndArtist(track.trackName, track.artistName)
            .firstOrNull()
        if (storedTrack == null) {
            tracksDao.insertTrack(track.toEntity())
            playlistsDao.insertPlaylistTrack(
                PlaylistTrackEntity(playlistId = playlistId, trackId = track.id)
            )
        } else {
            playlistsDao.insertPlaylistTrack(
                PlaylistTrackEntity(playlistId = playlistId, trackId = storedTrack.id)
            )
        }
    }

    override suspend fun deleteTrackFromPlaylist(track: Track, playlistId: Long) {
        playlistsDao.deletePlaylistTrack(playlistId = playlistId, trackId = track.id)
    }

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        val storedTrack = tracksDao
            .getTrackByNameAndArtist(track.trackName, track.artistName)
            .firstOrNull()?.toTrack() ?: track
        tracksDao.insertTrack(storedTrack.copy(favorite = isFavorite).toEntity())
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
