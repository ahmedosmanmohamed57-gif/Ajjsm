package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChatMessageEntity
import com.example.ui.ChatUiState
import com.example.ui.components.ImagePreviewBox
import com.example.ui.components.LovelyTopBrandRow
import com.example.ui.components.SampleNoticeBadge
import com.example.ui.components.UriBitmapImage
import com.example.ui.theme.LovelyTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    messages: List<ChatMessageEntity>,
    uiState: ChatUiState,
    autoReadEnabled: Boolean,
    isLiveAiEnabled: Boolean,
    onToggleTheme: () -> Unit,
    onInputChange: (String) -> Unit,
    onImagePicked: (android.net.Uri?) -> Unit,
    onRemoveImage: () -> Unit,
    onSendClick: (String?) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LovelyTheme.colors
    val listState = rememberLazyListState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        onImagePicked(uri)
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val topPadding = if (autoReadEnabled) 44.dp else 12.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp)
                .padding(top = topPadding)
        ) {
            LovelyTopBrandRow(
                isDark = colors.isDark,
                onToggleTheme = onToggleTheme
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Chat header with avatar + Online + Clear
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(10.dp, CircleShape, spotColor = colors.accent)
                        .clip(CircleShape)
                        .border(1.5.dp, colors.accent.copy(alpha = 0.45f), CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_lovely_avatar_1797619918240),
                        contentDescription = stringResource(R.string.avatar_cd),
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.chat_name),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.chat_online),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onlineText
                    )
                }
                Surface(
                    onClick = onClearChat,
                    shape = CircleShape,
                    color = colors.card,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .border(1.dp, colors.border, CircleShape)
                        .testTag("chat_clear_button")
                ) {
                    Text(
                        text = stringResource(R.string.chat_clear),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
            HorizontalDivider(color = colors.border)

            if (!isLiveAiEnabled) {
                Spacer(modifier = Modifier.height(10.dp))
                SampleNoticeBadge(
                    text = stringResource(R.string.sample_notice_banner),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(message = msg)
                }

                // Show quick prompt chips when conversation is freshly started
                if (messages.size <= 1) {
                    item(key = "quick_chips") {
                        val suggestions = listOf(
                            stringResource(R.string.chip_love_msg),
                            stringResource(R.string.chip_explain_lesson),
                            stringResource(R.string.chip_improve_text)
                        )
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            suggestions.forEachIndexed { idx, prompt ->
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .border(1.5.dp, colors.cardSecondary, CircleShape)
                                        .clickable(enabled = !uiState.isSending) {
                                            onSendClick(prompt)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("chat_chip_$idx")
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                                        color = colors.accentSoft
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom composer pill
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            AnimatedVisibility(visible = uiState.selectedImageUri != null) {
                Column {
                    uiState.selectedImageUri?.let { uriStr ->
                        ImagePreviewBox(
                            uriString = uriStr,
                            onRemove = onRemoveImage,
                            thumbnailSize = true,
                            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(28.dp), spotColor = Color.Black.copy(alpha = 0.25f))
                    .clip(RoundedCornerShape(28.dp))
                    .background(colors.card)
                    .border(1.dp, colors.border, RoundedCornerShape(28.dp))
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("chat_attach_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AttachFile,
                        contentDescription = stringResource(R.string.attach_image_cd),
                        tint = colors.textMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp, max = 120.dp)
                        .padding(horizontal = 4.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (uiState.input.isEmpty()) {
                        Text(
                            text = stringResource(R.string.chat_placeholder),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textMuted
                        )
                    }
                    BasicTextField(
                        value = uiState.input,
                        onValueChange = onInputChange,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_input"),
                        maxLines = 4
                    )
                }

                IconButton(
                    onClick = { onSendClick(null) },
                    enabled = !uiState.isSending,
                    modifier = Modifier
                        .alpha(if (uiState.isSending) 0.55f else 1f)
                        .testTag("chat_send_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(R.string.chat_send_cd),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessageEntity) {
    val colors = LovelyTheme.colors
    val isUser = message.isUser
    val bubbleShape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = if (isUser) 18.dp else 6.dp,
        bottomEnd = if (isUser) 6.dp else 18.dp
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .shadow(if (colors.isDark) 6.dp else 3.dp, bubbleShape)
                .clip(bubbleShape)
                .background(if (isUser) colors.accent else colors.card)
                .then(
                    if (!isUser) Modifier.border(1.dp, colors.border, bubbleShape)
                    else Modifier
                )
                .padding(horizontal = 15.dp, vertical = 11.dp)
        ) {
            message.imageUri?.let { uriStr ->
                UriBitmapImage(
                    uriString = uriStr,
                    contentDescription = stringResource(R.string.selected_image_cd),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 190.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.5.sp,
                    lineHeight = 22.sp
                ),
                color = if (isUser) Color.White else colors.textPrimary
            )
            if (!isUser && message.isSample && message.text != "• • •") {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.sample_notice_short),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = colors.accentSoft.copy(alpha = 0.85f)
                )
            }
        }
    }
}
