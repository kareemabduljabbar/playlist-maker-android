package com.example.playlist_maker_android_poberezhnyidmitry.data.database

import com.example.playlist_maker_android_poberezhnyidmitry.data.database.entity.PlaylistWithTracks
import com.example.playlist_maker_android_poberezhnyidmitry.data.database.entity.TrackEntity
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Playlist
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Track

fun TrackEntity.toTrack(): Track {
    return Track(
        id = id,
        trackName = trackName,
        artistName = artistName,
        trackTime = trackTime,
        image = image,
        favorite = favorite,
    )
}

fun Track.toEntity(): TrackEntity {
    return TrackEntity(
        id = id,
        trackName = trackName,
        artistName = artistName,
        trackTime = trackTime,
        image = image,
        favorite = favorite,
    )
}

fun PlaylistWithTracks.toPlaylist(): Playlist {
    return Playlist(
        id = playlist.id,
        name = playlist.name,
        description = playlist.description,
        coverImageUri = playlist.coverImageUri,
        tracks = tracks.map { it.toTrack() },
    )
}
