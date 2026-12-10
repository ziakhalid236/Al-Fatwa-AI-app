package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.FatwaMode
import com.example.data.local.MessageEntity
import com.example.ui.theme.ArabicUrduFont
import com.example.ui.theme.EditorialSerifFont
import com.example.ui.theme.LocalAlFatwaPalette
import com.example.ui.theme.isPredominantlyRtl

private enum class BookCategory(val label: String) {
    ALL("All Sources"),
    CLASSICAL_MUTUN("Classical Mutun"),
    DEOBANDI_FATAWA("Deobandi Fatawa"),
    FIQH_MUAMALAT("Fiqh & Finance")
}

private data class ClassicalKitabEntry(
    val title: String,
    val author: String,
    val category: BookCategory,
    val description: String,
    val prompt: String
)

private val HanafiDeobandiBooks = listOf(
    ClassicalKitabEntry(
        title = "Radd al-Muhtar (فتاویٰ شامی)",
        author = "Allamah Ibn Abidin al-Shami (رحمہ اللہ)",
        category = BookCategory.CLASSICAL_MUTUN,
        description = "Authoritative Hanafi Fiqh encyclopedia for verified Fatwa positions.",
        prompt = "فتاویٰ شامی (رد المحتار) کے فقہی منہج اور اس کی معتبر حیثیت علمائے احناف کے نزدیک بیان کریں۔"
    ),
    ClassicalKitabEntry(
        title = "Imdad-ul-Fatawa (امداد الفتاویٰ)",
        author = "Hakim-ul-Ummat Maulana Ashraf Ali Thanwi (رحمہ اللہ)",
        category = BookCategory.DEOBANDI_FATAWA,
        description = "Foundational Fatawa collection of Ulama-e-Deoband on worship & modern issues.",
        prompt = "امداد الفتاویٰ اور بہشتی زیور میں بیان کردہ عبادات و معاملات کے بنیادی اصولوں کا تعارف پیش کریں۔"
    ),
    ClassicalKitabEntry(
        title = "Kifayat-ul-Mufti (کفایت المفتی)",
        author = "Mufti-e-Azam Hind Mufti Kifayatullah Dehlawi (رحمہ اللہ)",
        category = BookCategory.DEOBANDI_FATAWA,
        description = "Concise, evidence-backed Hanafi Fatawa grounded in Quran & Sunnah.",
        prompt = "کفایت المفتی میں بیان کردہ فتاویٰ کے دلائل اور علمائے دیوبند کے طرزِ استدلال کی مثالیں بیان کریں۔"
    ),
    ClassicalKitabEntry(
        title = "Fatawa Mahmoodiya (فتاویٰ محمودیہ)",
        author = "Faqih-ul-Ummat Mufti Mahmood Hasan Gangohi (رحمہ اللہ)",
        category = BookCategory.DEOBANDI_FATAWA,
        description = "Comprehensive Darul Uloom Deoband Fatawa covering Ibadat, Nikah & Aqidah.",
        prompt = "فتاویٰ محمودیہ اور احسن الفتاویٰ کی روشنی میں روزمرہ کے اہم فقہی مسائل کے اصول بیان کریں۔"
    ),
    ClassicalKitabEntry(
        title = "Al-Hidayah (الہدایہ)",
        author = "Imam Burhan al-Din al-Marghinani (رحمہ اللہ)",
        category = BookCategory.CLASSICAL_MUTUN,
        description = "Core Hanafi jurisprudence manual linking rulings directly to Quran & Hadith.",
        prompt = "الہدایہ میں فقہِ حنفی کے دلائلِ نقلیہ و عقلیہ کا اسلوب اور اہم ابواب کی وضاحت فرمائیں۔"
    ),
    ClassicalKitabEntry(
        title = "Fatawa Alamgiri (الفتاویٰ الہندیہ)",
        author = "Compiled under Sultan Aurangzeb Alamgir (رحمہ اللہ)",
        category = BookCategory.CLASSICAL_MUTUN,
        description = "Landmark compilation of Hanafi rulings used across South Asian Darul Iftas.",
        prompt = "فتاویٰ عالمگیری (الفتاویٰ الہندیہ) کی تالیف کا پس منظر اور فقہِ حنفی میں اس کی اہمیت بیان کریں۔"
    ),
    ClassicalKitabEntry(
        title = "Fiqh al-Buyu' (فقہ البیوع)",
        author = "Justice Mufti Muhammad Taqi Usmani (حفظہ اللہ)",
        category = BookCategory.FIQH_MUAMALAT,
        description = "Modern Islamic trade, contracts, and banking principles in Hanafi Fiqh.",
        prompt = "فقہ البیوع کی روشنی میں جدید تجارتی معاہدوں اور حلال و حرام کے بنیادی اصول واضح کریں۔"
    ),
    ClassicalKitabEntry(
        title = "Ahsan-ul-Fatawa (احسن الفتاویٰ)",
        author = "Mufti Rashid Ahmad Ludhianvi (رحمہ اللہ)",
        category = BookCategory.DEOBANDI_FATAWA,
        description = "Precise scholarly rulings and contemporary Masail from Jamia-tur-Rasheed.",
        prompt = "احسن الفتاویٰ کے علمی انداز اور جدید مسائل کے شرعی حل کی اہم مثالیں بیان کریں۔"
    )
)

private data class QuickFiqhTopic(
    val category: String,
    val icon: ImageVector,
    val questionUrdu: String,
    val subtitleEn: String
)

private val QuickWorshipAndFiqhTopics = listOf(
    QuickFiqhTopic(
        category = "Taharat & Wudu",
        icon = Icons.Outlined.Mosque,
        questionUrdu = "وضو کے فرائض، سنتیں اور کن چیزوں سے وضو ٹوٹ جاتا ہے؟",
        subtitleEn = "Faraid, Sunan & nullifiers of Wudu in Hanafi Fiqh"
    ),
    QuickFiqhTopic(
        category = "Salah & Jama'at",
        icon = Icons.Outlined.Mosque,
        questionUrdu = "قصر نماز اور مسافر کے احکام فقہِ حنفی کے مطابق کیا ہیں؟",
        subtitleEn = "Traveler (Musafir) Salah & Qasr distance in Hanafi Fiqh"
    ),
    QuickFiqhTopic(
        category = "Zakat & Sadaqah",
        icon = Icons.Outlined.VolunteerActivism,
        questionUrdu = "سونے چاندی، نقدی اور کاروباری مال پر زکوٰۃ کا حساب کیسے ہوگا؟",
        subtitleEn = "Calculating Zakat on gold, silver, cash & trade inventory"
    ),
    QuickFiqhTopic(
        category = "Nikah & Family",
        icon = Icons.Outlined.FamilyRestroom,
        questionUrdu = "نکاح کے شرعی شرائط، گواہ اور مہر کے احکام قرآن و حدیث کی روشنی میں بتائیں",
        subtitleEn = "Valid Nikah conditions, witnesses & Mahr rulings"
    ),
    QuickFiqhTopic(
        category = "Halal Finance",
        icon = Icons.Outlined.AccountBalance,
        questionUrdu = "اسلام میں قرض، مضاربت اور شراکت کے جائز و ناجائز اصول کیا ہیں؟",
        subtitleEn = "Mudarabah, Musharakah & riba-free financing principles"
    )
)

@Composable
fun FiqhLibraryView(
    onAskFromLibrary: (String, FatwaMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAlFatwaPalette.current
    var selectedCategory by remember { mutableStateOf(BookCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredBooks = remember(selectedCategory, searchQuery) {
        val byCat = if (selectedCategory == BookCategory.ALL) HanafiDeobandiBooks
        else HanafiDeobandiBooks.filter { it.category == selectedCategory }

        val q = searchQuery.trim()
        if (q.isEmpty()) byCat
        else byCat.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.author.contains(q, ignoreCase = true) ||
                it.description.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Fiqh Library & Sources",
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = EditorialSerifFont),
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Authentic Hanafi & Ulama-e-Deoband reference texts and quick Fiqh topics.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkSecondary
            )
        }

        item {
            CompactSearchBar(
                query = searchQuery,
                placeholder = "Search classical books or scholars…",
                onQueryChange = { searchQuery = it },
                tag = "library_search_input"
            )
        }

        if (searchQuery.isBlank()) {
            item {
                Text(
                    text = "Quick Worship & Fiqh Topics",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickWorshipAndFiqhTopics.forEach { topic ->
                        Surface(
                            onClick = { onAskFromLibrary(topic.questionUrdu, FatwaMode.FATWA_QA) },
                            shape = RoundedCornerShape(14.dp),
                            color = palette.card,
                            border = BorderStroke(1.dp, palette.hairline),
                            modifier = Modifier.width(210.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = topic.icon,
                                        contentDescription = null,
                                        tint = palette.emeraldAction,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = topic.category,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.emeraldAction,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = topic.subtitleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.inkSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Hanafi & Deobandi Kitab Sources",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BookCategory.entries.forEach { cat ->
                    val active = cat == selectedCategory
                    Surface(
                        onClick = { selectedCategory = cat },
                        shape = RoundedCornerShape(50),
                        color = if (active) palette.emeraldAction else palette.card,
                        border = BorderStroke(
                            1.dp,
                            if (active) palette.emeraldAction else palette.hairline
                        )
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (active) Color.White else palette.inkPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (filteredBooks.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.card,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No matching Kitab sources found for \"$searchQuery\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filteredBooks, key = { it.title }) { book ->
                Surface(
                    onClick = { onAskFromLibrary(book.prompt, FatwaMode.DALAIL_RESEARCH) },
                    shape = RoundedCornerShape(16.dp),
                    color = palette.card,
                    shadowElevation = 1.dp,
                    border = BorderStroke(
                        1.dp,
                        Brush.verticalGradient(listOf(palette.luminousHighlight, palette.hairline))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(palette.emeraldGlow, palette.sage.copy(alpha = 0.2f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null,
                                tint = palette.emeraldAction,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.inkPrimary
                            )
                            Text(
                                text = book.author,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.emeraldAction
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = book.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedFatawaView(
    bookmarkedMessages: List<MessageEntity>,
    onOpenConversation: (Long) -> Unit,
    onCopyText: (String) -> Unit,
    onShareText: (String) -> Unit,
    onRemoveBookmark: (MessageEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAlFatwaPalette.current
    var searchQuery by remember { mutableStateOf("") }
    var expandedIds by remember { mutableStateOf(setOf<Long>()) }

    val filteredBookmarks = remember(bookmarkedMessages, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) bookmarkedMessages
        else bookmarkedMessages.filter { it.text.contains(q, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Saved Fatawa & Dalail",
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = EditorialSerifFont),
                        color = palette.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Bookmarked Islamic answers and scholarly references for quick review.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary
                    )
                }
                if (bookmarkedMessages.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.emeraldGlow,
                        border = BorderStroke(1.dp, palette.emeraldAction.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "${bookmarkedMessages.size} Saved",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.emeraldAction,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        if (bookmarkedMessages.isNotEmpty()) {
            item {
                CompactSearchBar(
                    query = searchQuery,
                    placeholder = "Filter saved Fatawa…",
                    onQueryChange = { searchQuery = it },
                    tag = "saved_search_input"
                )
            }
        }

        if (bookmarkedMessages.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.card,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(palette.warmGoldGlow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Bookmark,
                                contentDescription = null,
                                tint = palette.bronzeGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Tap the Bookmark icon under any Fatwa response to save it here for offline reference.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                }
            }
        } else if (filteredBookmarks.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.card,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No saved Fatawa match \"$searchQuery\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filteredBookmarks, key = { it.id }) { msg ->
                val isRtl = isPredominantlyRtl(msg.text)
                val isExpanded = msg.id in expandedIds
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.card,
                    shadowElevation = 1.dp,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (isExpanded) {
                            RichFatwaEditorialBody(rawText = msg.text)
                        } else {
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                            ) {
                                Text(
                                    text = msg.text.replace("#", "").replace(">", "").replace("**", "").trim(),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = if (isRtl) ArabicUrduFont else MaterialTheme.typography.bodyMedium.fontFamily,
                                        lineHeight = if (isRtl) 25.sp else 21.sp,
                                        textDirection = if (isRtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr
                                    ),
                                    color = palette.inkPrimary,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { expandedIds = expandedIds + msg.id }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    expandedIds = if (isExpanded) expandedIds - msg.id else expandedIds + msg.id
                                }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                tint = palette.emeraldAction,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isExpanded) "Collapse" else "Read full Fatwa",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.emeraldAction
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${msg.modelLabel.ifBlank { "Al-Fatwa AI" }} • ${msg.timestampLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkMuted,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onCopyText(msg.text) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = "Copy saved Fatwa",
                                        tint = palette.inkSecondary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onShareText(msg.text) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = "Share saved Fatwa",
                                        tint = palette.inkSecondary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveBookmark(msg) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.BookmarkRemove,
                                        contentDescription = "Remove bookmark",
                                        tint = palette.coral,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onOpenConversation(msg.conversationId) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                        contentDescription = "Open full conversation",
                                        tint = palette.emeraldAction,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactSearchBar(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    tag: String
) {
    val palette = LocalAlFatwaPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = palette.inkMuted,
                modifier = Modifier.size(18.dp)
            )
            Box(modifier = Modifier.weight(1f)) {
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.inkPrimary),
                    cursorBrush = SolidColor(palette.coral),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(tag),
                    decorationBox = { innerTextField ->
                        if (query.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkMuted
                            )
                        }
                        innerTextField()
                    }
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Clear search",
                    tint = palette.inkSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onQueryChange("") }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickTopicsSheet(
    onSelectTopicQuestion: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAlFatwaPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.card
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Fiqh & Worship Topics",
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = EditorialSerifFont),
                color = palette.inkPrimary
            )
            Text(
                text = "Choose a verified Hanafi topic to ask immediately:",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))

            QuickWorshipAndFiqhTopics.forEachIndexed { idx, topic ->
                Surface(
                    onClick = { onSelectTopicQuestion(topic.questionUrdu) },
                    shape = RoundedCornerShape(16.dp),
                    color = palette.sidebar,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_topic_item_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.emeraldGlow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = topic.icon,
                                contentDescription = null,
                                tint = palette.emeraldAction,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = topic.category,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.emeraldAction
                            )
                            Text(
                                text = topic.questionUrdu,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = ArabicUrduFont,
                                    fontWeight = FontWeight.Medium,
                                    textDirection = TextDirection.Content
                                ),
                                color = palette.inkPrimary
                            )
                            Text(
                                text = topic.subtitleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScholarlyMethodologySheet(
    onOpenLibraryTab: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalAlFatwaPalette.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = palette.card
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(98.dp)
                    .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = palette.coral)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF7EDBA5),
                                palette.coral,
                                palette.emeraldAction
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                AlFatwaLogo(
                    color = Color.White,
                    size = 50.dp,
                    contentDescriptionText = "Al-Fatwa AI emblem"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Al-Fatwa AI • الفتویٰ اے آئی",
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = EditorialSerifFont),
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Thoughtful Islamic Q&A combining Quran, Sunnah, classical & contemporary Fiqh reasoning, and open scholarly insight.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.sidebar)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MethodologyRow("Quranic Ayahs & authentic Hadith collections")
                MethodologyRow("Open reasoning alongside Hanafi & comparative Fiqh context")
                MethodologyRow("Structured Urdu, Arabic & English Answer Cards")
                MethodologyRow("Classical Mutun & Deobandi references available anytime in Fiqh Library")
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    onDismiss()
                    onOpenLibraryTab()
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.emeraldAction,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.Outlined.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Explore Classical Fiqh Library",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}

@Composable
private fun MethodologyRow(text: String) {
    val palette = LocalAlFatwaPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Check,
            contentDescription = null,
            tint = palette.coral,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkPrimary
        )
    }
}

