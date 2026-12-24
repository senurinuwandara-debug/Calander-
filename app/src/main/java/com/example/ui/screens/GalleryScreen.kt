package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.PhotoAssetEntity
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.PhotoCategory
import com.example.ui.components.GlassCard
import com.example.ui.components.PhotoViewerDialog
import com.example.ui.components.StatusPill
import com.example.ui.components.resolvePhotoModel

@Composable
fun GalleryScreen(
    photos: List<PhotoAssetEntity>,
    language: AppLanguage,
    strings: AppStrings,
    onToggleFavorite: (PhotoAssetEntity) -> Unit,
    onAddPhotoUri: (uri: String, category: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(PhotoCategory.ALL) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var viewingPhoto by remember { mutableStateOf<PhotoAssetEntity?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Some providers don't support persistable grants
            }
            val cat = if (selectedCategory == PhotoCategory.ALL) "special" else selectedCategory.id
            onAddPhotoUri(uri.toString(), cat)
        }
    }

    val filtered = remember(photos, selectedCategory, favoritesOnly) {
        photos.filter { photo ->
            val catMatch = selectedCategory == PhotoCategory.ALL || photo.category.equals(selectedCategory.id, true)
            val favMatch = !favoritesOnly || photo.isFavorite
            catMatch && favMatch
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                    }
                    Text(
                        text = strings.gallery,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.uploadPhoto)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = { favoritesOnly = !favoritesOnly },
                        label = { Text(strings.favorites) },
                        leadingIcon = {
                            Icon(if (favoritesOnly) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                }
                items(PhotoCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat && !favoritesOnly,
                        onClick = {
                            favoritesOnly = false
                            selectedCategory = cat
                        },
                        label = { Text(cat.localized(language)) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No photographs in this category yet.", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Tap \"${strings.uploadPhoto}\" to attach authentic licensed festival photography from your device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { photo ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                onClick = { viewingPhoto = photo }
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
                    AsyncImage(
                        model = resolvePhotoModel(photo),
                        contentDescription = photo.localizedTitle(language),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                    ) {
                        IconButton(onClick = { onToggleFavorite(photo) }) {
                            Icon(
                                if (photo.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = strings.favorites,
                                tint = if (photo.isFavorite) Color(0xFFFF5E7E) else Color.White
                            )
                        }
                    }
                    StatusPill(
                        text = photo.category.uppercase(),
                        containerColor = Color(0xCC0E111B),
                        contentColor = Color(0xFFF6D273),
                        modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                    )
                }
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(photo.localizedTitle(language), style = MaterialTheme.typography.titleMedium)
                    Text(photo.localizedCaption(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${strings.attribution}: ${photo.attribution}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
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
