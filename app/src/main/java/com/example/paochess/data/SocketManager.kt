package com.example.paochess.data

import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.*
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket

object SocketManager {
    private const val PORT = 8988
    var isHost = false
    var connected = false
    val incomingBoard = MutableStateFlow<String?>(null)

    private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null
    private var reader: BufferedReader? = null
    private var writer: PrintWriter? = null

    fun getLocalIpAddress(): String? {
        try {
            val en = NetworkInterface.getNetworkInterfaces()
            while (en.hasMoreElements()) {
                val intf = en.nextElement()
                val enumIpAddr = intf.inetAddresses
                while (enumIpAddr.hasMoreElements()) {
                    val inetAddress = enumIpAddr.nextElement()
                    if (!inetAddress.isLoopbackAddress && inetAddress is Inet4Address) {
                        return inetAddress.hostAddress
                    }
                }
            }
        } catch (ex: Exception) {}
        return null
    }

    fun startHost(onConnected: () -> Unit) {
        isHost = true
        CoroutineScope(Dispatchers.IO).launch {
            try {
                serverSocket = ServerSocket(PORT)
                clientSocket = serverSocket?.accept()
                connected = true
                setupStreams()
                withContext(Dispatchers.Main) { onConnected() }
                listenForMessages()
            } catch (e: Exception) {
                Log.e("Socket", "Host error: ${e.message}")
            }
        }
    }

    fun joinHost(ip: String, onConnected: () -> Unit) {
        isHost = false
        CoroutineScope(Dispatchers.IO).launch {
            try {
                clientSocket = Socket(ip, PORT)
                connected = true
                setupStreams()
                withContext(Dispatchers.Main) { onConnected() }
                listenForMessages()
            } catch (e: Exception) {
                Log.e("Socket", "Join error: ${e.message}")
            }
        }
    }

    private fun setupStreams() {
        reader = BufferedReader(InputStreamReader(clientSocket?.inputStream))
        writer = PrintWriter(BufferedWriter(OutputStreamWriter(clientSocket?.outputStream)), true)
    }

    private suspend fun listenForMessages() {
        try {
            while (connected) {
                val msg = reader?.readLine()
                if (msg != null) incomingBoard.value = msg
            }
        } catch (e: Exception) { connected = false }
    }

    fun sendBoardState(serializedBoard: String) {
        writer?.println(serializedBoard)
        writer?.flush()
    }
}
