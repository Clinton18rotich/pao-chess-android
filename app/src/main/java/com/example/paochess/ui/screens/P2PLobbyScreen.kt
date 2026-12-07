package com.example.paochess.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.paochess.data.SocketManager
import com.example.paochess.ui.theme.*

@Composable
fun P2PLobbyScreen(onNavigateToGame: () -> Unit) {
    var isHost by remember { mutableStateOf(false) }
    var ipAddress by remember { mutableStateOf("") }
    var joinIp by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().background(DarkBg).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("👥 Play via Hotspot", color = Orange, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Turn on Mobile Hotspot on ONE phone.", color = LightGrey, fontSize = 12.sp)
        Text("Connect the other phone to that Hotspot.", color = LightGrey, fontSize = 12.sp)
        Spacer(Modifier.height(24.dp))

        if (!isHost) {
            Button(
                onClick = {
                    isHost = true
                    ipAddress = SocketManager.getLocalIpAddress() ?: "192.168.43.1"
                    SocketManager.startHost(onConnected = { onNavigateToGame() })
                },
                colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth().height(60.dp)
            ) { Text("Host Game", fontSize = 18.sp, fontWeight = FontWeight.Bold) }

            Spacer(Modifier.height(24.dp))
            Text("--- OR ---", color = LightGrey)
            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = joinIp,
                onValueChange = { joinIp = it },
                label = { Text("Enter Host IP (e.g. 192.168.43.1)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    if (joinIp.isNotBlank()) {
                        SocketManager.joinHost(joinIp, onConnected = { onNavigateToGame() })
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth().height(60.dp)
            ) { Text("Join Game", fontSize = 18.sp, fontWeight = FontWeight.Bold) }

        } else {
            Text("Hosting on: $ipAddress", color = White, fontSize = 16.sp)
            Spacer(Modifier.height(16.dp))
            Text("Waiting for opponent...", color = Orange, fontSize = 18.sp)
            CircularProgressIndicator(color = Orange)
        }

        Spacer(Modifier.height(24.dp))
        if (errorMsg.isNotEmpty()) {
            Text("⚠️ $errorMsg", color = Red, fontSize = 12.sp)
        }
    }
}
