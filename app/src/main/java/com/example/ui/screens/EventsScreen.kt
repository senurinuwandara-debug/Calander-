package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Note
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CountdownEntity
import com.example.data.local.PersonalEventEntity
import com.example.domain.AppStrings
import com.example.domain.MathraDate
import com.example.ui.components.CountdownTile
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill

@Composable
fun EventsScreen(
    strings: AppStrings,
    nowMillis: Long,
    personalEvents: List<PersonalEventEntity>,
    customCountdowns: List<CountdownEntity>,
    onSaveEvent: (PersonalEventEntity) -> Unit,
    onDeleteEvent: (PersonalEventEntity) -> Unit,
    onSaveCountdown: (String, String, String) -> Unit,
    onDeleteCountdown: (CountdownEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddEvent by remember { mutableStateOf(false) }
    var showAddCountdown by remember { mutableStateOf(false) }
    var filterCat by remember { mutableStateOf("all") }

    val filteredEvents = remember(personalEvents, filterCat) {
        if (filterCat == "all") personalEvents else personalEvents.filter { it.category == filterCat }
    }

    androidx.compose.foundation.layout.Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.navEvents,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    OutlinedButton(onClick = { showAddCountdown = true }, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.addCountdown)
                    }
                }
            }

            // Custom Countdowns
            if (customCountdowns.isNotEmpty()) {
                item { SectionHeader(title = strings.upcomingCountdowns) }
                items(customCountdowns, key = { "cd_${it.id}" }) { cdEntity ->
                    val cd = remember(nowMillis / 1000L, cdEntity.targetDateIso) {
                        MathraDate.countdownTo(MathraDate.parse(cdEntity.targetDateIso))
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(cdEntity.title, style = MaterialTheme.typography.titleSmall)
                                    Text(cdEntity.targetDateIso, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteCountdown(cdEntity) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CountdownTile(cd.days, "D", Modifier.weight(1f))
                                CountdownTile(cd.hours, "H", Modifier.weight(1f))
                                CountdownTile(cd.minutes, "M", Modifier.weight(1f))
                                CountdownTile(cd.seconds, "S", Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Filter Chips
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("all" to "All", "birthday" to "Birthdays", "anniversary" to "Anniv.", "personal" to "Events", "note" to "Notes").forEach { (id, lbl) ->
                        FilterChip(selected = filterCat == id, onClick = { filterCat = id }, label = { Text(lbl) })
                    }
                }
            }

            if (filteredEvents.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(strings.noEventsYet, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            items(filteredEvents, key = { it.id }) { ev ->
                val icon = when (ev.category) {
                    "birthday" -> Icons.Rounded.Cake
                    "anniversary" -> Icons.Rounded.Favorite
                    "note" -> Icons.Rounded.Note
                    else -> Icons.Rounded.Event
                }
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, contentDescription = ev.category, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.title, style = MaterialTheme.typography.titleSmall)
                            Text("${ev.dateIso} • ${ev.repeatRule}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            if (ev.notes.isNotBlank()) {
                                Text(ev.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (ev.reminderEnabled) {
                            StatusPill("Bell", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        IconButton(onClick = { onDeleteEvent(ev) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddEvent = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 92.dp)
                .testTag("add_event_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.addEvent)
        }
    }

    if (showAddEvent) {
        AddPersonalEventDialog(
            strings = strings,
            onDismiss = { showAddEvent = false },
            onSave = { ev ->
                onSaveEvent(ev)
                showAddEvent = false
            }
        )
    }

    if (showAddCountdown) {
        AddCountdownDialog(
            strings = strings,
            onDismiss = { showAddCountdown = false },
            onSave = { title, dateIso ->
                onSaveCountdown(title, dateIso, "personal")
                showAddCountdown = false
            }
        )
    }
}

@Composable
private fun AddPersonalEventDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (PersonalEventEntity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var dateIso by remember { mutableStateOf(MathraDate.today().plusDays(1).toIsoString()) }
    var notes by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("personal") }
    var repeatRule by remember { mutableStateOf("none") }
    var reminder by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addEvent) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dateIso, onValueChange = { dateIso = it }, label = { Text("Date (yyyy-MM-dd)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("personal", "birthday", "anniversary", "note").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.take(4).uppercase()) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("none", "yearly", "monthly").forEach { rep ->
                        FilterChip(selected = repeatRule == rep, onClick = { repeatRule = rep }, label = { Text(rep) })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Reminder")
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(PersonalEventEntity(title = title.trim(), dateIso = dateIso.trim(), notes = notes.trim(), category = category, repeatRule = repeatRule, reminderEnabled = reminder))
                    }
                }
            ) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
private fun AddCountdownDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var targetIso by remember { mutableStateOf("2027-04-14") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.addCountdown) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = targetIso, onValueChange = { targetIso = it }, label = { Text("Target Date (yyyy-MM-dd)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank()) onSave(title.trim(), targetIso.trim()) }) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
