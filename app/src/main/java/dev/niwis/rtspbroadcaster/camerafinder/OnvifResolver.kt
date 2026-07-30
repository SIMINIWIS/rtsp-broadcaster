package dev.niwis.rtspbroadcaster.camerafinder

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.regex.Pattern

object OnvifResolver {

    private val client = OkHttpClient()
    private val xmlMediaType = "application/soap+xml; charset=utf-8".toMediaType()

    // 1. SOAP Request to get the list of Profiles
    private val GET_PROFILES_XML = """
        <soap:Envelope xmlns:soap="http://www.w3.org/2003/05/soap-envelope" xmlns:trt="http://www.onvif.org/ver10/media/wsdl">
            <soap:Body>
                <trt:GetProfiles/>
            </soap:Body>
        </soap:Envelope>
    """.trimIndent()

    // 2. SOAP Request to get the Stream URL for a specific profile token
    private fun getStreamUriXml(profileToken: String) = """
        <soap:Envelope xmlns:soap="http://www.w3.org/2003/05/soap-envelope" xmlns:trt="http://www.onvif.org/ver10/media/wsdl" xmlns:tt="http://www.onvif.org/ver10/schema">
            <soap:Body>
                <trt:GetStreamUri>
                    <trt:StreamSetup>
                        <tt:Stream>RTP-Unicast</tt:Stream>
                        <tt:Transport>
                            <tt:Protocol>RTSP</tt:Protocol>
                        </tt:Transport>
                    </trt:StreamSetup>
                    <trt:ProfileToken>$profileToken</trt:ProfileToken>
                </trt:GetStreamUri>
            </soap:Body>
        </soap:Envelope>
    """.trimIndent()

    suspend fun resolveRtspUrl(ipAddress: String): String? = withContext(Dispatchers.IO) {
        try {
            // Step 1: Ask the camera for its media profiles
            val mediaServiceUrl = "http://$ipAddress/onvif/Media"

            val profilesRequest = Request.Builder()
                .url(mediaServiceUrl)
                .post(GET_PROFILES_XML.toRequestBody(xmlMediaType))
                .build()

            val profilesResponse = client.newCall(profilesRequest).execute()
            val profilesXml = profilesResponse.body?.string() ?: return@withContext null

            // Use regex to extract the first Profile token (e.g., "Profile_1")
            // A robust XML parser is better, but regex works fine for this simple ONVIF task
            val tokenPattern = Pattern.compile("token=\"([^\"]+)\"")
            val tokenMatcher = tokenPattern.matcher(profilesXml)

            if (!tokenMatcher.find()) return@withContext null
            val profileToken = tokenMatcher.group(1)

            // Step 2: Ask the camera for the RTSP URL of that specific profile
            val streamRequest = Request.Builder()
                .url(mediaServiceUrl)
                .post(getStreamUriXml(profileToken).toRequestBody(xmlMediaType))
                .build()

            val streamResponse = client.newCall(streamRequest).execute()
            val streamXml = streamResponse.body?.string() ?: return@withContext null

            // Extract the actual RTSP URI from the response
            val uriPattern = Pattern.compile("<tt:Uri>(.+?)</tt:Uri>")
            val uriMatcher = uriPattern.matcher(streamXml)

            if (uriMatcher.find()) {
                return@withContext uriMatcher.group(1)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext null
    }
}