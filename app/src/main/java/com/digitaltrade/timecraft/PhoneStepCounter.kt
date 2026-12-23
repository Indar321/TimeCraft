package com.digitaltrade.timecraft

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.time.LocalDate

@Composable
fun PhoneStepCounterCard() {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val stepSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) }
    var permissionGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED)
    }
    var steps by remember { mutableLongStateOf(0L) }
    var status by remember {
        mutableStateOf(if (stepSensor == null) "This phone does not expose a hardware step counter." else "Grant activity recognition to read the phone's step sensor.")
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
        status = if (granted) "Reading the phone's hardware step counter." else "Permission denied. No step data is being read."
    }

    DisposableEffect(permissionGranted, stepSensor) {
        if (permissionGranted && stepSensor != null) {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val totalSinceBoot = event.values.firstOrNull()?.toLong() ?: return
                    val prefs = context.getSharedPreferences("timecraft_sensor", Context.MODE_PRIVATE)
                    val today = LocalDate.now().toString()
                    val savedDay = prefs.getString("step_day", "")
                    var baseline = prefs.getLong("step_baseline", -1L)
                    if (savedDay != today || baseline < 0L || totalSinceBoot < baseline) {
                        baseline = totalSinceBoot
                        prefs.edit().putString("step_day", today).putLong("step_baseline", baseline).apply()
                    }
                    steps = (totalSinceBoot - baseline).coerceAtLeast(0L)
                    status = "Live phone sensor • today's count since first reading"
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            val registered = sensorManager.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_NORMAL)
            if (!registered) status = "Could not register the step sensor."
            onDispose { sensorManager.unregisterListener(listener) }
        } else {
            onDispose { }
        }
    }

    Column(
        Modifier.fillMaxWidth().background(Color(0xFF17191D), RoundedCornerShape(18.dp)).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text("PHONE STEP SENSOR", color = Color(0xFFD9F45A), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
        Text(if (permissionGranted && stepSensor != null) steps.toString() else "—", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Black)
        Text(status, color = Color(0xFF9A9DA5), fontSize = 10.sp)
        if (!permissionGranted && stepSensor != null) {
            Button(onClick = { permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD9F45A), contentColor = Color(0xFF08090B))) {
                Text("ALLOW STEP ACCESS", fontWeight = FontWeight.Bold)
            }
        }
    }
}
