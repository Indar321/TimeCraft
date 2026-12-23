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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.UUID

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
    var tab by rememberSaveable { mutableStateOf("Home") }
    var selectedFace by rememberSaveable { mutableStateOf(prefs.getString("style", "Digital Sport") ?: "Digital Sport") }
    var accentIndex by rememberSaveable { mutableIntStateOf(prefs.getInt("accent", 0)) }
    var showCreateTask by rememberSaveable { mutableStateOf(false) }
    var taskTitle by rememberSaveable { mutableStateOf("") }
    var taskDetail by rememberSaveable { mutableStateOf("") }
    var taskDate by rememberSaveable { mutableStateOf("Today") }
    var musicEnabled by rememberSaveable { mutableStateOf(false) }
    var stepsEnabled by rememberSaveable { mutableStateOf(true) }
    var heartEnabled by rememberSaveable { mutableStateOf(true) }
    var notificationsEnabled by rememberSaveable { mutableStateOf(true) }
    val accents = listOf(lime, cyan, coral, violet, Color(0xFFFFC857))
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

    MaterialTheme(colorScheme = darkColorScheme(
        background = bg, surface = surface, primary = lime, onPrimary = bg,
        onBackground = Color.White, onSurface = Color.White, secondary = cyan
    )) {
        Scaffold(
            containerColor = bg,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF111316), contentColor = Color.White) {
                    listOf("Home" to "⌂", "Faces" to "◉", "Tasks" to "▤", "Settings" to "⚙").forEach { (name, glyph) ->
                        NavigationBarItem(
                            selected = tab == name,
                            onClick = { tab = name },
                            icon = { Text(glyph, fontSize = 20.sp, color = if (tab == name) lime else muted) },
                            label = { Text(name, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = lime, selectedTextColor = lime,
                                indicatorColor = Color(0xFF292D20), unselectedTextColor = muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                when (tab) {
                    "Home" -> {
                        item { Header("TIMECRAFT", "YOUR TIME. YOUR RHYTHM.", "☻") }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Hello, there 👋", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                                Text("Here’s your day at a glance.", color = muted, fontSize = 13.sp)
                            }
                        }
                        item { SectionHeading("OVERVIEW", "Today") }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatTile("FOCUS", "2h 40m", "↑ 12% this week", lime, Modifier.weight(1f))
                                StatTile("TASKS", "${tasks.count { it.done }}/${tasks.size}", "Completed", cyan, Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                StatTile("STEPS", "—", "Connect a watch", coral, Modifier.weight(1f))
                                StatTile("HEART RATE", "—", "No live data", violet, Modifier.weight(1f))
                            }
                        }
                        item { SectionHeading("UP NEXT", "See all") }
                        items(tasks.take(2), key = { it.id }) { task -> TaskCard(task, onToggle = { t ->
                            val i = tasks.indexOfFirst { it.id == t.id }; if (i >= 0) tasks[i] = tasks[i].copy(done = !tasks[i].done)
                        }) }
                        item { SectionHeading("WATCH FACE", "Customize") }
                        item { WatchFaceCard(selectedFace, accents[accentIndex], onClick = { tab = "Faces" }) }
                        item { SectionHeading("IMPORTANT DATES", "Calendar") }
                        if (events.isEmpty()) item { EmptyCard("No important dates yet", "Add birthdays, anniversaries and countdowns in Tasks.") }
                        items(events.take(2), key = { it.id }) { EventCard(it, accents[accentIndex]) }
                    }
                    "Faces" -> {
                        item { Header("WATCH STUDIO", "MAKE IT YOURS", "◉") }
                        item { Text("Choose your look.", fontSize = 25.sp, fontWeight = FontWeight.Bold) }
                        item { Text("Explore styles, then tune every detail.", color = muted, fontSize = 13.sp) }
                        items(listOf("Digital Sport", "Industrial", "Luxury Minimal", "Travel Mode", "Fitness Pulse", "Photo Face")) { face ->
                            WatchFaceCard(face, accents[accentIndex], selected = selectedFace == face, onClick = {
                                selectedFace = face
                                prefs.edit().putString("style", face).apply()
                            })
                        }
                        item { SectionHeading("ACCENT COLOUR", "Selected") }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                accents.forEachIndexed { i, c ->
                                    Box(Modifier.size(38.dp).background(c, CircleShape).clickable {
                                        accentIndex = i; prefs.edit().putInt("accent", i).apply()
                                    }, contentAlignment = Alignment.Center) {
                                        if (accentIndex == i) Text("✓", color = bg, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                        item { SettingSwitch("Show seconds", "Display a seconds indicator", true, {}) }
                        item { SettingSwitch("Always-on preview", "Preview a low-power face state", false, {}) }
                        item { InfoNote("This build saves your selected style and accent in the app. Installing a design as a native system watch face requires the Watch Face Format module, which is not included yet.") }
                    }
                    "Tasks" -> {
                        item { Header("YOUR PLANNER", "PLAN WITH PURPOSE", "＋") }
                        item { Text("Manage your tasks", fontSize = 25.sp, fontWeight = FontWeight.Bold) }
                        item { Text("Keep projects, routines and important dates together.", color = muted, fontSize = 13.sp) }
                        item {
                            Button(onClick = { showCreateTask = !showCreateTask }, modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = lime, contentColor = bg),
                                shape = RoundedCornerShape(16.dp)) {
                                Text(if (showCreateTask) "CLOSE" else "+  CREATE NEW TASK", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (showCreateTask) {
                            item {
                                Column(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(20.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("New task", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    OutlinedTextField(taskTitle, { taskTitle = it }, label = { Text("Task title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    OutlinedTextField(taskDetail, { taskDetail = it }, label = { Text("Details / due date") }, modifier = Modifier.fillMaxWidth())
                                    Button(onClick = {
                                        if (taskTitle.isNotBlank()) {
                                            tasks.add(0, TaskItem(UUID.randomUUID().toString(), taskTitle.trim(), taskDetail.ifBlank { "Personal • Today" }))
                                            taskTitle = ""; taskDetail = ""; showCreateTask = false
                                        }
                                    }, enabled = taskTitle.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = lime, contentColor = bg)) { Text("Save task") }
                                }
                            }
                        }
                        item { SectionHeading("TASK LIST", "${tasks.count { !it.done }} remaining") }
                        items(tasks, key = { it.id }) { task ->
                            TaskCard(task, onToggle = { t ->
                                val i = tasks.indexOfFirst { it.id == t.id }; if (i >= 0) tasks[i] = tasks[i].copy(done = !tasks[i].done)
                            }, onDelete = { tasks.remove(task) })
                        }
                        item { SectionHeading("IMPORTANT DATES", "Countdowns") }
                        item { EventCreator(onAdd = { title, date ->
                            val e = SavedEvent(UUID.randomUUID().toString(), title, date)
                            events.add(e)
                            prefs.edit().putStringSet("events", events.map { "${it.id}|${it.title}|${it.date}" }.toSet()).apply()
                            scheduleReminder(context, e)
                        }) }
                        items(events, key = { it.id }) { event ->
                            EventCard(event, accents[accentIndex], onDelete = {
                                events.remove(event)
                                prefs.edit().putStringSet("events", events.map { "${it.id}|${it.title}|${it.date}" }.toSet()).apply()
                                cancelReminder(context, event.id)
                            })
                        }
                    }
                    else -> {
                        item { Header("PREFERENCES", "YOUR TIMECRAFT", "⚙") }
                        item { Text("Settings", fontSize = 27.sp, fontWeight = FontWeight.Bold) }
                        item { ProfileCard() }
                        item { SectionHeading("CONNECTED EXPERIENCES", "Manage") }
                        item { SettingSwitch("Music controls", "Control compatible phone media sessions", musicEnabled, { musicEnabled = it }) }
                        item { SettingSwitch("Step tracking", "Allow activity data when connected", stepsEnabled, { stepsEnabled = it }) }
                        item { SettingSwitch("Heart-rate display", "Show heart rate when sensor access is available", heartEnabled, { heartEnabled = it }) }
                        item { SettingSwitch("Notifications", "Show reminders and supported alerts", notificationsEnabled, { notificationsEnabled = it }) }
                        item { SectionHeading("APP SETTINGS", "") }
                        item { SettingRow("Account & sign in", "Account UI can be connected to an auth provider") }
                        item { SettingRow("Watch connection", "Pairing and sync status") }
                        item { SettingRow("Privacy & permissions", "Review access to health and notifications") }
                        item { SettingRow("About TimeCraft", "Version 0.3 • Digital Trade") }
                        item { InfoNote("Music and health controls are settings and interface previews at this stage. Live media control, sensor readings, account authentication and cloud sync still need their respective integrations.") }
                    }
                }
                item { Text("TIMECRAFT  •  DESIGNED FOR YOUR DAY", color = Color(0xFF62666E), fontSize = 9.sp, letterSpacing = 1.4.sp, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String, symbol: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = lime, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text(subtitle, color = muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
        }
        Box(Modifier.size(40.dp).background(surface, CircleShape), contentAlignment = Alignment.Center) {
            Text(symbol, fontSize = 20.sp, color = lime)
        }
    }
}

@Composable
private fun SectionHeading(title: String, action: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        if (action.isNotBlank()) Text(action, color = lime, fontSize = 11.sp)
    }
}

@Composable
private fun StatTile(label: String, value: String, detail: String, tint: Color, modifier: Modifier = Modifier) {
    Column(modifier.background(tint, RoundedCornerShape(22.dp)).padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, color = Color(0xFF252820), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(value, color = Color(0xFF11130D), fontSize = 26.sp, fontWeight = FontWeight.Black)
        Text(detail, color = Color(0xFF34372C), fontSize = 10.sp)
    }
}

@Composable
private fun WatchFaceCard(name: String, tint: Color, selected: Boolean = false, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(22.dp)).clickable { onClick() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.size(width = 92.dp, height = 104.dp).background(Color.Black, RoundedCornerShape(19.dp)).padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween) {
            Text("SAT 17", color = Color.LightGray, fontSize = 7.sp)
            Text("09:34", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Light)
            Box(Modifier.fillMaxWidth().height(17.dp).background(tint, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                Text("ACTIVITY  •  4.4K", color = Color.Black, fontSize = 6.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(if (selected) "CURRENTLY SELECTED" else "TAP TO PREVIEW", color = if (selected) tint else muted, fontSize = 9.sp, letterSpacing = 1.sp)
            Text("Time  •  Date  •  Widgets", color = muted, fontSize = 10.sp)
        }
        Text(if (selected) "✓" else "›", color = tint, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TaskCard(task: TaskItem, onToggle: (TaskItem) -> Unit, onDelete: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(20.dp)).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(24.dp).background(if (task.done) lime else Color(0xFF30343A), CircleShape).clickable { onToggle(task) }, contentAlignment = Alignment.Center) {
            Text(if (task.done) "✓" else "", color = bg, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(task.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
                color = if (task.done) muted else Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(task.detail, color = muted, fontSize = 10.sp)
        }
        if (onDelete != null) Text("×", color = coral, fontSize = 22.sp, modifier = Modifier.clickable { onDelete() }.padding(start = 8.dp))
    }
}

@Composable
private fun EventCreator(onAdd: (String, String) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().plusDays(1).format(dateFormat)) }
    Column(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(20.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("ADD A DATE", color = lime, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(title, { title = it }, label = { Text("Birthday, anniversary...") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(date, { date = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Button(onClick = {
            if (title.isNotBlank() && runCatching { LocalDate.parse(date, dateFormat) }.isSuccess) {
                onAdd(title.trim(), date); title = ""
            }
        }, enabled = title.isNotBlank() && runCatching { LocalDate.parse(date, dateFormat) }.isSuccess,
            colors = ButtonDefaults.buttonColors(containerColor = lime, contentColor = bg)) { Text("Save important date") }
    }
}

@Composable
private fun EventCard(event: SavedEvent, tint: Color, onDelete: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(18.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(event.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(event.displayDate(), color = muted, fontSize = 10.sp)
            Text(if (event.daysAway() == 0L) "TODAY" else if (event.daysAway() > 0) "${event.daysAway()} DAYS TO GO" else "${-event.daysAway()} DAYS AGO",
                color = tint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        if (onDelete != null) Text("×", color = coral, fontSize = 22.sp, modifier = Modifier.clickable { onDelete() })
    }
}

@Composable
private fun SettingSwitch(title: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(18.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(detail, color = muted, fontSize = 10.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SettingRow(title: String, detail: String) {
    Column(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(16.dp)).padding(15.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Text(detail, color = muted, fontSize = 10.sp)
    }
}

@Composable
private fun ProfileCard() {
    Row(Modifier.fillMaxWidth().background(Color(0xFF24271E), RoundedCornerShape(20.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).background(lime, CircleShape), contentAlignment = Alignment.Center) {
            Text("TC", color = bg, fontWeight = FontWeight.Black, fontSize = 17.sp)
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text("TimeCraft profile", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Local preview • Sign-in not connected", color = Color(0xFFB9C19B), fontSize = 10.sp)
        }
    }
}

@Composable
private fun EmptyCard(title: String, detail: String) {
    Column(Modifier.fillMaxWidth().background(surface, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, fontWeight = FontWeight.Bold)
        Text(detail, color = muted, fontSize = 11.sp)
    }
}

@Composable
private fun InfoNote(text: String) {
    Text(text, color = muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.fillMaxWidth().background(Color(0xFF141619), RoundedCornerShape(14.dp)).padding(13.dp))
}

private fun scheduleReminder(context: Context, event: SavedEvent) {
    val date = LocalDate.parse(event.date, dateFormat)
    val trigger = date.atTime(9, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    if (trigger <= System.currentTimeMillis()) return
    val intent = Intent(context, EventReminderReceiver::class.java).apply {
        putExtra("title", event.title); putExtra("eventId", event.id)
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
