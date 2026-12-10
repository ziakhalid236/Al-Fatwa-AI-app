package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.FatwaMode
import com.example.data.local.MessageEntity
import kotlinx.coroutines.launch
import com.example.ui.theme.ArabicUrduFont
import com.example.ui.theme.EditorialSerifFont
import com.example.ui.theme.LocalAlFatwaPalette
import com.example.ui.theme.detectResponseLanguageLabel
import com.example.ui.theme.isPredominantlyRtl

enum class SuggestionIconType {
    AI_SEARCH,
    QUESTION
}

data class FatwaSuggestion(
    val title: String,
    val question: String,
    val iconType: SuggestionIconType,
    val mode: FatwaMode
)

val DefaultFatwaSuggestions = listOf(
    FatwaSuggestion(
        title = "وضو کا طریقہ",
        question = "فقہِ حنفی کے مطابق وضو کا مسنون اور مکمل طریقہ فرائض و سنن کے ساتھ بیان کریں۔",
        iconType = SuggestionIconType.AI_SEARCH,
        mode = FatwaMode.FATWA_QA
    ),
    FatwaSuggestion(
        title = "نماز کا طریقہ",
        question = "قرآن و حدیث اور فقہِ حنفی کی روشنی میں نماز کا مکمل مسنون طریقہ بیان کریں۔",
        iconType = SuggestionIconType.AI_SEARCH,
        mode = FatwaMode.FATWA_QA
    ),
    FatwaSuggestion(
        title = "امام ابو حنیفہ کون تھے؟",
        question = "امامِ اعظم ابو حنیفہ رحمۃ اللہ علیہ کون تھے؟ ان کا علمی مقام، فقہی خدمات اور ائمہ و محدثین کے اقوال بیان کریں۔",
        iconType = SuggestionIconType.QUESTION,
        mode = FatwaMode.FATWA_QA
    )
)

@Composable
fun FatwaMessageArea(
    messages: List<MessageEntity>,
    streamingText: String,
    streamingStatusLine: String,
    isLoading: Boolean,
    errorMessage: String?,
    fatwaMode: FatwaMode,
    onSelectSuggestion: (FatwaSuggestion) -> Unit,
    onOpenTopics: () -> Unit,
    onEditMessage: (MessageEntity) -> Unit,
    onCopyText: (String) -> Unit,
    onShareText: (String) -> Unit,
    onToggleBookmark: (MessageEntity) -> Unit,
    onRegenerateResponse: () -> Unit,
    onRetryError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAlFatwaPalette.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val showScrollDown by remember {
        derivedStateOf { listState.canScrollForward }
    }

    LaunchedEffect(messages.size, streamingText.length, isLoading) {
        val total = messages.size + (if (isLoading || streamingText.isNotEmpty()) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    if (messages.isEmpty() && !isLoading && streamingText.isEmpty()) {
        EmptyFatwaGrid(
            fatwaMode = fatwaMode,
            onSelectSuggestion = onSelectSuggestion,
            onOpenTopics = onOpenTopics,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(palette.canvas)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    if (msg.isUser) {
                        UserQuestionBubble(
                            message = msg,
                            onEdit = { onEditMessage(msg) },
                            onCopy = { onCopyText(msg.text) }
                        )
                    } else {
                        FatwaAnswerBlock(
                            text = msg.text,
                            statusLine = msg.statusLine,
                            modelLabel = msg.modelLabel,
                            timestampLabel = msg.timestampLabel,
                            isBookmarked = msg.isBookmarked,
                            showFinishActions = true,
                            onCopy = { onCopyText(msg.text) },
                            onShare = { onShareText(msg.text) },
                            onToggleBookmark = { onToggleBookmark(msg) },
                            onRegenerate = onRegenerateResponse
                        )
                    }
                }

                if (isLoading || streamingText.isNotEmpty()) {
                    item(key = "streaming_turn") {
                        if (streamingText.isEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = palette.emeraldAction
                                )
                                Text(
                                    text = streamingStatusLine.ifBlank { "Preparing Islamic scholarly response…" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.inkMuted
                                )
                            }
                        } else {
                            FatwaAnswerBlock(
                                text = streamingText,
                                statusLine = streamingStatusLine,
                                modelLabel = "",
                                timestampLabel = "",
                                isBookmarked = false,
                                showFinishActions = false,
                                onCopy = { onCopyText(streamingText) },
                                onShare = { onShareText(streamingText) },
                                onToggleBookmark = {},
                                onRegenerate = null
                            )
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    item(key = "error_banner") {
                        val uriHandler = LocalUriHandler.current
                        val isBillingError = "billing" in errorMessage.lowercase() ||
                            "free tier" in errorMessage.lowercase()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.errorSurface,
                            border = BorderStroke(1.dp, palette.errorInk.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.errorInk
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isBillingError) {
                                        TextButton(
                                            onClick = {
                                                uriHandler.openUri("https://aistudio.google.com/billing")
                                            },
                                            colors = ButtonDefaults.textButtonColors(contentColor = palette.errorInk)
                                        ) {
                                            Text("Set Up Billing", fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    TextButton(
                                        onClick = onRetryError,
                                        colors = ButtonDefaults.textButtonColors(contentColor = palette.errorInk)
                                    ) {
                                        Text("Retry", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showScrollDown,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 12.dp)
            ) {
                Surface(
                    onClick = {
                        scope.launch {
                            val target = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
                            listState.animateScrollToItem(target)
                        }
                    },
                    shape = CircleShape,
                    color = palette.card,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, palette.hairlineStrong),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("scroll_to_bottom_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Scroll to latest answer",
                            tint = palette.inkPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyFatwaGrid(
    fatwaMode: FatwaMode,
    onSelectSuggestion: (FatwaSuggestion) -> Unit,
    onOpenTopics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAlFatwaPalette.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
    ) {
        val availableHeight = maxHeight
        val suggestions = DefaultFatwaSuggestions

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .heightIn(min = availableHeight),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Serene scholarly welcome header (without circular emblem or bilingual heading)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(top = 28.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = ArabicUrduFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 21.sp
                    ),
                    color = palette.emeraldAction,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(palette.coral, palette.bronzeGold)
                            )
                        )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Ask Islamic questions grounded in Quran, Sunnah, and authentic scholarly reasoning.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    textAlign = TextAlign.Center
                )

                if (fatwaMode == FatwaMode.DALAIL_RESEARCH) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.warmGoldGlow,
                        border = BorderStroke(1.dp, palette.bronzeGold.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Dalail & Classical Books Research Active",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.bronzeGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Responsive starter pills + Fiqh topics chip above the composer capsule
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 22.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Suggested Questions",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.3.sp
                    ),
                    color = palette.inkMuted,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                )

                suggestions.forEachIndexed { index, suggestion ->
                    StarterPillChip(
                        suggestion = suggestion,
                        onClick = { onSelectSuggestion(suggestion) },
                        tag = "suggestion_card_$index"
                    )
                }

                Surface(
                    onClick = onOpenTopics,
                    shape = RoundedCornerShape(50),
                    color = palette.emeraldGlow,
                    border = BorderStroke(1.dp, palette.coral.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("empty_more_topics_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = null,
                            tint = palette.emeraldAction,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Browse Quick Fiqh Topics",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.emeraldAction
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StarterPillChip(
    suggestion: FatwaSuggestion,
    onClick: () -> Unit,
    tag: String
) {
    val palette = LocalAlFatwaPalette.current

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = palette.card,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, palette.hairlineStrong),
        modifier = Modifier
            .heightIn(min = 52.dp)
            .widthIn(min = 264.dp, max = 340.dp)
            .fillMaxWidth(0.86f)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(palette.coralGlow),
                contentAlignment = Alignment.Center
            ) {
                when (suggestion.iconType) {
                    SuggestionIconType.AI_SEARCH -> AiMagnifierSparkleIcon(
                        color = palette.emeraldAction,
                        size = 22.dp
                    )
                    SuggestionIconType.QUESTION -> SpeechQuestionIcon(
                        color = palette.emeraldAction,
                        size = 22.dp
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(22.dp)
                    .background(palette.hairline)
            )

            Text(
                text = suggestion.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = ArabicUrduFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp,
                    textDirection = TextDirection.Content
                ),
                color = palette.inkPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.emeraldAction,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun UserQuestionBubble(
    message: MessageEntity,
    onEdit: () -> Unit,
    onCopy: () -> Unit
) {
    val palette = LocalAlFatwaPalette.current
    val isRtl = isPredominantlyRtl(message.text)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 6.dp,
                bottomStart = 18.dp,
                bottomEnd = 18.dp
            ),
            color = Color.Transparent,
            shadowElevation = 1.dp,
            border = BorderStroke(1.dp, palette.sageDeep.copy(alpha = 0.55f)),
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            listOf(palette.sage, palette.emeraldGlow)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                ) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = if (isRtl) ArabicUrduFont else MaterialTheme.typography.bodyLarge.fontFamily,
                            fontWeight = FontWeight.Medium,
                            lineHeight = if (isRtl) 27.sp else 23.sp,
                            textDirection = if (isRtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr
                        ),
                        color = palette.inkPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = message.timestampLabel,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary,
                modifier = Modifier.padding(end = 4.dp)
            )
            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(R.string.cd_edit_message),
                    tint = palette.inkPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = stringResource(R.string.cd_copy_message),
                    tint = palette.inkPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun FatwaAnswerBlock(
    text: String,
    statusLine: String,
    modelLabel: String,
    timestampLabel: String,
    isBookmarked: Boolean,
    showFinishActions: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onToggleBookmark: () -> Unit,
    onRegenerate: (() -> Unit)?
) {
    val palette = LocalAlFatwaPalette.current
    val detectedLang = remember(text) { detectResponseLanguageLabel(text) }
    val isRtlBadge = detectedLang != "English"

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        shadowElevation = 1.5.dp,
        border = BorderStroke(1.dp, palette.hairlineStrong.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card top bar with Al-Fatwa identity & detected language chip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.quoteSurface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    AlFatwaLogo(
                        color = palette.emeraldAction,
                        size = 18.dp,
                        contentDescriptionText = stringResource(R.string.cd_alfatwa_logo)
                    )
                    Text(
                        text = statusLine.ifBlank { "Al-Fatwa AI Response" },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.emeraldAction,
                        maxLines = 1
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!showFinishActions) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 1.8.dp,
                            color = palette.emeraldAction
                        )
                    }
                    if (text.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.card,
                            border = BorderStroke(1.dp, palette.hairlineStrong)
                        ) {
                            Text(
                                text = detectedLang,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = if (isRtlBadge) ArabicUrduFont else MaterialTheme.typography.labelSmall.fontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = palette.inkSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = palette.hairline)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 15.dp)
            ) {
                RichFatwaEditorialBody(rawText = text)
            }

            if (showFinishActions) {
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(onClick = onCopy, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_message),
                            tint = palette.inkSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = onShare, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.cd_share_message),
                            tint = palette.inkSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = onToggleBookmark, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_bookmark_fatwa),
                            tint = if (isBookmarked) palette.emeraldAction else palette.inkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (onRegenerate != null) {
                        IconButton(onClick = onRegenerate, modifier = Modifier.size(44.dp)) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = stringResource(R.string.cd_regenerate_response),
                                tint = palette.inkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    val metaText = listOf(modelLabel, timestampLabel)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    if (metaText.isNotBlank()) {
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = metaText,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkMuted,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

private sealed interface FatwaBlock {
    data class Heading(val title: String, val level: Int) : FatwaBlock
    data class Quote(val lines: List<String>) : FatwaBlock
    data class BulletItem(val text: String) : FatwaBlock
    data class NumberedItem(val number: String, val text: String) : FatwaBlock
    data object Divider : FatwaBlock
    data class Paragraph(val line: String) : FatwaBlock
}

private val NUMBERED_LIST_REGEX = Regex("^([\\d\\u0660-\\u0669\\u06F0-\\u06F9]+[.)])\\s+(.+)$")

private fun parseFatwaBlocks(raw: String): List<FatwaBlock> {
    val result = mutableListOf<FatwaBlock>()
    val quoteBuffer = mutableListOf<String>()

    fun flushQuotes() {
        if (quoteBuffer.isNotEmpty()) {
            result.add(FatwaBlock.Quote(quoteBuffer.toList()))
            quoteBuffer.clear()
        }
    }

    for (rawLine in raw.lines()) {
        val trimmed = rawLine.trim()
        when {
            trimmed.startsWith(">") -> {
                val quoteText = trimmed.removePrefix(">").trim()
                if (quoteText.isNotEmpty()) {
                    quoteBuffer.add(quoteText)
                }
            }
            trimmed.startsWith("#") -> {
                flushQuotes()
                val hashes = trimmed.takeWhile { it == '#' }.length
                val title = trimmed.trimStart('#', ' ')
                if (title.isNotEmpty()) {
                    result.add(FatwaBlock.Heading(title = title, level = hashes))
                }
            }
            trimmed == "---" || trimmed == "***" || trimmed == "___" -> {
                flushQuotes()
                result.add(FatwaBlock.Divider)
            }
            trimmed.startsWith("- ") || trimmed.startsWith("* ") ||
                trimmed.startsWith("• ") || trimmed.startsWith("+ ") -> {
                flushQuotes()
                val itemText = trimmed.drop(2).trim()
                if (itemText.isNotEmpty()) {
                    result.add(FatwaBlock.BulletItem(itemText))
                }
            }
            NUMBERED_LIST_REGEX.matches(trimmed) -> {
                flushQuotes()
                val match = NUMBERED_LIST_REGEX.find(trimmed)
                if (match != null) {
                    result.add(
                        FatwaBlock.NumberedItem(
                            number = match.groupValues[1],
                            text = match.groupValues[2].trim()
                        )
                    )
                }
            }
            trimmed.isEmpty() -> {
                flushQuotes()
            }
            else -> {
                flushQuotes()
                result.add(FatwaBlock.Paragraph(trimmed))
            }
        }
    }
    flushQuotes()
    return result
}

@Composable
fun RichFatwaEditorialBody(rawText: String, modifier: Modifier = Modifier) {
    val palette = LocalAlFatwaPalette.current
    val blocks = remember(rawText) { parseFatwaBlocks(rawText) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is FatwaBlock.Heading -> {
                    val isRtl = isPredominantlyRtl(block.title)
                    val isMajor = block.level <= 2
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = if (isMajor) 4.dp else 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(if (isMajor) 4.dp else 6.dp)
                                    .height(if (isMajor) 18.dp else 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isMajor) palette.emeraldAction else palette.bronzeGold)
                            )
                            Text(
                                text = buildInlineFormattedText(block.title, palette.emeraldAction, palette.quoteSurface),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = if (isRtl) ArabicUrduFont else EditorialSerifFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isMajor) 17.sp else 15.5.sp,
                                    lineHeight = if (isRtl) 27.sp else 23.sp,
                                    textDirection = if (isRtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr
                                ),
                                color = palette.inkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                is FatwaBlock.Quote -> {
                    val isQuoteRtl = isPredominantlyRtl(block.lines.joinToString(" "))
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isQuoteRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.quoteSurface,
                            border = BorderStroke(1.dp, palette.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .fillMaxHeight()
                                        .background(palette.bronzeGold)
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    block.lines.forEach { line ->
                                        val lineRtl = isPredominantlyRtl(line)
                                        CompositionLocalProvider(
                                            LocalLayoutDirection provides if (lineRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                                        ) {
                                            Text(
                                                text = buildInlineFormattedText(line, palette.emeraldAction, palette.subtleChip),
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontFamily = if (lineRtl) ArabicUrduFont else MaterialTheme.typography.bodyLarge.fontFamily,
                                                    fontSize = if (lineRtl) 16.sp else 15.sp,
                                                    lineHeight = if (lineRtl) 30.sp else 24.sp,
                                                    textDirection = if (lineRtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr
                                                ),
                                                color = palette.inkPrimary,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                is FatwaBlock.BulletItem -> {
                    val isRtl = isPredominantlyRtl(block.text)
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = if (isRtl) 12.dp else 9.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(palette.coral)
                            )
                            Text(
                                text = buildInlineFormattedText(block.text, palette.emeraldAction, palette.quoteSurface),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = if (isRtl) ArabicUrduFont else MaterialTheme.typography.bodyLarge.fontFamily,
                                    fontSize = if (isRtl) 16.sp else 15.sp,
                                    lineHeight = if (isRtl) 29.sp else 24.sp,
                                    textDirection = if (isRtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr
                                ),
                                color = palette.inkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                is FatwaBlock.NumberedItem -> {
                    val isRtl = isPredominantlyRtl(block.text)
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = palette.emeraldGlow,
                                modifier = Modifier.padding(top = if (isRtl) 4.dp else 2.dp)
                            ) {
                                Text(
                                    text = block.number.trimEnd('.', ')'),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.emeraldAction,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = buildInlineFormattedText(block.text, palette.emeraldAction, palette.quoteSurface),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = if (isRtl) ArabicUrduFont else MaterialTheme.typography.bodyLarge.fontFamily,
                                    fontSize = if (isRtl) 16.sp else 15.sp,
                                    lineHeight = if (isRtl) 29.sp else 24.sp,
                                    textDirection = if (isRtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr
                                ),
                                color = palette.inkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                FatwaBlock.Divider -> {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = palette.hairline,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                is FatwaBlock.Paragraph -> {
                    val isRtl = isPredominantlyRtl(block.line)
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Text(
                            text = buildInlineFormattedText(block.line, palette.emeraldAction, palette.quoteSurface),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = if (isRtl) ArabicUrduFont else MaterialTheme.typography.bodyLarge.fontFamily,
                                fontSize = if (isRtl) 16.sp else 15.sp,
                                lineHeight = if (isRtl) 29.sp else 24.sp,
                                textDirection = if (isRtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr
                            ),
                            color = palette.inkPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

private fun buildInlineFormattedText(
    input: String,
    accentColor: Color,
    codeBgColor: Color
) = buildAnnotatedString {
    var i = 0
    while (i < input.length) {
        when {
            input.startsWith("***", i) -> {
                val end = input.indexOf("***", i + 3)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)) {
                        append(input.substring(i + 3, end))
                    }
                    i = end + 3
                } else {
                    append(input[i])
                    i++
                }
            }
            input.startsWith("**", i) -> {
                val end = input.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(input.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append(input[i])
                    i++
                }
            }
            input.startsWith("*", i) -> {
                val end = input.indexOf('*', i + 1)
                if (end != -1 && end > i + 1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(input.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append(input[i])
                    i++
                }
            }
            input.startsWith("`", i) -> {
                val end = input.indexOf('`', i + 1)
                if (end != -1 && end > i + 1) {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor,
                            background = codeBgColor
                        )
                    ) {
                        append(input.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append(input[i])
                    i++
                }
            }
            else -> {
                append(input[i])
                i++
            }
        }
    }
}
