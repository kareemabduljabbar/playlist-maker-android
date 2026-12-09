package com.example.playlist_maker_android_poberezhnyidmitry.ui.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.navigation.compose.rememberNavController
import com.example.playlist_maker_android_poberezhnyidmitry.ui.navigation.PlaylistHost
import com.example.playlist_maker_android_poberezhnyidmitry.ui.theme.PlaylistmakerandroidPoberezhnyiDmitryTheme
import com.google.gson.Gson

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlaylistmakerandroidPoberezhnyiDmitryTheme {
                PlaylistHost(
                    navController = rememberNavController(),
                    gson = remember { Gson() }
                )
            }
        }
    }
}
