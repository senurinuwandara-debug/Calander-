package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSettings
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.AppThemeMode
import com.example.domain.ClockStyle
import com.example.domain.SriLankanCities
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: UserSettings,
    strings: AppStrings,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetTheme: (AppThemeMode) -> Unit,
    onSetClockStyle: (ClockStyle) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleReduceAnim: (Boolean) -> Unit,
    onToggleWeekMonday: (Boolean) -> Unit,
    onToggleNotifHolidays: (Boolean) -> Unit,
    onToggleNotifPoya: (Boolean) -> Unit,
    onToggleNotifPersonal: (Boolean) -> Unit,
    onSelectCity: (String) -> Unit,
    onUseLocation: () -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String) -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showCityDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val locPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onUseLocation()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onExportJson()
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                onImportJson(reader.readText())
            }
        }
    }

    val currentCity = SriLankanCities.byId(settings.selectedCityId)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Language
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = strings.languageLabel)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = settings.language == lang,
                                onClick = { onSetLanguage(lang) },
                                label = { Text(lang.nativeName, maxLines = 1) },
                                modifier = Modifier.weight(1f).testTag("lang_chip_${lang.code}")
                            )
                        }
                    }
                }
            }
        }

        // Themes
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = strings.themeLabel)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AppThemeMode.entries) { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onSetTheme(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                }
            }
        }

        // Clock & Calendar Preferences
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Clock & Calendar")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ClockStyle.entries) { st ->
                            FilterChip(
                                selected = settings.clockStyle == st,
                                onClick = { onSetClockStyle(st) },
                                label = { Text(st.label) }
                            )
                        }
                    }
                    ToggleRow(strings.clockFormat24h, settings.is24HourClock, onToggle24Hour)
                    ToggleRow("Week starts on Monday", settings.weekStartsOnMonday, onToggleWeekMonday)
                    ToggleRow(strings.reduceAnimations, settings.reduceAnimations, onToggleReduceAnim)
                }
            }
        }

        // Weather City & Location
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "${strings.weather} • ${currentCity.localized(settings.language)}")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { showCityDialog = true }, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text(strings.cityPicker)
                        }
                        Button(
                            onClick = { locPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.useLocation)
                        }
                    }
                }
            }
        }

        // Notifications
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = strings.notificationsLabel)
                    ToggleRow("Poya Day reminders", settings.notificationsPoya, onToggleNotifPoya)
                    ToggleRow("Public holiday reminders", settings.notificationsHolidays, onToggleNotifHolidays)
                    ToggleRow("Personal event reminders", settings.notificationsPersonal, onToggleNotifPersonal)
                }
            }
        }

        // Backup & Restore
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = strings.backupRestore)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { exportLauncher.launch("mathra_backup.json") },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export")
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Restore")
                        }
                    }
                }
            }
        }

        // Admin Studio & About
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth().testTag("open_admin_button"),
                onClick = onOpenAdmin
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.adminCms, style = MaterialTheme.typography.titleSmall)
                        Text("Manage holidays, Gazette sources & festival photos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showAboutDialog = true }
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("About Mathra Calendar & Privacy", style = MaterialTheme.typography.titleSmall)
                        Text("Version 1.0 • Offline-first Sri Lankan Calendar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text(strings.cityPicker) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.height(320.dp)) {
                    items(SriLankanCities.all) { city ->
                        TextButton(
                            onClick = {
                                onSelectCity(city.id)
                                showCityDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "${city.localized(settings.language)} (${city.nameEn})",
                                color = if (city.id == settings.selectedCityId) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCityDialog = false }) { Text(strings.cancel) } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Mathra Calendar & Clock") },
            text = {
                Text(
                    "Version 1.0\n\nOfficial Sri Lankan 2026 & 2027 holidays are sourced from Government Gazette notifications (Ext. No. 2438/22 and 2493/05). Islamic holidays are marked Provisional pending crescent moon sighting.\n\nPrivacy: Personal events, alarms, and backups stay strictly on your device. Optional coarse location is only used to pick the nearest Sri Lankan city for live Open-Meteo weather. No broad storage permissions are requested — photos use Android's zero-permission Photo Picker.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text("OK") } }
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
