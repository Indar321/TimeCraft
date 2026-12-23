package com.digitaltrade.timecraft

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.MaterialTheme as WearMaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.TimeText

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TimeCraftApp() }
    }
}

@Composable
private fun TimeCraftApp() {
    var selectedTab by rememberSaveable { mutableStateOf("Discover") }
    var selectedStyle by rememberSaveable { mutableStateOf("Digital Sport") }
    val styles = listOf("Digital Sport", "Industrial", "Luxury Minimal", "Photo Face")
    WearMaterialTheme {
        Scaffold(timeText = { TimeText() }) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().background(Color(0xFF080B12)).padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)) {
                        Text("TIMECRAFT", color = Color(0xFF69D6FF), fontSize = 17.sp, fontWeight = FontWeight.Black)
                        Text("Make time yours.", color = Color.LightGray, fontSize = 10.sp)
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Discover", "Fitness", "Events").forEach { tab ->
                            Button(onClick = { selectedTab = tab }) { Text(tab, fontSize = 9.sp) }
                        }
                    }
                }
                when (selectedTab) {
                    "Discover" -> {
                        item { SectionTitle("WATCH FACE COLLECTION") }
                        items(styles.size) { index ->
                            val style = styles[index]
                            Chip(
                                onClick = { selectedStyle = style },
                                label = { Text(style, fontSize = 12.sp) },
                                secondaryLabel = { Text(if (selectedStyle == style) "Selected style" else "Tap to preview", fontSize = 9.sp) },
                                colors = ChipDefaults.secondaryChipColors()
                            )
                        }
                        item {
                            Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFF172131), modifier = Modifier.padding(vertical = 6.dp)) {
                                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("10:08", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                                    Text(selectedStyle.uppercase(), color = Color(0xFF69D6FF), fontSize = 9.sp)
                                    Text("Preview concept", color = Color.LightGray, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                    "Fitness" -> {
                        item { SectionTitle("YOUR ACTIVITY") }
                        item { MetricCard("Steps", "—", "Connect Health Services to read activity") }
                        item { MetricCard("Heart rate", "—", "Available on supported watch hardware") }
                        item { MetricCard("Calories / distance", "—", "Fitness tracking is planned") }
                    }
                    else -> {
                        item { SectionTitle("IMPORTANT DATES") }
                        item { MetricCard("Birthdays", "No dates yet", "Event reminders are coming next") }
                        item { MetricCard("Anniversaries", "No dates yet", "Add and manage dates in a future update") }
                        item { MetricCard("Countdowns", "—", "Countdown widgets are planned") }
                    }
                }
                item {
                    Text("Prototype 0.1.0 • Companion app preview", color = Color.Gray, fontSize = 8.sp, modifier = Modifier.padding(vertical = 12.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(value: String) {
    Text(value, color = Color(0xFF69D6FF), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun MetricCard(title: String, value: String, detail: String) {
    Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFF172131)) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = Color.LightGray, fontSize = 10.sp)
            Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = Color.Gray, fontSize = 8.sp)
        }
    }
}
