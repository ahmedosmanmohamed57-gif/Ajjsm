package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.AppDatabase
import com.example.data.AppTab
import com.example.data.ChatMessageEntity
import com.example.data.HistoryEntity
import com.example.data.LocalHistoryRepository
import com.example.data.LoveLevel
import com.example.data.PlaceholderAiRepository
import com.example.data.PreferencesRepository
import com.example.data.ReplyCategory
import com.example.data.ThemeMode
import com.example.ui.components.decodeSampledBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class HomeUiState(
    val query: String = "",
    val selectedImageUri: String? = null,
    val isLoading: Boolean = false,
    val errorText: String? = null,
    val replyText: String? = null,
    val replyIsSample: Boolean = true,
    val variationIndex: Int = 0,
    val copiedRecently: Boolean = false
)

data class ChatUiState(
    val input: String = "",
    val selectedImageUri: String? = null,
    val isSending: Boolean = false
)

data class OverlayUiState(
    val isCardOpen: Boolean = false,
    val showHintToast: Boolean = false,
    val level: LoveLevel = LoveLevel.WAALI,
    val replyIndex: Int = 0,
    val replyText: String = "",
    val isSample: Boolean = true,
    val cardOnTop: Boolean = false,
    val copiedRecently: Boolean = false
)

enum class ClearHistoryButtonState {
    IDLE,
    CONFIRM,
    DONE
}

class LovelyViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsRepo = PreferencesRepository(application)
    private val database = AppDatabase.getInstance(application)
    private val historyRepo = LocalHistoryRepository(database.historyDao(), database.chatDao())
    private val aiRepository: AiRepository = PlaceholderAiRepository()

    val isLiveAiEnabled: Boolean get() = aiRepository.isLiveAiEnabled

    val themeMode: StateFlow<ThemeMode> = prefsRepo.themeMode
    val loveLevel: StateFlow<LoveLevel> = prefsRepo.loveLevel
    val autoReadEnabled: StateFlow<Boolean> = prefsRepo.autoReadEnabled

    val historyItems: StateFlow<List<HistoryEntity>> = historyRepo.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessageEntity>> = historyRepo.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _chatState = MutableStateFlow(ChatUiState())
    val chatState: StateFlow<ChatUiState> = _chatState.asStateFlow()

    private val _overlayState = MutableStateFlow(
        OverlayUiState(
            level = prefsRepo.loveLevel.value,
            replyText = aiRepository.getQuickOverlayReply(prefsRepo.loveLevel.value, 0).text,
            isSample = !aiRepository.isLiveAiEnabled
        )
    )
    val overlayState: StateFlow<OverlayUiState> = _overlayState.asStateFlow()

    private val _clearHistoryState = MutableStateFlow(ClearHistoryButtonState.IDLE)
    val clearHistoryState: StateFlow<ClearHistoryButtonState> = _clearHistoryState.asStateFlow()

    private var hintJob: Job? = null
    private var clearResetJob: Job? = null
    private var copyResetJob: Job? = null
    private var overlayCopyJob: Job? = null

    init {
        viewModelScope.launch {
            if (historyRepo.chatCount() == 0) {
                historyRepo.insertChatMessage(
                    isUser = false,
                    text = "Salaan! Waxaan ahay Lovely 💜 Sideen kaa caawin karaa maanta?",
                    isSample = false
                )
            }
            if (prefsRepo.autoReadEnabled.value) {
                triggerOverlayHint()
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun toggleDarkLight() {
        prefsRepo.toggleDarkLight()
    }

    fun setThemeMode(mode: ThemeMode) {
        prefsRepo.setThemeMode(mode)
    }

    fun setLoveLevel(level: LoveLevel) {
        prefsRepo.setLoveLevel(level)
        _overlayState.update { state ->
            val next = aiRepository.getQuickOverlayReply(level, 0)
            state.copy(level = level, replyIndex = 0, replyText = next.text, isSample = next.isSample)
        }
    }

    fun setAutoReadEnabled(enabled: Boolean) {
        prefsRepo.setAutoReadEnabled(enabled)
        if (enabled) {
            triggerOverlayHint()
        } else {
            hintJob?.cancel()
            _overlayState.update { it.copy(isCardOpen = false, showHintToast = false) }
        }
    }

    private fun triggerOverlayHint() {
        hintJob?.cancel()
        _overlayState.update { it.copy(showHintToast = true) }
        hintJob = viewModelScope.launch {
            delay(4000L)
            _overlayState.update { it.copy(showHintToast = false) }
        }
    }

    // Home actions
    fun onQueryChanged(query: String) {
        _homeState.update { it.copy(query = query, errorText = null) }
    }

    fun onHomeImagePicked(uri: Uri?) {
        if (uri == null) return
        _homeState.update { it.copy(selectedImageUri = uri.toString(), errorText = null) }
        if (prefsRepo.autoReadEnabled.value) {
            askLovely()
        }
    }

    fun clearHomeImage() {
        _homeState.update { it.copy(selectedImageUri = null) }
    }

    fun askLovely(regenerate: Boolean = false) {
        val current = _homeState.value
        if (current.isLoading) return
        val trimmed = current.query.trim()
        val imageUriString = current.selectedImageUri
        if (trimmed.isEmpty() && imageUriString == null) {
            _homeState.update {
                it.copy(errorText = "Fadlan qor su’aal ama geli sawirka chat-ka.")
            }
            return
        }

        val nextIndex = if (regenerate) current.variationIndex + 1 else current.variationIndex
        _homeState.update {
            it.copy(
                isLoading = true,
                errorText = null,
                variationIndex = nextIndex,
                copiedRecently = false
            )
        }

        viewModelScope.launch {
            val bitmap: Bitmap? = imageUriString?.let { uriStr ->
                withContext(Dispatchers.IO) {
                    decodeSampledBitmap(getApplication(), Uri.parse(uriStr), maxDim = 1024)
                }
            }
            val result = aiRepository.generateLoveReply(
                prompt = trimmed,
                level = prefsRepo.loveLevel.value,
                hasImage = imageUriString != null,
                image = bitmap,
                variationIndex = nextIndex
            )
            _homeState.update {
                it.copy(
                    isLoading = false,
                    replyText = result.text,
                    replyIsSample = result.isSample
                )
            }
            historyRepo.saveHistory(
                category = result.category,
                text = result.text,
                promptPreview = trimmed.ifEmpty { "Screenshot chat-ka" },
                level = prefsRepo.loveLevel.value,
                isSample = result.isSample
            )
        }
    }

    fun markHomeReplyCopied() {
        copyResetJob?.cancel()
        _homeState.update { it.copy(copiedRecently = true) }
        copyResetJob = viewModelScope.launch {
            delay(1600L)
            _homeState.update { it.copy(copiedRecently = false) }
        }
    }

    // Chat actions
    fun onChatInputChanged(value: String) {
        _chatState.update { it.copy(input = value) }
    }

    fun onChatImagePicked(uri: Uri?) {
        if (uri == null) return
        _chatState.update { it.copy(selectedImageUri = uri.toString()) }
    }

    fun clearChatImage() {
        _chatState.update { it.copy(selectedImageUri = null) }
    }

    fun sendChatMessage(preset: String? = null) {
        val state = _chatState.value
        if (state.isSending) return
        val raw = (preset ?: state.input).trim()
        val imgUriStr = if (preset != null) null else state.selectedImageUri
        if (raw.isEmpty() && imgUriStr == null) return

        val messageText = raw.ifEmpty { "Fadlan fiiri sawirkan oo ii jawaab." }
        _chatState.update {
            it.copy(
                input = if (preset == null) "" else it.input,
                selectedImageUri = null,
                isSending = true
            )
        }

        viewModelScope.launch {
            historyRepo.insertChatMessage(
                isUser = true,
                text = messageText,
                imageUri = imgUriStr,
                isSample = false
            )
            val placeholderId = historyRepo.insertChatMessage(
                isUser = false,
                text = "• • •",
                isSample = !aiRepository.isLiveAiEnabled
            )
            val bitmap: Bitmap? = imgUriStr?.let {
                withContext(Dispatchers.IO) {
                    decodeSampledBitmap(getApplication(), Uri.parse(it), maxDim = 1024)
                }
            }
            var finalReply = ""
            aiRepository.sendChatMessageStream(
                userMessage = messageText,
                level = prefsRepo.loveLevel.value,
                hasImage = imgUriStr != null,
                image = bitmap,
                historyCount = chatMessages.value.size
            ).collect { partial ->
                finalReply = partial
                historyRepo.updateChatMessage(
                    id = placeholderId,
                    text = partial,
                    isSample = !aiRepository.isLiveAiEnabled
                )
            }
            if (finalReply.isNotBlank()) {
                historyRepo.saveHistory(
                    category = ReplyCategory.SMART,
                    text = finalReply,
                    promptPreview = messageText,
                    level = prefsRepo.loveLevel.value,
                    isSample = !aiRepository.isLiveAiEnabled
                )
            }
            _chatState.update { it.copy(isSending = false) }
        }
    }

    fun clearChat() {
        if (_chatState.value.isSending) return
        viewModelScope.launch {
            historyRepo.clearChat()
            historyRepo.insertChatMessage(
                isUser = false,
                text = "Salaan! Waxaan ahay Lovely 💜 Sideen kaa caawin karaa maanta?",
                isSample = false
            )
        }
    }

    // History actions
    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyRepo.deleteHistoryItem(id)
        }
    }

    fun onClearHistoryTapped() {
        clearResetJob?.cancel()
        when (_clearHistoryState.value) {
            ClearHistoryButtonState.IDLE, ClearHistoryButtonState.DONE -> {
                _clearHistoryState.value = ClearHistoryButtonState.CONFIRM
                clearResetJob = viewModelScope.launch {
                    delay(3000L)
                    _clearHistoryState.value = ClearHistoryButtonState.IDLE
                }
            }
            ClearHistoryButtonState.CONFIRM -> {
                viewModelScope.launch {
                    historyRepo.clearHistory()
                    _clearHistoryState.value = ClearHistoryButtonState.DONE
                    clearResetJob = viewModelScope.launch {
                        delay(1600L)
                        _clearHistoryState.value = ClearHistoryButtonState.IDLE
                    }
                }
            }
        }
    }

    // Floating Overlay actions
    fun toggleOverlayCard() {
        _overlayState.update { state ->
            val nextOpen = !state.isCardOpen
            if (nextOpen) hintJob?.cancel()
            val reply = aiRepository.getQuickOverlayReply(state.level, state.replyIndex)
            state.copy(
                isCardOpen = nextOpen,
                showHintToast = if (nextOpen) false else state.showHintToast,
                replyText = reply.text,
                isSample = reply.isSample
            )
        }
    }

    fun closeOverlayCard() {
        _overlayState.update { it.copy(isCardOpen = false) }
    }

    fun setOverlayLevel(level: LoveLevel) {
        val reply = aiRepository.getQuickOverlayReply(level, 0)
        _overlayState.update {
            it.copy(
                level = level,
                replyIndex = 0,
                replyText = reply.text,
                isSample = reply.isSample,
                copiedRecently = false
            )
        }
    }

    fun nextOverlayReply() {
        _overlayState.update { state ->
            val nextIdx = state.replyIndex + 1
            val reply = aiRepository.getQuickOverlayReply(state.level, nextIdx)
            state.copy(
                replyIndex = nextIdx,
                replyText = reply.text,
                isSample = reply.isSample,
                copiedRecently = false
            )
        }
    }

    fun flipOverlayCardPosition() {
        _overlayState.update { it.copy(cardOnTop = !it.cardOnTop) }
    }

    fun markOverlayCopied() {
        overlayCopyJob?.cancel()
        _overlayState.update { it.copy(copiedRecently = true) }
        overlayCopyJob = viewModelScope.launch {
            delay(1500L)
            _overlayState.update { it.copy(copiedRecently = false) }
        }
    }
}
