package com.example.playlist_maker_android_poberezhnyidmitry.data.database.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "trackId"],
    indices = [Index(value = ["trackId"])],
)
data class PlaylistTrackEntity(
    val playlistId: Long,
    val trackId: Long,
)
