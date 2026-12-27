package com.example.playlist_maker_android_poberezhnyidmitry.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playlist_maker_android_poberezhnyidmitry.R
import com.example.playlist_maker_android_poberezhnyidmitry.domain.model.Track
import com.example.playlist_maker_android_poberezhnyidmitry.presentation.SearchState
import com.example.playlist_maker_android_poberezhnyidmitry.presentation.SearchViewModel
import com.example.playlist_maker_android_poberezhnyidmitry.ui.components.TopBar
import com.example.playlist_maker_android_poberezhnyidmitry.ui.theme.YPBlack
import com.example.playlist_maker_android_poberezhnyidmitry.ui.theme.YPBlue
import com.example.playlist_maker_android_poberezhnyidmitry.ui.theme.YPCursorBlue
import com.example.playlist_maker_android_poberezhnyidmitry.ui.theme.YPLightGray
import com.example.playlist_maker_android_poberezhnyidmitry.ui.theme.YPTextGray
import com.example.playlist_maker_android_poberezhnyidmitry.ui.theme.YPWhite
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SearchScreen(
    navigateToDetailScreen: (Track) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    searchViewModel: SearchViewModel = koinViewModel(),
) {
    val screenState by searchViewModel.searchScreenState.collectAsState()
    val history by searchViewModel.history.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(query) {
        searchViewModel.updateQuery(query)
    }

    LaunchedEffect(screenState) {
        if (screenState is SearchState.Success) {
            focusManager.clearFocus()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(YPWhite)
            .statusBarsPadding()
    ) {
        TopBar(
            title = stringResource(R.string.search),
            onBackClick = onBackClick
        )

        SearchField(
            query = query,
            onQueryChange = { newQuery -> query = newQuery },
            onClearClick = {
                query = ""
                searchViewModel.clearSearch()
                focusManager.clearFocus()
            },
            onSearchAction = { focusManager.clearFocus() },
            onFocusChange = { isFocused = it }
        )

        if (isFocused && query.isEmpty() && history.isNotEmpty()) {
            HistoryRequests(
                historyList = history,
                onClick = { word -> query = word }
            )
        }

        SearchResults(
            screenState = screenState,
            modifier = Modifier
                .weight(1f)
                .padding(top = 16.dp),
            onTrackClick = navigateToDetailScreen,
            onRetryClick = searchViewModel::retrySearch
        )
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onSearchAction: () -> Unit,
    onFocusChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .background(
                    color = YPLightGray,
                    shape = RoundedCornerShape(8.dp)
                )
        )

        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxSize()
                .onFocusChanged { focusState -> onFocusChange(focusState.isFocused) },
            textStyle = TextStyle(
                fontSize = 16.sp,
                lineHeight = 19.sp,
                color = YPBlack
            ),
            singleLine = true,
            placeholder = {
                Text(
                    text = stringResource(R.string.search),
                    color = YPTextGray,
                    fontSize = 16.sp,
                    lineHeight = 19.sp,
                    maxLines = 1
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search),
                    contentDescription = null,
                    tint = YPTextGray,
                    modifier = Modifier
                        .size(16.dp)
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = onClearClick,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_clear),
                            contentDescription = stringResource(R.string.clear_search_query),
                            tint = YPTextGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearchAction() }),
            shape = RoundedCornerShape(8.dp),
            colors = TextFieldDefaults.colors(
                focusedTextColor = YPBlack,
                unfocusedTextColor = YPBlack,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                cursorColor = YPCursorBlue,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                focusedPlaceholderColor = YPTextGray,
                unfocusedPlaceholderColor = YPTextGray,
                focusedLeadingIconColor = YPTextGray,
                unfocusedLeadingIconColor = YPTextGray,
                focusedTrailingIconColor = YPTextGray,
                unfocusedTrailingIconColor = YPTextGray
            )
        )
    }
}

@Composable
private fun HistoryRequests(
    historyList: List<String>,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 200.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        items(historyList.size) { index ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp)
                    .clickable { onClick(historyList[index]) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_history),
                    contentDescription = null,
                    tint = YPTextGray,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = historyList[index],
                    color = YPBlack,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SearchResults(
    screenState: SearchState,
    modifier: Modifier,
    onTrackClick: (Track) -> Unit,
    onRetryClick: () -> Unit
) {
    when (screenState) {
        is SearchState.Initial -> Unit

        is SearchState.Searching -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = YPBlue
                )
            }
        }

        is SearchState.Success -> {
            val tracks = screenState.foundList
            if (tracks.isEmpty()) {
                InformerState(
                    imageRes = R.drawable.ic_no_results,
                    titleText = stringResource(R.string.no_tracks_found),
                    modifier = modifier
                )
            } else {
                LazyColumn(
                    modifier = modifier,
                    contentPadding = PaddingValues(start = 13.dp, end = 13.dp, bottom = 16.dp)
                ) {
                    items(tracks.size) { index ->
                        TrackListItem(
                            track = tracks[index],
                            onClick = { onTrackClick(tracks[index]) }
                        )
                    }
                }
            }
        }

        is SearchState.Fail -> {
            InformerState(
                imageRes = R.drawable.ic_connection_error,
                titleText = stringResource(R.string.connection_problems),
                subtitleText = stringResource(R.string.download_failed),
                buttonText = stringResource(R.string.refresh),
                onButtonClick = onRetryClick,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun InformerState(
    imageRes: Int,
    titleText: String,
    modifier: Modifier = Modifier,
    subtitleText: String? = null,
    buttonText: String? = null,
    onButtonClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 86.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            modifier = Modifier.size(120.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = titleText,
            fontSize = 19.sp,
            color = YPBlack,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        subtitleText?.let {
            Text(
                text = it,
                fontSize = 19.sp,
                color = YPBlack,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }

        if (buttonText != null && onButtonClick != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onButtonClick,
                modifier = Modifier.height(36.dp),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = YPBlue,
                    contentColor = YPWhite
                )
            ) {
                Text(
                    text = buttonText,
                    fontSize = 14.sp
                )
            }
        }
    }
}
