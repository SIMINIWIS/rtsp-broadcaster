[//]: # (# rtsp-broadcaster)

[//]: # ()

[//]: # (This is a simple rtsp broadcaster that can be used to stream videos)

[//]: # (from IP camera &#40;security camera&#41; in the local Wi-Fi network to YouTube.)

[//]: # ()

[//]: # (Due to ffmpeg-kit library became archived, you need to clone the)

[//]: # (ffmpeg-kit repository and build the library yourself and place the .aar)

[//]: # (int the lib directory.)

[//]: # ()

[//]: # (## Usage)

[//]: # ()

[//]: # (1. Clone the repository and open it in Android Studio.)

[//]: # (2. Build the ffmpeg-kit library and place the .aar file in the lib directory)

[//]: # (3. Run the app on your Android device.)

[//]: # (4. Enter the RTSP URL of your IP camera and the YouTube stream key.)

[//]: # (5. Click the "Start Streaming" button to start streaming to YouTube.)

[//]: # ()

[//]: # (## Licensing & Architecture Notes)

[//]: # ()

[//]: # (This project wraps [FFmpegKit]&#40;https://github.com/arthenica/ffmpeg-kit&#41; to handle the network)

[//]: # (routing of the stream.)

[//]: # ()

[//]: # (Because this application relies entirely on stream multiplexing &#40;`-c copy`&#41; to route the raw video)

[//]: # (bytes from RTSP directly to RTMP, it **does not** perform any software video encoding or decoding.)

[//]: # ()

[//]: # (As a result, when building the FFmpeg dependency for this project, you should use the `min` build)

[//]: # (configuration:)

[//]: # ()

[//]: # (* **No GPL Components:** Built without `--enable-gpl`. The underlying FFmpeg library remains under)

[//]: # (  the more relaxed **LGPL v3.0**.)

[//]: # (* **No Patent Encumbrances:** Built without external video encoders like `libx264` or `libx265`,)

[//]: # (  entirely avoiding MPEG-LA software patent distributions.)

[//]: # ()

[//]: # (**Recommended build command:**)

[//]: # ()

[//]: # (`./android.sh --disable-arm-v7a --disable-x86 --disable-x86-64`)