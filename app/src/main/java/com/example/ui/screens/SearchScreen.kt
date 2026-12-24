package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.example.data.local.HolidayEntity
import com.example.data.local.PersonalEventEntity
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader

@Composable
fun SearchScreen(
    language: AppLanguage,
    strings: AppStrings,
    holidays: List<HolidayEntity>,
    personalEvents: List<PersonalEventEntity>,
    onOpenHoliday: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }

    val matchedHolidays = remember(query, holidays) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) holidays.take(10)
        else holidays.filter {
            it.englishTitle.lowercase().contains(q) ||
                it.sinhalaTitle.contains(query.trim()) ||
                it.tamilTitle.contains(query.trim()) ||
                it.dateIso.contains(q) ||
                it.category.lowercase().contains(q)
        }
    }

    val matchedPersonal = remember(query, personalEvents) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) personalEvents.take(5)
        else personalEvents.filter {
            it.title.lowercase().contains(q) || it.notes.lowercase().contains(q) || it.dateIso.contains(q)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("global_search_input")
                )
            }
        }

        if (matchedHolidays.isNotEmpty()) {
            item { SectionHeader(title = "${strings.upcomingHolidays} (${matchedHolidays.size})") }
            items(matchedHolidays, key = { it.id }) { h ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    onClick = { onOpenHoliday(h.id) }
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Brightness3, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(h.localizedTitle(language), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                            Text("${h.dateIso} • ${h.sinhalaTitle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        if (matchedPersonal.isNotEmpty()) {
            item { SectionHeader(title = "${strings.navEvents} (${matchedPersonal.size})") }
            items(matchedPersonal, key = { "pe_${it.id}" }) { ev ->
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Event, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(ev.title, style = MaterialTheme.typography.titleSmall)
                            Text("${ev.dateIso} • ${ev.notes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
