package com.example.playlist_maker_android_poberezhnyidmitry.data.dto

class TracksSearchResponse(
    val resultCount: Int = 0,
    val results: List<TrackDto>? = null,
) : BaseResponse()
