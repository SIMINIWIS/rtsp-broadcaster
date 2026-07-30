package dev.niwis.rtspbroadcaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.dp
import dev.niwis.rtspbroadcaster.camerafinder.CameraDiscovery
import dev.niwis.rtspbroadcaster.ui.theme.RtspBroadcasterTheme
import dev.niwis.rtspbroadcaster.videoplayer.RtspPlayerScreen
import kotlinx.coroutines.launch
import androidx.compose.ui.text.AnnotatedString
import dev.niwis.rtspbroadcaster.camerafinder.OnvifResolver

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RtspBroadcasterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Holds the camera URL once selected
                    var selectedRtspUrl by remember { mutableStateOf<String?>(null) }

                    if (selectedRtspUrl == null) {
                        CameraFinderScreen(
                            onCameraSelected = { url ->
                                selectedRtspUrl = url
                            }
                        )
                    } else {
                        // Renders your player screen with the selected URL
                        RtspPlayerScreen(rtspUrl = selectedRtspUrl!!)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraFinderScreen(onCameraSelected: (String) -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    var isScanning by remember { mutableStateOf(false) }
    var foundCameras by remember { mutableStateOf<List<String>>(emptyList()) }
    var manualInputUrl by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        OutlinedTextField(
            value = manualInputUrl,
            onValueChange = { manualInputUrl = it },
            label = { Text("RTSP Stream URL") },
            placeholder = { Text("rtsp://...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (manualInputUrl.isNotBlank()) {
                    onCameraSelected(manualInputUrl)
                }
            },
            enabled = manualInputUrl.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Connect to Stream")
        }

        Spacer(modifier = Modifier.height(24.dp))
        Divider()
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                isScanning = true
                coroutineScope.launch {
                    foundCameras = CameraDiscovery.discoverCameras()
                    isScanning = false
                }
            },
            enabled = !isScanning,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isScanning) "Scanning Network..." else "Find IP Cameras")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(foundCameras) { rawIpAddress ->

                var isResolving by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            if (isResolving) return@clickable

                            isResolving = true
                            coroutineScope.launch {
                                val resolvedUrl = OnvifResolver.resolveRtspUrl(rawIpAddress)

                                val finalUrl = resolvedUrl ?: rawIpAddress

                                manualInputUrl = finalUrl
                                clipboardManager.setText(AnnotatedString(finalUrl))
                                isResolving = false
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = rawIpAddress,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = if (isResolving) "Fetching URL from camera..." else "Tap to resolve RTSP URL",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isResolving) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}