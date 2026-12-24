package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ClockStyle
import com.example.domain.SolarTimes
import com.example.ui.theme.LocalMathraColors
import com.example.ui.theme.OutfitFontFamily
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun StyledClockFace(
    nowMillis: Long,
    style: ClockStyle,
    is24Hour: Boolean,
    modifier: Modifier = Modifier
) {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val h24 = cal.get(Calendar.HOUR_OF_DAY)
    val min = cal.get(Calendar.MINUTE)
    val sec = cal.get(Calendar.SECOND)
    val amPm = if (h24 >= 12) "PM" else "AM"
    val displayHour = if (is24Hour) h24 else {
        when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
    }
    val timeText = String.format(Locale.US, "%02d:%02d", displayHour, min)
    val secText = String.format(Locale.US, "%02d", sec)

    when (style) {
        ClockStyle.ANALOG -> AnalogClockCanvas(h24, min, sec, modifier.size(220.dp))
        ClockStyle.CELESTIAL_3D -> Digital3DClockCard(timeText, secText, if (is24Hour) "24H" else amPm, modifier)
        ClockStyle.NEON -> NeonDigitalClock(timeText, secText, if (is24Hour) "24H" else amPm, modifier)
        ClockStyle.GLASS -> GlassDigitalClock(timeText, secText, if (is24Hour) "24H" else amPm, modifier)
        ClockStyle.COLORFUL -> ColorfulDigitalClock(timeText, secText, if (is24Hour) "24H" else amPm, modifier)
        ClockStyle.MINIMAL -> MinimalDigitalClock(timeText, secText, if (is24Hour) "24H" else amPm, modifier)
    }
}

@Composable
private fun Digital3DClockCard(time: String, sec: String, suffix: String, modifier: Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Box(
        modifier = modifier
            .shadow(16.dp, RoundedCornerShape(28.dp), ambientColor = primary, spotColor = primary)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = time,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 54.sp,
                letterSpacing = (-1.5).sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = suffix,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = secondary
                )
                Text(
                    text = sec,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = primary
                )
            }
        }
    }
}

@Composable
private fun NeonDigitalClock(time: String, sec: String, suffix: String, modifier: Modifier) {
    val glow = MaterialTheme.colorScheme.tertiary
    val accent = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .shadow(20.dp, RoundedCornerShape(28.dp), ambientColor = glow, spotColor = glow)
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF060B14))
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = time,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 54.sp,
                color = glow
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(suffix, fontFamily = OutfitFontFamily, fontSize = 12.sp, color = accent)
                Text(sec, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = accent)
            }
        }
    }
}

@Composable
private fun GlassDigitalClock(time: String, sec: String, suffix: String, modifier: Modifier) {
    GlassCard(modifier = modifier, cornerRadius = 28.dp) {
        Row(
            modifier = Modifier.padding(horizontal = 26.dp, vertical = 20.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = time,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 54.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(suffix, fontFamily = OutfitFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                Text(sec, fontFamily = OutfitFontFamily, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ColorfulDigitalClock(time: String, sec: String, suffix: String, modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f),
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)
                    )
                )
            )
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = time,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 54.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(suffix, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.tertiary)
                Text(sec, fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
private fun MinimalDigitalClock(time: String, sec: String, suffix: String, modifier: Modifier) {
    Row(
        modifier = modifier.padding(vertical = 12.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = time,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 60.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "$sec $suffix",
            fontFamily = OutfitFontFamily,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp)
        )
    }
}

@Composable
fun AnalogClockCanvas(
    hour24: Int,
    minute: Int,
    second: Int,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
    val ext = LocalMathraColors.current

    val secAngle by animateFloatAsState(
        targetValue = (second * 6f),
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.7f),
        label = "sec"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val radius = min(size.width, size.height) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Subtle outer ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(surfaceColor, ext.gradientStart),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
            drawCircle(
                color = primary.copy(alpha = 0.65f),
                radius = radius,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )

            // 12 hour markers
            for (i in 0 until 12) {
                val angle = (i * 30.0 - 90.0) * PI / 180.0
                val isMajor = i % 3 == 0
                val inner = radius * if (isMajor) 0.78f else 0.85f
                val outer = radius * 0.92f
                drawLine(
                    color = if (isMajor) primary else onSurface.copy(alpha = 0.45f),
                    start = Offset(center.x + (cos(angle) * inner).toFloat(), center.y + (sin(angle) * inner).toFloat()),
                    end = Offset(center.x + (cos(angle) * outer).toFloat(), center.y + (sin(angle) * outer).toFloat()),
                    strokeWidth = if (isMajor) 3.dp.toPx() else 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Hour hand
            val hourAngle = (((hour24 % 12) + minute / 60f) * 30f - 90f) * PI / 180.0
            drawLine(
                color = onSurface,
                start = center,
                end = Offset(
                    center.x + (cos(hourAngle) * radius * 0.48f).toFloat(),
                    center.y + (sin(hourAngle) * radius * 0.48f).toFloat()
                ),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Minute hand
            val minAngle = ((minute + second / 60f) * 6f - 90f) * PI / 180.0
            drawLine(
                color = primary,
                start = center,
                end = Offset(
                    center.x + (cos(minAngle) * radius * 0.68f).toFloat(),
                    center.y + (sin(minAngle) * radius * 0.68f).toFloat()
                ),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Second hand
            val sRad = (secAngle - 90f) * PI / 180.0
            drawLine(
                color = secondary,
                start = Offset(
                    center.x - (cos(sRad) * radius * 0.14f).toFloat(),
                    center.y - (sin(sRad) * radius * 0.14f).toFloat()
                ),
                end = Offset(
                    center.x + (cos(sRad) * radius * 0.78f).toFloat(),
                    center.y + (sin(sRad) * radius * 0.78f).toFloat()
                ),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )

            drawCircle(color = primary, radius = 6.dp.toPx(), center = center)
            drawCircle(color = ext.gradientStart, radius = 2.5.dp.toPx(), center = center)
        }
    }
}

@Composable
fun SolarArcCard(
    solar: SolarTimes,
    sunriseLabel: String,
    sunsetLabel: String,
    cityLabel: String,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = cityLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                val padX = 24.dp.toPx()
                val arcW = size.width - padX * 2
                val arcH = size.height * 1.6f
                drawArc(
                    color = track,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(padX, 10.dp.toPx()),
                    size = Size(arcW, arcH),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = primary,
                    startAngle = 180f,
                    sweepAngle = 180f * solar.daylightProgress,
                    useCenter = false,
                    topLeft = Offset(padX, 10.dp.toPx()),
                    size = Size(arcW, arcH),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                val sunAngle = PI + PI * solar.daylightProgress
                val cx = padX + arcW / 2f + (cos(sunAngle) * arcW / 2f).toFloat()
                val cy = 10.dp.toPx() + arcH / 2f + (sin(sunAngle) * arcH / 2f).toFloat()
                drawCircle(color = primary.copy(alpha = 0.25f), radius = 12.dp.toPx(), center = Offset(cx, cy))
                drawCircle(color = primary, radius = 6.dp.toPx(), center = Offset(cx, cy))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WbSunny, contentDescription = sunriseLabel, tint = primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Column {
                        Text(sunriseLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(solar.sunriseText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(sunsetLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(solar.sunsetText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Rounded.WbTwilight, contentDescription = sunsetLabel, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
