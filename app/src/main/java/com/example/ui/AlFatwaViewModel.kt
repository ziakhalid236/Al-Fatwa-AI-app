package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiModelOption
import com.example.ai.AiTurnMessage
import com.example.ai.AlFatwaAiRepository
import com.example.ai.FatwaMode
import com.example.ai.ResponseLanguage
import com.example.data.AuthOperationResult
import com.example.data.ChatRepository
import com.example.data.PreferencesRepository
import com.example.data.SurfacePreset
import com.example.data.UserScholarRole
import com.example.data.WorkspacePreferences
import com.example.data.local.CodeMindDatabase
import com.example.data.local.ConversationEntity
import com.example.data.local.MessageEntity
import com.example.ui.components.FatwaSuggestion
import com.example.ui.components.RailSection
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "AlFatwaViewModel"

enum class AuthTab {
    SIGN_IN,
    SIGN_UP
}

enum class LegalDocType(val title: String, val subtitle: String) {
    TERMS_CONDITIONS(
        title = "Terms & Conditions",
        subtitle = "Usage guidelines, scholarly scope & user responsibilities"
    ),
    PRIVACY_POLICY(
        title = "Privacy Policy",
        subtitle = "How your questions, profile & device data are protected"
    ),
    DATA_POLICY(
        title = "Data Policy",
        subtitle = "Local storage, AI processing & retention controls"
    )
}

sealed interface AppOverlay {
    data object None : AppOverlay
    data object Settings : AppOverlay
    data object GeneralSettings : AppOverlay
    data object StorageAndData : AppOverlay
    data class Auth(val initialTab: AuthTab = AuthTab.SIGN_IN) : AppOverlay
    data class Legal(
        val docType: LegalDocType,
        val previous: AppOverlay
    ) : AppOverlay
}

data class AlFatwaUiState(
    val activeRail: RailSection = RailSection.FATWA_QA,
    val fatwaMode: FatwaMode = FatwaMode.FATWA_QA,
    val activeConversationId: Long? = null,
    val inputText: String = "",
    val kitabRefsEnabled: Boolean = true,
    val deepDalailEnabled: Boolean = false,
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val streamingText: String = "",
    val streamingStatusLine: String = "",
    val errorMessage: String? = null,
    val showMethodologySheet: Boolean = false,
    val showTopicsSheet: Boolean = false,
    val editingFromMessageId: Long? = null,
    val overlay: AppOverlay = AppOverlay.None,
    val authError: String? = null,
    val isAuthBusy: Boolean = false,
    val ephemeralMessages: List<MessageEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class AlFatwaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = CodeMindDatabase.getInstance(application)
    private val chatRepository = ChatRepository(database.chatDao())
    private val preferencesRepository = PreferencesRepository(application)
    private val aiRepository = AlFatwaAiRepository()

    private val _uiState = MutableStateFlow(AlFatwaUiState())
    val uiState: StateFlow<AlFatwaUiState> = _uiState.asStateFlow()

    val preferences: StateFlow<WorkspacePreferences> = preferencesRepository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WorkspacePreferences()
        )

    val filteredConversations: StateFlow<List<ConversationEntity>> = combine(
        chatRepository.conversations,
        _uiState
    ) { convos, state ->
        val query = state.searchQuery.trim()
        if (query.isEmpty()) convos
        else convos.filter { it.title.contains(query, ignoreCase = true) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val roomMessages = _uiState
        .flatMapLatest { state ->
            val id = state.activeConversationId
            if (id == null) flowOf(emptyList()) else chatRepository.observeMessages(id)
        }

    val messages: StateFlow<List<MessageEntity>> = combine(
        roomMessages,
        _uiState
    ) { persisted, state ->
        if (state.activeConversationId == null && state.ephemeralMessages.isNotEmpty()) {
            state.ephemeralMessages
        } else {
            persisted
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val bookmarkedAnswers: StateFlow<List<MessageEntity>> = chatRepository.bookmarkedAnswers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val totalMessageCount: StateFlow<Int> = chatRepository.totalMessageCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    val totalTextBytes: StateFlow<Long> = chatRepository.totalTextBytes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    private val _dbFileBytes = MutableStateFlow(0L)
    val dbFileBytes: StateFlow<Long> = _dbFileBytes.asStateFlow()

    private var activeStreamJob: Job? = null
    private var lastSubmittedQuestion: String? = null
    private var ephemeralIdCounter = -1L

    init {
        refreshDbFileSize()
    }

    fun refreshDbFileSize() {
        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) {
                val app = getApplication<Application>()
                val dbFile = app.getDatabasePath("alfatwa_ai_db")
                listOf(
                    dbFile,
                    File(dbFile.path + "-wal"),
                    File(dbFile.path + "-shm")
                ).sumOf { if (it.exists()) it.length() else 0L }
            }
            _dbFileBytes.value = bytes
        }
    }

    fun selectRail(section: RailSection) {
        _uiState.update { it.copy(activeRail = section) }
    }

    fun openLibraryFromSettings(section: RailSection) {
        _uiState.update {
            it.copy(
                activeRail = section,
                overlay = AppOverlay.None
            )
        }
    }

    fun openSettings() {
        refreshDbFileSize()
        _uiState.update { it.copy(overlay = AppOverlay.Settings) }
    }

    fun openGeneralSettings() {
        _uiState.update { it.copy(overlay = AppOverlay.GeneralSettings) }
    }

    fun openStorageAndData() {
        refreshDbFileSize()
        _uiState.update { it.copy(overlay = AppOverlay.StorageAndData) }
    }

    fun openAuth(initialTab: AuthTab = AuthTab.SIGN_IN) {
        _uiState.update {
            it.copy(
                overlay = AppOverlay.Auth(initialTab),
                authError = null
            )
        }
    }

    fun openLegalDoc(docType: LegalDocType) {
        _uiState.update { state ->
            val current = state.overlay
            val returnTarget = if (current is AppOverlay.Legal) current.previous else current
            state.copy(overlay = AppOverlay.Legal(docType = docType, previous = returnTarget))
        }
    }

    fun navigateBackOverlay() {
        _uiState.update { state ->
            when (val current = state.overlay) {
                AppOverlay.None -> state
                is AppOverlay.Legal -> state.copy(overlay = current.previous)
                AppOverlay.GeneralSettings, AppOverlay.StorageAndData ->
                    state.copy(overlay = AppOverlay.Settings)
                is AppOverlay.Auth -> state.copy(overlay = AppOverlay.None, authError = null)
                AppOverlay.Settings -> state.copy(overlay = AppOverlay.None)
            }
        }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun signInLocal(email: String, password: String, onSuccess: (String) -> Unit) {
        if (_uiState.value.isAuthBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            when (val res = preferencesRepository.signInLocal(email, password)) {
                is AuthOperationResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            authError = null,
                            overlay = AppOverlay.None
                        )
                    }
                    onSuccess("Welcome back, ${res.session.displayName}")
                }
                is AuthOperationResult.Error -> {
                    _uiState.update {
                        it.copy(isAuthBusy = false, authError = res.message)
                    }
                }
            }
        }
    }

    fun signUpLocal(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        role: UserScholarRole,
        onSuccess: (String) -> Unit
    ) {
        if (_uiState.value.isAuthBusy) return
        if (password != confirmPassword) {
            _uiState.update { it.copy(authError = "Passwords do not match.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            when (val res = preferencesRepository.signUpLocal(fullName, email, password, role)) {
                is AuthOperationResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            authError = null,
                            overlay = AppOverlay.None
                        )
                    }
                    onSuccess("Account created for ${res.session.displayName}")
                }
                is AuthOperationResult.Error -> {
                    _uiState.update {
                        it.copy(isAuthBusy = false, authError = res.message)
                    }
                }
            }
        }
    }

    fun signOutToGuest(onComplete: () -> Unit) {
        viewModelScope.launch {
            preferencesRepository.signOutToGuest()
            onComplete()
        }
    }

    fun updateSignedInProfile(
        fullName: String,
        role: UserScholarRole,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            when (val res = preferencesRepository.updateSignedInProfile(fullName, role)) {
                is AuthOperationResult.Success -> onResult(true, "Profile updated for ${res.session.displayName}")
                is AuthOperationResult.Error -> onResult(false, res.message)
            }
        }
    }

    fun resetLocalPassword(
        email: String,
        newPassword: String,
        onSuccess: (String) -> Unit
    ) {
        if (_uiState.value.isAuthBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            when (val res = preferencesRepository.resetLocalPassword(email, newPassword)) {
                is AuthOperationResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            authError = null,
                            overlay = AppOverlay.None
                        )
                    }
                    onSuccess("Password updated & signed in as ${res.session.displayName}")
                }
                is AuthOperationResult.Error -> {
                    _uiState.update {
                        it.copy(isAuthBusy = false, authError = res.message)
                    }
                }
            }
        }
    }

    fun updateGeneralPersonalization(
        userName: String,
        interests: String,
        customPrompt: String,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            preferencesRepository.updateGeneralPersonalization(userName, interests, customPrompt)
            onSaved()
        }
    }

    fun startNewQuestion() {
        activeStreamJob?.cancel()
        _uiState.update {
            it.copy(
                activeRail = RailSection.FATWA_QA,
                activeConversationId = null,
                inputText = "",
                isLoading = false,
                streamingText = "",
                streamingStatusLine = "",
                errorMessage = null,
                editingFromMessageId = null,
                ephemeralMessages = emptyList()
            )
        }
    }

    fun selectConversation(conversationId: Long) {
        activeStreamJob?.cancel()
        val selected = filteredConversations.value.firstOrNull { it.id == conversationId }
        val mode = selected?.mode?.let { raw ->
            FatwaMode.entries.firstOrNull { it.name == raw }
        } ?: _uiState.value.fatwaMode

        _uiState.update {
            it.copy(
                activeRail = RailSection.FATWA_QA,
                activeConversationId = conversationId,
                fatwaMode = mode,
                isLoading = false,
                streamingText = "",
                streamingStatusLine = "",
                errorMessage = null,
                editingFromMessageId = null,
                ephemeralMessages = emptyList()
            )
        }
    }

    fun deleteConversation(conversationId: Long) {
        viewModelScope.launch {
            if (_uiState.value.activeConversationId == conversationId) {
                startNewQuestion()
            }
            chatRepository.deleteConversation(conversationId)
            refreshDbFileSize()
        }
    }

    fun setFatwaMode(mode: FatwaMode) {
        _uiState.update { it.copy(fatwaMode = mode) }
        val activeId = _uiState.value.activeConversationId
        if (activeId != null) {
            viewModelScope.launch {
                chatRepository.updateConversationMode(activeId, mode)
            }
        }
    }

    fun toggleKitabRefs() {
        _uiState.update { it.copy(kitabRefsEnabled = !it.kitabRefsEnabled) }
    }

    fun toggleDeepDalail() {
        _uiState.update { it.copy(deepDalailEnabled = !it.deepDalailEnabled) }
    }

    fun toggleSearch() {
        _uiState.update {
            val nextOpen = !it.isSearchOpen
            it.copy(
                isSearchOpen = nextOpen,
                searchQuery = if (nextOpen) it.searchQuery else ""
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateInputText(text: String) {
        _uiState.update { it.copy(inputText = text, errorMessage = null) }
    }

    fun appendVoiceTranscript(transcript: String) {
        val clean = transcript.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val combined = if (state.inputText.isBlank()) clean else "${state.inputText.trimEnd()} $clean"
            state.copy(inputText = combined)
        }
    }

    fun selectModel(option: AiModelOption) {
        viewModelScope.launch {
            preferencesRepository.setSelectedModel(option)
        }
    }

    fun selectLanguage(language: ResponseLanguage) {
        viewModelScope.launch {
            preferencesRepository.setResponseLanguage(language)
        }
    }

    fun selectSurfacePreset(preset: SurfacePreset) {
        viewModelScope.launch {
            preferencesRepository.setSurfacePreset(preset)
        }
    }

    fun setSaveHistoryLocally(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setSaveHistoryLocally(enabled)
        }
    }

    fun clearUnbookmarkedHistory(onComplete: () -> Unit) {
        viewModelScope.launch {
            chatRepository.clearUnbookmarkedConversations()
            val activeId = _uiState.value.activeConversationId
            if (activeId != null) {
                val stillExists = chatRepository.getMessagesOnce(activeId).isNotEmpty()
                if (!stillExists) {
                    startNewQuestion()
                }
            }
            refreshDbFileSize()
            onComplete()
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            startNewQuestion()
            chatRepository.clearAllConversations()
            refreshDbFileSize()
        }
    }

    fun exportAllConversationsArchive(onReady: (String, Int) -> Unit) {
        viewModelScope.launch {
            val convos = filteredConversations.value
            val allMessages = chatRepository.getAllMessagesOnce()
            if (allMessages.isEmpty()) {
                onReady("", 0)
                return@launch
            }
            val titleById = convos.associate { it.id to it.title }
            val grouped = allMessages.groupBy { it.conversationId }
            val archive = buildString {
                appendLine("Al-Fatwa AI — Complete Fatwa Archive")
                appendLine("======================================")
                grouped.forEach { (convoId, turns) ->
                    appendLine()
                    appendLine("Topic: ${titleById[convoId] ?: "Conversation #$convoId"}")
                    appendLine("--------------------------------------")
                    turns.forEach { msg ->
                        val role = if (msg.isUser) "Question" else "Al-Fatwa AI"
                        appendLine("[$role • ${msg.timestampLabel}]")
                        appendLine(msg.text.trim())
                        appendLine()
                    }
                }
            }
            onReady(archive, grouped.size)
        }
    }

    fun buildExportSavedFatawaText(): String {
        val saved = bookmarkedAnswers.value
        if (saved.isEmpty()) return ""
        return buildString {
            appendLine("Al-Fatwa AI — Saved Fatawa & References")
            appendLine("======================================")
            saved.forEachIndexed { index, msg ->
                appendLine()
                appendLine("${index + 1}. [${msg.modelLabel.ifBlank { "Al-Fatwa AI" }} • ${msg.timestampLabel}]")
                appendLine(msg.text.trim())
                appendLine("--------------------------------------")
            }
        }
    }

    fun setShowMethodologySheet(show: Boolean) {
        _uiState.update { it.copy(showMethodologySheet = show) }
    }

    fun setShowTopicsSheet(show: Boolean) {
        _uiState.update { it.copy(showTopicsSheet = show) }
    }

    fun toggleBookmark(message: MessageEntity) {
        viewModelScope.launch {
            if (message.id > 0L) {
                val nextBookmarked = !message.isBookmarked
                chatRepository.setBookmarked(message.id, nextBookmarked)
                _uiState.update { state ->
                    if (state.ephemeralMessages.any { it.id == message.id }) {
                        state.copy(
                            ephemeralMessages = state.ephemeralMessages.map { item ->
                                if (item.id == message.id) item.copy(isBookmarked = nextBookmarked) else item
                            }
                        )
                    } else {
                        state
                    }
                }
            } else {
                val currentEphemeral = _uiState.value.ephemeralMessages
                val answerIndex = currentEphemeral.indexOfFirst { it.id == message.id }
                val questionMsg = if (answerIndex > 0) {
                    currentEphemeral.subList(0, answerIndex).lastOrNull { it.isUser }
                } else {
                    null
                }
                val title = (questionMsg?.text ?: message.text).trim().take(52).ifBlank { "Saved Fatwa" }
                val savedConvoId = chatRepository.createConversation(title = title, mode = _uiState.value.fatwaMode)
                if (questionMsg != null) {
                    chatRepository.addMessage(
                        questionMsg.copy(
                            id = 0L,
                            conversationId = savedConvoId
                        )
                    )
                }
                val savedAnswerId = chatRepository.addMessage(
                    message.copy(
                        id = 0L,
                        conversationId = savedConvoId,
                        isBookmarked = true
                    )
                )
                _uiState.update { state ->
                    state.copy(
                        ephemeralMessages = state.ephemeralMessages.map { item ->
                            if (item.id == message.id) {
                                item.copy(
                                    id = savedAnswerId,
                                    conversationId = savedConvoId,
                                    isBookmarked = true
                                )
                            } else {
                                item
                            }
                        }
                    )
                }
                refreshDbFileSize()
            }
        }
    }

    fun selectSuggestion(suggestion: FatwaSuggestion) {
        _uiState.update {
            it.copy(
                activeRail = RailSection.FATWA_QA,
                fatwaMode = suggestion.mode,
                inputText = suggestion.question
            )
        }
        sendQuestion()
    }

    fun launchLibraryPrompt(prompt: String, mode: FatwaMode) {
        _uiState.update {
            it.copy(
                activeRail = RailSection.FATWA_QA,
                fatwaMode = mode,
                inputText = prompt,
                showTopicsSheet = false
            )
        }
        sendQuestion()
    }

    fun prepareEditMessage(message: MessageEntity) {
        _uiState.update {
            it.copy(
                inputText = message.text,
                editingFromMessageId = message.id
            )
        }
    }

    fun cancelEdit() {
        _uiState.update {
            it.copy(
                inputText = "",
                editingFromMessageId = null
            )
        }
    }

    fun regenerateLastResponse() {
        val state = _uiState.value
        val convoId = state.activeConversationId
        val currentMessages = messages.value
        val lastUser = currentMessages.lastOrNull { it.isUser } ?: return
        viewModelScope.launch {
            if (convoId != null) {
                chatRepository.deleteMessagesFrom(convoId, lastUser.id)
            } else {
                val idx = state.ephemeralMessages.indexOfFirst { it.id == lastUser.id }
                if (idx >= 0) {
                    _uiState.update { it.copy(ephemeralMessages = it.ephemeralMessages.take(idx)) }
                }
            }
            _uiState.update { it.copy(inputText = lastUser.text) }
            sendQuestion()
        }
    }

    fun retryLastFailedQuestion() {
        val convoId = _uiState.value.activeConversationId
        val lastMsg = messages.value.lastOrNull()
        val prompt = if (lastMsg != null && lastMsg.isUser) {
            lastMsg.text
        } else {
            lastSubmittedQuestion
        } ?: return

        viewModelScope.launch {
            if (convoId != null && lastMsg != null && lastMsg.isUser) {
                chatRepository.deleteMessagesFrom(convoId, lastMsg.id)
            } else if (convoId == null && lastMsg != null && lastMsg.isUser) {
                _uiState.update {
                    it.copy(ephemeralMessages = it.ephemeralMessages.dropLast(1))
                }
            }
            _uiState.update { it.copy(inputText = prompt, errorMessage = null) }
            sendQuestion()
        }
    }

    fun stopGeneration() {
        activeStreamJob?.cancel()
        val partial = _uiState.value.streamingText
        val status = _uiState.value.streamingStatusLine
        val convoId = _uiState.value.activeConversationId
        val modelLabel = preferences.value.selectedModel.displayName
        _uiState.update {
            it.copy(
                isLoading = false,
                streamingText = "",
                streamingStatusLine = ""
            )
        }
        if (partial.isNotBlank()) {
            val reply = MessageEntity(
                id = if (convoId == null) ephemeralIdCounter-- else 0L,
                conversationId = convoId ?: 0L,
                isUser = false,
                text = partial,
                statusLine = status,
                modelLabel = modelLabel,
                timestampLabel = formatTimeNow()
            )
            if (convoId != null) {
                viewModelScope.launch { chatRepository.addMessage(reply) }
            } else {
                _uiState.update { it.copy(ephemeralMessages = it.ephemeralMessages + reply) }
            }
        }
    }

    fun sendQuestion() {
        val stateSnapshot = _uiState.value
        val questionText = stateSnapshot.inputText.trim()
        if (questionText.isEmpty() || stateSnapshot.isLoading) return

        lastSubmittedQuestion = questionText
        val prefs = preferences.value
        val shouldPersist = prefs.saveHistoryLocally || stateSnapshot.activeConversationId != null
        val effectiveUserName = prefs.customUserName.ifBlank { prefs.accountSession.fullName }

        val statusLine = buildStatusLine(stateSnapshot.fatwaMode)

        activeStreamJob?.cancel()
        activeStreamJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    inputText = "",
                    isLoading = true,
                    streamingText = "",
                    streamingStatusLine = statusLine,
                    errorMessage = null
                )
            }

            try {
                if (shouldPersist) {
                    val existingConvoId = stateSnapshot.activeConversationId
                    val editFromId = stateSnapshot.editingFromMessageId
                    if (existingConvoId != null && editFromId != null) {
                        chatRepository.deleteMessagesFrom(existingConvoId, editFromId)
                    }

                    val convoId = existingConvoId ?: chatRepository.createConversation(
                        title = questionText.take(52),
                        mode = stateSnapshot.fatwaMode
                    )

                    _uiState.update {
                        it.copy(
                            activeConversationId = convoId,
                            editingFromMessageId = null
                        )
                    }

                    val priorMessages = chatRepository.getMessagesOnce(convoId)
                        .map { AiTurnMessage(isUser = it.isUser, text = it.text) }

                    chatRepository.addMessage(
                        MessageEntity(
                            conversationId = convoId,
                            isUser = true,
                            text = questionText,
                            timestampLabel = formatTimeNow()
                        )
                    )
                    if (priorMessages.isEmpty()) {
                        chatRepository.touchConversation(convoId, questionText.take(52))
                    } else {
                        val existingTitle = filteredConversations.value
                            .firstOrNull { it.id == convoId }?.title ?: questionText.take(52)
                        chatRepository.touchConversation(convoId, existingTitle)
                    }

                    var finalReply = ""
                    aiRepository.streamFatwaAnswer(
                        history = priorMessages,
                        question = questionText,
                        mode = stateSnapshot.fatwaMode,
                        language = prefs.responseLanguage,
                        modelOption = prefs.selectedModel,
                        kitabRefsEnabled = stateSnapshot.kitabRefsEnabled,
                        deepDalailEnabled = stateSnapshot.deepDalailEnabled,
                        userName = effectiveUserName,
                        userInterests = prefs.userInterests,
                        customPrompt = prefs.customAiPrompt
                    ).collect { accumulated ->
                        finalReply = accumulated
                        _uiState.update { it.copy(streamingText = accumulated) }
                    }

                    chatRepository.addMessage(
                        MessageEntity(
                            conversationId = convoId,
                            isUser = false,
                            text = finalReply,
                            statusLine = statusLine,
                            modelLabel = prefs.selectedModel.displayName,
                            timestampLabel = formatTimeNow()
                        )
                    )
                } else {
                    val editFromId = stateSnapshot.editingFromMessageId
                    val baseHistory = if (editFromId != null) {
                        val idx = stateSnapshot.ephemeralMessages.indexOfFirst { it.id == editFromId }
                        if (idx >= 0) stateSnapshot.ephemeralMessages.take(idx) else stateSnapshot.ephemeralMessages
                    } else {
                        stateSnapshot.ephemeralMessages
                    }
                    val userMsg = MessageEntity(
                        id = ephemeralIdCounter--,
                        conversationId = 0L,
                        isUser = true,
                        text = questionText,
                        timestampLabel = formatTimeNow()
                    )
                    val priorAiTurns = baseHistory.map { AiTurnMessage(isUser = it.isUser, text = it.text) }
                    _uiState.update {
                        it.copy(
                            editingFromMessageId = null,
                            ephemeralMessages = baseHistory + userMsg
                        )
                    }

                    var finalReply = ""
                    aiRepository.streamFatwaAnswer(
                        history = priorAiTurns,
                        question = questionText,
                        mode = stateSnapshot.fatwaMode,
                        language = prefs.responseLanguage,
                        modelOption = prefs.selectedModel,
                        kitabRefsEnabled = stateSnapshot.kitabRefsEnabled,
                        deepDalailEnabled = stateSnapshot.deepDalailEnabled,
                        userName = effectiveUserName,
                        userInterests = prefs.userInterests,
                        customPrompt = prefs.customAiPrompt
                    ).collect { accumulated ->
                        finalReply = accumulated
                        _uiState.update { it.copy(streamingText = accumulated) }
                    }

                    val aiMsg = MessageEntity(
                        id = ephemeralIdCounter--,
                        conversationId = 0L,
                        isUser = false,
                        text = finalReply,
                        statusLine = statusLine,
                        modelLabel = prefs.selectedModel.displayName,
                        timestampLabel = formatTimeNow()
                    )
                    _uiState.update {
                        it.copy(ephemeralMessages = it.ephemeralMessages + aiMsg)
                    }
                }

                preferencesRepository.incrementQuestionsAsked()
                refreshDbFileSize()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        streamingStatusLine = ""
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Fatwa generation timed out", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = "Request timed out. Please try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Fatwa generation failed", e)
                val rawMessage = e.localizedMessage.orEmpty()
                val lowerMessage = rawMessage.lowercase()
                val friendlyMessage = when {
                    "api key not valid" in lowerMessage || "invalid api key" in lowerMessage ||
                        "api_key" in lowerMessage || "api key is not configured" in lowerMessage ->
                        "The Gemini API key is invalid or missing. Please check the key and try again."
                    "not found" in lowerMessage || "404" in lowerMessage ->
                        "The selected Gemini model is not available. Please choose another model and try again."
                    "permission denied" in lowerMessage || "403" in lowerMessage ->
                        "The Gemini API key does not have permission for this request. Please check the key and try again."
                    "quota" in lowerMessage || "rate limit" in lowerMessage ||
                        "too many requests" in lowerMessage || "resource exhausted" in lowerMessage ||
                        "429" in lowerMessage ->
                        "The Gemini free quota is used up for now. Please try again later."
                    "free tier is not available" in lowerMessage ||
                        "set up billing" in lowerMessage ->
                        "The Gemini API free tier is not available for this key. Please enable billing for the key's project and try again."
                    else -> rawMessage.ifBlank { "Unable to reach Al-Fatwa AI." }
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = friendlyMessage
                    )
                }
            }
        }
    }

    private fun buildStatusLine(mode: FatwaMode): String =
        if (mode == FatwaMode.DALAIL_RESEARCH) "Deep Research & Evidences"
        else "Al-Fatwa AI Response"

    private fun formatTimeNow(): String {
        val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
        return formatter.format(Date()).lowercase(Locale.getDefault())
    }
}
