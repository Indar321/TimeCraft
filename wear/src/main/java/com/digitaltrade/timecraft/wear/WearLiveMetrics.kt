package com.digitaltrade.timecraft.wear

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Text

@Composable
fun WearLiveMetrics() {
    val context = LocalContext.current
    val manager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val heartSensor = remember { manager.getDefaultSensor(Sensor.TYPE_HEART_RATE) }
    val stepSensor = remember { manager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) }
    var heartPermission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.BODY_SENSORS) == PackageManager.PERMISSION_GRANTED) }
    var activityPermission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) }
    var bpm by remember { mutableIntStateOf(0) }
    var steps by remember { mutableLongStateOf(0L) }
    var message by remember { mutableStateOf("Sensor access is optional. Allow it to show watch readings.") }
    val heartLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        heartPermission = granted
        message = if (granted) "Heart-rate sensor permission granted." else "Heart-rate permission denied."
    }
    val stepsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        activityPermission = granted
        message = if (granted) "Step sensor permission granted." else "Activity recognition permission denied."
    }

    DisposableEffect(heartPermission, activityPermission, heartSensor, stepSensor) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_HEART_RATE -> bpm = event.values.firstOrNull()?.toInt() ?: 0
                    Sensor.TYPE_STEP_COUNTER -> steps = event.values.firstOrNull()?.toLong() ?: 0L
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (heartPermission && heartSensor != null) manager.registerListener(listener, heartSensor, SensorManager.SENSOR_DELAY_NORMAL)
        if (activityPermission && stepSensor != null) manager.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_NORMAL)
        onDispose { manager.unregisterListener(listener) }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            WatchMetric("HEART", if (heartPermission && bpm > 0) bpm.toString() else "—")
            WatchMetric("STEPS", if (activityPermission && stepSensor != null && steps > 0L) steps.toString() else "—")
        }
        Text(message, fontSize = 7.sp)
        if (!heartPermission && heartSensor != null) {
            Button(onClick = { heartLauncher.launch(Manifest.permission.BODY_SENSORS) }) { Text("ALLOW HEART RATE") }
        }
        if (!activityPermission && stepSensor != null) {
            Button(onClick = { stepsLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) }) { Text("ALLOW STEPS") }
        }
        if (heartSensor == null && stepSensor == null) Text("No compatible sensors found on this watch.", fontSize = 7.sp)
    }
}

@Composable
private fun WatchMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color(0xFFD9F45A))
        Text(label, fontSize = 7.sp)
    }
}
