package dev.niwis.rtspbroadcaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import dev.niwis.rtspbroadcaster.ui.theme.RtspBroadcasterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RtspBroadcasterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RtspPlayerScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RtspPlayerScreen() {
    var rtspUrl by remember { mutableStateOf("rtsp://") }
    var playRequested by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    errorMessage = null
                    playRequested = true
                },
                enabled = rtspUrl.startsWith("rtsp://") && rtspUrl.length > 7,
                modifier = Modifier.weight(1f)
            ) {
                Text("Play")
            }
            if (playRequested) {
                OutlinedButton(
                    onClick = { playRequested = false },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Stop")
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
                onError = {
                    errorMessage = "Failed to play stream. Check the URL and network connection."
                    playRequested = false
                }
            )
        }
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun RtspVideoPlayer(rtspUrl: String, onError: () -> Unit) {
    val context = LocalContext.current

    val exoPlayer = remember(rtspUrl) {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(rtspUrl)
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    onError()
                }
            })
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = {
                PlayerView(it).apply {
                    player = exoPlayer
                    useController = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }

    DisposableEffect(rtspUrl) {
        onDispose {
            exoPlayer.release()
        }
    }
}