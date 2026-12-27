package com.example.playlist_maker_android_poberezhnyidmitry.ui.playlists

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.playlist_maker_android_poberezhnyidmitry.R
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Playlist
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Track
import com.example.playlist_maker_android_poberezhnyidmitry.presentation.PlaylistViewModel
import com.example.playlist_maker_android_poberezhnyidmitry.ui.components.TopBar
import com.example.playlist_maker_android_poberezhnyidmitry.ui.search.TrackListItem
import com.example.playlist_maker_android_poberezhnyidmitry.ui.theme.YPBlack
import com.example.playlist_maker_android_poberezhnyidmitry.ui.theme.YPLightGray
import com.example.playlist_maker_android_poberezhnyidmitry.ui.theme.YPTextGray
import com.example.playlist_maker_android_poberezhnyidmitry.ui.theme.YPWhite
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PlaylistScreen(
    navigateToTrack: (Track) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    playlistViewModel: PlaylistViewModel = koinViewModel(),
) {
    val playlist by playlistViewModel.playlist.collectAsState(initial = null)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(YPWhite)
            .statusBarsPadding()
    ) {
        TopBar(
            title = "",
            onBackClick = navigateBack
        )

        playlist?.let { currentPlaylist ->
            PlaylistHeader(playlist = currentPlaylist)

            Spacer(modifier = Modifier.height(48.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 13.dp,
                    end = 13.dp,
                    bottom = 16.dp
                )
            ) {
                items(currentPlaylist.tracks.size) { index ->
                    val track = currentPlaylist.tracks[index]
                    TrackListItem(
                        track = track,
                        onClick = { navigateToTrack(track) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaylistHeader(
    playlist: Playlist,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(YPLightGray),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_track_placeholder),
                contentDescription = null,
                tint = YPTextGray,
                modifier = Modifier.size(72.dp)
            )

            if (!playlist.coverImageUri.isNullOrBlank()) {
                AsyncImage(
                    model = playlist.coverImageUri,
                    contentDescription = playlist.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = playlist.name,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(28.dp),
            color = YPBlack,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 28.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = playlist.description,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(21.dp),
            color = YPBlack,
            fontSize = 18.sp,
            lineHeight = 21.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = pluralStringResource(
                    R.plurals.playlist_tracks_count,
                    playlist.tracks.size,
                    playlist.tracks.size
                ),
                color = YPBlack,
                fontSize = 18.sp,
                lineHeight = 21.sp
            )

            Text(
                text = "•",
                modifier = Modifier.padding(horizontal = 4.dp),
                color = YPBlack,
                fontSize = 18.sp,
                lineHeight = 21.sp
            )

            val durationMinutes = playlist.tracks.sumOf { track ->
                trackDurationSeconds(track.trackTime)
            } / 60

            Text(
                text = pluralStringResource(
                    R.plurals.playlist_duration_minutes,
                    durationMinutes,
                    durationMinutes
                ),
                color = YPBlack,
                fontSize = 18.sp,
                lineHeight = 21.sp
            )
        }
    }
}

private fun trackDurationSeconds(trackTime: String): Int {
    val parts = trackTime.split(":")
    val minutes = parts.getOrNull(0)?.toIntOrNull() ?: 0
    val seconds = parts.getOrNull(1)?.toIntOrNull() ?: 0
    return minutes * 60 + seconds
}
