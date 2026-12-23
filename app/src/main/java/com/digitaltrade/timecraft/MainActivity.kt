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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.UUID
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.digitaltrade.timecraft.data.ProfileEntity
import com.digitaltrade.timecraft.data.TimeCraftDatabase

private val bg = Color(0xFF08090B)
private val surface = Color(0xFF17191D)
private val muted = Color(0xFF9A9DA5)
private val lime = Color(0xFFD9F45A)
private val coral = Color(0xFFFF756B)
private val violet = Color(0xFF9B91F4)
private val cyan = Color(0xFF48C7C4)
private val dateFormat = DateTimeFormatter.ISO_LOCAL_DATE

data class SavedEvent(val id: String, val title: String, val date: String) {
    fun daysAway(): Long = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(date, dateFormat))
    fun displayDate(): String = LocalDate.parse(date, dateFormat).format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
}
data class TaskItem(val id: String, val title: String, val detail: String, val done: Boolean = false)
data class WorkoutRecord(val id: String, val name: String, val category: String, val minutes: Int, val date: String)

private val faceNames = listOf(
    "Minimal White", "Mono Digital", "Sport Matrix", "Chronograph", "Pulse Arc",
    "Retro LCD", "Moonphase", "Aero Panel", "Neon Orbit", "Split Calendar", "Iron Analog"
)
private val workoutTypes = listOf(
    "Walking" to "🚶", "Running" to "🏃", "Cycling" to "🚴", "Strength" to "🏋",
    "Yoga" to "🧘", "Swimming" to "🏊", "Hiking" to "🥾", "HIIT" to "⚡",
    "Dance" to "💃", "Other" to "＋"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
        setContent { TimeCraftApp() }
    }
}

@Composable
private fun TimeCraftApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("timecraft", Context.MODE_PRIVATE) }
    val database = remember { TimeCraftDatabase.get(context) }
    val scope = rememberCoroutineScope()
    var tab by rememberSaveable { mutableStateOf("Home") }
    var selectedFace by rememberSaveable { mutableStateOf(prefs.getString("style", "Minimal White") ?: "Minimal White") }
    var accentIndex by rememberSaveable { mutableIntStateOf(prefs.getInt("accent", 0)) }
    var faceMode by rememberSaveable { mutableStateOf(prefs.getString("faceMode", "Digital") ?: "Digital") }
    var showSeconds by rememberSaveable { mutableStateOf(prefs.getBoolean("seconds", true)) }
    var showDate by rememberSaveable { mutableStateOf(prefs.getBoolean("date", true)) }
    var showSteps by rememberSaveable { mutableStateOf(prefs.getBoolean("steps", true)) }
    var showHeart by rememberSaveable { mutableStateOf(prefs.getBoolean("heart", true)) }
    var showBattery by rememberSaveable { mutableStateOf(prefs.getBoolean("battery", true)) }
    var showWeather by rememberSaveable { mutableStateOf(prefs.getBoolean("weather", false)) }
    var showCreateTask by rememberSaveable { mutableStateOf(false) }
    var taskTitle by rememberSaveable { mutableStateOf("") }
    var taskDetail by rememberSaveable { mutableStateOf("") }
    var profileName by rememberSaveable { mutableStateOf(prefs.getString("profileName", "") ?: "") }
    var profileEmail by rememberSaveable { mutableStateOf(prefs.getString("profileEmail", "") ?: "") }
    var profileAge by rememberSaveable { mutableStateOf(prefs.getString("profileAge", "") ?: "") }
    var profileGender by rememberSaveable { mutableStateOf(prefs.getString("profileGender", "") ?: "") }
    var profileHeight by rememberSaveable { mutableStateOf(prefs.getString("profileHeight", "") ?: "") }
    var profileWeight by rememberSaveable { mutableStateOf(prefs.getString("profileWeight", "") ?: "") }
    var signedIn by rememberSaveable { mutableStateOf(prefs.getBoolean("signedIn", false)) }
    var selectedWorkout by rememberSaveable { mutableStateOf("Walking") }
    var workoutMinutes by rememberSaveable { mutableIntStateOf(30) }
    var showWorkoutForm by rememberSaveable { mutableStateOf(false) }
    var musicTrack by rememberSaveable { mutableStateOf(prefs.getString("bestTrack", "") ?: "") }
    var musicArtist by rememberSaveable { mutableStateOf(prefs.getString("bestArtist", "") ?: "") }
    var favoriteTrack by rememberSaveable { mutableStateOf(prefs.getString("favoriteTrack", "") ?: "") }
    val accents = listOf(lime, cyan, coral, violet, Color(0xFFFFC857), Color(0xFFFF8CCB))
    val accent = accents[accentIndex.coerceIn(accents.indices)]
    val tasks = remember {
        mutableStateListOf<TaskItem>().apply {
            add(TaskItem("1", "Finish project concept", "Design • Today"))
            add(TaskItem("2", "Review weekly progress", "Personal • Tomorrow"))
            add(TaskItem("3", "Plan next workout", "Health • Friday"))
        }
    }
    val events = remember {
        mutableStateListOf<SavedEvent>().apply {
            prefs.getStringSet("events", emptySet()).orEmpty().forEach { raw ->
                val p = raw.split("|", limit = 3)
                if (p.size == 3) add(SavedEvent(p[0], p[1], p[2]))
            }
        }
    }
    val workouts = remember {
        mutableStateListOf<WorkoutRecord>().apply {
            addAll(prefs.getStringSet("workouts", emptySet()).orEmpty().mapNotNull { raw ->
                val p = raw.split("|", limit = 5)
                if (p.size == 5) WorkoutRecord(p[0], p[1], p[2], p[3].toIntOrNull() ?: 0, p[4]) else null
            })
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = bg, surface = surface, primary = lime, onPrimary = bg,
        onBackground = Color.White, onSurface = Color.White, secondary = cyan
    )) {
        Scaffold(
            containerColor = bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF111316), contentColor = Color.White) {
                    listOf("Home" to "⌂", "Music" to "♫", "Exercise" to "↗", "Smartwatch" to "◉", "Profile" to "●").forEach { (name, glyph) ->
                        NavigationBarItem(
                            selected = tab == name, onClick = { tab = name },
                            icon = { Text(glyph, fontSize = 18.sp, color = if (tab == name) accent else muted) },
                            label = { Text(name, fontSize = 9.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = accent, selectedTextColor = accent,
                                indicatorColor = Color(0xFF292D20), unselectedTextColor = muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (tab) {
                    "Home" -> {
                        item { Header("TIMECRAFT", "YOUR TIME. YOUR RHYTHM.", "◷") }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(if (signedIn && profileName.isNotBlank()) "Welcome back, ${profileName.substringBefore(" ")} 👋" else "Make every moment count.", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                                Text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")), color = muted, fontSize = 12.sp)
                            }
                        }
                        item { SectionHeading("TODAY AT A GLANCE", "Live data needs watch connection") }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                StatTile("TASKS DONE", "${tasks.count { it.done }}/${tasks.size}", "Today's planner", accent, Modifier.weight(1f))
                                StatTile("WORKOUTS", workouts.count { it.date == LocalDate.now().toString() }.toString(), "Sessions today", cyan, Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                StatTile("STEPS", "—", "Waiting for health access", coral, Modifier.weight(1f))
                                StatTile("HEART RATE", "—", "Waiting for sensor access", violet, Modifier.weight(1f))
                            }
                        }
                        item { PhoneStepCounterCard() }
                        item { SectionHeading("YOUR CURRENT FACE", "Open studio") }
                        item { FacePreview(selectedFace, accent, faceMode, showSeconds, showDate, showSteps, showHeart, showBattery, showWeather, onClick = { tab = "Smartwatch" }) }
                        item { SectionHeading("TODAY'S PLAN", "Open planner") }
                        items(tasks.take(3), key = { it.id }) { task ->
                            TaskCard(task, onToggle = { t -> val i = tasks.indexOfFirst { it.id == t.id }; if (i >= 0) tasks[i] = tasks[i].copy(done = !tasks[i].done) })
                        }
                        item { SectionHeading("RECENT ACTIVITY", "All activity") }
                        if (workouts.isEmpty()) item { EmptyCard("Your activity story starts here", "Log a workout or connect Wear Health Services to build your history.") }
                        items(workouts.take(2), key = { it.id }) { WorkoutCard(it, accent) }
                        item { SectionHeading("UPCOMING", "Calendar") }
                        if (events.isEmpty()) item { EmptyCard("No upcoming dates", "Add birthdays, anniversaries and reminders in your planner.") }
                        items(events.sortedBy { it.date }.take(2), key = { it.id }) { EventCard(it, accent) }
                    }
                    "Smartwatch" -> {
                        item { Header("WATCH STUDIO", "DESIGN YOUR OWN FACE", "◉") }
                        item { Text("Your watch. Your signature.", fontSize = 25.sp, fontWeight = FontWeight.Bold) }
                        item { Text("Choose a design, change its details and preview your layout.", color = muted, fontSize = 12.sp) }
                        item { FacePreview(selectedFace, accent, faceMode, showSeconds, showDate, showSteps, showHeart, showBattery, showWeather) }
                        item { SectionHeading("FACE COLLECTION", "${faceNames.size} original styles") }
                        items(faceNames) { face ->
                            FaceChoice(face, selectedFace == face, accent) {
                                selectedFace = face
                                prefs.edit().putString("style", face).apply()
                            }
                        }
                        item { SectionHeading("DISPLAY STYLE", "Choose") }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Digital", "Analog", "Hybrid").forEach { mode ->
                                    FilterChip(selected = faceMode == mode, onClick = { faceMode = mode; prefs.edit().putString("faceMode", mode).apply() }, label = { Text(mode) })
                                }
                            }
                        }
                        item { SectionHeading("ACCENT PALETTE", "Tap to apply") }
                        item {
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                accents.forEachIndexed { i, c ->
                                    Box(Modifier.size(38.dp).background(c, CircleShape).clickable {
                                        accentIndex = i; prefs.edit().putInt("accent", i).apply()
                                    }, contentAlignment = Alignment.Center) {
                                        if (accentIndex == i) Text("✓", color = bg, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                        item { SectionHeading("COMPLICATIONS", "Show or hide") }
                        item { SettingSwitch("Seconds", "Show a seconds indicator", showSeconds) { showSeconds = it; prefs.edit().putBoolean("seconds", it).apply() } }
                        item { SettingSwitch("Date and day", "Display today's date", showDate) { showDate = it; prefs.edit().putBoolean("date", it).apply() } }
                        item { SettingSwitch("Steps", "Reserve a complication for steps", showSteps) { showSteps = it; prefs.edit().putBoolean("steps", it).apply() } }
                        item { SettingSwitch("Heart rate", "Reserve a complication for BPM", showHeart) { showHeart = it; prefs.edit().putBoolean("heart", it).apply() } }
                        item { SettingSwitch("Battery", "Show watch battery indicator", showBattery) { showBattery = it; prefs.edit().putBoolean("battery", it).apply() } }
                        item { SettingSwitch("Weather", "Reserve a weather complication", showWeather) { showWeather = it; prefs.edit().putBoolean("weather", it).apply() } }
                        item { InfoNote("These settings customize the in-app face preview and are saved on this device. Deploying a selectable system watch face still requires a Watch Face Format module and watch-side installation.") }
                    }
                    "Exercise" -> {
                        item { Header("ACTIVITY LAB", "MOVE MORE. FEEL BETTER.", "↗") }
                        item { Text("Every kind of movement counts.", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        item { Text("Pick an activity and log a session. Sensor-based tracking will be connected through Wear Health Services.", color = muted, fontSize = 12.sp) }
                        item { WorkoutTracker(database = database, accent = accent) }
                        item { SectionHeading("ACTIVITY CATEGORIES", "10 categories") }
                        items(workoutTypes.chunked(2)) { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { (name, emoji) ->
                                    Column(Modifier.weight(1f).background(surface, RoundedCornerShape(18.dp)).clickable {
                                        selectedWorkout = name; showWorkoutForm = true
                                    }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(emoji, fontSize = 23.sp)
                                        Text(name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text("Select activity  ›", color = muted, fontSize = 10.sp)
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                        if (showWorkoutForm) {
                            item {
                                Column(Modifier.fillMaxWidth().background(Color(0xFF20251A), RoundedCornerShape(20.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("LOG SESSION • $selectedWorkout", color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("Duration: $workoutMinutes minutes", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Slider(value = workoutMinutes.toFloat(), onValueChange = { workoutMinutes = it.toInt() }, valueRange = 5f..180f, steps = 34)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = {
                                            val record = WorkoutRecord(UUID.randomUUID().toString(), selectedWorkout, "Manual log", workoutMinutes, LocalDate.now().toString())
                                            workouts.add(0, record)
                                            prefs.edit().putStringSet("workouts", workouts.map { "${it.id}|${it.name}|${it.category}|${it.minutes}|${it.date}" }.toSet()).apply()
                                            showWorkoutForm = false
                                        }, colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = bg)) { Text("Save session") }
                                        OutlinedButton(onClick = { showWorkoutForm = false }) { Text("Cancel") }
                                    }
                                }
                            }
                        }
                        item { SectionHeading("YOUR ACTIVITY HISTORY", "${workouts.size} sessions") }
                        if (workouts.isEmpty()) item { EmptyCard("No sessions recorded", "Choose a category above to add your first activity.") }
                        items(workouts, key = { it.id }) { record ->
                            WorkoutCard(record, accent, onDelete = {
                                workouts.remove(record)
                                prefs.edit().putStringSet("workouts", workouts.map { "${it.id}|${it.name}|${it.category}|${it.minutes}|${it.date}" }.toSet()).apply()
                            })
                        }
                        item { InfoNote("Manual workout logs are saved locally. Steps, distance, calories, heart rate, GPS routes and automatic exercise detection are not yet connected to watch sensors.") }
                    }
                    "Plan" -> {
                        item { Header("DAILY PLANNER", "CALENDAR • TASKS • REMINDERS", "▦") }
                        item { Text("Make room for what matters.", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        item { SectionHeading("THIS WEEK", "Daily view") }
                        item {
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (0..6).forEach { offset ->
                                    val date = LocalDate.now().plusDays(offset.toLong())
                                    Column(Modifier.width(48.dp).background(if (offset == 0) accent else surface, RoundedCornerShape(14.dp)).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Text(date.format(DateTimeFormatter.ofPattern("EEE")).uppercase(), color = if (offset == 0) bg else muted, fontSize = 9.sp)
                                        Text(date.dayOfMonth.toString(), color = if (offset == 0) bg else Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        Box(Modifier.size(5.dp).background(if (tasks.isNotEmpty() && offset == 0) if (offset == 0) bg else accent else muted, CircleShape))
                                    }
                                }
                            }
                        }
                        item { SectionHeading("TASKS", "${tasks.count { !it.done }} remaining") }
                        item {
                            Button(onClick = { showCreateTask = !showCreateTask }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = bg), shape = RoundedCornerShape(14.dp)) {
                                Text(if (showCreateTask) "CLOSE TASK FORM" else "+  ADD A TASK", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (showCreateTask) item {
                            Column(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(18.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                OutlinedTextField(taskTitle, { taskTitle = it }, label = { Text("Task title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(taskDetail, { taskDetail = it }, label = { Text("Category / due date") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Button(onClick = {
                                    if (taskTitle.isNotBlank()) {
                                        tasks.add(0, TaskItem(UUID.randomUUID().toString(), taskTitle.trim(), taskDetail.ifBlank { "Personal • Today" }))
                                        taskTitle = ""; taskDetail = ""; showCreateTask = false
                                    }
                                }, enabled = taskTitle.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = bg)) { Text("Save task") }
                            }
                        }
                        items(tasks, key = { it.id }) { task ->
                            TaskCard(task, onToggle = { t -> val i = tasks.indexOfFirst { it.id == t.id }; if (i >= 0) tasks[i] = tasks[i].copy(done = !tasks[i].done) }, onDelete = { tasks.remove(task) })
                        }
                        item { SectionHeading("IMPORTANT DATES", "Birthdays • Events") }
                        item { EventCreator(onAdd = { title, date ->
                            val event = SavedEvent(UUID.randomUUID().toString(), title, date)
                            events.add(event)
                            prefs.edit().putStringSet("events", events.map { "${it.id}|${it.title}|${it.date}" }.toSet()).apply()
                            scheduleReminder(context, event)
                        }) }
                        items(events, key = { it.id }) { event ->
                            EventCard(event, accent, onDelete = {
                                events.remove(event)
                                prefs.edit().putStringSet("events", events.map { "${it.id}|${it.title}|${it.date}" }.toSet()).apply()
                                cancelReminder(context, event.id)
                            })
                        }
                    }
                    "Music" -> {
                        item { Header("SOUNDTRACK", "YOUR MUSIC SPACE", "♫") }
                        item { Text("The tracks that move you.", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        item { InfoNote("Music player connection is not active yet. This section lets you save your favourite track details while media-session integration is prepared.") }
                        item { SectionHeading("YOUR ALL-TIME FAVOURITE", "Personal pick") }
                        item {
                            Column(Modifier.fillMaxWidth().background(Color(0xFF25213A), RoundedCornerShape(20.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("♫", color = violet, fontSize = 30.sp)
                                Text(if (favoriteTrack.isBlank()) "Set your signature track" else favoriteTrack, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(if (favoriteTrack.isBlank()) "Your personal soundtrack" else "Saved as your favourite", color = muted, fontSize = 11.sp)
                                OutlinedButton(onClick = { musicTrack = favoriteTrack; tab = "Profile" }) { Text("Edit music profile") }
                            }
                        }
                        item { SectionHeading("RECENTLY PLAYED", "Add manually") }
                        item {
                            Column(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(18.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                OutlinedTextField(musicTrack, { musicTrack = it }, label = { Text("Track name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(musicArtist, { musicArtist = it }, label = { Text("Artist") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Button(onClick = {
                                    if (musicTrack.isNotBlank()) {
                                        favoriteTrack = musicTrack.trim()
                                        prefs.edit().putString("bestTrack", musicTrack.trim()).putString("bestArtist", musicArtist.trim()).putString("favoriteTrack", musicTrack.trim()).apply()
                                    }
                                }, enabled = musicTrack.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = violet, contentColor = bg)) { Text("Save favourite track") }
                            }
                        }
                        item { SectionHeading("MUSIC CONTROLS", "Coming with media access") }
                        item { SettingRow("Playback controls", "Play, pause, skip and volume from your watch") }
                        item { SettingRow("Listening history", "Track your most-played songs and artists") }
                        item { SettingRow("Workout soundtrack", "Connect music sessions to exercise activity") }
                    }
                    "Profile" -> {
                        item { Header("YOUR IDENTITY", "PROFILE • PREFERENCES • SYNC", "●") }
                        item { Text(if (signedIn) "Your TimeCraft profile" else "A space that is yours.", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                        item { DeviceConnectionPanel() }
                        item {
                            Column(Modifier.fillMaxWidth().background(Color(0xFF20251A), RoundedCornerShape(22.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(Modifier.size(58.dp).background(accent, CircleShape), contentAlignment = Alignment.Center) {
                                    Text(if (profileName.isBlank()) "TC" else profileName.take(1).uppercase(), color = bg, fontSize = 23.sp, fontWeight = FontWeight.Black)
                                }
                                Text(if (signedIn) profileName.ifBlank { "TimeCraft Member" } else "Create your local profile", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Text(if (signedIn) profileEmail else "Save your name and email on this device.", color = muted, fontSize = 11.sp)
                                OutlinedTextField(profileName, { profileName = it }, label = { Text("Your name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(profileEmail, { profileEmail = it }, label = { Text("Email address") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(profileAge, { profileAge = it.filter(Char::isDigit).take(3) }, label = { Text("Age (years)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(profileGender, { profileGender = it }, label = { Text("Gender (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(profileHeight, { profileHeight = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) }, label = { Text("Height cm") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(profileWeight, { profileWeight = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) }, label = { Text("Weight kg") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Button(onClick = {
                                    if (profileName.isNotBlank() && profileEmail.contains("@")) {
                                        signedIn = true
                                        prefs.edit().putString("profileName", profileName.trim()).putString("profileEmail", profileEmail.trim()).putBoolean("signedIn", true).apply()
                                        prefs.edit().putString("profileAge", profileAge).putString("profileGender", profileGender).putString("profileHeight", profileHeight).putString("profileWeight", profileWeight).apply()
                                        scope.launch {
                                            database.dao().saveProfile(ProfileEntity(
                                                displayName = profileName.trim(), email = profileEmail.trim(),
                                                age = profileAge.toIntOrNull(), gender = profileGender,
                                                heightCm = profileHeight.toFloatOrNull(), weightKg = profileWeight.toFloatOrNull()
                                            ))
                                        }
                                    }
                                }, enabled = profileName.isNotBlank() && profileEmail.contains("@"), modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = bg)) {
                                    Text(if (signedIn) "UPDATE PROFILE" else "SAVE LOCAL PROFILE", fontWeight = FontWeight.Bold)
                                }
                                if (signedIn) TextButton(onClick = { signedIn = false; prefs.edit().putBoolean("signedIn", false).apply() }) { Text("Sign out on this device", color = coral) }
                            }
                        }
                        item { SectionHeading("YOUR PERSONAL WATCH", "Saved locally") }
                        item { FacePreview(selectedFace, accent, faceMode, showSeconds, showDate, showSteps, showHeart, showBattery, showWeather) }
                        item { SectionHeading("PERSONAL HIGHLIGHTS", "Your records") }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                StatTile("SESSIONS", workouts.size.toString(), "Logged activities", cyan, Modifier.weight(1f))
                                StatTile("FAVOURITE TRACK", if (favoriteTrack.isBlank()) "—" else "♫", if (favoriteTrack.isBlank()) "Not set yet" else favoriteTrack, violet, Modifier.weight(1f))
                            }
                        }
                        item { SettingRow("Privacy and permissions", "Health, notifications and device access") }
                        item { SettingRow("Cloud backup and sync", "Requires account service integration") }
                        item { InfoNote("Your profile is stored locally in the Room database on this phone. This is not online authentication; account recovery and cloud backup require a secure account service. BMI is an estimate, not a medical assessment.") }
                    }
                }
                item { Text("TIMECRAFT  •  DESIGNED FOR YOUR DAY", color = Color(0xFF62666E), fontSize = 9.sp, letterSpacing = 1.4.sp, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), textAlign = TextAlign.Center) }
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String, symbol: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = lime, fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text(subtitle, color = muted, fontSize = 8.sp, letterSpacing = 1.3.sp)
        }
        Box(Modifier.size(38.dp).background(surface, CircleShape), contentAlignment = Alignment.Center) { Text(symbol, fontSize = 19.sp, color = lime) }
    }
}
@Composable
private fun SectionHeading(title: String, action: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
        if (action.isNotBlank()) Text(action, color = lime, fontSize = 9.sp)
    }
}
@Composable
private fun StatTile(label: String, value: String, detail: String, tint: Color, modifier: Modifier = Modifier) {
    Column(modifier.background(tint, RoundedCornerShape(19.dp)).padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(label, color = Color(0xFF252820), fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
        Text(value, color = Color(0xFF11130D), fontSize = 22.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(detail, color = Color(0xFF34372C), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
@Composable
private fun FacePreview(name: String, tint: Color, mode: String, seconds: Boolean, date: Boolean, steps: Boolean, heart: Boolean, battery: Boolean, weather: Boolean, onClick: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(25.dp)
    Column((if (onClick != null) Modifier.clickable { onClick() } else Modifier).fillMaxWidth().background(Color(0xFF050608), shape).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name.uppercase(), color = tint, fontSize = 9.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
            Text("TIMECRAFT", color = Color(0xFF777B82), fontSize = 8.sp)
        }
        if (mode == "Analog") {
            Box(Modifier.fillMaxWidth().height(172.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(164.dp).background(Color(0xFF101216), CircleShape), contentAlignment = Alignment.Center) {
                    Text("12\n•      •\n6", color = Color.LightGray, fontSize = 16.sp, textAlign = TextAlign.Center, lineHeight = 48.sp)
                    Text("10:10", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Light)
                    Box(Modifier.width(3.dp).height(64.dp).background(tint).offset(y = (-24).dp))
                }
            }
        } else {
            Text(if (seconds) "10:10:42" else "10:10", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Light, letterSpacing = (-1).sp)
        }
        if (date) Text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEE  dd MMM")).uppercase(), color = Color(0xFFB4B8BE), fontSize = 10.sp, letterSpacing = 1.2.sp)
        if (mode != "Digital") Text("ANALOG HANDS  •  DIGITAL READOUT", color = tint, fontSize = 8.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            if (steps) MiniComplication("STEPS", "—", tint, Modifier.weight(1f))
            if (heart) MiniComplication("HEART", "— BPM", coral, Modifier.weight(1f))
            if (battery) MiniComplication("BATTERY", "—%", cyan, Modifier.weight(1f))
            if (weather) MiniComplication("WEATHER", "—°", violet, Modifier.weight(1f))
        }
        Text("PREVIEW • DATA VALUES ARE PLACEHOLDERS", color = Color(0xFF747982), fontSize = 7.sp, letterSpacing = 1.sp)
    }
}
@Composable
private fun MiniComplication(label: String, value: String, tint: Color, modifier: Modifier) {
    Column(modifier.background(Color(0xFF171A1F), RoundedCornerShape(10.dp)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = tint, fontSize = 7.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}
@Composable
private fun FaceChoice(name: String, selected: Boolean, tint: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(17.dp)).clickable { onClick() }.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(52.dp).background(Color.Black, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Text(if (name.contains("Analog") || name.contains("Chronograph") || name.contains("Moon")) "◷" else "10:10", color = tint, fontSize = if (name.contains("Analog")) 23.sp else 13.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(if (selected) "SELECTED • CUSTOMIZE BELOW" else "TAP TO SELECT", color = if (selected) tint else muted, fontSize = 8.sp, letterSpacing = .7.sp)
        }
        Text(if (selected) "✓" else "›", color = tint, fontSize = 20.sp)
    }
}
@Composable
private fun TaskCard(task: TaskItem, onToggle: (TaskItem) -> Unit, onDelete: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(17.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(23.dp).background(if (task.done) lime else Color(0xFF30343A), CircleShape).clickable { onToggle(task) }, contentAlignment = Alignment.Center) {
            Text(if (task.done) "✓" else "", color = bg, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f).padding(start = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(task.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = if (task.done) muted else Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(task.detail, color = muted, fontSize = 9.sp)
        }
        if (onDelete != null) Text("×", color = coral, fontSize = 21.sp, modifier = Modifier.clickable { onDelete() }.padding(start = 8.dp))
    }
}
@Composable
private fun WorkoutCard(record: WorkoutRecord, tint: Color, onDelete: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(17.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).background(Color(0xFF292D20), CircleShape), contentAlignment = Alignment.Center) { Text("↗", color = tint, fontSize = 19.sp) }
        Column(Modifier.weight(1f).padding(start = 11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(record.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("${record.minutes} min • ${record.date}", color = muted, fontSize = 9.sp)
        }
        if (onDelete != null) Text("×", color = coral, fontSize = 21.sp, modifier = Modifier.clickable { onDelete() })
    }
}
@Composable
private fun EventCreator(onAdd: (String, String) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().plusDays(1).format(dateFormat)) }
    Column(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(17.dp)).padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("ADD A DATE", color = lime, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(title, { title = it }, label = { Text("Birthday, anniversary, event...") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(date, { date = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = { if (title.isNotBlank() && runCatching { LocalDate.parse(date, dateFormat) }.isSuccess) { onAdd(title.trim(), date); title = "" } },
            enabled = title.isNotBlank() && runCatching { LocalDate.parse(date, dateFormat) }.isSuccess,
            colors = ButtonDefaults.buttonColors(containerColor = lime, contentColor = bg)) { Text("Save important date") }
    }
}
@Composable
private fun EventCard(event: SavedEvent, tint: Color, onDelete: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(16.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(event.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(event.displayDate(), color = muted, fontSize = 9.sp)
            Text(if (event.daysAway() == 0L) "TODAY" else if (event.daysAway() > 0) "${event.daysAway()} DAYS TO GO" else "${-event.daysAway()} DAYS AGO", color = tint, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
        if (onDelete != null) Text("×", color = coral, fontSize = 21.sp, modifier = Modifier.clickable { onDelete() })
    }
}
@Composable
private fun SettingSwitch(title: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(16.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(detail, color = muted, fontSize = 9.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
@Composable
private fun SettingRow(title: String, detail: String) {
    Column(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(15.dp)).padding(13.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        Text(detail, color = muted, fontSize = 9.sp)
    }
}
@Composable
private fun EmptyCard(title: String, detail: String) {
    Column(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(16.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(detail, color = muted, fontSize = 10.sp)
    }
}
@Composable
private fun InfoNote(text: String) {
    Text(text, color = muted, fontSize = 9.sp, lineHeight = 14.sp, modifier = Modifier.fillMaxWidth().background(Color(0xFF141619), RoundedCornerShape(13.dp)).padding(12.dp))
}
private fun scheduleReminder(context: Context, event: SavedEvent) {
    val date = LocalDate.parse(event.date, dateFormat)
    val trigger = date.atTime(9, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    if (trigger <= System.currentTimeMillis()) return
    val intent = Intent(context, EventReminderReceiver::class.java).apply { putExtra("title", event.title); putExtra("eventId", event.id) }
    val pending = PendingIntent.getBroadcast(context, event.id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
}
private fun cancelReminder(context: Context, id: String) {
    val intent = Intent(context, EventReminderReceiver::class.java)
    val pending = PendingIntent.getBroadcast(context, id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
}
