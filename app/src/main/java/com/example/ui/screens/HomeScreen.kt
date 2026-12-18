package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LoveLevel
import com.example.ui.HomeUiState
import com.example.ui.components.ImagePreviewBox
import com.example.ui.components.LoveLevelChipRow
import com.example.ui.components.LovelyGlassCard
import com.example.ui.components.LovelyToggleSwitch
import com.example.ui.components.LovelyTopBrandRow
import com.example.ui.components.SampleNoticeBadge
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.LovelyTheme

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    selectedLevel: LoveLevel,
    autoReadEnabled: Boolean,
    onToggleTheme: () -> Unit,
    onQueryChange: (String) -> Unit,
    onImagePicked: (android.net.Uri?) -> Unit,
    onRemoveImage: () -> Unit,
    onAskClick: () -> Unit,
    onRegenerateClick: () -> Unit,
    onCopied: () -> Unit,
    onAutoReadToggle: (Boolean) -> Unit,
    onLevelSelect: (LoveLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LovelyTheme.colors
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        onImagePicked(uri)
    }

    val openPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val topPadding = if (autoReadEnabled) 44.dp else 12.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
            .padding(top = topPadding, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
        ) {
            LovelyTopBrandRow(
                isDark = colors.isDark,
                onToggleTheme = onToggleTheme
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Atmospheric Hero Greeting Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .border(
                        width = 1.dp,
                        color = if (colors.isDark) Color.White.copy(alpha = 0.08f) else colors.border,
                        shape = RoundedCornerShape(26.dp)
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_lovely_hero_1797619917131),
                    contentDescription = stringResource(R.string.hero_banner_cd),
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(if (colors.isDark) 0.58f else 0.16f),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    colors.background.copy(alpha = if (colors.isDark) 0.25f else 0.55f),
                                    colors.background.copy(alpha = if (colors.isDark) 0.72f else 0.85f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.home_greeting),
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.home_question),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.accentSoft,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.home_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Main Ask Lovely Card
            LovelyGlassCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = stringResource(R.string.ask_box_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = uiState.query,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 90.dp)
                            .testTag("home_query_input"),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.ask_box_placeholder),
                                color = colors.textMuted,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.cardSecondary,
                            unfocusedContainerColor = colors.cardSecondary,
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.border,
                            cursorColor = colors.accent
                        ),
                        maxLines = 6
                    )

                    AnimatedVisibility(visible = uiState.selectedImageUri != null) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            uiState.selectedImageUri?.let { uriStr ->
                                ImagePreviewBox(
                                    uriString = uriStr,
                                    onRemove = onRemoveImage
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = openPicker,
                            modifier = Modifier.testTag("attach_image_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AttachFile,
                                contentDescription = stringResource(R.string.attach_image_cd),
                                tint = colors.accent,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .shadow(
                                    elevation = 10.dp,
                                    shape = CircleShape,
                                    ambientColor = colors.askStart,
                                    spotColor = colors.askEnd
                                )
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(colors.askStart, colors.askEnd)
                                    )
                                )
                                .alpha(if (uiState.isLoading) 0.72f else 1f)
                                .clickable(enabled = !uiState.isLoading, onClick = onAskClick)
                                .padding(horizontal = 22.dp, vertical = 13.dp)
                                .testTag("ask_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = stringResource(R.string.ask_loading),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Text(
                                        text = stringResource(R.string.ask_button),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Inline error message
            AnimatedVisibility(visible = uiState.errorText != null) {
                Text(
                    text = uiState.errorText.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.errorText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .testTag("home_error_text")
                )
            }

            // Gradient Reply Card
            AnimatedVisibility(
                visible = !uiState.replyText.isNullOrBlank(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val reply = uiState.replyText.orEmpty()
                Column {
                    Spacer(modifier = Modifier.height(18.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = colors.replyGradientEnd)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(colors.replyGradientStart, colors.replyGradientEnd)
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                            .padding(18.dp)
                            .testTag("home_reply_card")
                    ) {
                        Column {
                            Text(
                                text = "💌 " + stringResource(R.string.reply_header),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = reply,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 17.5.sp,
                                    lineHeight = 26.sp
                                ),
                                color = Color.White
                            )
                            if (uiState.replyIsSample) {
                                Spacer(modifier = Modifier.height(12.dp))
                                SampleNoticeBadge(
                                    text = stringResource(R.string.sample_notice_short),
                                    onGradient = true
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        copyToClipboard(context, "Lovely Reply", reply)
                                        onCopied()
                                    },
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.22f),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("copy_reply_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.copiedRecently) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (uiState.copiedRecently) stringResource(R.string.action_copied) else stringResource(R.string.action_copy),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onRegenerateClick,
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("regenerate_reply_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.action_regenerate),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Auto-read chat section
            Text(
                text = stringResource(R.string.section_auto_read),
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            LovelyGlassCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = stringResource(R.string.auto_read_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (autoReadEnabled) stringResource(R.string.auto_read_on) else stringResource(R.string.auto_read_off),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (autoReadEnabled) colors.onlineText else colors.textMuted
                            )
                        }
                        LovelyToggleSwitch(
                            checked = autoReadEnabled,
                            onCheckedChange = onAutoReadToggle
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        onClick = openPicker,
                        shape = RoundedCornerShape(16.dp),
                        color = colors.cardSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
                            .testTag("pick_screenshot_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(PaddingValues(horizontal = 16.dp, vertical = 14.dp)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Screenshot,
                                contentDescription = null,
                                tint = colors.accentSoft,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.btn_pick_screenshot),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.auto_read_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Reply style chips section
            Text(
                text = stringResource(R.string.section_style),
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            LoveLevelChipRow(
                selectedLevel = selectedLevel,
                onSelect = onLevelSelect
            )
        }
    }
}
