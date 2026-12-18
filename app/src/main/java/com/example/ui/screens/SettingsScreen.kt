package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LoveLevel
import com.example.data.ThemeMode
import com.example.ui.ClearHistoryButtonState
import com.example.ui.components.LovelyGlassCard
import com.example.ui.components.LovelyToggleSwitch
import com.example.ui.components.LovelyTopBrandRow
import com.example.ui.theme.LovelyTheme

@Composable
fun SettingsScreen(
    selectedLevel: LoveLevel,
    themeMode: ThemeMode,
    autoReadEnabled: Boolean,
    isLiveAiEnabled: Boolean,
    clearHistoryState: ClearHistoryButtonState,
    onToggleTheme: () -> Unit,
    onSelectLevel: (LoveLevel) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onAutoReadToggle: (Boolean) -> Unit,
    onClearHistoryTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LovelyTheme.colors
    val topPadding = if (autoReadEnabled) 44.dp else 12.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.displaySmall,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Love Reply Level selector
            LovelyGlassCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = stringResource(R.string.settings_level_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LoveLevel.entries.forEach { level ->
                        val label = when (level) {
                            LoveLevel.MACAAN -> stringResource(R.string.level_macaan_full)
                            LoveLevel.WAALI -> stringResource(R.string.level_waali_full)
                            LoveLevel.QOSOL -> stringResource(R.string.level_qosol_full)
                        }
                        SelectableRow(
                            label = label,
                            selected = level == selectedLevel,
                            onClick = { onSelectLevel(level) },
                            testTag = "settings_level_${level.key}"
                        )
                        if (level != LoveLevel.entries.last()) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Theme selector
            LovelyGlassCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = colors.accentSoft,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.settings_theme_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ThemeMode.entries.forEach { mode ->
                        val label = when (mode) {
                            ThemeMode.DARK -> stringResource(R.string.theme_dark)
                            ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                            ThemeMode.AUTO -> stringResource(R.string.theme_auto)
                        }
                        SelectableRow(
                            label = label,
                            selected = mode == themeMode,
                            onClick = { onSelectTheme(mode) },
                            testTag = "settings_theme_${mode.key}"
                        )
                        if (mode != ThemeMode.entries.last()) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Auto-read toggle
            LovelyGlassCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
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
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Clear History card with 2-tap confirm
            LovelyGlassCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = stringResource(R.string.settings_history_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val btnLabel = when (clearHistoryState) {
                        ClearHistoryButtonState.IDLE -> stringResource(R.string.btn_clear_history)
                        ClearHistoryButtonState.CONFIRM -> stringResource(R.string.btn_clear_history_confirm)
                        ClearHistoryButtonState.DONE -> stringResource(R.string.btn_clear_history_done)
                    }
                    val btnBrush = when (clearHistoryState) {
                        ClearHistoryButtonState.CONFIRM -> Brush.horizontalGradient(
                            listOf(Color(0xFFD93F5E), Color(0xFFAC2B4A))
                        )
                        ClearHistoryButtonState.DONE -> Brush.horizontalGradient(
                            listOf(Color(0xFF16A34A), Color(0xFF15803D))
                        )
                        ClearHistoryButtonState.IDLE -> Brush.horizontalGradient(
                            listOf(colors.askStart, colors.askEnd)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .shadow(8.dp, CircleShape, spotColor = colors.accent.copy(alpha = 0.35f))
                            .clip(CircleShape)
                            .background(btnBrush)
                            .clickable(onClick = onClearHistoryTap)
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .testTag("clear_history_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (clearHistoryState == ClearHistoryButtonState.DONE) Icons.Rounded.CheckCircle else Icons.Rounded.DeleteSweep,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = btnLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (!isLiveAiEnabled) {
                Spacer(modifier = Modifier.height(14.dp))
                LovelyGlassCard {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = colors.accentSoft,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.settings_ai_info_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.settings_ai_info_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LovelyTheme.colors
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(shape)
            .background(if (selected) colors.accent.copy(alpha = 0.16f) else colors.cardSecondary)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) colors.accent else colors.border,
                shape = shape
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.textPrimary else colors.textMuted,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
