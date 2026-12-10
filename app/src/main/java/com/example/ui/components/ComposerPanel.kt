package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.AiModelOption
import com.example.ai.FatwaMode
import com.example.ai.ResponseLanguage
import com.example.ui.theme.ArabicUrduFont
import com.example.ui.theme.LocalAlFatwaPalette
import com.example.ui.theme.containsArabicOrUrdu

@Composable
fun AlFatwaComposer(
    inputText: String,
    isEditing: Boolean,
    fatwaMode: FatwaMode,
    kitabRefsEnabled: Boolean,
    deepDalailEnabled: Boolean,
    responseLanguage: ResponseLanguage,
    selectedModel: AiModelOption,
    isStreaming: Boolean,
    onInputChange: (String) -> Unit,
    onCancelEdit: () -> Unit,
    onNewQuestion: () -> Unit,
    onOpenQuickTopics: () -> Unit,
    onSelectMode: (FatwaMode) -> Unit,
    onToggleKitabRefs: () -> Unit,
    onToggleDeepDalail: () -> Unit,
    onSelectLanguage: (ResponseLanguage) -> Unit,
    onSelectModel: (AiModelOption) -> Unit,
    onVoiceClick: () -> Unit,
    onSendClick: () -> Unit,
    onStopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAlFatwaPalette.current
    var optionsMenuExpanded by remember { mutableStateOf(false) }
    val canSend = inputText.isNotBlank() && !isStreaming
    val isRtlInput = containsArabicOrUrdu(inputText)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.canvas)
            .imePadding()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Active Edit Banner when modifying a previous question
        AnimatedVisibility(
            visible = isEditing,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.warmGoldGlow,
                border = BorderStroke(1.dp, palette.bronzeGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = palette.bronzeGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Editing previous question",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.inkPrimary
                        )
                    }
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.emeraldAction,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onCancelEdit)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("cancel_edit_button")
                    )
                }
            }
        }

        // Capsule input bar with serene light-green outline and luminous glow
        Surface(
            shape = RoundedCornerShape(50),
            color = palette.card,
            border = BorderStroke(
                width = 1.3.dp,
                color = if (canSend) palette.emeraldAction else palette.coral.copy(alpha = 0.72f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = palette.coral.copy(alpha = 0.22f),
                    spotColor = palette.coral.copy(alpha = 0.28f)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 7.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { optionsMenuExpanded = true }
                            .testTag("composer_options_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(palette.coralGlow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "New question and options",
                                tint = palette.emeraldAction,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = optionsMenuExpanded,
                        onDismissRequest = { optionsMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("New Question", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = palette.emeraldAction,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                onNewQuestion()
                                optionsMenuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Quick Fiqh Topics", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.AutoStories,
                                    contentDescription = null,
                                    tint = palette.emeraldAction,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                optionsMenuExpanded = false
                                onOpenQuickTopics()
                            }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "Research Mode",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.inkSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                        DropdownMenuItem(
                            text = { Text("Fatwa Q&A", style = MaterialTheme.typography.bodyMedium) },
                            trailingIcon = {
                                if (fatwaMode == FatwaMode.FATWA_QA) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = palette.emeraldAction,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                onSelectMode(FatwaMode.FATWA_QA)
                                optionsMenuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Dalail & Books Research", style = MaterialTheme.typography.bodyMedium) },
                            trailingIcon = {
                                if (fatwaMode == FatwaMode.DALAIL_RESEARCH) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = palette.emeraldAction,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                onSelectMode(FatwaMode.DALAIL_RESEARCH)
                                optionsMenuExpanded = false
                            }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "Scholarly Depth",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.inkSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                        DropdownMenuItem(
                            text = { Text("Kitab Citations", style = MaterialTheme.typography.bodyMedium) },
                            leadingIcon = {
                                Icon(
                                    Icons.AutoMirrored.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = if (kitabRefsEnabled) palette.emeraldAction else palette.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (kitabRefsEnabled) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = palette.emeraldAction,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                onToggleKitabRefs()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Deep Dalail Analysis", style = MaterialTheme.typography.bodyMedium) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Psychology,
                                    contentDescription = null,
                                    tint = if (deepDalailEnabled) palette.emeraldAction else palette.inkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (deepDalailEnabled) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = palette.emeraldAction,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                onToggleDeepDalail()
                            }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "Response Language",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.inkSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                        ResponseLanguage.entries.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang.label, style = MaterialTheme.typography.bodyMedium) },
                                trailingIcon = {
                                    if (lang == responseLanguage) {
                                        Icon(
                                            Icons.Outlined.Check,
                                            contentDescription = null,
                                            tint = palette.emeraldAction,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                onClick = {
                                    onSelectLanguage(lang)
                                    optionsMenuExpanded = false
                                }
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Text(
                            text = "AI Engine",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.inkSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                        AiModelOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.displayName, style = MaterialTheme.typography.bodyMedium) },
                                trailingIcon = {
                                    if (option == selectedModel) {
                                        Icon(
                                            Icons.Outlined.Check,
                                            contentDescription = null,
                                            tint = palette.emeraldAction,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                onClick = {
                                    onSelectModel(option)
                                    optionsMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(start = 4.dp, end = 10.dp)
                        .size(width = 1.dp, height = 22.dp)
                        .background(palette.hairlineStrong)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp, max = 110.dp)
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isRtlInput) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        BasicTextField(
                            value = inputText,
                            onValueChange = onInputChange,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = palette.inkPrimary,
                                fontFamily = if (isRtlInput) ArabicUrduFont else MaterialTheme.typography.bodyLarge.fontFamily,
                                textDirection = if (isRtlInput) TextDirection.ContentOrRtl else TextDirection.Content
                            ),
                            cursorBrush = SolidColor(palette.emeraldAction),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = { if (canSend) onSendClick() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("composer_input"),
                            decorationBox = { innerTextField ->
                                if (inputText.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.composer_placeholder),
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = FontFamily.SansSerif,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 15.5.sp
                                        ),
                                        color = palette.inkPrimary.copy(alpha = 0.9f)
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }
                }

                if (inputText.isNotEmpty() && !isStreaming) {
                    IconButton(
                        onClick = { onInputChange("") },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Clear text",
                            tint = palette.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(start = 6.dp, end = 6.dp)
                        .size(width = 1.dp, height = 22.dp)
                        .background(palette.hairlineStrong)
                )

                // Soft mint-tinted circle Mic button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onVoiceClick)
                        .testTag("composer_voice_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.subtleChip),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.cd_voice_input),
                            tint = palette.emeraldAction,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Emerald gradient Send / Stop circular action button
                val sendGradient = when {
                    isStreaming -> Brush.linearGradient(listOf(palette.coralPressed, palette.emeraldAction))
                    canSend -> Brush.linearGradient(listOf(palette.coral, palette.emeraldAction))
                    else -> Brush.linearGradient(listOf(palette.selectedPill, palette.selectedPill))
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(enabled = canSend || isStreaming) {
                            if (isStreaming) onStopClick() else onSendClick()
                        }
                        .testTag("composer_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(sendGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isStreaming) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = stringResource(R.string.cd_stop_generation),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = stringResource(R.string.cd_send_message),
                                tint = if (canSend) Color.White else palette.inkMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
