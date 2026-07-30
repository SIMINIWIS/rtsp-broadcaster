package dev.niwis.rtspbroadcaster.camerafinder

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.SocketTimeoutException

object CameraDiscovery {

    // The ONVIF WS-Discovery SOAP message
    private val PROBE_MESSAGE = """
        <?xml version="1.0" encoding="UTF-8"?>
        <e:Envelope xmlns:e="http://www.w3.org/2003/05/soap-envelope"
        xmlns:w="http://schemas.xmlsoap.org/ws/2004/08/addressing"
        xmlns:d="http://schemas.xmlsoap.org/ws/2005/04/discovery"
        xmlns:dn="http://www.onvif.org/ver10/network/wsdl">
        <e:Header>
        <w:MessageID>uuid:84ede3de-7dec-11d0-c360-f01234567890</w:MessageID>
        <w:To e:mustUnderstand="true">urn:schemas-xmlsoap-org:ws:2005:04:discovery</w:To>
        <w:Action a:mustUnderstand="true">http://schemas.xmlsoap.org/ws/2005/04/discovery/Probe</w:Action>
        </e:Header>
        <e:Body>
        <d:Probe>
        <d:Types>dn:NetworkVideoTransmitter</d:Types>
        </d:Probe>
        </e:Body>
        </e:Envelope>
    """.trimIndent()

    suspend fun discoverCameras(): List<String> = withContext(Dispatchers.IO) {
        val discoveredIps = mutableSetOf<String>()
        var socket: DatagramSocket? = null

        try {
            // Bind to a random local port
            socket = DatagramSocket()
            socket.broadcast = true
            socket.soTimeout = 3000 // Wait 3 seconds for cameras to reply

            // The standard multicast address and port for WS-Discovery
            val multicastAddress = InetAddress.getByName("239.255.255.250")
            val port = 3702

            val requestData = PROBE_MESSAGE.toByteArray()
            val packet = DatagramPacket(requestData, requestData.size, multicastAddress, port)

            // Broadcast the probe to the network
            socket.send(packet)

            // Listen for replies
            val buffer = ByteArray(4096)
            while (true) {
                val receivePacket = DatagramPacket(buffer, buffer.size)
                socket.receive(receivePacket)

                // Extract the IP address of the camera that replied
                val cameraIp = receivePacket.address.hostAddress
                if (cameraIp != null) {
                    discoveredIps.add(cameraIp)
                }
            }
        } catch (e: SocketTimeoutException) {
            // Expected when the 3-second listening window closes
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            socket?.close()
        }

        return@withContext discoveredIps.toList()
    }
}