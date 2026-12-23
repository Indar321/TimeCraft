package com.digitaltrade.timecraft

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digitaltrade.timecraft.data.TimeCraftDatabase
import com.digitaltrade.timecraft.data.WorkoutSessionEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID

@Composable
fun WorkoutTracker(database: TimeCraftDatabase, accent: Color) {
    val dao = database.dao()
    val history by dao.observeWorkouts().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var activity by remember { mutableStateOf("Strength") }
    var running by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var sessionStart by remember { mutableLongStateOf(0L) }
    var status by remember { mutableStateOf("Ready when you are") }

    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            elapsedSeconds++
        }
    }

    Column(
        Modifier.fillMaxWidth().background(Color(0xFF17191D), RoundedCornerShape(20.dp)).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Text("LIVE WORKOUT TRACKER", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
        Text("Train with intention.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Select an activity, start the timer and end the session to save its real start time, end time and elapsed duration to your phone database.", color = Color(0xFF9A9DA5), fontSize = 10.sp, lineHeight = 15.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Strength", "Running", "Walking").forEach { kind ->
                FilterChip(selected = activity == kind, onClick = { if (!running && sessionStart == 0L) activity = kind }, label = { Text(kind, fontSize = 10.sp) })
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("%02d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60), color = Color.White, fontSize = 43.sp, fontWeight = FontWeight.Black)
        }
        Text(status, color = if (running) accent else Color(0xFF9A9DA5), fontSize = 10.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (!running) {
                        if (sessionStart == 0L) sessionStart = System.currentTimeMillis()
                        running = true
                        status = "Workout timer running • $activity"
                    } else {
                        running = false
                        status = "Paused • resume when ready"
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF08090B))
            ) { Text(if (running) "PAUSE" else if (sessionStart > 0L) "RESUME" else "START", fontWeight = FontWeight.Bold) }
            OutlinedButton(
                onClick = {
                    if (sessionStart > 0L) {
                        val ended = System.currentTimeMillis()
                        val duration = elapsedSeconds.toLong()
                        val record = WorkoutSessionEntity(
                            id = UUID.randomUUID().toString(),
                            activityType = activity,
                            startedAt = sessionStart,
                            endedAt = ended,
                            durationSeconds = duration,
                            source = "phone_timer"
                        )
                        scope.launch {
                            dao.saveWorkout(record)
                            status = "Saved • ${duration / 60} min ${duration % 60} sec"
                        }
                        running = false
                        elapsedSeconds = 0
                        sessionStart = 0L
                    } else {
                        status = "Start a workout before ending it"
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("END & SAVE") }
        }
        Text("SESSION HISTORY • ${history.size}", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        if (history.isEmpty()) {
            Text("No recorded sessions yet. Your first completed timer session will appear here.", color = Color(0xFF9A9DA5), fontSize = 10.sp)
        } else {
            history.take(5).forEach { record ->
                val date = Instant.ofEpochMilli(record.startedAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd MMM • HH:mm"))
                Row(Modifier.fillMaxWidth().background(Color(0xFF22252A), RoundedCornerShape(12.dp)).padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(record.activityType, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(date, color = Color(0xFF9A9DA5), fontSize = 9.sp)
                    }
                    Text("%d:%02d".format(record.durationSeconds / 60, record.durationSeconds % 60), color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("No calories, steps, distance or heart-rate values are estimated. Those fields will appear only after the relevant real sensor integration and permissions are active.", color = Color(0xFF777C85), fontSize = 9.sp, lineHeight = 13.sp)
    }
}
