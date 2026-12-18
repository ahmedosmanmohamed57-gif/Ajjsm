package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppTab
import com.example.ui.components.FloatingLovelyOverlay
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LovelyTheme
import kotlinx.coroutines.launch

private data class NavItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val LovelyNavItems = listOf(
    NavItem(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    NavItem(AppTab.CHAT, R.string.nav_chat, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    NavItem(AppTab.HISTORY, R.string.nav_history, Icons.Rounded.Schedule, Icons.Outlined.Schedule),
    NavItem(AppTab.SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings)
)

@Composable
fun LovelyApp(viewModel: LovelyViewModel) {
    val colors = LovelyTheme.colors
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val loveLevel by viewModel.loveLevel.collectAsStateWithLifecycle()
    val autoReadEnabled by viewModel.autoReadEnabled.collectAsStateWithLifecycle()
    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val chatState by viewModel.chatState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()
    val overlayState by viewModel.overlayState.collectAsStateWithLifecycle()
    val clearHistoryState by viewModel.clearHistoryState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.action_copied)

    BackHandler(enabled = currentTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val useRail = maxWidth >= 840.dp

        // Ambient violet glow backdrop matching HTML body radial gradient
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.ambientGlow, Color.Transparent),
                    center = Offset(size.width * 0.16f, size.height * 0.04f),
                    radius = size.maxDimension * 0.62f
                ),
                radius = size.maxDimension * 0.62f,
                center = Offset(size.width * 0.16f, size.height * 0.04f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.ambientGlow.copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.78f),
                    radius = size.maxDimension * 0.45f
                ),
                radius = size.maxDimension * 0.45f,
                center = Offset(size.width * 0.88f, size.height * 0.78f)
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = colors.cardElevated,
                        contentColor = colors.textPrimary
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    Box(modifier = Modifier.background(colors.navBarBg)) {
                        HorizontalDivider(color = colors.border, thickness = 1.dp)
                        NavigationBar(
                            containerColor = Color.Transparent,
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp
                        ) {
                            LovelyNavItems.forEach { item ->
                                val selected = currentTab == item.tab
                                val label = stringResource(item.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.accentSoft,
                                        selectedTextColor = colors.accentSoft,
                                        unselectedIconColor = colors.textMuted,
                                        unselectedTextColor = colors.textMuted,
                                        indicatorColor = colors.accent.copy(alpha = 0.16f)
                                    ),
                                    modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = colors.navBarBg,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            LovelyNavItems.forEach { item ->
                                val selected = currentTab == item.tab
                                val label = stringResource(item.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = colors.accentSoft,
                                        selectedTextColor = colors.accentSoft,
                                        unselectedIconColor = colors.textMuted,
                                        unselectedTextColor = colors.textMuted,
                                        indicatorColor = colors.accent.copy(alpha = 0.16f)
                                    ),
                                    modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Crossfade(
                            targetState = currentTab,
                            animationSpec = tween(220),
                            label = "tabCrossfade"
                        ) { tab ->
                            when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    uiState = homeState,
                                    selectedLevel = loveLevel,
                                    autoReadEnabled = autoReadEnabled,
                                    onToggleTheme = viewModel::toggleDarkLight,
                                    onQueryChange = viewModel::onQueryChanged,
                                    onImagePicked = viewModel::onHomeImagePicked,
                                    onRemoveImage = viewModel::clearHomeImage,
                                    onAskClick = { viewModel.askLovely(regenerate = false) },
                                    onRegenerateClick = { viewModel.askLovely(regenerate = true) },
                                    onCopied = viewModel::markHomeReplyCopied,
                                    onAutoReadToggle = viewModel::setAutoReadEnabled,
                                    onLevelSelect = viewModel::setLoveLevel
                                )

                                AppTab.CHAT -> ChatScreen(
                                    messages = chatMessages,
                                    uiState = chatState,
                                    autoReadEnabled = autoReadEnabled,
                                    isLiveAiEnabled = viewModel.isLiveAiEnabled,
                                    onToggleTheme = viewModel::toggleDarkLight,
                                    onInputChange = viewModel::onChatInputChanged,
                                    onImagePicked = viewModel::onChatImagePicked,
                                    onRemoveImage = viewModel::clearChatImage,
                                    onSendClick = viewModel::sendChatMessage,
                                    onClearChat = viewModel::clearChat
                                )

                                AppTab.HISTORY -> HistoryScreen(
                                    items = historyItems,
                                    autoReadEnabled = autoReadEnabled,
                                    onToggleTheme = viewModel::toggleDarkLight,
                                    onDeleteItem = viewModel::deleteHistoryItem,
                                    onCopiedMessage = {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(copiedMessage)
                                        }
                                    }
                                )

                                AppTab.SETTINGS -> SettingsScreen(
                                    selectedLevel = loveLevel,
                                    themeMode = themeMode,
                                    autoReadEnabled = autoReadEnabled,
                                    isLiveAiEnabled = viewModel.isLiveAiEnabled,
                                    clearHistoryState = clearHistoryState,
                                    onToggleTheme = viewModel::toggleDarkLight,
                                    onSelectLevel = viewModel::setLoveLevel,
                                    onSelectTheme = viewModel::setThemeMode,
                                    onAutoReadToggle = viewModel::setAutoReadEnabled,
                                    onClearHistoryTap = viewModel::onClearHistoryTapped
                                )
                            }
                        }

                        // Draggable Floating Lovely Overlay (active whenever auto-read toggle is ON)
                        FloatingLovelyOverlay(
                            enabled = autoReadEnabled,
                            state = overlayState,
                            onToggleCard = viewModel::toggleOverlayCard,
                            onCloseCard = viewModel::closeOverlayCard,
                            onSelectLevel = viewModel::setOverlayLevel,
                            onNextReply = viewModel::nextOverlayReply,
                            onFlipPosition = viewModel::flipOverlayCardPosition,
                            onCopied = viewModel::markOverlayCopied
                        )
                    }
                }
            }
        }
    }
}
