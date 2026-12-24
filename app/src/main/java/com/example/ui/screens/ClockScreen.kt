package com.example.ui.screens

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AlarmEntity
import com.example.data.local.UserSettings
import com.example.domain.AppStrings
import com.example.domain.ClockStyle
import com.example.domain.MathraDate
import com.example.domain.SriLankanAstronomy
import com.example.domain.SriLankanCities
import com.example.system.AlarmScheduler
import com.example.ui.StopwatchState
import com.example.ui.TimerState
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SolarArcCard
import com.example.ui.components.StyledClockFace
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun ClockScreen(
    settings: UserSettings,
    strings: AppStrings,
    nowMillis: Long,
    alarms: List<AlarmEntity>,
    stopwatch: StopwatchState,
    timer: TimerState,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onSaveAlarm: (AlarmEntity) -> Unit,
    onToggleAlarm: (AlarmEntity, Boolean) -> Unit,
    onDeleteAlarm: (AlarmEntity) -> Unit,
    onToggleStopwatch: () -> Unit,
    onLapStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
    onSetTimer: (Long, String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    var showAddAlarm by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val tabs = listOf(strings.clock, strings.alarms, strings.stopwatch, strings.timer)

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx },
                    text = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        when (tabIndex) {
            0 -> ClockTabContent(settings, strings, nowMillis, onSelectClockStyle, onToggle24Hour)
            1 -> AlarmsTabContent(
                alarms = alarms,
                strings = strings,
                is24Hour = settings.is24HourClock,
                onAddClick = { showAddAlarm = true },
                onToggleAlarm = onToggleAlarm,
                onDeleteAlarm = onDeleteAlarm,
                onRequestExactPermission = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                    }
                }
            )
            2 -> StopwatchTabContent(stopwatch, strings, onToggleStopwatch, onLapStopwatch, onResetStopwatch)
            3 -> TimerTabContent(timer, strings, onSetTimer, onToggleTimer, onResetTimer)
        }
    }

    if (showAddAlarm) {
        AddAlarmDialog(
            strings = strings,
            onDismiss = { showAddAlarm = false },
            onConfirm = { hour, min, label, vibrate, mask ->
                onSaveAlarm(AlarmEntity(hour = hour, minute = min, label = label, isEnabled = true, repeatDaysMask = mask, vibrate = vibrate))
                showAddAlarm = false
            }
        )
    }
}

@Composable
private fun ClockTabContent(
    settings: UserSettings,
    strings: AppStrings,
    nowMillis: Long,
    onSelectStyle: (ClockStyle) -> Unit,
    onToggle24h: (Boolean) -> Unit
) {
    val city = SriLankanCities.byId(settings.selectedCityId)
    val solar = remember(MathraDate.today(), city.id) {
        SriLankanAstronomy.calculateSolarTimes(MathraDate.today(), city.lat, city.lon)
    }
    val worldZones = remember {
        listOf(
            "Colombo" to "Asia/Colombo",
            "London" to "Europe/London",
            "Dubai" to "Asia/Dubai",
            "Singapore" to "Asia/Singapore",
            "Tokyo" to "Asia/Tokyo",
            "Sydney" to "Australia/Sydney",
            "New York" to "America/New_York"
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StyledClockFace(nowMillis, settings.clockStyle, settings.is24HourClock)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.clockFormat24h, style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = settings.is24HourClock, onCheckedChange = onToggle24h)
                    }
                }
            }
        }

        // Clock theme picker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Clock Style")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ClockStyle.entries) { st ->
                        FilterChip(
                            selected = settings.clockStyle == st,
                            onClick = { onSelectStyle(st) },
                            label = { Text(st.label) }
                        )
                    }
                }
            }
        }

        // Solar Arc Card
        item {
            SolarArcCard(
                solar = solar,
                sunriseLabel = strings.sunrise,
                sunsetLabel = strings.sunset,
                cityLabel = "${city.localized(settings.language)} • Solar Daylight"
            )
        }

        // World Clock
        item {
            SectionHeader(title = strings.worldClock)
        }
        items(worldZones) { (name, tzId) ->
            val fmt = remember(tzId, settings.is24HourClock) {
                SimpleDateFormat(if (settings.is24HourClock) "HH:mm" else "hh:mm a", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone(tzId)
                }
            }
            val dateFmt = remember(tzId) {
                SimpleDateFormat("EEE, MMM d", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone(tzId)
                }
            }
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(name, style = MaterialTheme.typography.titleSmall)
                            Text(dateFmt.format(Date(nowMillis)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Text(
                        text = fmt.format(Date(nowMillis)),
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun AlarmsTabContent(
    alarms: List<AlarmEntity>,
    strings: AppStrings,
    is24Hour: Boolean,
    onAddClick: () -> Unit,
    onToggleAlarm: (AlarmEntity, Boolean) -> Unit,
    onDeleteAlarm: (AlarmEntity) -> Unit,
    onRequestExactPermission: () -> Unit
) {
    val context = LocalContext.current
    val exactOk = remember { AlarmScheduler.canScheduleExact(context) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!exactOk) {
            item {
                GlassCard(borderColor = MaterialTheme.colorScheme.secondary) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Exact alarm permission off", style = MaterialTheme.typography.titleSmall)
                            Text("Enable exact alarms for precise ring timing.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = onRequestExactPermission) { Text("Allow") }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onAddClick,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("add_alarm_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.addAlarm)
            }
        }

        if (alarms.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("No alarms set yet.", style = MaterialTheme.typography.titleSmall)
                        Text("Add a wake-up, Poya sil, or meditation alarm.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items(alarms, key = { it.id }) { alarm ->
            val timeStr = if (is24Hour) {
                String.format(Locale.US, "%02d:%02d", alarm.hour, alarm.minute)
            } else {
                val suf = if (alarm.hour >= 12) "PM" else "AM"
                val h = when {
                    alarm.hour == 0 -> 12
                    alarm.hour > 12 -> alarm.hour - 12
                    else -> alarm.hour
                }
                String.format(Locale.US, "%d:%02d %s", h, alarm.minute, suf)
            }
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(timeStr, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = "${alarm.label} • ${repeatMaskText(alarm.repeatDaysMask)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = alarm.isEnabled, onCheckedChange = { onToggleAlarm(alarm, it) })
                    IconButton(onClick = { onDeleteAlarm(alarm) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun StopwatchTabContent(
    state: StopwatchState,
    strings: AppStrings,
    onToggle: () -> Unit,
    onLap: () -> Unit,
    onReset: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formatMillis(state.elapsedMs),
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 48.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onToggle, modifier = Modifier.height(48.dp)) {
                            Icon(if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (state.isRunning) strings.pause else if (state.elapsedMs > 0) strings.resume else strings.start)
                        }
                        OutlinedButton(onClick = onLap, enabled = state.isRunning, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Rounded.Flag, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(strings.lap)
                        }
                        IconButton(onClick = onReset) {
                            Icon(Icons.Rounded.Refresh, contentDescription = strings.reset)
                        }
                    }
                }
            }
        }
        items(state.laps.indices.toList()) { i ->
            val lapNum = state.laps.size - i
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${strings.lap} $lapNum", style = MaterialTheme.typography.titleSmall)
                    Text(formatMillis(state.laps[i]), fontFamily = OutfitFontFamily, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun TimerTabContent(
    state: TimerState,
    strings: AppStrings,
    onSetTimer: (Long, String) -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit
) {
    val presets = listOf(
        "1 min Tea" to 60_000L,
        "5 min Meditation" to 5 * 60_000L,
        "15 min Break" to 15 * 60_000L,
        "25 min Focus" to 25 * 60_000L,
        "45 min Study" to 45 * 60_000L
    )
    val progress = if (state.totalMs > 0) state.remainingMs.toFloat() / state.totalMs.toFloat() else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = formatSeconds(state.remainingMs / 1000L),
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 52.sp,
                        color = if (state.isFinished) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = onToggle, modifier = Modifier.height(48.dp)) {
                            Icon(if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (state.isRunning) strings.pause else strings.start)
                        }
                        OutlinedButton(onClick = onReset, modifier = Modifier.height(48.dp)) {
                            Text(strings.reset)
                        }
                    }
                    if (state.isFinished) {
                        Spacer(Modifier.height(10.dp))
                        Text("Time is up!", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
        item {
            SectionHeader(title = "Presets")
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(presets) { (label, ms) ->
                    FilterChip(
                        selected = state.totalMs == ms,
                        onClick = { onSetTimer(ms, label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AddAlarmDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int, String, Boolean, Int) -> Unit
) {
    var hourText by remember { mutableStateOf("06") }
    var minuteText by remember { mutableStateOf("00") }
    var label by remember { mutableStateOf("Morning Alarm") }
    var vibrate by remember { mutableStateOf(true) }
    var repeatMask by remember { mutableIntStateOf(0) }
    val dayLetters = listOf("S", "M", "T", "W", "T", "F", "S")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addAlarm) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = hourText,
                        onValueChange = { if (it.length <= 2) hourText = it.filter(Char::isDigit) },
                        label = { Text("Hour (0-23)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minuteText,
                        onValueChange = { if (it.length <= 2) minuteText = it.filter(Char::isDigit) },
                        label = { Text("Min (0-59)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label") }, modifier = Modifier.fillMaxWidth())
                Text("Repeat days", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    dayLetters.forEachIndexed { idx, letter ->
                        val active = ((repeatMask shr idx) and 1) == 1
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { repeatMask = repeatMask xor (1 shl idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(letter, color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Vibrate")
                    Switch(checked = vibrate, onCheckedChange = { vibrate = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val h = hourText.toIntOrNull()?.coerceIn(0, 23) ?: 6
                val m = minuteText.toIntOrNull()?.coerceIn(0, 59) ?: 0
                onConfirm(h, m, label.ifBlank { "Alarm" }, vibrate, repeatMask)
            }) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

private fun repeatMaskText(mask: Int): String {
    if (mask == 0) return "Once"
    if (mask == 0b1111111) return "Every day"
    val names = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    return names.filterIndexed { i, _ -> ((mask shr i) and 1) == 1 }.joinToString(", ")
}

private fun formatMillis(ms: Long): String {
    val totalSec = ms / 1000L
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    val centi = (ms % 1000L) / 10L
    return String.format(Locale.US, "%02d:%02d.%02d", mins, secs, centi)
}

private fun formatSeconds(sec: Long): String {
    val h = sec / 3600L
    val m = (sec % 3600L) / 60L
    val s = sec % 60L
    return if (h > 0) String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%02d:%02d", m, s)
}
