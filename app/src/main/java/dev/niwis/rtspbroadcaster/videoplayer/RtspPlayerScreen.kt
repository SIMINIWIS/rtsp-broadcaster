package dev.niwis.rtspbroadcaster.videoplayer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.niwis.rtspbroadcaster.broadcaster.YouTubeBroadcaster

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RtspPlayerScreen(rtspUrl: String? = null) {
    var rtspUrl by remember { mutableStateOf("rtsp://") }
    var playRequested by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var muted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "RTSP Camera Viewer",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        OutlinedTextField(
            value = rtspUrl,
            onValueChange = {
                rtspUrl = it
                errorMessage = null
                playRequested = false
            },
            label = { Text("RTSP URL  e.g. rtsp://192.168.1.100:554/stream") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val canPlay = rtspUrl.startsWith("rtsp://") && rtspUrl.length > 7

            Button(
                onClick = {
                    if (playRequested) {
                        playRequested = false
                    } else {
                        errorMessage = null
                        playRequested = true
                    }
                },
                enabled = if (playRequested) true else canPlay,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (playRequested) "Stop" else "Play")
            }

            if (playRequested) {
                OutlinedButton(
                    onClick = { muted = !muted },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (muted) "Unmute" else "Mute")
                }
            }
        }
        errorMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (playRequested) {
            RtspVideoPlayer(
                rtspUrl = rtspUrl,
                isMuted = muted,
                onError = {
                    errorMessage = "Failed to play stream. Check the URL and network connection."
                    playRequested = false
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
            // YouTube broadcast section appears once the stream is playing
            YouTubeBroadcaster(cameraRtspUrl = rtspUrl)
        }
    }
}