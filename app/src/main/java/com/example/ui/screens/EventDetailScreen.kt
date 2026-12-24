package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.HolidayEntity
import com.example.data.local.PhotoAssetEntity
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.MathraDate
import com.example.ui.components.CountdownTile
import com.example.ui.components.GlassCard
import com.example.ui.components.PhotoViewerDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.resolveFestivalDrawable
import com.example.ui.components.resolvePhotoModel
import com.example.ui.components.shareText
import com.example.ui.theme.LocalMathraColors

@Composable
fun EventDetailScreen(
    holiday: HolidayEntity,
    photos: List<PhotoAssetEntity>,
    language: AppLanguage,
    strings: AppStrings,
    onToggleFavorite: (PhotoAssetEntity) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = LocalMathraColors.current
    val date = remember(holiday.dateIso) { MathraDate.parse(holiday.dateIso) }
    val cd = MathraDate.countdownTo(date)
    val relatedPhotos = remember(photos, holiday.photoKey) {
        val exact = photos.filter { it.category.equals(holiday.photoKey, true) || it.photoKey.equals(holiday.photoKey, true) }
        exact.ifEmpty { photos }
    }
    var viewingPhoto by remember { mutableStateOf<PhotoAssetEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Large hero festival photograph
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                Image(
                    painter = painterResource(resolveFestivalDrawable(holiday.photoKey)),
                    contentDescription = holiday.localizedTitle(language),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent, Color.Black.copy(alpha = 0.88f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.5f)) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back, tint = Color.White)
                        }
                    }
                    Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.5f)) {
                        IconButton(onClick = {
                            shareText(
                                context,
                                holiday.englishTitle,
                                "${holiday.sinhalaTitle}\n${holiday.englishTitle}\n${holiday.tamilTitle}\n\n${date.formatReadable(language)} (${holiday.dateIso})\n\n${holiday.localizedDescription(language)}\n\nSource: ${holiday.sourceUrl}"
                            )
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = strings.share, tint = Color.White)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (holiday.isPoya) StatusPill(strings.poyaDay, ext.poyaHighlight, Color(0xFF1A1202))
                        StatusPill(
                            if (holiday.isConfirmed) strings.confirmed else strings.provisional,
                            if (holiday.isConfirmed) ext.successTint else MaterialTheme.colorScheme.secondary,
                            Color.White
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = holiday.localizedTitle(language),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "${date.formatReadable(language)} • ${date.dayOfWeekName(language)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFF6D273)
                    )
                }
            }
        }

        // Countdown bar
        item {
            GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (holiday.dateIso == MathraDate.today().toIsoString()) strings.todayLabel else if (cd.isPast) "Observed on ${holiday.dateIso}" else strings.upcomingCountdowns,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (!cd.isPast && holiday.dateIso != MathraDate.today().toIsoString()) {
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CountdownTile(cd.days, "DAYS", Modifier.weight(1f))
                            CountdownTile(cd.hours, "HRS", Modifier.weight(1f))
                            CountdownTile(cd.minutes, "MIN", Modifier.weight(1f))
                            CountdownTile(cd.seconds, "SEC", Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Multilingual Titles & Official Status Badges
        item {
            GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("සිංහල: ${holiday.sinhalaTitle}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text("English: ${holiday.englishTitle}", style = MaterialTheme.typography.titleSmall)
                    Text("தமிழ்: ${holiday.tamilTitle}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (holiday.isPublic) StatusPill(strings.publicHoliday, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                        if (holiday.isBank) StatusPill(strings.bankHoliday, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                        if (holiday.isMercantile) StatusPill(strings.mercantileHoliday, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Full Explanation & Significance
        item {
            GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(holiday.sinhalaDescription, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text(holiday.englishDescription, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(strings.culturalSignificance, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Text(holiday.significance, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // Related Photography Gallery
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = strings.relatedPhotos)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(relatedPhotos, key = { it.id }) { photo ->
                        GlassCard(
                            modifier = Modifier.width(200.dp),
                            cornerRadius = 18.dp,
                            onClick = { viewingPhoto = photo }
                        ) {
                            AsyncImage(
                                model = resolvePhotoModel(photo),
                                contentDescription = photo.localizedTitle(language),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(126.dp)
                            )
                            Text(
                                text = photo.localizedTitle(language),
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(10.dp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Official Source & Verification Footer
        item {
            GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (holiday.isConfirmed) Icons.Rounded.Verified else Icons.Rounded.Info,
                        contentDescription = null,
                        tint = if (holiday.isConfirmed) ext.successTint else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(strings.officialSource, style = MaterialTheme.typography.labelLarge)
                        Text(holiday.sourceUrl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        Text("Verified: ${holiday.lastVerified}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    viewingPhoto?.let { photo ->
        PhotoViewerDialog(
            photo = photo,
            language = language,
            strings = strings,
            onToggleFavorite = {
                onToggleFavorite(photo)
                viewingPhoto = photo.copy(isFavorite = !photo.isFavorite)
            },
            onDismiss = { viewingPhoto = null }
        )
    }
}
