package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HolidayEntity
import com.example.data.local.PersonalEventEntity
import com.example.data.local.UserSettings
import com.example.domain.AppStrings
import com.example.domain.CalendarViewMode
import com.example.domain.MathraDate
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.components.resolveFestivalDrawable
import com.example.ui.theme.LocalMathraColors
import com.example.ui.theme.OutfitFontFamily

@Composable
fun CalendarScreen(
    settings: UserSettings,
    strings: AppStrings,
    selectedDate: MathraDate,
    holidays: List<HolidayEntity>,
    personalEvents: List<PersonalEventEntity>,
    onSelectDate: (MathraDate) -> Unit,
    onOpenHoliday: (String) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { MathraDate.today() }
    var viewMode by remember { mutableStateOf(CalendarViewMode.MONTH) }
    var displayedMonth by remember { mutableStateOf(selectedDate.copy(day = 1)) }

    val holidayMap = remember(holidays) { holidays.groupBy { it.dateIso } }
    val eventMap = remember(personalEvents) { personalEvents.groupBy { it.dateIso } }
    val ext = LocalMathraColors.current

    val selectedHolidays = holidayMap[selectedDate.toIsoString()].orEmpty()
    val selectedPersonal = eventMap[selectedDate.toIsoString()].orEmpty()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "${displayedMonth.monthName(settings.language)} ${displayedMonth.year}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${displayedMonth.sinhalaCalendarInfo()} • ${displayedMonth.tamilCalendarInfo()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row {
                    IconButton(onClick = {
                        displayedMonth = today.copy(day = 1)
                        onSelectDate(today)
                    }) {
                        Icon(Icons.Rounded.Today, contentDescription = strings.today, tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onOpenSearch, modifier = Modifier.testTag("calendar_search_button")) {
                        Icon(Icons.Rounded.Search, contentDescription = strings.search, tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }

        // View mode chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val modes = listOf(
                    CalendarViewMode.MONTH to strings.month,
                    CalendarViewMode.WEEK to strings.week,
                    CalendarViewMode.DAY to strings.day,
                    CalendarViewMode.YEAR to strings.year
                )
                modes.forEach { (mode, label) ->
                    FilterChip(
                        selected = viewMode == mode,
                        onClick = { viewMode = mode },
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        when (viewMode) {
            CalendarViewMode.MONTH -> {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // Month navigation arrows
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { displayedMonth = displayedMonth.plusMonths(-1) },
                                    modifier = Modifier.testTag("prev_month_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
                                }
                                Text(
                                    text = "${displayedMonth.monthName(settings.language)} ${displayedMonth.year}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(
                                    onClick = { displayedMonth = displayedMonth.plusMonths(1) },
                                    modifier = Modifier.testTag("next_month_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month")
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            // Weekday headers
                            val headers = if (settings.weekStartsOnMonday) {
                                listOf(2, 3, 4, 5, 6, 7, 1)
                            } else {
                                listOf(1, 2, 3, 4, 5, 6, 7)
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                headers.forEach { dow ->
                                    val label = when (settings.language) {
                                        com.example.domain.AppLanguage.SINHALA -> MathraDate.DAY_SI_SHORT[dow - 1]
                                        com.example.domain.AppLanguage.TAMIL -> MathraDate.DAY_TA_SHORT[dow - 1]
                                        com.example.domain.AppLanguage.ENGLISH -> MathraDate.DAY_EN_SHORT[dow - 1]
                                    }
                                    Text(
                                        text = label,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (dow == 1 || dow == 7) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))

                            val firstDow = displayedMonth.dayOfWeek() // 1=Sun..7=Sat
                            val offset = if (settings.weekStartsOnMonday) {
                                if (firstDow == 1) 6 else firstDow - 2
                            } else {
                                firstDow - 1
                            }
                            val daysInMonth = displayedMonth.daysInMonth()
                            val totalCells = ((offset + daysInMonth + 6) / 7) * 7

                            for (row in 0 until (totalCells / 7)) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    for (col in 0 until 7) {
                                        val idx = row * 7 + col - offset + 1
                                        if (idx in 1..daysInMonth) {
                                            val cellDate = displayedMonth.copy(day = idx)
                                            val iso = cellDate.toIsoString()
                                            val dayHolidays = holidayMap[iso].orEmpty()
                                            val hasPoya = dayHolidays.any { it.isPoya }
                                            val hasHoliday = dayHolidays.isNotEmpty()
                                            val hasPersonal = !eventMap[iso].isNullOrEmpty()
                                            val isSelected = cellDate == selectedDate
                                            val isToday = cellDate == today

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(0.95f)
                                                    .padding(2.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        when {
                                                            isSelected -> MaterialTheme.colorScheme.primary
                                                            hasPoya -> ext.poyaHighlight.copy(alpha = 0.2f)
                                                            isToday -> MaterialTheme.colorScheme.primaryContainer
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                                    .border(
                                                        width = if (isToday && !isSelected) 1.dp else 0.dp,
                                                        color = if (isToday && !isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                        shape = RoundedCornerShape(12.dp)
                                                    )
                                                    .clickable { onSelectDate(cellDate) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = idx.toString(),
                                                        fontFamily = OutfitFontFamily,
                                                        fontWeight = if (isSelected || isToday || hasPoya) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 14.sp,
                                                        color = when {
                                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                                            hasPoya -> ext.poyaHighlight
                                                            else -> MaterialTheme.colorScheme.onSurface
                                                        }
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        if (hasPoya) {
                                                            Box(Modifier.size(5.dp).clip(CircleShape).background(if (isSelected) MaterialTheme.colorScheme.onPrimary else ext.poyaHighlight))
                                                        } else if (hasHoliday) {
                                                            Box(Modifier.size(5.dp).clip(CircleShape).background(if (isSelected) MaterialTheme.colorScheme.onPrimary else ext.holidayHighlight))
                                                        }
                                                        if (hasPersonal) {
                                                            Box(Modifier.size(5.dp).clip(CircleShape).background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.tertiary))
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            CalendarViewMode.WEEK -> {
                val startOfWeek = selectedDate.plusDays(-(selectedDate.dayOfWeek() - 1))
                items((0..6).map { startOfWeek.plusDays(it) }) { d ->
                    val dh = holidayMap[d.toIsoString()].orEmpty()
                    val pe = eventMap[d.toIsoString()].orEmpty()
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (d == selectedDate) MaterialTheme.colorScheme.primary else null,
                        onClick = { onSelectDate(d) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.width(64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(d.dayOfWeekName(settings.language, short = true), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(d.day.toString(), fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = if (dh.any { it.isPoya }) ext.poyaHighlight else MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(d.formatReadable(settings.language), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (dh.isNotEmpty()) dh.joinToString { it.localizedTitle(settings.language) }
                                    else if (pe.isNotEmpty()) pe.joinToString { it.title }
                                    else d.tamilCalendarInfo(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            CalendarViewMode.DAY -> {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onSelectDate(selectedDate.plusDays(-1)) }) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous day")
                                }
                                Text(selectedDate.dayOfWeekName(settings.language), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                IconButton(onClick = { onSelectDate(selectedDate.plusDays(1)) }) {
                                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next day")
                                }
                            }
                            Text(
                                text = selectedDate.day.toString(),
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 68.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(selectedDate.formatReadable(settings.language), style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill(selectedDate.sinhalaCalendarInfo(), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                                StatusPill(selectedDate.tamilCalendarInfo(), MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }
                }
            }

            CalendarViewMode.YEAR -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (row in 0 until 4) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                for (col in 0 until 3) {
                                    val m = row * 3 + col + 1
                                    val monthDate = MathraDate(displayedMonth.year, m, 1)
                                    val count = holidays.count { it.year == displayedMonth.year && it.dateIso.startsWith(String.format("%04d-%02d", displayedMonth.year, m)) }
                                    GlassCard(
                                        modifier = Modifier.weight(1f),
                                        cornerRadius = 16.dp,
                                        onClick = {
                                            displayedMonth = monthDate
                                            viewMode = CalendarViewMode.MONTH
                                        }
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = monthDate.monthName(settings.language, short = true),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "$count holidays",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Date Details Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = selectedDate.formatReadable(settings.language),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${selectedDate.dayOfWeekName(settings.language)} • ${selectedDate.sinhalaCalendarInfo()} • ${selectedDate.tamilCalendarInfo()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (selectedHolidays.isEmpty() && selectedPersonal.isEmpty()) {
                        Text(
                            text = "No official holiday or personal event scheduled on this date.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    selectedHolidays.forEach { holiday ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                .clickable { onOpenHoliday(holiday.id) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(resolveFestivalDrawable(holiday.photoKey)),
                                contentDescription = holiday.localizedTitle(settings.language),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (holiday.isPoya) {
                                        StatusPill(strings.poyaDay, ext.poyaHighlight, Color(0xFF1A1202))
                                    }
                                    StatusPill(
                                        if (holiday.isConfirmed) strings.confirmed else strings.provisional,
                                        if (holiday.isConfirmed) ext.successTint.copy(alpha = 0.25f) else MaterialTheme.colorScheme.secondaryContainer,
                                        if (holiday.isConfirmed) ext.successTint else MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(holiday.localizedTitle(settings.language), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    holiday.localizedDescription(settings.language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    selectedPersonal.forEach { ev ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Brightness3, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(ev.title, style = MaterialTheme.typography.titleSmall)
                                if (ev.notes.isNotBlank()) {
                                    Text(ev.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
