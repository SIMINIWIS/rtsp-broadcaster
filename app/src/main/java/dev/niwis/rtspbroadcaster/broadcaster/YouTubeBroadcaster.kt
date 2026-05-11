package dev.niwis.rtspbroadcaster.broadcaster

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegSession
import android.os.Handler
import android.os.Looper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTubeBroadcaster(cameraRtspUrl: String) {
    var streamKey by remember { mutableStateOf("") }
    var isStreaming by remember { mutableStateOf(false) }
    var activeSession by remember { mutableStateOf<FFmpegSession?>(null) }  // ADD THIS

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = streamKey,
            onValueChange = { newValue -> streamKey = newValue },
            label = { Text("YouTube Stream Key") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (streamKey.isNotBlank()) {
                    isStreaming = true
                    val rtmpUrl = "rtmp://a.rtmp.youtube.com/live2/$streamKey"
                    val command = "-i $cameraRtspUrl -c copy -f flv $rtmpUrl"

                    val session = FFmpegKit.executeAsync(command) { _ ->  // STORE SESSION
                        Handler(Looper.getMainLooper()).post {
                            isStreaming = false
                            activeSession = null
                        }
                    }
                    activeSession = session  // ADD THIS
                }
            },
            enabled = !isStreaming && streamKey.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isStreaming) "Streaming to YouTube..." else "Start Broadcast")
        }

        // ADD THIS BLOCK ↓
        if (isStreaming) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    activeSession?.cancel()
                    isStreaming = false
                    activeSession = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Stop Broadcast")
            }
        }
        // ADD THIS BLOCK ↑
    }
}