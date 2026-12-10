package com.example.ui

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ai.FatwaMode
import com.example.data.AccountSession
import com.example.ui.components.AlFatwaComposer
import com.example.ui.components.AlFatwaDualSidebar
import com.example.ui.components.AuthScreen
import com.example.ui.components.FatwaMessageArea
import com.example.ui.components.FiqhLibraryView
import com.example.ui.components.GeneralSettingsScreen
import com.example.ui.components.LegalDocumentScreen
import com.example.ui.components.QuickTopicsSheet
import com.example.ui.components.RailSection
import com.example.ui.components.SavedFatawaView
import com.example.ui.components.ScholarlyMethodologySheet
import com.example.ui.components.SettingsScreen
import com.example.ui.components.StorageAndDataScreen
import com.example.ui.theme.AlFatwaTheme
import com.example.ui.theme.EditorialSerifFont
import com.example.ui.theme.LocalAlFatwaPalette
import kotlinx.coroutines.launch

@Composable
fun AlFatwaApp(
    viewModel: AlFatwaViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val conversations by viewModel.filteredConversations.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val bookmarkedAnswers by viewModel.bookmarkedAnswers.collectAsStateWithLifecycle()
    val totalMessageCount by viewModel.totalMessageCount.collectAsStateWithLifecycle()
    val totalTextBytes by viewModel.totalTextBytes.collectAsStateWithLifecycle()
    val dbFileBytes by viewModel.dbFileBytes.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    fun showFeedback(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.appendVoiceTranscript(spoken)
            }
        }
    }

    fun launchVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask your Islamic question")
        }
        try {
            voiceLauncher.launch(intent)
        } catch (_: Exception) {
            showFeedback("Voice input is unavailable on this device.")
        }
    }

    fun copyToClipboard(text: String) {
        clipboard.setText(AnnotatedString(text))
        showFeedback("Copied to clipboard")
    }

    fun shareText(text: String) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Al-Fatwa AI")
            putExtra(Intent.EXTRA_TEXT, cleanText)
        }
        try {
            context.startActivity(Intent.createChooser(sendIntent, "Share Fatwa"))
        } catch (_: Exception) {
            copyToClipboard(cleanText)
        }
    }

    AlFatwaTheme(surfacePreset = prefs.surfacePreset) {
        val palette = LocalAlFatwaPalette.current

        Scaffold(
            containerColor = palette.canvas,
            contentWindowInsets = WindowInsets(0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(16.dp),
                        containerColor = palette.inkPrimary,
                        contentColor = Color.White
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(palette.canvas)
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val isExpandedLayout = maxWidth >= 720.dp

                    BackHandler(
                        enabled = uiState.overlay == AppOverlay.None && (
                            drawerState.isOpen ||
                                uiState.showTopicsSheet ||
                                uiState.activeRail != RailSection.FATWA_QA
                            )
                    ) {
                        when {
                            uiState.showTopicsSheet -> viewModel.setShowTopicsSheet(false)
                            drawerState.isOpen -> scope.launch { drawerState.close() }
                            uiState.activeRail != RailSection.FATWA_QA -> viewModel.selectRail(RailSection.FATWA_QA)
                        }
                    }

                    val sidebarContent: @Composable (Modifier) -> Unit = { sidebarModifier ->
                        AlFatwaDualSidebar(
                            activeRail = uiState.activeRail,
                            conversations = conversations,
                            activeConversationId = uiState.activeConversationId,
                            searchQuery = uiState.searchQuery,
                            isSearchOpen = uiState.isSearchOpen,
                            questionsAsked = prefs.questionsAsked,
                            savedFatawaCount = bookmarkedAnswers.size,
                            accountSession = prefs.accountSession,
                            onSelectRail = { section ->
                                viewModel.selectRail(section)
                                if (!isExpandedLayout) scope.launch { drawerState.close() }
                            },
                            onOpenSettings = {
                                viewModel.openSettings()
                                if (!isExpandedLayout) scope.launch { drawerState.close() }
                            },
                            onOpenAuth = {
                                if (prefs.accountSession.isSignedIn) {
                                    viewModel.openSettings()
                                } else {
                                    viewModel.openAuth(AuthTab.SIGN_UP)
                                }
                                if (!isExpandedLayout) scope.launch { drawerState.close() }
                            },
                            onToggleSearch = viewModel::toggleSearch,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onNewQuestion = {
                                viewModel.startNewQuestion()
                                if (!isExpandedLayout) scope.launch { drawerState.close() }
                            },
                            onSelectConversation = { id ->
                                viewModel.selectConversation(id)
                                if (!isExpandedLayout) scope.launch { drawerState.close() }
                            },
                            onDeleteConversation = viewModel::deleteConversation,
                            onBrowseLibrary = {
                                viewModel.selectRail(RailSection.FIQH_LIBRARY)
                                if (!isExpandedLayout) scope.launch { drawerState.close() }
                            },
                            onOpenMethodologySheet = {
                                viewModel.setShowMethodologySheet(true)
                                if (!isExpandedLayout) scope.launch { drawerState.close() }
                            },
                            modifier = sidebarModifier
                        )
                    }

                    val mainWorkspace: @Composable () -> Unit = {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(palette.canvas)
                        ) {
                            AlFatwaTopHeader(
                                showDrawerTrigger = !isExpandedLayout,
                                accountSession = prefs.accountSession,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onAccountAction = {
                                    if (prefs.accountSession.isSignedIn) {
                                        viewModel.openSettings()
                                    } else {
                                        viewModel.openAuth(AuthTab.SIGN_IN)
                                    }
                                }
                            )

                            when (uiState.activeRail) {
                                RailSection.FATWA_QA -> {
                                    FatwaMessageArea(
                                        messages = messages,
                                        streamingText = uiState.streamingText,
                                        streamingStatusLine = uiState.streamingStatusLine,
                                        isLoading = uiState.isLoading,
                                        errorMessage = uiState.errorMessage,
                                        fatwaMode = uiState.fatwaMode,
                                        onSelectSuggestion = viewModel::selectSuggestion,
                                        onOpenTopics = { viewModel.setShowTopicsSheet(true) },
                                        onEditMessage = viewModel::prepareEditMessage,
                                        onCopyText = ::copyToClipboard,
                                        onShareText = ::shareText,
                                        onToggleBookmark = { msg ->
                                            val willSave = !msg.isBookmarked
                                            viewModel.toggleBookmark(msg)
                                            showFeedback(
                                                if (willSave) "Saved to Fatawa bookmarks"
                                                else "Removed from Saved Fatawa"
                                            )
                                        },
                                        onRegenerateResponse = viewModel::regenerateLastResponse,
                                        onRetryError = viewModel::retryLastFailedQuestion,
                                        modifier = Modifier.weight(1f)
                                    )

                                    AlFatwaComposer(
                                        inputText = uiState.inputText,
                                        isEditing = uiState.editingFromMessageId != null,
                                        fatwaMode = uiState.fatwaMode,
                                        kitabRefsEnabled = uiState.kitabRefsEnabled,
                                        deepDalailEnabled = uiState.deepDalailEnabled,
                                        responseLanguage = prefs.responseLanguage,
                                        selectedModel = prefs.selectedModel,
                                        isStreaming = uiState.isLoading,
                                        onInputChange = viewModel::updateInputText,
                                        onCancelEdit = viewModel::cancelEdit,
                                        onNewQuestion = viewModel::startNewQuestion,
                                        onOpenQuickTopics = { viewModel.setShowTopicsSheet(true) },
                                        onSelectMode = viewModel::setFatwaMode,
                                        onToggleKitabRefs = viewModel::toggleKitabRefs,
                                        onToggleDeepDalail = viewModel::toggleDeepDalail,
                                        onSelectLanguage = viewModel::selectLanguage,
                                        onSelectModel = viewModel::selectModel,
                                        onVoiceClick = ::launchVoiceInput,
                                        onSendClick = viewModel::sendQuestion,
                                        onStopClick = viewModel::stopGeneration
                                    )
                                }
                                RailSection.FIQH_LIBRARY -> {
                                    FiqhLibraryView(
                                        onAskFromLibrary = viewModel::launchLibraryPrompt,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                RailSection.SAVED_FATAWA -> {
                                    SavedFatawaView(
                                        bookmarkedMessages = bookmarkedAnswers,
                                        onOpenConversation = viewModel::selectConversation,
                                        onCopyText = ::copyToClipboard,
                                        onShareText = ::shareText,
                                        onRemoveBookmark = { msg ->
                                            viewModel.toggleBookmark(msg)
                                            showFeedback("Removed from Saved Fatawa")
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    if (isExpandedLayout) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            sidebarContent(Modifier.width(310.dp))
                            VerticalDivider(thickness = 1.dp, color = palette.hairline)
                            Box(modifier = Modifier.weight(1f)) {
                                mainWorkspace()
                            }
                        }
                    } else {
                        ModalNavigationDrawer(
                            drawerState = drawerState,
                            drawerContent = {
                                ModalDrawerSheet(
                                    drawerContainerColor = palette.sidebar,
                                    modifier = Modifier
                                        .width(318.dp)
                                        .fillMaxHeight()
                                ) {
                                    sidebarContent(Modifier.fillMaxWidth())
                                }
                            }
                        ) {
                            mainWorkspace()
                        }
                    }
                }

                // Full-screen Settings, Legal Policy, and Auth pages
                AnimatedContent(
                    targetState = uiState.overlay,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "app_overlay_transition"
                ) { overlay ->
                    when (overlay) {
                        AppOverlay.None -> Unit
                        AppOverlay.Settings -> {
                            SettingsScreen(
                                preferences = prefs,
                                savedFatawaCount = bookmarkedAnswers.size,
                                conversationsCount = conversations.size,
                                totalMessageCount = totalMessageCount,
                                totalTextBytes = totalTextBytes,
                                dbFileBytes = dbFileBytes,
                                onBack = viewModel::navigateBackOverlay,
                                onOpenAuth = { tab -> viewModel.openAuth(tab) },
                                onUpdateProfile = { name, role ->
                                    viewModel.updateSignedInProfile(name, role) { _, msg ->
                                        showFeedback(msg)
                                    }
                                },
                                onSignOut = {
                                    viewModel.signOutToGuest {
                                        showFeedback("Switched to Guest Mode")
                                    }
                                },
                                onOpenLibrarySection = viewModel::openLibraryFromSettings,
                                onSelectSurfacePreset = viewModel::selectSurfacePreset,
                                onOpenGeneralPage = viewModel::openGeneralSettings,
                                onOpenStoragePage = viewModel::openStorageAndData,
                                onOpenLegalDoc = viewModel::openLegalDoc
                            )
                        }
                        AppOverlay.GeneralSettings -> {
                            GeneralSettingsScreen(
                                preferences = prefs,
                                onBack = viewModel::navigateBackOverlay,
                                onSave = { name, interests, prompt ->
                                    viewModel.updateGeneralPersonalization(name, interests, prompt) {
                                        showFeedback("General preferences saved")
                                    }
                                }
                            )
                        }
                        AppOverlay.StorageAndData -> {
                            StorageAndDataScreen(
                                preferences = prefs,
                                conversationsCount = conversations.size,
                                totalMessageCount = totalMessageCount,
                                savedFatawaCount = bookmarkedAnswers.size,
                                totalTextBytes = totalTextBytes,
                                dbFileBytes = dbFileBytes,
                                onBack = viewModel::navigateBackOverlay,
                                onToggleSaveHistory = viewModel::setSaveHistoryLocally,
                                onExportSavedFatawa = {
                                    val exported = viewModel.buildExportSavedFatawaText()
                                    if (exported.isBlank()) {
                                        showFeedback("No bookmarked Fatawa to export yet.")
                                    } else {
                                        clipboard.setText(AnnotatedString(exported))
                                        showFeedback("Copied ${bookmarkedAnswers.size} saved Fatawa to clipboard")
                                    }
                                },
                                onExportAllArchive = {
                                    viewModel.exportAllConversationsArchive { archive, count ->
                                        if (archive.isBlank()) {
                                            showFeedback("No conversations to export yet.")
                                        } else {
                                            clipboard.setText(AnnotatedString(archive))
                                            showFeedback("Copied $count conversation(s) to clipboard")
                                        }
                                    }
                                },
                                onClearUnbookmarkedHistory = {
                                    viewModel.clearUnbookmarkedHistory {
                                        showFeedback("Unbookmarked threads cleaned up")
                                    }
                                },
                                onClearAllHistory = {
                                    viewModel.clearAllHistory()
                                    showFeedback("All Fatwa history cleared")
                                }
                            )
                        }
                        is AppOverlay.Auth -> {
                            AuthScreen(
                                initialTab = overlay.initialTab,
                                isBusy = uiState.isAuthBusy,
                                errorMessage = uiState.authError,
                                onBackToGuest = viewModel::navigateBackOverlay,
                                onSignIn = { email, password ->
                                    viewModel.signInLocal(email, password) { msg ->
                                        showFeedback(msg)
                                    }
                                },
                                onSignUp = { name, email, password, confirmPassword, role ->
                                    viewModel.signUpLocal(name, email, password, confirmPassword, role) { msg ->
                                        showFeedback(msg)
                                    }
                                },
                                onResetPassword = { email, newPassword ->
                                    viewModel.resetLocalPassword(email, newPassword) { msg ->
                                        showFeedback(msg)
                                    }
                                },
                                onOpenLegalDoc = viewModel::openLegalDoc,
                                onClearError = viewModel::clearAuthError
                            )
                        }
                        is AppOverlay.Legal -> {
                            LegalDocumentScreen(
                                docType = overlay.docType,
                                onBack = viewModel::navigateBackOverlay
                            )
                        }
                    }
                }
            }
        }

        if (uiState.showTopicsSheet) {
            QuickTopicsSheet(
                onSelectTopicQuestion = { question ->
                    viewModel.launchLibraryPrompt(question, FatwaMode.FATWA_QA)
                },
                onDismiss = { viewModel.setShowTopicsSheet(false) }
            )
        }

        if (uiState.showMethodologySheet) {
            ScholarlyMethodologySheet(
                onOpenLibraryTab = { viewModel.selectRail(RailSection.FIQH_LIBRARY) },
                onDismiss = { viewModel.setShowMethodologySheet(false) }
            )
        }
    }
}

@Composable
private fun AlFatwaTopHeader(
    showDrawerTrigger: Boolean,
    accountSession: AccountSession,
    onOpenDrawer: () -> Unit,
    onAccountAction: () -> Unit
) {
    val palette = LocalAlFatwaPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.canvas)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (showDrawerTrigger) {
                Surface(
                    onClick = onOpenDrawer,
                    shape = CircleShape,
                    color = palette.card,
                    shadowElevation = 1.dp,
                    border = BorderStroke(1.dp, palette.hairlineStrong),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("open_sidebar_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = stringResource(R.string.cd_open_sidebar),
                            tint = palette.emeraldAction,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp))
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.brand_title),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = EditorialSerifFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        letterSpacing = (-0.25).sp
                    ),
                    color = palette.inkPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = stringResource(R.string.brand_tagline_header),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        letterSpacing = 0.3.sp
                    ),
                    color = palette.emeraldAction,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (accountSession.isSignedIn) {
                Surface(
                    onClick = onAccountAction,
                    shape = CircleShape,
                    color = palette.emeraldAction,
                    border = BorderStroke(1.5.dp, palette.coralGlow),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("header_auth_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = accountSession.initials,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            } else {
                Surface(
                    onClick = onAccountAction,
                    shape = RoundedCornerShape(50),
                    color = palette.emeraldGlow,
                    border = BorderStroke(1.dp, palette.coral.copy(alpha = 0.38f)),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("header_auth_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = palette.emeraldAction,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_sign_in),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.emeraldAction
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = palette.hairline.copy(alpha = 0.85f))
    }
}
