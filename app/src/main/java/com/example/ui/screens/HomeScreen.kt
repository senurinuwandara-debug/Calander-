package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HolidayEntity
import com.example.data.local.UserSettings
import com.example.data.remote.OpenMeteoClient
import com.example.domain.AppStrings
import com.example.domain.MathraDate
import com.example.domain.SriLankanAstronomy
import com.example.domain.SriLankanCities
import com.example.ui.WeatherUiState
import com.example.ui.components.CountdownTile
import com.example.ui.components.FestivalConfettiOverlay
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StyledClockFace
import com.example.ui.components.resolveFestivalDrawable
import com.example.ui.theme.LocalMathraColors
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    settings: UserSettings,
    strings: AppStrings,
    nowMillis: Long,
    todayHoliday: HolidayEntity?,
    nextPoya: HolidayEntity?,
    upcomingHolidays: List<HolidayEntity>,
    weatherState: WeatherUiState,
    onOpenHoliday: (String) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenEvents: () -> Unit,
    onRefreshWeather: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember(nowMillis / 60_000L) { MathraDate.today() }
    val moon = remember(today) { SriLankanAstronomy.moonPhase(today) }
    val city = SriLankanCities.byId(settings.selectedCityId)
    val ext = LocalMathraColors.current

    val featuredHoliday = todayHoliday ?: upcomingHolidays.firstOrNull()
    val festivalHighlightCountdowns = remember(upcomingHolidays, nowMillis / 1000L) {
        upcomingHolidays.take(4)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar with Brand & Search
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${today.dayOfWeekName(settings.language)} • ${city.localized(settings.language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = ext.cardGlass,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ext.cardBorder)
                    ) {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.testTag("home_search_button")
                        ) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = strings.search,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Hero animated Clock + Multilingual Date Card
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenClock
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        StyledClockFace(
                            nowMillis = nowMillis,
                            style = settings.clockStyle,
                            is24Hour = settings.is24HourClock
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = today.formatReadable(settings.language),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = today.sinhalaCalendarInfo(),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            StatusPill(
                                text = today.tamilCalendarInfo(),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Brightness3,
                                contentDescription = moon.localized(settings.language),
                                tint = ext.poyaHighlight,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${moon.localized(settings.language)} • ${moon.illuminationPercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Featured Today's Special Event / Next Festival Hero Photo Card
            if (featuredHoliday != null) {
                item {
                    AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically { it / 6 }) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_featured_event_card"),
                            cornerRadius = 26.dp,
                            onClick = { onOpenHoliday(featuredHoliday.id) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(215.dp)
                            ) {
                                Image(
                                    painter = painterResource(resolveFestivalDrawable(featuredHoliday.photoKey)),
                                    contentDescription = featuredHoliday.localizedTitle(settings.language),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = 0.15f),
                                                    Color.Black.copy(alpha = 0.85f)
                                                )
                                            )
                                        )
                                )
                                if (todayHoliday != null && !settings.reduceAnimations) {
                                    FestivalConfettiOverlay(enabled = true)
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatusPill(
                                        text = if (todayHoliday != null) strings.todaySpecialEvent else strings.upcomingHolidays,
                                        containerColor = ext.poyaHighlight,
                                        contentColor = Color(0xFF1A1202)
                                    )
                                    if (featuredHoliday.isPoya) {
                                        StatusPill(
                                            text = strings.poyaDay,
                                            containerColor = Color(0xCC0E111B),
                                            contentColor = Color(0xFFF6D273)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = featuredHoliday.localizedTitle(settings.language),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = featuredHoliday.localizedDescription(settings.language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFE0E5F2),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Navigation Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = strings.quickActions)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionButton(
                            icon = Icons.Rounded.CalendarMonth,
                            label = strings.navCalendar,
                            onClick = onOpenCalendar,
                            modifier = Modifier.weight(1f).testTag("quick_calendar")
                        )
                        QuickActionButton(
                            icon = Icons.Rounded.PhotoLibrary,
                            label = strings.gallery,
                            onClick = onOpenGallery,
                            modifier = Modifier.weight(1f).testTag("quick_gallery")
                        )
                        QuickActionButton(
                            icon = Icons.Rounded.Alarm,
                            label = strings.alarms,
                            onClick = onOpenClock,
                            modifier = Modifier.weight(1f).testTag("quick_alarms")
                        )
                        QuickActionButton(
                            icon = Icons.Rounded.Event,
                            label = strings.navEvents,
                            onClick = onOpenEvents,
                            modifier = Modifier.weight(1f).testTag("quick_events")
                        )
                    }
                }
            }

            // Next Poya Day Spotlight
            if (nextPoya != null) {
                item {
                    val poyaDate = MathraDate.parse(nextPoya.dateIso)
                    val daysLeft = today.daysUntil(poyaDate)
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = ext.poyaHighlight.copy(alpha = 0.55f),
                        onClick = { onOpenHoliday(nextPoya.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(ext.poyaHighlight.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Brightness3,
                                    contentDescription = strings.nextPoyaDay,
                                    tint = ext.poyaHighlight,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.nextPoyaDay.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.poyaHighlight
                                )
                                Text(
                                    text = nextPoya.localizedTitle(settings.language),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${poyaDate.formatReadable(settings.language)} • ${poyaDate.dayOfWeekName(settings.language)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(
                                text = if (daysLeft <= 0L) strings.todayLabel else "${daysLeft}d",
                                containerColor = ext.poyaHighlight,
                                contentColor = Color(0xFF1A1202)
                            )
                        }
                    }
                }
            }

            // Live Festival Countdowns Carousel
            if (festivalHighlightCountdowns.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = strings.upcomingCountdowns)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(festivalHighlightCountdowns, key = { it.id }) { h ->
                                val cd = MathraDate.countdownTo(MathraDate.parse(h.dateIso))
                                GlassCard(
                                    modifier = Modifier.width(236.dp),
                                    onClick = { onOpenHoliday(h.id) }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = h.localizedTitle(settings.language),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = h.dateIso,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        if (cd.isPast || h.dateIso == today.toIsoString()) {
                                            StatusPill(
                                                text = strings.todayLabel,
                                                containerColor = ext.poyaHighlight,
                                                contentColor = Color(0xFF1A1202)
                                            )
                                        } else {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                CountdownTile(cd.days, "D", Modifier.weight(1f))
                                                CountdownTile(cd.hours, "H", Modifier.weight(1f))
                                                CountdownTile(cd.minutes, "M", Modifier.weight(1f))
                                                CountdownTile(cd.seconds, "S", Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live Sri Lankan Weather Card (Open-Meteo real API)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "${strings.weather} • ${city.localized(settings.language)}")
                    WeatherDashboardCard(
                        weatherState = weatherState,
                        strings = strings,
                        onRetry = onRefreshWeather
                    )
                }
            }

            // Upcoming Holidays List
            if (upcomingHolidays.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = strings.upcomingHolidays,
                        actionLabel = strings.navCalendar,
                        onAction = onOpenCalendar
                    )
                }
                items(upcomingHolidays.take(5), key = { "up_${it.id}" }) { holiday ->
                    val d = MathraDate.parse(holiday.dateIso)
                    val daysLeft = today.daysUntil(d)
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        onClick = { onOpenHoliday(holiday.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .width(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (holiday.isPoya) ext.poyaHighlight.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    )
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = d.day.toString().padStart(2, '0'),
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = if (holiday.isPoya) ext.poyaHighlight else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = d.monthName(settings.language, short = true),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = holiday.localizedTitle(settings.language),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = buildString {
                                        append(d.dayOfWeekName(settings.language))
                                        if (!holiday.isConfirmed) append(" • ${strings.provisional}")
                                        else if (holiday.isPoya) append(" • ${strings.poyaDay}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = if (daysLeft <= 0L) strings.todayLabel else "${daysLeft}d",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.height(78.dp),
        cornerRadius = 18.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WeatherDashboardCard(
    weatherState: WeatherUiState,
    strings: AppStrings,
    onRetry: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        when (weatherState) {
            WeatherUiState.Loading -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Fetching live weather from Open-Meteo...", style = MaterialTheme.typography.bodyMedium)
                }
            }
            WeatherUiState.OfflineNoCache -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CloudOff, contentDescription = strings.weatherOffline, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.weatherOffline, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = onRetry) {
                        Icon(Icons.Rounded.Refresh, contentDescription = strings.retry, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            is WeatherUiState.Error -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.WbCloudy, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(weatherState.message, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    IconButton(onClick = onRetry) {
                        Icon(Icons.Rounded.Refresh, contentDescription = strings.retry, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            is WeatherUiState.Loaded -> {
                val c = weatherState.cache
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${c.temperatureC.roundToInt()}°C",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = OpenMeteoClient.describeWmoCode(c.weatherCode),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = weatherState.staleNote ?: "Live • Open-Meteo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = onRetry) {
                            Icon(Icons.Rounded.Refresh, contentDescription = strings.retry, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        WeatherMetricChip(Icons.Rounded.Umbrella, "${c.rainProbability}%", strings.rainChance)
                        WeatherMetricChip(Icons.Rounded.WaterDrop, "${c.humidityPercent}%", strings.humidity)
                        WeatherMetricChip(Icons.Rounded.Air, "${c.windSpeedKmh.roundToInt()} km/h", strings.wind)
                    }
                    if (weatherState.daily.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(weatherState.daily.take(7)) { day ->
                                val d = MathraDate.parse(day.dateIso)
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(d.dayOfWeekName(com.example.domain.AppLanguage.ENGLISH, short = true), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${day.maxTemp.roundToInt()}°", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text("${day.minTemp.roundToInt()}°", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherMetricChip(icon: ImageVector, value: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Column {
            Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
