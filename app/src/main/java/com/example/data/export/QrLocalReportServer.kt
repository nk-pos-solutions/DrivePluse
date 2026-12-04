package com.example.data.export

import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

data class ReportServerHandle(
    val reportUrl: String,
    val pdfUrl: String,
    val hostIp: String,
    val port: Int,
    val isLanReachable: Boolean,
    val localReportUrl: String = "http://127.0.0.1:$port/report.html",
    val isEmulatorOrVirtualNat: Boolean = false
)

/**
 * Lightweight embedded HTTP server for QR-scanned reports.
 * Serves /report.html and /report.pdf over the car head-unit's local Wi-Fi / Hotspot IPv4
 * so mobile phone cameras open the live report directly instead of running a Google Search.
 */
class QrLocalReportServer(
    private val htmlProvider: () -> ByteArray,
    private val pdfProvider: () -> ByteArray,
    private val pdfFilename: String = "drivepulse-report.pdf"
) {
    private val running = AtomicBoolean(false)
    private var serverSocket: ServerSocket? = null
    private val executor = Executors.newCachedThreadPool()

    fun start(): ReportServerHandle? {
        if (running.get()) {
            val port = serverSocket?.localPort ?: return null
            return buildHandle(port)
        }
        return runCatching {
            val socket = ServerSocket(0, 50, InetAddress.getByName("0.0.0.0"))
            socket.reuseAddress = true
            serverSocket = socket
            running.set(true)

            executor.execute {
                while (running.get() && !socket.isClosed) {
                    try {
                        val client = socket.accept()
                        runCatching {
                            executor.execute { handleClient(client) }
                        }.onFailure {
                            runCatching { client.close() }
                        }
                    } catch (_: Exception) {
                        if (!running.get()) break
                    }
                }
            }
            buildHandle(socket.localPort)
        }.getOrNull()
    }

    private fun buildHandle(port: Int): ReportServerHandle {
        val lanInfo = resolvePreferredLanDetails()
        val ip = lanInfo.ip
        val isLan = ip != "127.0.0.1"
        return ReportServerHandle(
            reportUrl = "http://$ip:$port/report.html",
            pdfUrl = "http://$ip:$port/report.pdf",
            hostIp = ip,
            port = port,
            isLanReachable = isLan,
            localReportUrl = "http://127.0.0.1:$port/report.html",
            isEmulatorOrVirtualNat = !isLan && lanInfo.sawVirtualOrEmulatorIp
        )
    }

    private fun handleClient(client: Socket) {
        try {
            client.use { sock ->
                sock.soTimeout = 5000
                val input = BufferedInputStream(sock.getInputStream())
                val reqBuf = ByteArrayOutputStream()
                var prevByte = -1
                var crlfState = 0
                try {
                    while (reqBuf.size() < 8192) {
                        val b = input.read()
                        if (b == -1) break
                        reqBuf.write(b)
                        // Detect both \r\n\r\n and \n\n header terminators
                        if (b == '\n'.code && prevByte == '\n'.code) break
                        crlfState = when {
                            b == '\r'.code && (crlfState == 0 || crlfState == 2) -> crlfState + 1
                            b == '\n'.code && (crlfState == 1 || crlfState == 3) -> crlfState + 1
                            b == '\r'.code -> 1
                            else -> 0
                        }
                        if (crlfState == 4) break
                        if (b != '\r'.code) prevByte = b
                    }
                } catch (_: java.net.SocketTimeoutException) {
                    // Browser speculative preconnect or incomplete header; serve if request line arrived, else close cleanly
                }
                if (reqBuf.size() == 0) return

                val requestLine = reqBuf.toString(StandardCharsets.UTF_8.name())
                    .lineSequence()
                    .firstOrNull()
                    .orEmpty()
                    .trim()
                val parts = requestLine.split(" ").filter { it.isNotBlank() }
                val method = parts.getOrNull(0)?.uppercase().orEmpty()
                val rawTarget = parts.getOrNull(1) ?: "/"
                val path = rawTarget.substringBefore("?").ifBlank { "/" }
                val isHeadOnly = method == "HEAD"

                val out = sock.getOutputStream()
                when (path) {
                    "/favicon.ico" -> {
                        val headers = buildString {
                            append("HTTP/1.1 204 No Content\r\n")
                            append("Access-Control-Allow-Origin: *\r\n")
                            append("Connection: close\r\n\r\n")
                        }.toByteArray(StandardCharsets.US_ASCII)
                        out.write(headers)
                        out.flush()
                    }
                    "/report.pdf" -> {
                        val pdfBytes = pdfProvider()
                        val headers = buildString {
                            append("HTTP/1.1 200 OK\r\n")
                            append("Content-Type: application/pdf\r\n")
                            append("Content-Disposition: attachment; filename=\"$pdfFilename\"\r\n")
                            append("Content-Length: ${pdfBytes.size}\r\n")
                            append("Access-Control-Allow-Origin: *\r\n")
                            append("Cache-Control: no-store\r\n")
                            append("Connection: close\r\n\r\n")
                        }.toByteArray(StandardCharsets.US_ASCII)
                        out.write(headers)
                        if (!isHeadOnly) {
                            out.write(pdfBytes)
                        }
                        out.flush()
                    }
                    "/", "/report.html", "/index.html" -> {
                        val htmlBytes = htmlProvider()
                        val headers = buildString {
                            append("HTTP/1.1 200 OK\r\n")
                            append("Content-Type: text/html; charset=utf-8\r\n")
                            append("Content-Length: ${htmlBytes.size}\r\n")
                            append("Access-Control-Allow-Origin: *\r\n")
                            append("Cache-Control: no-store\r\n")
                            append("Connection: close\r\n\r\n")
                        }.toByteArray(StandardCharsets.US_ASCII)
                        out.write(headers)
                        if (!isHeadOnly) {
                            out.write(htmlBytes)
                        }
                        out.flush()
                    }
                    else -> {
                        val body = "Not Found".toByteArray(StandardCharsets.UTF_8)
                        val headers = buildString {
                            append("HTTP/1.1 404 Not Found\r\n")
                            append("Content-Type: text/plain; charset=utf-8\r\n")
                            append("Content-Length: ${body.size}\r\n")
                            append("Access-Control-Allow-Origin: *\r\n")
                            append("Connection: close\r\n\r\n")
                        }.toByteArray(StandardCharsets.US_ASCII)
                        out.write(headers)
                        if (!isHeadOnly) {
                            out.write(body)
                        }
                        out.flush()
                    }
                }
            }
        } catch (_: Exception) {
            // Client disconnected, reset pipe, or timed out cleanly; never crash server worker thread
        }
    }

    fun stop() {
        running.set(false)
        runCatching { serverSocket?.close() }
        serverSocket = null
        executor.shutdownNow()
    }

    private data class LanResolution(
        val ip: String,
        val sawVirtualOrEmulatorIp: Boolean
    )

    companion object {
        private val BLOCKED_INTERFACE_PREFIXES = listOf(
            "tun", "tap", "ppp", "rmnet", "ccmni", "v4-", "dummy", "sit", "ip_vti", "ip6_vti", "lo"
        )

        fun isPhoneReachableIpv4(ifaceName: String, hostIp: String): Boolean {
            val normalizedIface = ifaceName.trim().lowercase()
            if (BLOCKED_INTERFACE_PREFIXES.any { normalizedIface.startsWith(it) }) {
                return false
            }
            val octets = hostIp.split(".")
            if (octets.size != 4) return false
            val a = octets[0].toIntOrNull() ?: return false
            val b = octets[1].toIntOrNull() ?: return false
            val c = octets[2].toIntOrNull() ?: return false
            val d = octets[3].toIntOrNull() ?: return false
            if (a !in 0..255 || b !in 0..255 || c !in 0..255 || d !in 0..255) return false

            if (a == 127) return false // loopback
            if (a == 169 && b == 254) return false // link-local
            if (a == 10 && b == 0 && (c == 2 || c == 3)) return false // Android QEMU / Genymotion NAT
            if (a == 192 && b == 168 && (c == 232 || c == 56)) return false // Emulator host-only NAT
            if (a == 100 && b in 64..127) return false // Carrier-grade NAT (mobile data)

            // Only true local private LAN / Hotspot addresses
            return a == 10 ||
                (a == 172 && b in 16..31) ||
                (a == 192 && b == 168)
        }

        private fun resolvePreferredLanDetails(): LanResolution {
            return runCatching {
                val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
                val candidates = mutableListOf<Pair<Int, String>>()
                var sawVirtualOrEmulator = false
                for (iface in interfaces) {
                    if (!iface.isUp || iface.isLoopback) continue
                    val name = iface.name.lowercase()
                    val priority = when {
                        name.startsWith("ap") || name.startsWith("swlan") -> 0
                        name.startsWith("wlan") -> 1
                        name.startsWith("eth") -> 2
                        name.startsWith("rndis") || name.startsWith("usb") -> 3
                        else -> 4
                    }
                    for (addr in iface.inetAddresses.toList()) {
                        if (addr is Inet4Address && !addr.isLoopbackAddress) {
                            val host = addr.hostAddress ?: continue
                            if (isPhoneReachableIpv4(name, host)) {
                                candidates.add(priority to host)
                            } else if (host != "127.0.0.1") {
                                sawVirtualOrEmulator = true
                            }
                        }
                    }
                }
                val bestIp = candidates.minByOrNull { it.first }?.second ?: "127.0.0.1"
                LanResolution(ip = bestIp, sawVirtualOrEmulatorIp = sawVirtualOrEmulator)
            }.getOrDefault(LanResolution(ip = "127.0.0.1", sawVirtualOrEmulatorIp = false))
        }

        fun resolvePreferredLanIpv4(): String = resolvePreferredLanDetails().ip
    }
}
