package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LoveLevel
import com.example.ui.theme.LovelyTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun copyToClipboard(context: Context, label: String, text: String) {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    manager.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun decodeSampledBitmap(context: Context, uri: Uri, maxDim: Int = 1024): Bitmap? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
    }
    var sampleSize = 1
    val largest = maxOf(bounds.outWidth, bounds.outHeight)
    if (largest > maxDim) {
        while ((largest / sampleSize) > maxDim) {
            sampleSize *= 2
        }
    }
    val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOptions)
    }
} catch (_: Exception) {
    null
}

@Composable
fun UriBitmapImage(
    uriString: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, uriString) {
        value = withContext(Dispatchers.IO) {
            decodeSampledBitmap(context, Uri.parse(uriString), maxDim = 960)
        }
    }
    val loaded = bitmap
    if (loaded != null) {
        Image(
            bitmap = loaded.asImageBitmap(),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        Box(
            modifier = modifier.background(LovelyTheme.colors.cardSecondary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = LovelyTheme.colors.accentSoft.copy(alpha = 0.6f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun LovelyTopBrandRow(
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LovelyTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .shadow(12.dp, RoundedCornerShape(13.dp), ambientColor = colors.accent, spotColor = colors.accent)
                    .clip(RoundedCornerShape(13.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(13.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_lovely_avatar_1797619918240),
                    contentDescription = stringResource(R.string.avatar_cd),
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.brand_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            onClick = onToggleTheme,
            shape = CircleShape,
            color = colors.card,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .height(44.dp)
                .border(1.dp, colors.border, CircleShape)
                .testTag("theme_toggle_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isDark) "☀️ / 🌙" else "🌙 / ☀️",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accentSoft,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun LovelyToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LovelyTheme.colors
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.accent else colors.cardSecondary,
        label = "switchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 4.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
        label = "switchThumb"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .width(58.dp)
            .height(34.dp)
            .clip(CircleShape)
            .background(trackColor)
            .semantics { this.toggleableState = ToggleableState(checked) }
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .testTag("auto_read_switch"),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(26.dp)
                .shadow(3.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun LoveLevelChipRow(
    selectedLevel: LoveLevel,
    onSelect: (LoveLevel) -> Unit,
    compact: Boolean = false,
    onDarkSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LovelyTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LoveLevel.entries.forEach { level ->
            val selected = level == selectedLevel
            val label = when (level) {
                LoveLevel.MACAAN -> if (compact) stringResource(R.string.level_macaan_plain) else stringResource(R.string.level_macaan_short)
                LoveLevel.WAALI -> if (compact) stringResource(R.string.level_waali_plain) else stringResource(R.string.level_waali_short)
                LoveLevel.QOSOL -> if (compact) stringResource(R.string.level_qosol_plain) else stringResource(R.string.level_qosol_short)
            }
            val bgColor by animateColorAsState(
                targetValue = when {
                    selected && onDarkSurface -> Color(0xFF6D4AE0)
                    selected -> colors.accent
                    else -> Color.Transparent
                },
                label = "chipBg"
            )
            val borderColor = when {
                selected && onDarkSurface -> Color(0xFF6D4AE0)
                selected -> colors.accent
                onDarkSurface -> Color.White.copy(alpha = 0.30f)
                else -> colors.cardSecondary
            }
            val textColor = when {
                selected -> Color.White
                onDarkSurface -> Color(0xFFE4D9FF)
                else -> colors.accentSoft
            }
            Box(
                modifier = Modifier
                    .then(if (compact) Modifier.weight(1f) else Modifier)
                    .minimumInteractiveComponentSize()
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(CircleShape)
                    .background(bgColor)
                    .border(1.5.dp, borderColor, CircleShape)
                    .clickable(role = Role.RadioButton) { onSelect(level) }
                    .padding(horizontal = if (compact) 8.dp else 16.dp, vertical = 10.dp)
                    .testTag("level_chip_${level.key}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = if (compact) 13.5.sp else 14.sp
                    ),
                    color = textColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SampleNoticeBadge(
    text: String,
    onGradient: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LovelyTheme.colors
    val bg = if (onGradient) Color.White.copy(alpha = 0.14f) else colors.accent.copy(alpha = 0.12f)
    val fg = if (onGradient) Color.White.copy(alpha = 0.90f) else colors.accentSoft
    val border = if (onGradient) Color.White.copy(alpha = 0.18f) else colors.accent.copy(alpha = 0.25f)

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            lineHeight = 15.sp
        )
    }
}

@Composable
fun ImagePreviewBox(
    uriString: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    thumbnailSize: Boolean = false
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .then(
                if (thumbnailSize) Modifier.size(76.dp)
                else Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 220.dp)
            )
    ) {
        UriBitmapImage(
            uriString = uriString,
            contentDescription = stringResource(R.string.selected_image_cd),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (thumbnailSize) Modifier.size(76.dp) else Modifier.heightIn(max = 220.dp))
                .clip(shape)
                .background(LovelyTheme.colors.cardSecondary),
            contentScale = if (thumbnailSize) ContentScale.Crop else ContentScale.Fit
        )
        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = if (thumbnailSize) 10.dp else 0.dp, y = if (thumbnailSize) (-10).dp else 0.dp)
                .testTag("remove_image_button")
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.68f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.remove_image_cd),
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun LovelyGlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    content: @Composable () -> Unit
) {
    val colors = LovelyTheme.colors
    val brush = if (colors.isDark) {
        Brush.linearGradient(
            listOf(colors.card, Color(0xFF28224A))
        )
    } else {
        Brush.linearGradient(
            listOf(colors.card, colors.cardElevated)
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(if (colors.isDark) 16.dp else 8.dp, shape, ambientColor = Color.Black.copy(alpha = 0.18f), spotColor = colors.accent.copy(alpha = 0.15f))
            .clip(shape)
            .background(brush)
            .border(1.dp, colors.border, shape)
    ) {
        content()
    }
}
