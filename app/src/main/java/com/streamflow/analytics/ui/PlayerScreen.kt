package com.streamflow.analytics.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.streamflow.analytics.core.ContentSource
import com.streamflow.analytics.core.VideoId

@Composable
fun PlayerScreen(viewModel: PlayerViewModel) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("StreamFlow Player", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { viewModel.onPlayClicked(VideoId("demo-video-1"), ContentSource.HOME_FEED) },
            enabled = state !is PlayerUiState.Loading
        ) {
            Text(if (state is PlayerUiState.Loading) "Loading…" else "Play Video")
        }

        Spacer(Modifier.height(24.dp))

        when (val s = state) {
            is PlayerUiState.Idle -> Unit
            is PlayerUiState.Loading -> CircularProgressIndicator()
            is PlayerUiState.Playing -> Text(
                text = "▶ ${s.streamUrl}",
                style = MaterialTheme.typography.bodySmall
            )
            is PlayerUiState.RequiresSubscription -> Text(
                text = "Subscription required",
                color = MaterialTheme.colorScheme.error
            )
            is PlayerUiState.NotAvailable -> Text(
                text = "Video not available",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
