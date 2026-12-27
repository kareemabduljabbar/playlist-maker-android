package com.example.playlist_maker_android_poberezhnyidmitry.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Track
import com.example.playlist_maker_android_poberezhnyidmitry.ui.favorites.FavoritesScreen
import com.example.playlist_maker_android_poberezhnyidmitry.ui.main.MainScreen
import com.example.playlist_maker_android_poberezhnyidmitry.ui.playlists.NewPlaylistScreen
import com.example.playlist_maker_android_poberezhnyidmitry.ui.playlists.PlaylistScreen
import com.example.playlist_maker_android_poberezhnyidmitry.ui.playlists.PlaylistsScreen
import com.example.playlist_maker_android_poberezhnyidmitry.ui.search.DetailsScreen
import com.example.playlist_maker_android_poberezhnyidmitry.ui.search.SearchScreen
import com.example.playlist_maker_android_poberezhnyidmitry.ui.setting.SettingsScreen
import com.google.gson.Gson
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PlaylistHost(
    navController: NavHostController,
    gson: Gson
) {
    NavHost(
        navController = navController,
        startDestination = Screen.MAIN.route
    ) {
        composable(route = Screen.MAIN.route) {
            MainScreen(
                onSearchClick = { navController.navigateToScreen(Screen.SEARCH) },
                onPlaylistsClick = { navController.navigateToScreen(Screen.PLAYLISTS) },
                onFavoritesClick = { navController.navigateToScreen(Screen.FAVORITES) },
                onSettingsClick = { navController.navigateToScreen(Screen.SETTINGS) }
            )
        }

        composable(route = Screen.SEARCH.route) {
            SearchScreen(
                navigateToDetailScreen = { track ->
                    val trackJson = Uri.encode(gson.toJson(track))
                    navController.navigate("details/$trackJson")
                },
                onBackClick = { navController.navigateBack() }
            )
        }

        composable(route = Screen.PLAYLISTS.route) {
            PlaylistsScreen(
                navigateToNewPlaylist = { navController.navigateToScreen(Screen.NEW_PLAYLIST) },
                navigateToPlaylist = { playlistId ->
                    navController.navigate("playlist/$playlistId")
                },
                onBackClick = { navController.navigateBack() }
            )
        }

        composable(
            route = Screen.PLAYLIST.route,
            arguments = listOf(
                navArgument("playlistId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getLong("playlistId") ?: 0L
            PlaylistScreen(
                navigateToTrack = { track ->
                    val trackJson = Uri.encode(gson.toJson(track))
                    navController.navigate("details/$trackJson")
                },
                navigateBack = { navController.navigateBack() },
                playlistViewModel = koinViewModel {
                    parametersOf(playlistId)
                }
            )
        }

        composable(route = Screen.NEW_PLAYLIST.route) {
            NewPlaylistScreen(
                onBackClick = { navController.navigateBack() }
            )
        }

        composable(route = Screen.FAVORITES.route) {
            FavoritesScreen(
                onBackClick = { navController.navigateBack() }
            )
        }

        composable(route = Screen.DETAILS.route) { backStackEntry ->
            val trackJson = backStackEntry.arguments?.getString("trackJson")
            if (trackJson != null) {
                val track = gson.fromJson(trackJson, Track::class.java)
                DetailsScreen(
                    track = track,
                    onBackClick = { navController.navigateBack() }
                )
            }
        }

        composable(route = Screen.SETTINGS.route) {
            SettingsScreen(
                onBackClick = { navController.navigateBack() }
            )
        }
    }
}

private fun NavController.navigateToScreen(screen: Screen) {
    navigate(screen.route)
}

private fun NavController.navigateBack() {
    popBackStack()
}
