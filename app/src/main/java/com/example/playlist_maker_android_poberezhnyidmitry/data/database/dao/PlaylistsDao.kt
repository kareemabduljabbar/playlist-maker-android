package com.example.playlist_maker_android_poberezhnyidmitry.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.entity.PlaylistEntity
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.entity.PlaylistTrackEntity
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.entity.PlaylistWithTracks
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.entity.TrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Transaction
    @Query("SELECT * FROM playlists")
    fun getAllPlaylists(): Flow<List<PlaylistWithTracks>>

    @Transaction
    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    fun getPlaylistById(playlistId: Long): Flow<PlaylistWithTracks?>

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylistById(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlaylistTrack(playlistTrack: PlaylistTrackEntity)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun deletePlaylistTrack(playlistId: Long, trackId: Long)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun deletePlaylistTracks(playlistId: Long)

    @Query(
        "SELECT tracks.* FROM tracks " +
            "INNER JOIN playlist_tracks ON tracks.id = playlist_tracks.trackId " +
            "WHERE playlist_tracks.playlistId = :playlistId"
    )
    fun getTracksForPlaylist(playlistId: Long): Flow<List<TrackEntity>>
}
