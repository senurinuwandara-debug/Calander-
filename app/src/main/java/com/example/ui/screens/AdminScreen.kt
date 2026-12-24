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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.HolidayEntity
import com.example.data.local.UserSettings
import com.example.domain.AppStrings
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalMathraColors

@Composable
fun AdminScreen(
    settings: UserSettings,
    strings: AppStrings,
    holidays: List<HolidayEntity>,
    onSetPasscode: (String) -> Unit,
    onVerifyPasscode: (String) -> Boolean,
    onSaveHoliday: (HolidayEntity) -> Unit,
    onDeleteHoliday: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasPasscode = settings.adminPasscodeHash.isNotEmpty()
    var unlocked by remember { mutableStateOf(false) }
    var passInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showAddHoliday by remember { mutableStateOf(false) }
    val ext = LocalMathraColors.current

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
            }
            Text(strings.adminCms, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        }

        if (!unlocked) {
            GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        if (!hasPasscode) "Configure Local Admin Passcode" else "Unlock Content Studio",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        if (!hasPasscode) "No admin credentials are embedded in this app. Set your own local passphrase (stored as a SHA-256 hash in DataStore) to manage holiday records."
                        else "Enter your configured local administrator passphrase.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = passInput,
                        onValueChange = { passInput = it; errorMsg = null },
                        label = { Text("Passphrase (min 4 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    Button(
                        onClick = {
                            if (!hasPasscode) {
                                if (passInput.length < 4) {
                                    errorMsg = "Choose at least 4 characters."
                                } else {
                                    onSetPasscode(passInput)
                                    unlocked = true
                                }
                            } else if (onVerifyPasscode(passInput)) {
                                unlocked = true
                            } else {
                                errorMsg = "Incorrect passphrase."
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(if (!hasPasscode) "Set Passphrase & Enter" else "Unlock")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Button(
                        onClick = { showAddHoliday = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add Official Holiday Record")
                    }
                }
                items(holidays, key = { it.id }) { h ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill(
                                        if (h.isConfirmed) strings.confirmed else strings.provisional,
                                        if (h.isConfirmed) ext.successTint.copy(alpha = 0.25f) else MaterialTheme.colorScheme.secondaryContainer,
                                        if (h.isConfirmed) ext.successTint else MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    if (h.isPoya) StatusPill("POYA", ext.poyaHighlight, androidx.compose.ui.graphics.Color(0xFF1A1202))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(h.englishTitle, style = MaterialTheme.typography.titleSmall)
                                Text("${h.dateIso} • ${h.sinhalaTitle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteHoliday(h.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddHoliday) {
        AddHolidayDialog(
            strings = strings,
            onDismiss = { showAddHoliday = false },
            onSave = { h ->
                onSaveHoliday(h)
                showAddHoliday = false
            }
        )
    }
}

@Composable
private fun AddHolidayDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (HolidayEntity) -> Unit
) {
    var dateIso by remember { mutableStateOf("2027-02-04") }
    var enTitle by remember { mutableStateOf("") }
    var siTitle by remember { mutableStateOf("") }
    var taTitle by remember { mutableStateOf("") }
    var sourceUrl by remember { mutableStateOf("https://www.moha.gov.lk/") }
    var isConfirmed by remember { mutableStateOf(false) }
    var isPoya by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Holiday Record") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(dateIso, { dateIso = it }, label = { Text("Date (yyyy-MM-dd)") }, singleLine = true)
                OutlinedTextField(enTitle, { enTitle = it }, label = { Text("English Title") }, singleLine = true)
                OutlinedTextField(siTitle, { siTitle = it }, label = { Text("Sinhala Title") }, singleLine = true)
                OutlinedTextField(taTitle, { taTitle = it }, label = { Text("Tamil Title") }, singleLine = true)
                OutlinedTextField(sourceUrl, { sourceUrl = it }, label = { Text("Official Gazette URL") }, singleLine = true)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Confirmed Gazette Date")
                    Switch(isConfirmed, { isConfirmed = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Full Moon Poya Day")
                    Switch(isPoya, { isPoya = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (enTitle.isNotBlank() && dateIso.length >= 10) {
                    val y = dateIso.take(4).toIntOrNull() ?: 2027
                    onSave(
                        HolidayEntity(
                            id = "custom_${dateIso}_${System.currentTimeMillis()}",
                            dateIso = dateIso.trim(),
                            year = y,
                            category = if (isPoya) "poya" else "national",
                            englishTitle = enTitle.trim(),
                            sinhalaTitle = siTitle.ifBlank { enTitle.trim() },
                            tamilTitle = taTitle.ifBlank { enTitle.trim() },
                            englishDescription = "Added via Mathra Admin Content Studio.",
                            sinhalaDescription = "මාත්‍රා පරිපාලක පද්ධතිය හරහා එක් කළ දිනයකි.",
                            tamilDescription = "மாத்ரா நிர்வாக அமைப்பின் மூலம் சேர்க்கப்பட்டது.",
                            significance = "Official record entered locally.",
                            isPublic = true, isBank = true, isMercantile = true, isPoya = isPoya,
                            isConfirmed = isConfirmed,
                            sourceUrl = sourceUrl.trim(),
                            lastVerified = "Local CMS Entry",
                            photoKey = if (isPoya) "vesak" else "esala"
                        )
                    )
                }
            }) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
