package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LoveLevel
import com.example.ui.OverlayUiState
import com.example.ui.theme.LogoGradientEnd
import com.example.ui.theme.LogoGradientStart
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.OnlineGreenDarkText
import com.example.ui.theme.ReplyGradientEnd
import com.example.ui.theme.ReplyGradientStart
import kotlin.math.roundToInt

@Composable
fun FloatingLovelyOverlay(
    enabled: Boolean,
    state: OverlayUiState,
    onToggleCard: () -> Unit,
    onCloseCard: () -> Unit,
    onSelectLevel: (LoveLevel) -> Unit,
    onNextReply: () -> Unit,
    onFlipPosition: () -> Unit,
    onCopied: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val context = LocalContext.current
    val density = LocalDensity.current
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val bubbleSizePx = with(density) { 54.dp.toPx() }
        val edgeMarginPx = with(density) { 10.dp.toPx() }
        val minTopPx = with(density) { 52.dp.toPx() }
        val maxBottomPx = with(density) { 112.dp.toPx() }

        var isRightSide by remember { mutableStateOf(true) }
        var offsetX by remember(widthPx) {
            mutableFloatStateOf(
                if (isRightSide) (widthPx - bubbleSizePx - edgeMarginPx).coerceAtLeast(edgeMarginPx)
                else edgeMarginPx
            )
        }
        var offsetY by remember(heightPx) {
            mutableFloatStateOf((heightPx * 0.56f).coerceIn(minTopPx, (heightPx - maxBottomPx).coerceAtLeast(minTopPx)))
        }

        // Top pulsing status pill
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
                .shadow(10.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.5f))
                .clip(CircleShape)
                .background(Color(0xE81D1840))
                .border(1.dp, Color(0x739B75FF), CircleShape)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(dotAlpha)
                    .clip(CircleShape)
                    .background(OnlineGreen)
            )
            Text(
                text = stringResource(R.string.overlay_pill),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                color = Color(0xFFE4D9FF)
            )
        }

        // Hint pill beside bubble
        AnimatedVisibility(
            visible = state.showHintToast && !state.isCardOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .offset {
                    val toastX = if (isRightSide) {
                        (offsetX - with(density) { 176.dp.toPx() }).coerceAtLeast(edgeMarginPx)
                    } else {
                        (offsetX + bubbleSizePx + with(density) { 8.dp.toPx() })
                    }
                    IntOffset(
                        x = toastX.roundToInt(),
                        y = (offsetY + with(density) { 8.dp.toPx() }).roundToInt()
                    )
                }
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xF01C1B35))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.overlay_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFE4D9FF)
                )
            }
        }

        // Draggable Floating Heart FAB
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .pointerInput(widthPx, heightPx) {
                    detectDragGestures(
                        onDragEnd = {
                            val centerX = offsetX + bubbleSizePx / 2f
                            isRightSide = centerX > widthPx / 2f
                            offsetX = if (isRightSide) {
                                (widthPx - bubbleSizePx - edgeMarginPx).coerceAtLeast(edgeMarginPx)
                            } else {
                                edgeMarginPx
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount.x).coerceIn(
                                edgeMarginPx,
                                (widthPx - bubbleSizePx - edgeMarginPx).coerceAtLeast(edgeMarginPx)
                            )
                            offsetY = (offsetY + dragAmount.y).coerceIn(
                                minTopPx,
                                (heightPx - maxBottomPx).coerceAtLeast(minTopPx)
                            )
                        }
                    )
                }
                .testTag("overlay_floating_button"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .shadow(16.dp, CircleShape, ambientColor = LogoGradientStart, spotColor = LogoGradientStart)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(LogoGradientStart, LogoGradientEnd))
                    )
                    .border(2.dp, Color(0x44FFFFFF), CircleShape)
                    .clickable(onClick = onToggleCard),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(R.string.overlay_fab_cd),
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }

            // ON pill badge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .clip(CircleShape)
                    .background(OnlineGreen)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = stringResource(R.string.overlay_on_badge),
                    color = OnlineGreenDarkText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 11.sp
                )
            }
        }

        // Expandable Quick Reply Card
        val cardAlignment = when {
            state.cardOnTop && isRightSide -> Alignment.TopEnd
            state.cardOnTop && !isRightSide -> Alignment.TopStart
            !state.cardOnTop && isRightSide -> Alignment.BottomEnd
            else -> Alignment.BottomStart
        }

        AnimatedVisibility(
            visible = state.isCardOpen,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f),
            modifier = Modifier
                .align(cardAlignment)
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = 48.dp,
                    bottom = 16.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 326.dp)
                    .fillMaxWidth()
                    .shadow(24.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.6f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xF21C1B35))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                    .padding(14.dp)
                    .testTag("overlay_quick_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.overlay_card_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFE4D9FF),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onFlipPosition,
                        modifier = Modifier.testTag("overlay_flip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = stringResource(R.string.overlay_flip_cd),
                            tint = Color(0xFFB8B3D0),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onCloseCard,
                        modifier = Modifier.testTag("overlay_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.overlay_close_cd),
                            tint = Color(0xFFB8B3D0),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LoveLevelChipRow(
                    selectedLevel = state.level,
                    onSelect = onSelectLevel,
                    compact = true,
                    onDarkSurface = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(ReplyGradientStart, ReplyGradientEnd)))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = state.replyText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 15.5.sp,
                                lineHeight = 22.sp
                            ),
                            color = Color.White
                        )
                        if (state.isSample) {
                            Spacer(modifier = Modifier.height(8.dp))
                            SampleNoticeBadge(
                                text = stringResource(R.string.sample_notice_short),
                                onGradient = true
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = {
                            copyToClipboard(context, "Lovely Quick Reply", state.replyText)
                            onCopied()
                        },
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("overlay_copy_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (state.copiedRecently) stringResource(R.string.action_copied) else stringResource(R.string.action_copy),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF1C1B35),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        onClick = onNextReply,
                        shape = CircleShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.30f), CircleShape)
                            .testTag("overlay_next_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.action_regenerate),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFE4D9FF),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
