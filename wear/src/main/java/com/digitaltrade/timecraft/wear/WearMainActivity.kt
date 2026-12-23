package com.digitaltrade.timecraft.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import kotlinx.coroutines.delay

private val neon = Color(0xFFD9F45A)
private val ink = Color(0xFF08090B)

class WearMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WearTrainingHome() }
    }
}

@Composable
private fun WearTrainingHome() {
    var running by remember { mutableStateOf(false) }
    var elapsed by remember { mutableIntStateOf(0) }
    var activity by remember { mutableStateOf("Strength") }
    var tab by remember { mutableStateOf("TRAIN") }
    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            elapsed++
        }
    }
    MaterialTheme(colors = androidx.wear.compose.material.Colors(
        primary = neon, primaryVariant = neon, secondary = Color(0xFF48C7C4),
        secondaryVariant = Color(0xFF48C7C4), background = ink, surface = Color(0xFF17191D),
        error = Color(0xFFFF756B), onPrimary = ink, onSecondary = ink,
        onBackground = Color.White, onSurface = Color.White, onError = ink
    )) {
        Scaffold(timeText = { TimeText() }) {
            Column(
                Modifier.fillMaxSize().background(ink).padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("TRAIN", "FACE").forEach { label ->
                        Text(label, color = if (tab == label) neon else Color.Gray, fontSize = 10.sp,
                            modifier = Modifier.padding(4.dp).weight(1f).then(Modifier).run { this })
                    }
                }
                if (tab == "FACE") {
                    Text("TIMECRAFT", color = neon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("10:10", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Black)
                    Text("RETRO PIXEL • PREVIEW", color = Color.Gray, fontSize = 8.sp)
                    Text("Steps  —     Heart  —", color = Color.White, fontSize = 10.sp)
                    Text("Apply a face from the phone app", color = Color.Gray, fontSize = 8.sp, textAlign = TextAlign.Center)
                } else {
                    Text("WORKOUT MODE", color = neon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(activity, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("%02d:%02d".format(elapsed / 60, elapsed % 60), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Metric("HEART", "—")
                        Metric("CAL", "—")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Metric("STEPS", "—")
                        Metric("DIST", "—")
                    }
                    Text("LIVE SENSOR DATA APPEARS WHEN PERMITTED", color = Color.Gray, fontSize = 7.sp, textAlign = TextAlign.Center)
                    Button(onClick = { running = !running }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (running) "PAUSE" else if (elapsed > 0) "RESUME" else "START")
                    }
                    Button(onClick = { running = false; elapsed = 0 }, modifier = Modifier.fillMaxWidth()) {
                        Text("END SESSION")
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text("TIMECRAFT • WEAR OS", color = Color.Gray, fontSize = 7.sp)
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Column(Modifier.background(Color(0xFF17191D), RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = neon, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.Gray, fontSize = 7.sp)
    }
}
