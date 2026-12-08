package com.example.justplanner.ui.screens

import com.example.justplanner.ui.components.*

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.justplanner.data.CounselingCategory
import com.example.justplanner.data.CounselingLibrary
import com.example.justplanner.data.SubjectStudyMethod
import com.example.justplanner.ui.components.ExpressiveConnectedToggleGroup
import com.example.justplanner.util.PersianUtils
@Composable
fun CounselingScreen(
    onOpenBuiltInTutor: (String?) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf<CounselingCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var tipLimit by remember { mutableIntStateOf(25) }

    val tips = remember(selectedCategory, searchQuery, tipLimit) {
        CounselingLibrary.getTipsPage(selectedCategory, searchQuery, tipLimit)
    }

    val openUrl: (String) -> Unit = { url ->
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("counseling_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "counselor_hero") {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.jp_ic_vec_counselor),
                        contentDescription = "مشاور تخصصی انسانی و سرباز معلم",
                        modifier = Modifier.size(50.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مرکز مشاوره واقع‌بینانه انسانی و سرباز معلم",
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "نه امید واهی و دروغین، نه ناامیدی! نقشه دقیق برای شروع از زیر صفر، ترمیم معدل و قبولی واقعی فرهنگیان ۱۴۰۶.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        item(key = "counseling_tabs") {
            val tabs = remember {
                listOf(
                    "مشاور AI و لینک مدل‌ها",
                    "روش خواندن هر درس انسانی",
                    "بانک +۱۰٬۰۰۰ نکته مشاوره‌ای"
                )
            }
            ExpressiveConnectedToggleGroup(
                items = tabs.indices.toList(),
                selectedIndex = activeTab,
                onSelect = { idx, _ -> activeTab = idx },
                labelProvider = { tabs[it] },
                minItemWidth = 104.dp
            )
        }

        when (activeTab) {
            // TAB 0: Built-In Live AI Mentor + Direct Links to ALL AI Models & Official Portals
            0 -> {
                item(key = "quick_ai_prompts") {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("پرسش‌های فوری از مشاور هوشمند داخل برنامه:", style = MaterialTheme.typography.titleSmallEmphasized)
                            val quickPrompts = listOf(
                                "امروز خیلی خسته‌ام و در مدرسه هستم؛ یک برنامه ۲ ساعته نجات روز برایم بچین.",
                                "از زیر صفر چطور ریاضی و آمار دهم و دوازدهم را هم‌زمان پیش ببرم؟",
                                "برای ترمیم معدل در خرداد ۱۴۰۶ کدام دروس نهایی بیشترین جهش تراز را دارند؟",
                                "کمال‌گرایی و کندخوانی اذیتم می‌کند؛ راهکار علمی و سریع بده."
                            )
                            quickPrompts.forEach { prompt ->
                                FilledTonalButton(
                                    onClick = { onOpenBuiltInTutor(prompt) },
                                    shape = JpTokens.ButtonShape,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                items(CounselingLibrary.directAiLinks, key = { it.name }) { link ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .clickable {
                                if (link.isBuiltIn) onOpenBuiltInTutor(null) else openUrl(link.url)
                            }
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            val stackButton = maxWidth < 330.dp
                            if (stackButton) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(Color(link.badgeColorHex).copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (link.isBuiltIn) Icons.Filled.AutoAwesome else Icons.Filled.OpenInBrowser,
                                                contentDescription = link.name,
                                                tint = Color(link.badgeColorHex)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(link.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(link.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    FilledTonalButton(
                                        onClick = { if (link.isBuiltIn) onOpenBuiltInTutor(null) else openUrl(link.url) },
                                        shape = JpTokens.ButtonShape,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text(if (link.isBuiltIn) "شروع چت" else "ورود مستقیم", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color(link.badgeColorHex).copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (link.isBuiltIn) Icons.Filled.AutoAwesome else Icons.Filled.OpenInBrowser,
                                            contentDescription = link.name,
                                            tint = Color(link.badgeColorHex)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(link.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(link.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    FilledTonalButton(
                                        onClick = { if (link.isBuiltIn) onOpenBuiltInTutor(null) else openUrl(link.url) },
                                        shape = JpTokens.ButtonShape,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(if (link.isBuiltIn) "شروع چت" else "ورود مستقیم", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 1: Specialized Study Methods for EVERY Humanities Subject
            1 -> {
                items(CounselingLibrary.subjectStudyMethods, key = { it.subjectId }) { method ->
                    SubjectMethodCard(
                        method = method,
                        onAskMore = {
                            onOpenBuiltInTutor("روش دقیق مطالعه و برنامه هفته اول درس «${method.subjectTitle}» را برای سطح زیر صفر توضیح بده.")
                        }
                    )
                }
            }

            // TAB 2: +10,000 Searchable & Filterable Counseling Tips Bank
            2 -> {
                item(key = "tips_search_bar") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("جستجو در بیش از ۱۰٬۰۰۰ نکته مشاوره‌ای (مثلاً عربی، نهایی، کمال‌گرایی...)") },
                            leadingIcon = { Icon(Icons.Filled.Search, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedCategory == null,
                                    onClick = { selectedCategory = null },
                                    label = { Text("همه (${PersianUtils.toPersianDigits(CounselingLibrary.TOTAL_TIPS_CAPACITY)}+)", maxLines = 1) }
                                )
                            }
                            items(CounselingCategory.entries, key = { it.name }) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat.persianLabel, maxLines = 1) }
                                )
                            }
                        }
                    }
                }

                items(tips, key = { it.id }) { tip ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tip.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = tip.category.persianLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(tip.body, style = MaterialTheme.typography.bodySmall)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "اقدام عملی الان: ${tip.actionableStep}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }

                item(key = "load_more_tips") {
                    OutlinedButton(
                        onClick = { tipLimit += 30 },
                        shape = JpTokens.ButtonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("نمایش ۳۰ نکته جدید دیگر (بانک +۱۰٬۰۰۰ نکته)", textAlign = TextAlign.Center)
                    }
                }
            }
        }

        item(key = "couns_bottom") { Spacer(Modifier.height(84.dp)) }
    }
}
@Composable
private fun SubjectMethodCard(
    method: SubjectStudyMethod,
    onAskMore: () -> Unit
) {
    var expanded by remember(method.subjectId) { mutableStateOf(false) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(method.subjectTitle, style = MaterialTheme.typography.titleSmallEmphasized)
            Text(
                text = "${method.weightTag} • ${method.konkoorCoeff}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            if (expanded) {
                Text("نقش در نهایی: ${method.nahayiRole}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                method.zeroToHeroSteps.forEach { step ->
                    Text(step, style = MaterialTheme.typography.bodySmall)
                }
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("روش تشریحی (نهایی): ${method.descriptiveMethod}", style = MaterialTheme.typography.labelSmall)
                        Text("روش تستی (کنکور): ${method.testingMethod}", style = MaterialTheme.typography.labelSmall)
                        Text("اشتباه رایج ممنوع: ${method.commonMistakeToAvoid}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
                Button(
                    onClick = onAskMore,
                    shape = JpTokens.ButtonShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text("پرسش اختصاصی از مشاور هوشمند")
                }
            } else {
                Text(
                    "برای مشاهده گام‌های شروع از صفر، روش تشریحی و تست‌زنی ضربه بزنید",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
