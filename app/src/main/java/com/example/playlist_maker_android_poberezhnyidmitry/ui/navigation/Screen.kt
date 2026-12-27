package com.example.playlist_maker_android_poberezhnyidmitry.ui.navigation

enum class Screen(val route: String) {
    MAIN("main"),
    SEARCH("search"),
    PLAYLISTS("playlists"),
    PLAYLIST("playlist/{playlistId}"),
    NEW_PLAYLIST("new_playlist"),
    FAVORITES("favorites"),
    DETAILS("details/{trackJson}"),
    SETTINGS("settings")
}
