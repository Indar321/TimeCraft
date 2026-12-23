package com.digitaltrade.timecraft

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun DeviceConnectionPanel() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var devices by remember { mutableStateOf<List<String>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Checking for a paired Wear OS device…") }
    val accent = Color(0xFFD9F45A)

    suspend fun refreshDevices() {
        devices = TimeCraftDeviceSync.connectedDevices(context)
        message = if (devices.isEmpty()) {
            "No connected watch found. Pair your Wear OS watch with this phone and install TimeCraft on both."
        } else {
            "Ready • ${devices.size} connected device(s). Data Layer chooses Bluetooth or Wi-Fi automatically."
        }
    }

    LaunchedEffect(Unit) { refreshDevices() }

    Column(
        Modifier.fillMaxWidth().background(Color(0xFF17191D), RoundedCornerShape(20.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("WATCH ↔ PHONE LINK", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
        Text("One TimeCraft. Two screens.", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text("Sync your selected face, colours, display settings, profile, saved events, workout logs and favourite track between your paired phone and watch.", color = Color(0xFF9A9DA5), fontSize = 11.sp, lineHeight = 16.sp)
        Text(message, color = if (devices.isEmpty()) Color(0xFFFFB36B) else accent, fontSize = 10.sp, lineHeight = 15.sp)
        devices.forEach { name -> Text("●  $name", color = Color.White, fontSize = 11.sp) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    scope.launch {
                        loading = true
                        refreshDevices()
                        val result = TimeCraftDeviceSync.syncNow(context)
                        message = result.fold(
                            { count -> if (count > 0) "Sync sent • $count connected device(s)." else "Snapshot prepared. No paired watch is currently connected." },
                            { "Sync could not complete: ${it.localizedMessage ?: "Check Google Play services and watch pairing."}" }
                        )
                        loading = false
                    }
                },
                enabled = !loading,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF08090B))
            ) {
                if (loading) CircularProgressIndicator(color = Color(0xFF08090B), strokeWidth = 2.dp)
                else Text("SYNC NOW", fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = { scope.launch { refreshDevices() } }, enabled = !loading) {
                Text("Refresh devices", color = Color.White)
            }
        }
        Text("Requires the same TimeCraft app ID/signing identity on a compatible Wear OS watch and Android phone. Pairing is handled by Wear OS; no separate Wi-Fi password or manual Bluetooth socket is needed.", color = Color(0xFF777C85), fontSize = 9.sp, lineHeight = 13.sp)
    }
}
