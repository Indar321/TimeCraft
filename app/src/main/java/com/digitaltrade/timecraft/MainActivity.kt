package com.digitaltrade.timecraft

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.TimeText
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.format.DateTimeFormatter
import java.util.UUID

private val ink = Color(0xFF080B12)
private val panel = Color(0xFF172131)
private val accent = Color(0xFF69D6FF)
private val dateFormat = DateTimeFormatter.ISO_LOCAL_DATE

data class SavedEvent(val id: String, val title: String, val date: String) {
    fun daysAway(): Long = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(date, dateFormat))
    fun displayDate(): String = LocalDate.parse(date, dateFormat).format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {\n            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)\n        }\n        setContent { TimeCraftApp() }
    }
}

@Composable
private fun TimeCraftApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("timecraft", Context.MODE_PRIVATE) }
    var tab by rememberSaveable { mutableStateOf("Faces") }
    var style by rememberSaveable { mutableStateOf(prefs.getString("style", "Digital Sport") ?: "Digital Sport") }
    var accentIndex by rememberSaveable { mutableStateOf(prefs.getInt("accent", 0)) }
    val accents = listOf(Color(0xFF69D6FF), Color(0xFFFF6B6B), Color(0xFFB7F36B), Color(0xFFC7A6FF), Color(0xFFFFC857))
    val events = remember {
        mutableStateListOf<SavedEvent>().apply {
            prefs.getStringSet("events", emptySet()).orEmpty().forEach { raw ->
                val parts = raw.split("|", limit = 3)
                if (parts.size == 3) add(SavedEvent(parts[0], parts[1], parts[2]))
            }
        }
    }
    MaterialTheme {
        Scaffold(timeText = { TimeText() }) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().background(ink).padding(horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 18.dp, bottom = 4.dp)) {
                        Text("TIMECRAFT", color = accents[accentIndex], fontSize = 17.sp, fontWeight = FontWeight.Black)
                        Text("MAKE TIME YOURS", color = Color.LightGray, fontSize = 8.sp, letterSpacing = 2.sp)
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Faces", "Events", "Fitness").forEach { name ->
                            Button(onClick = { tab = name }) { Text(name, fontSize = 9.sp) }
                        }
                    }
                }
                when (tab) {
                    "Faces" -> {
                        item { SectionTitle("FACE COLLECTION") }
                        items(listOf("Digital Sport", "Industrial", "Luxury Minimal", "Photo Face")) { name ->
                            Chip(
                                onClick = { style = name; prefs.edit().putString("style", name).apply() },
                                label = { Text(name, fontSize = 11.sp) },
                                secondaryLabel = { Text(if (style == name) "Selected" else "Choose style", fontSize = 8.sp) },
                                colors = if (style == name) ChipDefaults.primaryChipColors() else ChipDefaults.secondaryChipColors()
                            )
                        }
                        item { FacePreview(style, accents[accentIndex]) }
                        item { SectionTitle("ACCENT COLOUR") }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                                accents.forEachIndexed { index, colour ->
                                    Surface(
                                        modifier = Modifier.padding(2.dp).clickable {
                                            accentIndex = index
                                            prefs.edit().putInt("accent", index).apply()
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = colour,
                                        content = {}
                                    )
                                }
                            }
                        }
                        item { SmallNote("Your selected style and accent are saved on this watch. Native installable watch-face packages are a separate next-stage deliverable.") }
                    }
                    "Events" -> {
                        item { SectionTitle("IMPORTANT DATES") }
                        item { EventEditor(onAdd = { title, date ->
                            val event = SavedEvent(UUID.randomUUID().toString(), title.trim(), date)
                            events.add(event)
                            prefs.edit().putStringSet("events", events.map { "${it.id}|${it.title}|${it.date}" }.toSet()).apply()
                            scheduleReminder(context, event)
                        }) }
                        if (events.isEmpty()) item { SmallNote("Add birthdays, anniversaries and special dates below. Dates use YYYY-MM-DD.") }
                        items(events, key = { it.id }) { event ->
                            Surface(shape = RoundedCornerShape(16.dp), color = panel, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(event.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(event.displayDate(), color = Color.LightGray, fontSize = 9.sp)
                                    Text(if (event.daysAway() == 0L) "TODAY" else if (event.daysAway() > 0) "${event.daysAway()} DAYS TO GO" else "${-event.daysAway()} DAYS AGO", color = accents[accentIndex], fontSize = 10.sp)
                                    Button(onClick = {
                                        events.remove(event)
                                        prefs.edit().putStringSet("events", events.map { "${it.id}|${it.title}|${it.date}" }.toSet()).apply()
                                        cancelReminder(context, event.id)
                                    }) { Text("Delete", fontSize = 9.sp) }
                                }
                            }
                        }
                    }
                    else -> {
                        item { SectionTitle("ACTIVITY & HEALTH") }
                        item { MetricCard("Step tracking", "Not connected", "Health Services integration is not enabled in this build.") }
                        item { MetricCard("Heart rate", "Not connected", "Requires a supported heart-rate sensor and user permission.") }
                        item { MetricCard("Calories & distance", "Not connected", "No activity values are fabricated or estimated.") }
                        item { SmallNote("Fitness data integration is still pending. This screen intentionally does not display fake health measurements.") }
                    }
                }
                item { Text("TIMECRAFT • 0.2.0", color = Color.Gray, fontSize = 8.sp, modifier = Modifier.padding(vertical = 10.dp)) }
            }
        }
    }
}

@Composable
private fun EventEditor(onAdd: (String, String) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().plusDays(1).format(dateFormat)) }
    Column(
        modifier = Modifier.fillMaxWidth().background(panel, RoundedCornerShape(16.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ADD A DATE", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        LabeledInput("Event name", title, { title = it })
        LabeledInput("Date (YYYY-MM-DD)", date, { date = it })
        Button(onClick = {
            val valid = runCatching { LocalDate.parse(date, dateFormat) }.isSuccess
            if (title.isNotBlank() && valid) {
                onAdd(title, date)
                title = ""
            }
        }, enabled = title.isNotBlank() && runCatching { LocalDate.parse(date, dateFormat) }.isSuccess) {
            Text("Save event", fontSize = 10.sp)
        }
    }
}

@Composable
private fun LabeledInput(label: String, value: String, onValue: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = Color.LightGray, fontSize = 8.sp)
        BasicTextField(
            value = value,
            onValueChange = onValue,
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 11.sp),
            modifier = Modifier.fillMaxWidth().background(Color(0xFF26364A), RoundedCornerShape(8.dp)).padding(9.dp)
        )
    }
}

@Composable
private fun FacePreview(style: String, colour: Color) {
    Surface(shape = RoundedCornerShape(22.dp), color = panel, modifier = Modifier.padding(vertical = 5.dp)) {
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("10:08", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
            Text("WED 23 DEC", color = colour, fontSize = 9.sp, letterSpacing = 2.sp)
            Text(style.uppercase(), color = Color.LightGray, fontSize = 8.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
private fun SectionTitle(value: String) {
    Text(value, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 7.dp))
}

@Composable
private fun MetricCard(title: String, value: String, detail: String) {
    Surface(shape = RoundedCornerShape(16.dp), color = panel, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = Color.LightGray, fontSize = 10.sp)
            Text(value, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = Color.Gray, fontSize = 8.sp)
        }
    }
}

@Composable
private fun SmallNote(value: String) {
    Text(value, color = Color.Gray, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
}

private fun scheduleReminder(context: Context, event: SavedEvent) {
    val date = LocalDate.parse(event.date, dateFormat)
    val trigger = date.atTime(9, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    if (trigger <= System.currentTimeMillis()) return
    val intent = Intent(context, EventReminderReceiver::class.java).apply {
        putExtra("title", event.title)
        putExtra("eventId", event.id)
    }
    val pending = PendingIntent.getBroadcast(context, event.id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
}

private fun cancelReminder(context: Context, id: String) {
    val intent = Intent(context, EventReminderReceiver::class.java)
    val pending = PendingIntent.getBroadcast(context, id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
}
