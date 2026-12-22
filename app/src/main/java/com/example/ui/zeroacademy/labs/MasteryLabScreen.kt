package com.example.ui.zeroacademy.labs

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text

private fun iconForLab(tab: MasteryLabTab): ImageVector = when (tab) {
    MasteryLabTab.ARABIC_SIGHA -> Icons.Outlined.Translate
    MasteryLabTab.ARABIC_GRAMMAR -> Icons.Outlined.Balance
    MasteryLabTab.ENGLISH_GRAMMAR -> Icons.Outlined.Language
    MasteryLabTab.AROOZ_QAFIEH -> Icons.Outlined.GraphicEq
    MasteryLabTab.SAMAEE_EYE -> Icons.Outlined.Visibility
    MasteryLabTab.FAST_ECON -> Icons.Outlined.Calculate
    MasteryLabTab.PHILOSOPHY -> Icons.Outlined.Psychology
}

/**
 * ردیف آرام ورود به ۷ آزمایشگاه تعاملی و انیمیشنی برای استفاده درون GroupCard.
 */
@Composable
fun MasteryLabGroupRow(
    onOpenTab: (MasteryLabTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = MaterialTheme.colorScheme.secondary
    com.example.ui.calm.GroupRow(
        title = "آزمایشگاه شگردها و انیمیشن‌ها",
        subtitle = "صیغه و قواعد عربی، گرامر زبان، عروض، سماعی، اقتصاد سریع و فلسفه",
        icon = Icons.Outlined.AutoAwesome,
        tint = tint,
        trailingText = "۷ ابزار",
        onClick = { onOpenTab(MasteryLabTab.ARABIC_SIGHA) },
        modifier = modifier.testTag("mastery_lab_promo_card")
    )
}

/**
 * کارت آرام ورود سریع به ۷ آزمایشگاه تعاملی و انیمیشنی
 */
@Composable
fun MasteryLabPromoCard(
    onOpenTab: (MasteryLabTab) -> Unit,
    modifier: Modifier = Modifier
) {
    com.example.ui.calm.GroupCard(modifier = modifier) {
        MasteryLabGroupRow(onOpenTab = onOpenTab)
    }
}

/**
 * صفحهٔ کامل آزمایشگاه شگردها با ۷ تب انیمیشنی و تعاملی
 */
@Composable
fun MasteryLabScreen(
    initialTab: MasteryLabTab = MasteryLabTab.ARABIC_SIGHA,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mastery_lab_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "hdr") {
            BackHeader(
                title = selectedTab.title,
                subtitle = selectedTab.subtitle,
                onBack = onBack
            )
        }

        item(key = "tabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 8.dp)
                    .testTag("mastery_lab_tab_row"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MasteryLabTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    FilterChip(
                        selected = selected,
                        onClick = { selectedTab = tab },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mastery_tab_${tab.id}"),
                        leadingIcon = {
                            Icon(
                                imageVector = iconForLab(tab),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.shortTitle,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary,
                            selectedLeadingIconColor = colors.onPrimary
                        )
                    )
                }
            }
        }

        item(key = "lab_body") {
            Column(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn(tween(200)).togetherWith(fadeOut(tween(130))) },
                    label = "lab_switch"
                ) { tab ->
                    when (tab) {
                        MasteryLabTab.ARABIC_SIGHA -> ArabicSighaLab()
                        MasteryLabTab.ARABIC_GRAMMAR -> ArabicGrammarLab()
                        MasteryLabTab.ENGLISH_GRAMMAR -> EnglishGrammarLab()
                        MasteryLabTab.AROOZ_QAFIEH -> AroozQafiehLab()
                        MasteryLabTab.SAMAEE_EYE -> SamaeeEyeLab()
                        MasteryLabTab.FAST_ECON -> FastEconomicsLab()
                        MasteryLabTab.PHILOSOPHY -> PhilosophyAndLogicLab()
                    }
                }
            }
        }
    }
}
