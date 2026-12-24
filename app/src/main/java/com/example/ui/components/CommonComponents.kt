package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.PhotoAssetEntity
import com.example.ui.theme.LocalMathraColors
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun MathraGradientBackground(
    reduceAnimations: Boolean,
    showParticles: Boolean = true,
    content: @Composable () -> Unit
) {
    val ext = LocalMathraColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ext.gradientStart, ext.gradientEnd, ext.gradientStart)
                )
            )
    ) {
        if (showParticles && !reduceAnimations) {
            AmbientLanternParticles(
                color = ext.accentGlow.copy(alpha = 0.28f),
                secondaryColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f)
            )
        }
        content()
    }
}

@Composable
fun AmbientLanternParticles(
    color: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "particles")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val seeds = remember {
        val rng = Random(42)
        List(16) {
            Triple(rng.nextFloat(), rng.nextFloat(), 2f + rng.nextFloat() * 4.5f)
        }
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        seeds.forEachIndexed { idx, (fx, fy, radius) ->
            val yShift = (fy - phase + 1f) % 1f
            val xSway = fx + sin((phase * 6.28f) + idx) * 0.025f
            val alphaBoost = (0.4f + 0.6f * cos((phase * 6.28f) + idx * 1.4f).coerceAtLeast(0f))
            drawCircle(
                color = (if (idx % 2 == 0) color else secondaryColor).copy(alpha = 0.22f * alphaBoost),
                radius = radius.dp.toPx(),
                center = Offset(size.width * xSway, size.height * yShift)
            )
        }
    }
}

@Composable
fun FestivalConfettiOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val infinite = rememberInfiniteTransition(label = "confetti")
    val fall by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4800, easing = LinearEasing)),
        label = "fall"
    )
    val palette = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        Color(0xFFFFD166)
    )
    val bits = remember {
        val rng = Random(99)
        List(26) { Triple(rng.nextFloat(), rng.nextFloat(), it % 4) }
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        bits.forEach { (fx, fy, cIdx) ->
            val y = ((fy + fall) % 1f) * size.height
            val x = (fx + sin((fall * 6.28f) + cIdx) * 0.03f) * size.width
            drawCircle(
                color = palette[cIdx].copy(alpha = 0.65f),
                radius = 3.5.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderColor: Color? = null,
    backgroundColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalMathraColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val border = BorderStroke(1.dp, borderColor ?: ext.cardBorder)
    val bg = backgroundColor ?: ext.cardGlass

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = bg,
            border = border,
            tonalElevation = 2.dp
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = bg,
            border = border,
            tonalElevation = 2.dp
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun CountdownTile(
    value: Long,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString().padStart(2, '0'),
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                onClick = onAction,
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                modifier = Modifier.height(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

fun resolveFestivalDrawable(photoKey: String): Int = when (photoKey.lowercase()) {
    "vesak", "deepavali", "christmas" -> R.drawable.img_vesak_poya
    "avurudu", "pongal" -> R.drawable.img_avurudu_new_year
    "esala", "independence" -> R.drawable.img_esala_perahera
    "poson", "mihintale" -> R.drawable.img_poson_mihintale
    else -> R.drawable.img_vesak_poya
}

fun resolvePhotoModel(photo: PhotoAssetEntity): Any =
    if (photo.localUri.isNotBlank()) photo.localUri else resolveFestivalDrawable(photo.photoKey.ifBlank { photo.resourceName })

fun shareText(context: Context, subject: String, body: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(intent, subject))
}
