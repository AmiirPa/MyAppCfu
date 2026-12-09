package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.ComprehensiveLexiconAndPoetryBank
import com.example.data.curriculum.KonkoorPoemVerseItem
import com.example.data.curriculum.RhetoricTechniqueGuide
import com.example.data.curriculum.VocabularyWordItem
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Castle
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.NotificationImportant
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Stairs
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Swipe
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Traffic
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.outlined.WorkspacePremium

@OptIn(ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ComprehensiveLexiconAndPoetryHubCard(
    modifier: Modifier = Modifier
) {
    if (com.example.ui.theme.isMinimalUi()) ComprehensiveLexiconAndPoetryHubCardMinimal(modifier = modifier) else ComprehensiveLexiconAndPoetryHubCardClassic(modifier = modifier)
}

@OptIn(ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ComprehensiveLexiconAndPoetryHubCardClassic(
    modifier: Modifier = Modifier
) {
    var selectedMainTab by remember { mutableIntStateOf(0) } // 0: بانک واژگان و املا، ۱: معانی اشعار کنکور، ۲: کارگاه آرایه‌ها (مشبه، ایهام)
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubjectFilter by remember { mutableStateOf("all") } // "all", "فارسی", "عربی", "انگلیسی"

    val vocabList = remember(searchQuery, selectedSubjectFilter) {
        val q = searchQuery.trim()
        ComprehensiveLexiconAndPoetryBank.vocabularyList.filter { item ->
            val matchSubject = selectedSubjectFilter == "all" || item.subjectTag.contains(selectedSubjectFilter, ignoreCase = true)
            val matchQuery = q.isEmpty() ||
                item.word.contains(q, ignoreCase = true) ||
                item.meaning.contains(q, ignoreCase = true) ||
                item.spellingWarning.contains(q, ignoreCase = true) ||
                item.synonyms.any { it.contains(q, ignoreCase = true) }
            matchSubject && matchQuery
        }
    }

    val poemList = remember(searchQuery) {
        val q = searchQuery.trim()
        ComprehensiveLexiconAndPoetryBank.konkoorPoemVerses.filter { item ->
            q.isEmpty() ||
                item.verseText.contains(q, ignoreCase = true) ||
                item.fluentMeaning.contains(q, ignoreCase = true) ||
                item.semanticAffinityTopic.contains(q, ignoreCase = true) ||
                item.poetAndSource.contains(q, ignoreCase = true)
        }
    }

    val rhetoricList = remember(searchQuery) {
        val q = searchQuery.trim()
        ComprehensiveLexiconAndPoetryBank.rhetoricGuides.filter { item ->
            q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.coreFormula.contains(q, ignoreCase = true) ||
                item.workedExampleVerse.contains(q, ignoreCase = true)
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_comprehensive_lexicon_poetry_hub")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "📚 گنجینه جامع لغت، املا، معنی اشعار و آرایه‌های کنکور",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "پوشش ۱۰۰٪ واژگان فارسی، عربی، انگلیسی + معنی ابیات و شگرد آرایه‌ها",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // 3 Main Secondary Tabs
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                SecondaryTabRow(
                    selectedTabIndex = selectedMainTab,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Tab(
                        selected = selectedMainTab == 0,
                        onClick = { selectedMainTab = 0 },
                        text = {
                            Text(
                                text = "🔤 لغات، املا و متضاد",
                                fontWeight = if (selectedMainTab == 0) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            )
                        }
                    )
                    Tab(
                        selected = selectedMainTab == 1,
                        onClick = { selectedMainTab = 1 },
                        text = {
                            Text(
                                text = "📜 معنی اشعار کنکور",
                                fontWeight = if (selectedMainTab == 1) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            )
                        }
                    )
                    Tab(
                        selected = selectedMainTab == 2,
                        onClick = { selectedMainTab = 2 },
                        text = {
                            Text(
                                text = "💡 مشبه، ایهام و آرایه‌ها",
                                fontWeight = if (selectedMainTab == 2) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            )
                        }
                    )
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = when (selectedMainTab) {
                            0 -> "جستجوی لغت، املا، مترادف یا متضاد (فارسی، عربی، انگلیسی)..."
                            1 -> "جستجوی شعر، شاعر، موضوع قرابت معنایی یا آرایه..."
                            else -> "جستجوی روش پیدا کردن مشبه، ایهام، اسلوب معادله..."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            // Content per Tab
            when (selectedMainTab) {
                0 -> {
                    // Subject Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val filters = listOf(
                            "all" to "همه زبان‌ها (فارسی، عربی، انگلیسی)",
                            "فارسی" to "🇮🇷 فارسی دهم تا دوازدهم",
                            "عربی" to "🇸🇦 عربی دهم تا دوازدهم",
                            "انگلیسی" to "🇬🇧 انگلیسی Vision 1-3"
                        )
                        filters.forEach { (key, label) ->
                            val isSelected = selectedSubjectFilter == key
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedSubjectFilter = key },
                                label = { Text(text = label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    vocabList.forEach { item ->
                        VocabularyCardItemView(item = item)
                    }
                }
                1 -> {
                    poemList.forEach { poem ->
                        PoemVerseCardItemView(poem = poem)
                    }
                }
                2 -> {
                    rhetoricList.forEach { guide ->
                        RhetoricGuideCardItemView(guide = guide)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ComprehensiveLexiconAndPoetryHubCardMinimal(
    modifier: Modifier = Modifier
) {
    var selectedMainTab by remember { mutableIntStateOf(0) } // 0: بانک واژگان و املا، ۱: معانی اشعار کنکور، ۲: کارگاه آرایه‌ها (مشبه، ایهام)
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubjectFilter by remember { mutableStateOf("all") } // "all", "فارسی", "عربی", "انگلیسی"

    val vocabList = remember(searchQuery, selectedSubjectFilter) {
        val q = searchQuery.trim()
        ComprehensiveLexiconAndPoetryBank.vocabularyList.filter { item ->
            val matchSubject = selectedSubjectFilter == "all" || item.subjectTag.contains(selectedSubjectFilter, ignoreCase = true)
            val matchQuery = q.isEmpty() ||
                item.word.contains(q, ignoreCase = true) ||
                item.meaning.contains(q, ignoreCase = true) ||
                item.spellingWarning.contains(q, ignoreCase = true) ||
                item.synonyms.any { it.contains(q, ignoreCase = true) }
            matchSubject && matchQuery
        }
    }

    val poemList = remember(searchQuery) {
        val q = searchQuery.trim()
        ComprehensiveLexiconAndPoetryBank.konkoorPoemVerses.filter { item ->
            q.isEmpty() ||
                item.verseText.contains(q, ignoreCase = true) ||
                item.fluentMeaning.contains(q, ignoreCase = true) ||
                item.semanticAffinityTopic.contains(q, ignoreCase = true) ||
                item.poetAndSource.contains(q, ignoreCase = true)
        }
    }

    val rhetoricList = remember(searchQuery) {
        val q = searchQuery.trim()
        ComprehensiveLexiconAndPoetryBank.rhetoricGuides.filter { item ->
            q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.coreFormula.contains(q, ignoreCase = true) ||
                item.workedExampleVerse.contains(q, ignoreCase = true)
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_comprehensive_lexicon_poetry_hub")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        G9IconLabel(icon = Icons.Outlined.LibraryBooks, tint = MaterialTheme.colorScheme.onSurface) {
                            Text(
                                text = "گنجینه جامع لغت، املا، معنی اشعار و آرایه‌های کنکور",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "پوشش ۱۰۰٪ واژگان فارسی، عربی، انگلیسی + معنی ابیات و شگرد آرایه‌ها",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // 3 Main Secondary Tabs
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                SecondaryTabRow(
                    selectedTabIndex = selectedMainTab,
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Tab(
                        selected = selectedMainTab == 0,
                        onClick = { selectedMainTab = 0 },
                        text = {
                            G9IconLabel(icon = Icons.Outlined.Translate, tint = MaterialTheme.colorScheme.primary) {
                                Text(
                                    text = "لغات، املا و متضاد",
                                    fontWeight = if (selectedMainTab == 0) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    )
                    Tab(
                        selected = selectedMainTab == 1,
                        onClick = { selectedMainTab = 1 },
                        text = {
                            G9IconLabel(icon = Icons.Outlined.HistoryEdu, tint = MaterialTheme.colorScheme.primary) {
                                Text(
                                    text = "معنی اشعار کنکور",
                                    fontWeight = if (selectedMainTab == 1) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    )
                    Tab(
                        selected = selectedMainTab == 2,
                        onClick = { selectedMainTab = 2 },
                        text = {
                            G9IconLabel(icon = com.example.ui.calm.CalmSvgIcons.SectionExampleBulb, tint = MaterialTheme.colorScheme.primary) {
                                Text(
                                    text = "مشبه، ایهام و آرایه‌ها",
                                    fontWeight = if (selectedMainTab == 2) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    )
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = when (selectedMainTab) {
                            0 -> "جستجوی لغت، املا، مترادف یا متضاد (فارسی، عربی، انگلیسی)..."
                            1 -> "جستجوی شعر، شاعر، موضوع قرابت معنایی یا آرایه..."
                            else -> "جستجوی روش پیدا کردن مشبه، ایهام، اسلوب معادله..."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            // Content per Tab
            when (selectedMainTab) {
                0 -> {
                    // Subject Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val filters = listOf(
                            "all" to "همه زبان‌ها (فارسی، عربی، انگلیسی)",
                            "فارسی" to "🇮🇷 فارسی دهم تا دوازدهم",
                            "عربی" to "🇸🇦 عربی دهم تا دوازدهم",
                            "انگلیسی" to "🇬🇧 انگلیسی Vision 1-3"
                        )
                        filters.forEach { (key, label) ->
                            val isSelected = selectedSubjectFilter == key
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedSubjectFilter = key },
                                label = { Text(text = g9NoEmoji(label), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    vocabList.forEach { item ->
                        VocabularyCardItemView(item = item)
                    }
                }
                1 -> {
                    poemList.forEach { poem ->
                        PoemVerseCardItemView(poem = poem)
                    }
                }
                2 -> {
                    rhetoricList.forEach { guide ->
                        RhetoricGuideCardItemView(guide = guide)
                    }
                }
            }
        }
    }
}

@Composable
fun VocabularyCardItemView(item: VocabularyWordItem) {
    if (com.example.ui.theme.isMinimalUi()) VocabularyCardItemViewMinimal(item = item) else VocabularyCardItemViewClassic(item = item)
}

@Composable
private fun VocabularyCardItemViewClassic(item: VocabularyWordItem) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = item.subjectTag,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.word,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = "معنی: ${item.meaning}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    if (item.synonyms.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "🔗 مترادف‌ها: ",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF059669)
                            )
                            Text(
                                text = item.synonyms.joinToString("، "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (item.antonyms.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "↔️ متضادها: ",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDC2626)
                            )
                            Text(
                                text = item.antonyms.joinToString("، "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (item.spellingWarning.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.spellingWarning,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB91C1C),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (com.example.data.curriculum.MnemonicPurge1406.display(item.memoryTrick).isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "💡 کد رمزی حفظ: ${com.example.data.curriculum.MnemonicPurge1406.display(item.memoryTrick)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
        }
    }
}

@Composable
private fun VocabularyCardItemViewMinimal(item: VocabularyWordItem) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = item.subjectTag,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.word,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = "معنی: ${item.meaning}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 6.dp)
            ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    if (item.synonyms.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            G9IconLabel(icon = Icons.Outlined.Link, tint = Color(0xFF059669)) {
                                Text(
                                    text = "مترادف‌ها: ",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF059669)
                                )
                            }
                            Text(
                                text = item.synonyms.joinToString("، "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (item.antonyms.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            G9IconLabel(icon = Icons.Outlined.SwapHoriz, tint = Color(0xFFDC2626)) {
                                Text(
                                    text = "متضادها: ",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFDC2626)
                                )
                            }
                            Text(
                                text = item.antonyms.joinToString("، "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (item.spellingWarning.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.spellingWarning,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB91C1C),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (com.example.data.curriculum.MnemonicPurge1406.display(item.memoryTrick).isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            G9IconLabel(icon = com.example.ui.calm.CalmSvgIcons.SectionExampleBulb, tint = Color(0xFFB45309)) {
                                Text(
                                    text = "کد رمزی حفظ: ${com.example.data.curriculum.MnemonicPurge1406.display(item.memoryTrick)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
        }
    }
}

@Composable
fun PoemVerseCardItemView(poem: KonkoorPoemVerseItem) {
    if (com.example.ui.theme.isMinimalUi()) PoemVerseCardItemViewMinimal(poem = poem) else PoemVerseCardItemViewClassic(poem = poem)
}

@Composable
private fun PoemVerseCardItemViewClassic(poem: KonkoorPoemVerseItem) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = poem.poetAndSource,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Verse Display
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = poem.verseText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Text(
                text = "📖 معنی روان: ${poem.fluentMeaning}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669)
                        )
                    ) {
                        append("🎯 موضوع قرابت معنایی: ")
                    }
                    append(poem.semanticAffinityTopic)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFDC2626).copy(alpha = 0.08f),
                border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = poem.konkoorTrapAlert,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF991B1B),
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun PoemVerseCardItemViewMinimal(poem: KonkoorPoemVerseItem) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = poem.poetAndSource,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Verse Display
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = poem.verseText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp)
                )
            }

            G9IconLabel(icon = Icons.Outlined.AutoStories, tint = MaterialTheme.colorScheme.onSurface) {

                Text(
                    text = "معنی روان: ${poem.fluentMeaning}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

            }

            G9IconLabel(icon = com.example.ui.calm.CalmSvgIcons.SectionCheckTarget, tint = Color(0xFF059669)) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF059669)
                            )
                        ) {
                            append("موضوع قرابت معنایی: ")
                        }
                        append(poem.semanticAffinityTopic)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFDC2626).copy(alpha = 0.08f),
                border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = poem.konkoorTrapAlert,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF991B1B),
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
fun RhetoricGuideCardItemView(guide: RhetoricTechniqueGuide) {
    if (com.example.ui.theme.isMinimalUi()) RhetoricGuideCardItemViewMinimal(guide = guide) else RhetoricGuideCardItemViewClassic(guide = guide)
}

@Composable
private fun RhetoricGuideCardItemViewClassic(guide: RhetoricTechniqueGuide) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = guide.subjectBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Core Formula Callout
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "⚡ فرمول طلایی: ${guide.coreFormula}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }

            // Step-by-Step Method
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "👣 مراحل ۵ ثانیه‌ای گام‌به‌گام:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                guide.stepByStepMethod.forEach { stepText ->
                    Text(
                        text = "• $stepText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Worked Example Verse
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "📜 نمونه بیت کنکوری: ${guide.workedExampleVerse}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "🔍 تحلیل و پاسخ: ${guide.breakdownSolution}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun RhetoricGuideCardItemViewMinimal(guide: RhetoricTechniqueGuide) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = guide.subjectBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Core Formula Callout
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                G9IconLabel(icon = Icons.Outlined.Bolt, tint = MaterialTheme.colorScheme.onTertiaryContainer) {
                    Text(
                        text = "فرمول طلایی: ${guide.coreFormula}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Step-by-Step Method
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                G9IconLabel(icon = Icons.Outlined.Stairs, tint = MaterialTheme.colorScheme.onSurface) {
                    Text(
                        text = "مراحل ۵ ثانیه‌ای گام‌به‌گام:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                guide.stepByStepMethod.forEach { stepText ->
                    Text(
                        text = "• $stepText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Worked Example Verse
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    G9IconLabel(icon = Icons.Outlined.HistoryEdu, tint = MaterialTheme.colorScheme.primary) {
                        Text(
                            text = "نمونه بیت کنکوری: ${guide.workedExampleVerse}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    G9IconLabel(icon = Icons.Outlined.Search, tint = MaterialTheme.colorScheme.onSurface) {
                        Text(
                            text = "تحلیل و پاسخ: ${guide.breakdownSolution}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

/** Minimal: کنار برچسب پوسته، آیکون برداری به‌جای ایموجی. */
@Composable
private fun G9IconLabel(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    content: @Composable () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        content()
    }
}

private val g9EmojiRegex = Regex("[\\x{1F000}-\\x{1FAFF}\\x{2600}-\\x{27BF}\\x{2B00}-\\x{2BFF}\\x{2190}-\\x{21FF}\\x{2300}-\\x{23FF}\\x{FE0F}\\x{200D}]")

/** Minimal: حذف ایموجی از برچسب‌های پوسته (عنوان کارت و …) هنگام نمایش. */
private fun g9NoEmoji(s: String): String = s.replace(g9EmojiRegex, "").replace(Regex("^ +"), "").replace(Regex(" {2,}"), " ")

/** Minimal: مانند G9IconLabel؛ وقتی آیکونی نیست فقط خود برچسب. */
@Composable
private fun G9IconLabelOpt(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    tint: Color,
    content: @Composable () -> Unit
) {
    if (icon != null) G9IconLabel(icon = icon, tint = tint, content = content) else content()
}

/** Minimal: آیکون برداری متناظر با ایموجی ابتدای برچسب پوسته (یا null). */
private fun g9LeadIcon(s: String): androidx.compose.ui.graphics.vector.ImageVector? {
    val t = s.trimStart()
    return when {
        t.startsWith("📕") -> Icons.Outlined.AutoStories
        t.startsWith("🎨") -> Icons.Outlined.Palette
        t.startsWith("🖨") -> Icons.Outlined.Print
        t.startsWith("📑") -> Icons.Outlined.Bookmarks
        t.startsWith("👈") -> Icons.Outlined.Swipe
        t.startsWith("📐") -> Icons.Outlined.Straighten
        t.startsWith("📚") -> Icons.Outlined.LibraryBooks
        t.startsWith("🎯") -> com.example.ui.calm.CalmSvgIcons.SectionCheckTarget
        t.startsWith("💡") -> com.example.ui.calm.CalmSvgIcons.SectionExampleBulb
        t.startsWith("⚡") -> Icons.Outlined.Bolt
        t.startsWith("🔑") -> Icons.Outlined.Key
        t.startsWith("🚀") -> Icons.Outlined.RocketLaunch
        t.startsWith("🏆") -> com.example.ui.calm.CalmSvgIcons.ExamTrophy
        t.startsWith("✏") -> Icons.Outlined.Edit
        t.startsWith("✅") -> Icons.Outlined.CheckCircle
        t.startsWith("⚠") -> Icons.Outlined.WarningAmber
        t.startsWith("🌟") -> Icons.Outlined.AutoAwesome
        t.startsWith("🔍") -> Icons.Outlined.Search
        t.startsWith("🔤") -> Icons.Outlined.Translate
        t.startsWith("📜") -> Icons.Outlined.HistoryEdu
        t.startsWith("🔗") -> Icons.Outlined.Link
        t.startsWith("↔") -> Icons.Outlined.SwapHoriz
        t.startsWith("📖") -> Icons.Outlined.AutoStories
        t.startsWith("👣") -> Icons.Outlined.Stairs
        t.startsWith("🏰") -> Icons.Outlined.Castle
        t.startsWith("🏛") -> Icons.Outlined.AccountBalance
        t.startsWith("👑") -> Icons.Outlined.WorkspacePremium
        t.startsWith("🔴") -> Icons.Outlined.Report
        t.startsWith("🌅") -> Icons.Outlined.WbTwilight
        t.startsWith("🏫") -> Icons.Outlined.School
        t.startsWith("🧠") -> Icons.Outlined.Psychology
        t.startsWith("🎓") -> Icons.Outlined.School
        t.startsWith("🌳") -> Icons.Outlined.Park
        t.startsWith("🚨") -> Icons.Outlined.NotificationImportant
        t.startsWith("📅") -> Icons.Outlined.CalendarToday
        t.startsWith("☕") -> Icons.Outlined.LocalCafe
        t.startsWith("⏰") -> Icons.Outlined.Alarm
        t.startsWith("☀") -> Icons.Outlined.WbSunny
        t.startsWith("🌆") -> Icons.Outlined.WbTwilight
        t.startsWith("🌙") -> Icons.Outlined.Bedtime
        t.startsWith("🌱") -> Icons.Outlined.Spa
        t.startsWith("🔥") -> com.example.ui.calm.CalmSvgIcons.StreakFlame
        t.startsWith("⏱") -> Icons.Outlined.Timer
        t.startsWith("📌") -> Icons.Outlined.PushPin
        t.startsWith("✓") -> Icons.Outlined.Check
        t.startsWith("✗") -> Icons.Outlined.Close
        t.startsWith("🟢") -> Icons.Outlined.CheckCircle
        t.startsWith("🚦") -> Icons.Outlined.Traffic
        t.startsWith("✨") -> Icons.Outlined.AutoAwesome
        t.startsWith("⬅") -> Icons.Outlined.ArrowBack
        else -> null
    }
}
