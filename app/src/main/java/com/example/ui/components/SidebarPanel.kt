package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountSession
import com.example.data.local.ConversationEntity
import com.example.ui.theme.ArabicUrduFont
import com.example.ui.theme.EditorialSerifFont
import com.example.ui.theme.LocalAlFatwaPalette
import com.example.ui.theme.containsArabicOrUrdu

enum class RailSection {
    FATWA_QA,
    FIQH_LIBRARY,
    SAVED_FATAWA
}

@Composable
fun AlFatwaDualSidebar(
    activeRail: RailSection,
    conversations: List<ConversationEntity>,
    activeConversationId: Long?,
    searchQuery: String,
    isSearchOpen: Boolean,
    questionsAsked: Int,
    savedFatawaCount: Int,
    accountSession: AccountSession,
    onSelectRail: (RailSection) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAuth: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onNewQuestion: () -> Unit,
    onSelectConversation: (Long) -> Unit,
    onDeleteConversation: (Long) -> Unit,
    onBrowseLibrary: () -> Unit,
    onOpenMethodologySheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAlFatwaPalette.current

    Row(
        modifier = modifier
            .fillMaxHeight()
            .background(palette.sidebar)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Left vertical icon rail (56.dp wide) matching editorial layout
        Column(
            modifier = Modifier
                .width(56.dp)
                .fillMaxHeight()
                .background(palette.rail),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clickable { onSelectRail(RailSection.FATWA_QA) },
                contentAlignment = Alignment.Center
            ) {
                AlFatwaLogo(
                    color = palette.coral,
                    size = 28.dp,
                    contentDescriptionText = stringResource(R.string.cd_alfatwa_logo)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            RailIconButton(
                icon = Icons.Outlined.ChatBubbleOutline,
                contentDescription = stringResource(R.string.tab_fatwa_qa),
                selected = activeRail == RailSection.FATWA_QA,
                badgeCount = 0,
                onClick = { onSelectRail(RailSection.FATWA_QA) },
                tag = "rail_fatwa_tab"
            )
            RailIconButton(
                icon = Icons.Outlined.MenuBook,
                contentDescription = "Fiqh Library & Topics",
                selected = activeRail == RailSection.FIQH_LIBRARY,
                badgeCount = 0,
                onClick = { onSelectRail(RailSection.FIQH_LIBRARY) },
                tag = "rail_library_tab"
            )
            RailIconButton(
                icon = Icons.Outlined.Bookmarks,
                contentDescription = "Saved Fatawa",
                selected = activeRail == RailSection.SAVED_FATAWA,
                badgeCount = savedFatawaCount,
                onClick = { onSelectRail(RailSection.SAVED_FATAWA) },
                tag = "rail_saved_tab"
            )

            Spacer(modifier = Modifier.weight(1f))

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("rail_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = palette.inkPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        VerticalDivider(thickness = 1.dp, color = palette.hairline)

        // Fatwa History & Scholarly Methodology Panel
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(palette.sidebar)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 14.dp, top = 16.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = EditorialSerifFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp
                        ),
                        color = palette.inkPrimary
                    )
                    Text(
                        text = stringResource(R.string.brand_subtitle_urdu),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = ArabicUrduFont,
                            fontSize = 11.5.sp
                        ),
                        color = palette.inkSecondary
                    )
                }

                Surface(
                    onClick = onToggleSearch,
                    shape = CircleShape,
                    color = if (isSearchOpen) palette.selectedPill else palette.card,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("sidebar_search_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSearchOpen) Icons.Outlined.Close else Icons.Outlined.Search,
                            contentDescription = stringResource(R.string.cd_search_chats),
                            tint = palette.inkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isSearchOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.card)
                        .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.inkPrimary),
                            cursorBrush = SolidColor(palette.coral),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sidebar_search_input"),
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.search_chats_hint),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.inkMuted
                                    )
                                }
                                innerTextField()
                            }
                        )
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search",
                                tint = palette.inkSecondary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onSearchQueryChange("") }
                            )
                        }
                    }
                }
            }

            // Luminous Terracotta-Coral "New Question +" Pill Button
            Surface(
                onClick = onNewQuestion,
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                shadowElevation = 5.dp,
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.45f), palette.coralPressed)
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(48.dp)
                    .testTag("new_question_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(palette.coral, Color(0xFFE06D4F))
                            )
                        )
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.action_new_question),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Account / Guest invitation strip
            Surface(
                onClick = onOpenAuth,
                shape = RoundedCornerShape(14.dp),
                color = if (accountSession.isSignedIn) palette.emeraldGlow.copy(alpha = 0.55f) else palette.coralGlow.copy(alpha = 0.65f),
                border = BorderStroke(
                    1.dp,
                    if (accountSession.isSignedIn) palette.emeraldAction.copy(alpha = 0.25f) else palette.coral.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .testTag("sidebar_account_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (accountSession.isSignedIn) palette.emeraldAction else palette.coral),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = accountSession.initials,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (accountSession.isSignedIn) accountSession.displayName else "Guest Mode",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (accountSession.isSignedIn) {
                                accountSession.role.label
                            } else {
                                "Sign in or create account"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (accountSession.isSignedIn) palette.emeraldAction else palette.coral,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)

            Text(
                text = stringResource(R.string.label_fatwa_history),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.inkPrimary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (conversations.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.empty_fatwa_history),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                        )
                    }
                } else {
                    items(conversations, key = { it.id }) { convo ->
                        val isSelected = convo.id == activeConversationId
                        val isRtlTitle = containsArabicOrUrdu(convo.title)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) palette.selectedPill else Color.Transparent
                                )
                                .clickable { onSelectConversation(convo.id) }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag("fatwa_history_item_${convo.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = if (isSelected) palette.inkPrimary else palette.inkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = convo.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = if (isRtlTitle) ArabicUrduFont else MaterialTheme.typography.bodyMedium.fontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                                ),
                                color = palette.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                IconButton(
                                    onClick = { onDeleteConversation(convo.id) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete question",
                                        tint = palette.inkSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Sage Gradient Scholarly Sources Card
            ScholarlySourcesCard(
                questionsAsked = questionsAsked,
                savedFatawaCount = savedFatawaCount,
                onBrowseLibrary = onBrowseLibrary,
                onOpenMethodologySheet = onOpenMethodologySheet
            )
        }
    }
}

@Composable
private fun RailIconButton(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    tag: String
) {
    val palette = LocalAlFatwaPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(if (selected) palette.selectedPill else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) palette.inkPrimary else palette.inkMuted,
            modifier = Modifier.size(20.dp)
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 11.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(palette.coral)
                    .border(1.dp, palette.rail, CircleShape)
            )
        }
    }
}

@Composable
private fun ScholarlySourcesCard(
    questionsAsked: Int,
    savedFatawaCount: Int,
    onBrowseLibrary: () -> Unit,
    onOpenMethodologySheet: () -> Unit
) {
    val palette = LocalAlFatwaPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.sageGradientTop,
                        palette.sageGradientMid.copy(alpha = 0.55f),
                        palette.card
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.sidebar_card_title),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = EditorialSerifFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                color = palette.inkPrimary
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.sage)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = stringResource(R.string.sidebar_card_badge),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = EditorialSerifFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = palette.inkPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.sidebar_card_subtitle),
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                lineHeight = 16.5.sp
            ),
            color = palette.inkSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$questionsAsked Asked • $savedFatawaCount Saved",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.inkPrimary
            )
            Text(
                text = "Methodology",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.emeraldAction,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenMethodologySheet)
                    .padding(horizontal = 6.dp, vertical = 3.dp)
                    .testTag("sidebar_methodology_link")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            onClick = onBrowseLibrary,
            shape = RoundedCornerShape(50),
            color = Color.Transparent,
            shadowElevation = 3.dp,
            border = BorderStroke(
                1.dp,
                Brush.verticalGradient(listOf(palette.luminousHighlight, palette.sageDeep))
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("browse_library_button")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(palette.sage, palette.sageGradientTop)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.action_fiqh_library),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.inkPrimary
                )
            }
        }
    }
}
