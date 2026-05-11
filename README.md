# rtsp-broadcaster

This is a simple rtsp broadcaster that can be used to stream videos
from IP camera (security camera) in the local Wi-Fi network to YouTube.

Due to ffmpeg-kit library became archived, you need to clone the
ffmpeg-kit repository and build the library yourself and place the .aar
int the lib directory.

# Requirements

This project is built using the following versions of the tools
java=21.0.8-tem
gradle=8.13
kotlin=2.0.21

## Usage

1. Clone the repository and open it in Android Studio.
2. Build the ffmpeg-kit library and place the .aar file in the lib directory
3. Run the app on your Android device.
4. Enter the RTSP URL of your IP camera and the YouTube stream key.
5. Click the "Start Streaming" button to start streaming to YouTube.