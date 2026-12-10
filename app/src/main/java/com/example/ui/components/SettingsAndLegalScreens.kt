package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DataUsage
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Interests
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.SurfacePreset
import com.example.data.UserScholarRole
import com.example.data.WorkspacePreferences
import com.example.ui.AuthTab
import com.example.ui.LegalDocType
import com.example.ui.theme.CrispWhiteCanvas
import com.example.ui.theme.EditorialSerifFont
import com.example.ui.theme.LocalAlFatwaPalette
import com.example.ui.theme.PaperCanvas
import com.example.ui.theme.SoftSageCanvas

@Composable
fun SettingsScreen(
    preferences: WorkspacePreferences,
    savedFatawaCount: Int,
    conversationsCount: Int,
    totalMessageCount: Int,
    totalTextBytes: Long,
    dbFileBytes: Long,
    onBack: () -> Unit,
    onOpenAuth: (AuthTab) -> Unit,
    onUpdateProfile: (fullName: String, role: UserScholarRole) -> Unit,
    onSignOut: () -> Unit,
    onOpenLibrarySection: (RailSection) -> Unit,
    onSelectSurfacePreset: (SurfacePreset) -> Unit,
    onOpenGeneralPage: () -> Unit,
    onOpenStoragePage: () -> Unit,
    onOpenLegalDoc: (LegalDocType) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAlFatwaPalette.current
    var showEditProfileDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SubPageTopBar(
            title = "Settings",
            subtitle = null,
            onBack = onBack,
            backTag = "settings_back_button"
        )
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Accounts
            item {
                val session = preferences.accountSession
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Accounts",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.2.sp
                        ),
                        color = palette.inkSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.card,
                        shadowElevation = 2.dp,
                        border = BorderStroke(
                            1.dp,
                            if (session.isSignedIn) palette.emeraldAction.copy(alpha = 0.35f)
                            else palette.coral.copy(alpha = 0.42f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.verticalGradient(
                                        colors = if (session.isSignedIn) {
                                            listOf(palette.emeraldGlow.copy(alpha = 0.55f), palette.card)
                                        } else {
                                            listOf(palette.coralGlow.copy(alpha = 0.55f), palette.card)
                                        }
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (session.isSignedIn) palette.emeraldAction
                                            else palette.coralPressed
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (session.isSignedIn) {
                                        Text(
                                            text = session.initials,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.AccountCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (session.isSignedIn) session.displayName else "Guest Mode",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = palette.inkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (session.isSignedIn) palette.emeraldGlow else palette.warmGoldGlow
                                        ) {
                                            Text(
                                                text = if (session.isSignedIn) session.role.label else "Guest",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = if (session.isSignedIn) palette.emeraldAction else palette.bronzeGold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (session.isSignedIn) {
                                            session.email
                                        } else {
                                            "Sign in or create an account to personalize your profile."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.inkSecondary
                                    )
                                }
                            }

                            if (!session.isSignedIn) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { onOpenAuth(AuthTab.SIGN_UP) },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.emeraldAction,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("settings_sign_up_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PersonAdd,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Sign Up", fontWeight = FontWeight.SemiBold)
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenAuth(AuthTab.SIGN_IN) },
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, palette.emeraldAction.copy(alpha = 0.5f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.emeraldAction),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("settings_sign_in_button")
                                    ) {
                                        Text("Sign In", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showEditProfileDialog = true },
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, palette.emeraldAction.copy(alpha = 0.45f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.emeraldAction),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .testTag("settings_edit_profile_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Edit Profile", fontWeight = FontWeight.SemiBold)
                                    }
                                    OutlinedButton(
                                        onClick = onSignOut,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(1.dp, palette.hairlineStrong),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.inkPrimary),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .testTag("settings_sign_out_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Guest Mode", fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Library
            item {
                SettingsSectionCard(
                    title = "Library",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    SettingsNavigationRow(
                        icon = Icons.Outlined.MenuBook,
                        title = "Fiqh Library & Sources",
                        subtitle = "Browse Hanafi & Ulama-e-Deoband reference books",
                        onClick = { onOpenLibrarySection(RailSection.FIQH_LIBRARY) },
                        tag = "settings_library_row"
                    )
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                    SettingsNavigationRow(
                        icon = Icons.Outlined.Bookmarks,
                        title = "Saved Fatawa",
                        subtitle = if (savedFatawaCount > 0) {
                            "$savedFatawaCount bookmarked answer(s)"
                        } else {
                            "No saved Fatawa yet"
                        },
                        onClick = { onOpenLibrarySection(RailSection.SAVED_FATAWA) },
                        tag = "settings_saved_fatawa_row"
                    )
                }
            }

            // 3. Customize (Light Mode / Surface Appearance)
            item {
                SettingsSectionCard(
                    title = "Customize",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LightMode,
                            contentDescription = null,
                            tint = palette.emeraldAction,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Light Mode Appearance",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.inkPrimary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SurfacePreset.entries.forEach { preset ->
                            val swatchColor = when (preset) {
                                SurfacePreset.WARM_PAPER -> PaperCanvas
                                SurfacePreset.SOFT_SAGE -> SoftSageCanvas
                                SurfacePreset.CRISP_WHITE -> CrispWhiteCanvas
                            }
                            ChoiceChipPill(
                                label = preset.label,
                                selected = preset == preferences.surfacePreset,
                                swatchColor = swatchColor,
                                onClick = { onSelectSurfacePreset(preset) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 4. General (Opens dedicated full GeneralSettingsScreen)
            item {
                val generalSummary = buildList {
                    if (preferences.customUserName.isNotBlank()) add(preferences.customUserName)
                    if (preferences.userInterests.isNotBlank()) add("Interests set")
                    if (preferences.customAiPrompt.isNotBlank()) add("Custom AI prompt active")
                }.joinToString(" • ").ifBlank {
                    "Your name, scholarly interests & custom AI prompt"
                }

                SettingsSectionCard(
                    title = "General",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    SettingsNavigationRow(
                        icon = Icons.Outlined.Tune,
                        title = "General & AI Personalization",
                        subtitle = generalSummary,
                        onClick = onOpenGeneralPage,
                        tag = "settings_open_general_page"
                    )
                }
            }

            // 5. Usage & Limits
            item {
                SettingsSectionCard(
                    title = "Usage & Limits",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UsageMetricTile(
                            value = preferences.questionsAsked.toString(),
                            label = "Questions Asked",
                            modifier = Modifier.weight(1f)
                        )
                        UsageMetricTile(
                            value = conversationsCount.toString(),
                            label = "Threads",
                            modifier = Modifier.weight(1f)
                        )
                        UsageMetricTile(
                            value = savedFatawaCount.toString(),
                            label = "Saved Fatawa",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.quoteSurface,
                        border = BorderStroke(1.dp, palette.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Speed,
                                contentDescription = null,
                                tint = palette.emeraldAction,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (preferences.accountSession.isSignedIn) {
                                        "Local Profile • Standard AI Access"
                                    } else {
                                        "Guest Mode • Standard AI Access"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.inkPrimary
                                )
                                Text(
                                    text = "Subject to project Gemini API quota & rate limits.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.inkSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 6. Storage, History & Data (Opens dedicated full StorageAndDataScreen)
            item {
                val reportedBytes = maxOf(dbFileBytes, totalTextBytes)
                SettingsSectionCard(
                    title = "Storage & History",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    SettingsNavigationRow(
                        icon = Icons.Outlined.Storage,
                        title = "Storage, History & Data",
                        subtitle = "$conversationsCount threads • $totalMessageCount messages • ${formatStorageSize(reportedBytes)}",
                        onClick = onOpenStoragePage,
                        tag = "settings_open_storage_page"
                    )
                }
            }

            // 7. Data Policy, Privacy Policy & Terms & Conditions (at the bottom)
            item {
                SettingsSectionCard(
                    title = "Policies & Terms",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    SettingsNavigationRow(
                        icon = Icons.Outlined.DataUsage,
                        title = "Data Policy",
                        subtitle = "On-device storage, ephemeral mode & AI processing",
                        onClick = { onOpenLegalDoc(LegalDocType.DATA_POLICY) },
                        tag = "settings_data_policy_row"
                    )
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                    SettingsNavigationRow(
                        icon = Icons.Outlined.PrivacyTip,
                        title = "Privacy Policy",
                        subtitle = "How your questions, preferences & profile are protected",
                        onClick = { onOpenLegalDoc(LegalDocType.PRIVACY_POLICY) },
                        tag = "settings_privacy_row"
                    )
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                    SettingsNavigationRow(
                        icon = Icons.Outlined.Gavel,
                        title = "Terms & Conditions",
                        subtitle = "Usage guidelines, scholarly scope & responsibilities",
                        onClick = { onOpenLegalDoc(LegalDocType.TERMS_CONDITIONS) },
                        tag = "settings_terms_row"
                    )
                }
            }

            item {
                Text(
                    text = "Al-Fatwa AI • Version ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 10.dp)
                )
            }
        }
    }

    if (showEditProfileDialog) {
        val session = preferences.accountSession
        var editName by remember(session.fullName) { mutableStateOf(session.fullName) }
        var editRole by remember(session.role) { mutableStateOf(session.role) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            containerColor = palette.card,
            title = {
                Text(
                    text = "Edit Local Profile",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = EditorialSerifFont),
                    color = palette.inkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = settingsFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Scholarly Focus",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.inkPrimary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        UserScholarRole.entries.forEach { role ->
                            ChoiceChipPill(
                                label = role.label,
                                selected = role == editRole,
                                onClick = { editRole = role },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showEditProfileDialog = false
                        onUpdateProfile(editName, editRole)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.emeraldAction,
                        contentColor = Color.White
                    )
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel", color = palette.inkPrimary)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneralSettingsScreen(
    preferences: WorkspacePreferences,
    onBack: () -> Unit,
    onSave: (name: String, interests: String, customPrompt: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAlFatwaPalette.current
    var name by rememberSaveable(preferences.customUserName) {
        mutableStateOf(preferences.customUserName)
    }
    var interests by rememberSaveable(preferences.userInterests) {
        mutableStateOf(preferences.userInterests)
    }
    var customPrompt by rememberSaveable(preferences.customAiPrompt) {
        mutableStateOf(preferences.customAiPrompt)
    }

    val interestSuggestions = listOf(
        "Fiqh & Ibadat",
        "Islamic Finance",
        "Nikah & Family",
        "Hadith Studies",
        "Quranic Tafsir",
        "Seerah & History"
    )
    val promptTemplates = listOf(
        "Keep answers concise with clear bullet points",
        "Always include Arabic text with clear Urdu explanation",
        "Highlight practical everyday examples and exceptions",
        "Explain Hanafi Usul reasoning in simple terms"
    )

    val hasChanges = name.trim() != preferences.customUserName ||
        interests.trim() != preferences.userInterests ||
        customPrompt.trim() != preferences.customAiPrompt

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        SubPageTopBar(
            title = "General",
            subtitle = "Personal profile, interests & custom AI prompt",
            onBack = onBack,
            backTag = "general_back_button"
        )
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                SettingsSectionCard(
                    title = "Personal Profile",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = palette.emeraldAction,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "How should Al-Fatwa AI address you?",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        placeholder = { Text("Enter your name (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = settingsFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("general_name_input")
                    )
                }
            }

            item {
                SettingsSectionCard(
                    title = "Your Interests & Focus",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Interests,
                            contentDescription = null,
                            tint = palette.emeraldAction,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Tap topics or type your own areas of study",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }

                    OutlinedTextField(
                        value = interests,
                        onValueChange = { interests = it },
                        label = { Text("Interests") },
                        placeholder = { Text("e.g., Fiqh & Ibadat, Islamic Finance, Hadith Studies") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = settingsFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("general_interests_input")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        interestSuggestions.forEach { tag ->
                            val alreadyPresent = tag.lowercase() in interests.lowercase()
                            Surface(
                                onClick = {
                                    if (!alreadyPresent) {
                                        interests = if (interests.isBlank()) tag else "${interests.trimEnd(',', ' ')}, $tag"
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                color = if (alreadyPresent) palette.emeraldGlow else palette.sidebar,
                                border = BorderStroke(
                                    1.dp,
                                    if (alreadyPresent) palette.emeraldAction else palette.hairline
                                )
                            ) {
                                Text(
                                    text = if (alreadyPresent) "✓ $tag" else "+ $tag",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (alreadyPresent) palette.emeraldAction else palette.inkPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                SettingsSectionCard(
                    title = "Custom AI Prompt",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = palette.emeraldAction,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Optional guidance applied to every Al-Fatwa AI answer",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }

                    OutlinedTextField(
                        value = customPrompt,
                        onValueChange = { customPrompt = it },
                        label = { Text("Custom Instructions for AI") },
                        placeholder = { Text("Write a custom prompt for style, structure, or level of detail...") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(14.dp),
                        colors = settingsFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("general_custom_prompt_input")
                    )

                    Text(
                        text = "Quick prompt starters",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.inkSecondary
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        promptTemplates.forEach { template ->
                            Surface(
                                onClick = {
                                    customPrompt = if (customPrompt.isBlank()) {
                                        template
                                    } else if (template !in customPrompt) {
                                        "${customPrompt.trimEnd()}\n$template"
                                    } else {
                                        customPrompt
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = palette.sidebar,
                                border = BorderStroke(1.dp, palette.hairline)
                            ) {
                                Text(
                                    text = "+ $template",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.inkPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onSave(name, interests, customPrompt) },
                        enabled = hasChanges,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.emeraldAction,
                            contentColor = Color.White,
                            disabledContainerColor = palette.selectedPill,
                            disabledContentColor = palette.inkMuted
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("general_save_button")
                    ) {
                        Text(
                            text = if (hasChanges) "Save General Preferences" else "Preferences Saved",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }

                    if (name.isNotBlank() || interests.isNotBlank() || customPrompt.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                name = ""
                                interests = ""
                                customPrompt = ""
                                onSave("", "", "")
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, palette.hairlineStrong),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.inkSecondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("general_reset_button")
                        ) {
                            Text("Reset Personalization")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StorageAndDataScreen(
    preferences: WorkspacePreferences,
    conversationsCount: Int,
    totalMessageCount: Int,
    savedFatawaCount: Int,
    totalTextBytes: Long,
    dbFileBytes: Long,
    onBack: () -> Unit,
    onToggleSaveHistory: (Boolean) -> Unit,
    onExportSavedFatawa: () -> Unit,
    onExportAllArchive: () -> Unit,
    onClearUnbookmarkedHistory: () -> Unit,
    onClearAllHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAlFatwaPalette.current
    var showClearAllDialog by remember { mutableStateOf(false) }
    var showCleanUnbookmarkedDialog by remember { mutableStateOf(false) }

    val formattedDbSize = remember(dbFileBytes, totalTextBytes) {
        formatStorageSize(maxOf(dbFileBytes, totalTextBytes))
    }
    val formattedTextSize = remember(totalTextBytes) { formatStorageSize(totalTextBytes) }

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SubPageTopBar(
            title = "Storage & History",
            subtitle = "Device storage usage, backups & retention",
            onBack = onBack,
            backTag = "storage_back_button"
        )
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Storage Breakdown Overview
            item {
                SettingsSectionCard(
                    title = "Device Storage Overview",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = formattedDbSize,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = EditorialSerifFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = palette.inkPrimary
                            )
                            Text(
                                text = "SQLite DB on disk • $formattedTextSize text content",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (preferences.saveHistoryLocally) palette.emeraldGlow else palette.warmGoldGlow
                        ) {
                            Text(
                                text = if (preferences.saveHistoryLocally) "Auto-Save On" else "Ephemeral Mode",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (preferences.saveHistoryLocally) palette.emeraldAction else palette.bronzeGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UsageMetricTile(
                            value = conversationsCount.toString(),
                            label = "Threads",
                            modifier = Modifier.weight(1f)
                        )
                        UsageMetricTile(
                            value = totalMessageCount.toString(),
                            label = "Messages",
                            modifier = Modifier.weight(1f)
                        )
                        UsageMetricTile(
                            value = savedFatawaCount.toString(),
                            label = "Saved Fatawa",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. History & Retention Controls
            item {
                SettingsSectionCard(
                    title = "History & Retention",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    SettingsSwitchRow(
                        icon = Icons.Outlined.History,
                        title = "Auto-Save Fatwa History",
                        subtitle = "Save questions & responses locally on this device (off = private session only)",
                        checked = preferences.saveHistoryLocally,
                        onCheckedChange = onToggleSaveHistory
                    )

                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                    SettingsNavigationRow(
                        icon = Icons.Outlined.CleaningServices,
                        title = "Clean Unbookmarked Threads",
                        subtitle = "Delete old conversations while keeping Saved Fatawa safe",
                        onClick = { showCleanUnbookmarkedDialog = true },
                        tag = "storage_clean_unbookmarked"
                    )
                }
            }

            // 3. Export & Backup
            item {
                SettingsSectionCard(
                    title = "Export & Backup",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    SettingsNavigationRow(
                        icon = Icons.Outlined.ContentCopy,
                        title = "Export Saved Fatawa",
                        subtitle = if (savedFatawaCount > 0) {
                            "Copy $savedFatawaCount bookmarked answer(s) to clipboard"
                        } else {
                            "No bookmarked Fatawa yet"
                        },
                        onClick = onExportSavedFatawa,
                        tag = "storage_export_saved"
                    )

                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                    SettingsNavigationRow(
                        icon = Icons.Outlined.FolderZip,
                        title = "Export Full Fatwa Archive",
                        subtitle = if (conversationsCount > 0) {
                            "Copy all $conversationsCount conversation(s) to clipboard"
                        } else {
                            "No conversations stored yet"
                        },
                        onClick = onExportAllArchive,
                        tag = "storage_export_all"
                    )
                }
            }

            // 4. Danger Zone
            item {
                SettingsSectionCard(
                    title = "Clear Device Data",
                    modifier = Modifier.widthIn(max = 640.dp)
                ) {
                    SettingsNavigationRow(
                        icon = Icons.Outlined.DeleteSweep,
                        title = "Clear All Fatwa History",
                        subtitle = "Permanently remove all threads, messages, and bookmarks from this device",
                        isDestructive = true,
                        onClick = { showClearAllDialog = true },
                        tag = "storage_clear_all"
                    )
                }
            }
        }
    }

    if (showCleanUnbookmarkedDialog) {
        AlertDialog(
            onDismissRequest = { showCleanUnbookmarkedDialog = false },
            containerColor = palette.card,
            title = {
                Text(
                    text = "Clean Unbookmarked Threads?",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = EditorialSerifFont),
                    color = palette.inkPrimary
                )
            },
            text = {
                Text(
                    text = "Conversations without any bookmarked Fatawa will be deleted. Threads containing Saved Fatawa will remain intact.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCleanUnbookmarkedDialog = false
                        onClearUnbookmarkedHistory()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.emeraldAction,
                        contentColor = Color.White
                    )
                ) {
                    Text("Clean Up")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCleanUnbookmarkedDialog = false }) {
                    Text("Cancel", color = palette.inkPrimary)
                }
            }
        )
    }

    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            containerColor = palette.card,
            title = {
                Text(
                    text = "Clear All Fatwa History?",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = EditorialSerifFont),
                    color = palette.inkPrimary
                )
            },
            text = {
                Text(
                    text = "This will permanently delete all saved conversations, answers, and bookmarks stored on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearAllDialog = false
                        onClearAllHistory()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.errorInk,
                        contentColor = Color.White
                    )
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text("Cancel", color = palette.inkPrimary)
                }
            }
        )
    }
}

private data class PolicySection(
    val heading: String,
    val body: String
)

@Composable
fun LegalDocumentScreen(
    docType: LegalDocType,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAlFatwaPalette.current
    val sections = remember(docType) { getLegalSections(docType) }
    val heroIcon = remember(docType) {
        when (docType) {
            LegalDocType.TERMS_CONDITIONS -> Icons.Outlined.Gavel
            LegalDocType.PRIVACY_POLICY -> Icons.Outlined.PrivacyTip
            LegalDocType.DATA_POLICY -> Icons.Outlined.DataUsage
        }
    }

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SubPageTopBar(
            title = docType.title,
            subtitle = docType.subtitle,
            onBack = onBack,
            backTag = "legal_back_button"
        )
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.card,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.emeraldGlow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = heroIcon,
                                contentDescription = null,
                                tint = palette.emeraldAction,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = docType.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Effective Date: December 2026 • Al-Fatwa AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.emeraldAction
                            )
                        }
                    }
                }
            }

            sections.forEachIndexed { index, sec ->
                item(key = "${docType.name}_$index") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(palette.bronzeGold)
                                )
                                Text(
                                    text = sec.heading,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.inkPrimary
                                )
                            }
                            Text(
                                text = sec.body,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = 22.sp
                                ),
                                color = palette.inkSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun getLegalSections(docType: LegalDocType): List<PolicySection> = when (docType) {
    LegalDocType.TERMS_CONDITIONS -> listOf(
        PolicySection(
            heading = "1. Acceptance of Terms",
            body = "By accessing or using Al-Fatwa AI (الفتویٰ اے آئی), whether in Guest Mode or with a registered profile, you agree to abide by these Terms & Conditions. If you do not agree with any provision, please discontinue use of the application."
        ),
        PolicySection(
            heading = "2. Educational & Reference Purpose",
            body = "Al-Fatwa AI is an Islamic knowledge and research assistant drawing upon the Quran, Sunnah, classical and contemporary Islamic scholarship—including Hanafi Fiqh and Ulama-e-Deoband literature—and structured scholarly reasoning. AI-generated summaries are provided for educational reference and do not replace a signed formal Fatwa from a qualified Mufti or recognized Darul Ifta."
        ),
        PolicySection(
            heading = "3. Personal & Sensitive Matters",
            body = "For personal rulings involving Talaq (divorce), Khula, contested Nikah, inheritance distribution (Mirath), commercial disputes, or medical/life-critical matters, you are required to consult a qualified local Mufti in person with complete context."
        ),
        PolicySection(
            heading = "4. Acceptable Use",
            body = "You agree to use Al-Fatwa AI respectfully for Islamic learning, worship guidance, and scholarly inquiry. You must not submit unlawful, abusive, hateful, or deceptive prompts, nor attempt to disrupt the application or API service."
        )
    )
    LegalDocType.PRIVACY_POLICY -> listOf(
        PolicySection(
            heading = "1. Information We Collect",
            body = "When you use Al-Fatwa AI in Guest Mode, no account credentials are collected. If you choose to create an account or sign in locally, we store your display name, email address, scholarly role preference, and a salted cryptographic password hash locally on your device."
        ),
        PolicySection(
            heading = "2. Questions & Conversation History",
            body = "Your asked questions, AI answers, custom General preferences, and bookmarked Fatawa are stored in a private local database on your device unless you disable Auto-Save Fatwa History in Storage & History."
        ),
        PolicySection(
            heading = "3. AI Processing & Secure Transmission",
            body = "To generate responses, your submitted question and active conversation turn context are transmitted securely over encrypted HTTPS to the Google Gemini API. Local profile passwords and private device settings are never transmitted to the AI service."
        ),
        PolicySection(
            heading = "4. Your Control & Deletion Rights",
            body = "You may switch back to Guest Mode, turn off local history saving, export bookmarked Fatawa, or permanently clear all conversation history at any time from Settings."
        )
    )
    LegalDocType.DATA_POLICY -> listOf(
        PolicySection(
            heading = "1. On-Device Data Architecture",
            body = "Al-Fatwa AI follows a local-first storage architecture. Workspace settings, General personalization (name, interests, custom prompt), and local account profiles are saved in Jetpack DataStore Preferences. Conversation threads and saved Fatawa are saved in a private SQLite/Room database."
        ),
        PolicySection(
            heading = "2. Ephemeral (Non-Saved) Mode",
            body = "When 'Auto-Save Fatwa History' is turned off in Storage & History, new questions run in memory only for the active session and are not written to persistent conversation history."
        ),
        PolicySection(
            heading = "3. Future Cloud Sync Readiness",
            body = "Local Sign In and Create Account profiles are currently device-local and are not yet attached to Firebase Authentication or cloud database sync. When cloud sync is introduced in a future release, migration will be opt-in and clearly disclosed."
        ),
        PolicySection(
            heading = "4. Retention & Removal",
            body = "Uninstalling the application or tapping 'Clear All Fatwa History' immediately removes locally stored conversations from your device."
        )
    )
}

private fun formatStorageSize(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val kb = bytes / 1024.0
    if (kb < 1.0) return "$bytes B"
    if (kb < 1024.0) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    return String.format("%.2f MB", mb)
}

@Composable
private fun SubPageTopBar(
    title: String,
    subtitle: String?,
    onBack: () -> Unit,
    backTag: String
) {
    val palette = LocalAlFatwaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag(backTag)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_navigate_back),
                tint = palette.inkPrimary
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = EditorialSerifFont,
                    fontWeight = FontWeight.SemiBold
                ),
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalAlFatwaPalette.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp
            ),
            color = palette.inkSecondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun UsageMetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalAlFatwaPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.sidebar,
        border = BorderStroke(1.dp, palette.hairline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = EditorialSerifFont,
                    fontWeight = FontWeight.Bold
                ),
                color = palette.emeraldAction
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChoiceChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    swatchColor: Color? = null
) {
    val palette = LocalAlFatwaPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) palette.selectedPill else palette.sidebar,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) palette.emeraldAction else palette.hairline
        ),
        modifier = modifier.height(44.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (swatchColor != null) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(1.dp, palette.hairlineStrong, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) palette.emeraldAction else palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalAlFatwaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.inkSecondary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.inkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.emeraldAction,
                uncheckedThumbColor = palette.inkSecondary,
                uncheckedTrackColor = palette.selectedPill
            )
        )
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String,
    isDestructive: Boolean = false
) {
    val palette = LocalAlFatwaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isDestructive) palette.errorSurface else palette.sidebar)
                .border(
                    1.dp,
                    if (isDestructive) palette.errorInk.copy(alpha = 0.25f) else palette.hairline,
                    RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isDestructive) palette.errorInk else palette.inkPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (isDestructive) palette.errorInk else palette.inkPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.inkMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun settingsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LocalAlFatwaPalette.current.emeraldAction,
    unfocusedBorderColor = LocalAlFatwaPalette.current.hairlineStrong,
    focusedLabelColor = LocalAlFatwaPalette.current.emeraldAction,
    cursorColor = LocalAlFatwaPalette.current.emeraldAction
)
