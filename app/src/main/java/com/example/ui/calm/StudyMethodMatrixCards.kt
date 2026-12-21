package com.example.ui.calm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.calm.art.Vivid
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.reading.ArabicAwareText as Text

@Composable
private fun MatrixSubjectCardShell(
    title: String,
    subtitle: String,
    badge: String,
    tint: Color,
    tag: String,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.30f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding, vertical = 6.dp)
            .testTag(tag)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(tint.copy(alpha = 0.16f), Vivid.hueShift(tint, 24f).copy(alpha = 0.08f))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = tint
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = contrastOn(tint),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun MethodSubBlock(
    heading: String,
    tint: Color,
    isWarning: Boolean = false,
    items: List<String>
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = if (isWarning) 0.09f else 0.065f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.24f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = when {
                        isWarning -> Icons.Outlined.WarningAmber
                        heading.contains("حفظ") -> Icons.Outlined.BookmarkAdded
                        else -> Icons.Outlined.Lightbulb
                    },
                    contentDescription = heading,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = heading,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = tint
                )
            }
            items.forEach { line ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .padding(top = 7.dp, end = 8.dp)
                            .size(6.dp)
                            .background(tint.copy(alpha = 0.8f), CircleShape)
                    )
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VisualTokenRow(
    title: String,
    tokens: List<String>,
    tint: Color
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tokens.forEach { token ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = tint.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, tint.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = token,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun ArabicMethodCard(onOpenTrack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    MatrixSubjectCardShell(
        title = "عربی از منفی صفر",
        subtitle = "کل عربی را لازم نیست حفظ کنی؛ اول فقط این ۵+۲ مورد!",
        badge = "۵ حفظی + ۲ فهمیدنی",
        tint = Tone.primary,
        tag = "smm_arabic_card"
    ) {
        MethodSubBlock(
            heading = "این ۵ مورد را باید حفظ کنی (با تکرار کم)",
            tint = Tone.tertiary,
            items = listOf(
                "۱. لغات آخر هر درس + جمع مکسرهای معروف (مثل کِتاب ← کُتُب)",
                "۲. ۸ حرفِ جر (معنی‌دار و خیلی پرتکرار در ترجمه)",
                "۳. ضمایر جدا (هو/هما/هم...) و ضمایر چسبیده (ـهُ/ـها/ـکَ...)",
                "۴. ۳ نشانهٔ اسم: «الـ» اول · «تنوین» آخر · «ة» آخر",
                "۵. ۳ تغییر‌دهندهٔ زمان فعل: «سَـ» آینده · «لَم» ماضی منفی · «لَن» آینده منفی"
            )
        )
        VisualTokenRow(
            title = "۸ حرف جرِ طلایی (هر روز یک بار بخوان):",
            tokens = listOf("فی (در)", "مِن (از)", "إلی (به)", "عَلَی (بر)", "عَن (از/درباره)", "بِـ (با)", "لِـ (برای)", "کَـ (مثل)"),
            tint = Tone.primary
        )
        MethodSubBlock(
            heading = "این ۲ مورد فهمیدنی است (طوطی‌وار حفظ نکن!)",
            tint = Tone.primary,
            items = listOf(
                "۱۴ صیغه: فقط الگوی اول و آخر فعل را با چشمت بشناس، نه حفظ خشکِ پشت‌سرهم.",
                "تفاوت مضاف‌الیه و صفت: در فارسی با یک کلمهٔ «تر» یا «و» راحت جدا می‌شوند."
            )
        )
        MethodSubBlock(
            heading = "اولِ کار اصلاً سراغ این‌ها نرو",
            tint = colors.error,
            isWarning = true,
            items = listOf(
                "استثناهای ریز، نواسخِ پیچیده و اعراب‌های سخت را بگذار برای وقتی که همین ۵+۲ تا جا افتاد."
            )
        )
        MatrixActionButton(
            label = "باز کردن درس عربی از منفی صفر",
            icon = Icons.Outlined.AutoAwesome,
            tint = Tone.primary,
            tag = "smm_open_arabic",
            onClick = onOpenTrack
        )
    }
}

@Composable
internal fun LiteraryArraysCard(onOpenTrack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val steps = listOf(
        Triple("۱", "تشبیه", "دو چیز را مثل هم می‌کند — مثل: «چهره‌اش مثل ماه است»"),
        Triple("۲", "تضاد", "دو کلمهٔ برعکس کنار هم — مثل: «شب و روز»، «سیاه و سفید»"),
        Triple("۳", "مراعات نظیر", "کلمه‌هایی از یک خانواده — مثل: «گل، باغبان، باران»"),
        Triple("۴", "تشخیص", "کارِ آدم دادن به چیز بی‌جان — مثل: «آسمان گریه کرد»"),
        Triple("۵", "استعاره", "تشبیهی که یک طرفش حذف شده — مثل: «خورشید خندید» (یعنی معشوق)"),
        Triple("۶", "کنایه", "جمله‌ای با معنیِ پنهان — مثل: «دستش بسته است» (یعنی نمی‌تواند)")
    )
    MatrixSubjectCardShell(
        title = "آرایه‌های ادبی (پله‌به‌پله)",
        subtitle = "اگر همه را یک‌جا بخوانی قاطی می‌کنی؛ فقط به همین ترتیب ۶ پله جلو برو.",
        badge = "روزی ۵ بیت تمرین",
        tint = Tone.secondary,
        tag = "smm_arrays_card"
    ) {
        Column(Modifier.fillMaxWidth()) {
            steps.forEachIndexed { idx, (num, name, example) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(34.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(Tone.secondary.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = num,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Tone.secondary
                            )
                        }
                        if (idx < steps.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .weight(1f)
                                    .background(Tone.secondary.copy(alpha = 0.25f))
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = if (idx < steps.lastIndex) 10.dp else 2.dp)
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Text(
                            text = example,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
        MatrixActionButton(
            label = "تمرین علوم و فنون از منفی صفر",
            icon = Icons.Outlined.AutoAwesome,
            tint = Tone.secondary,
            tag = "smm_open_fonoon",
            onClick = onOpenTrack
        )
    }
}

@Composable
internal fun AroozMethodCard(onOpenTrack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val successColor = CalmSuccess
    val meters = listOf(
        "فَعولُن" to listOf(false, true, true),
        "فاعِلاتُن" to listOf(true, false, true, true),
        "مُستَفعِلُن" to listOf(true, true, false, true),
        "مَفاعیلُن" to listOf(false, true, true, true),
        "مُفتَعِلُن" to listOf(true, false, false, true)
    )
    MatrixSubjectCardShell(
        title = "عروض (وزن شعر)",
        subtitle = "حفظی نیست! دقیقاً مثل گوش دادن به ریتمِ یک آهنگ و دست زدنه.",
        badge = "۱۰۰٪ تمرینی و ریتمی",
        tint = successColor,
        tag = "smm_arooz_card"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Tone.primary.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, Tone.primary.copy(alpha = 0.25f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("U  کوتاه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Tone.primary)
                    Text("یک حرف + مصوت کوتاه (مثل «بِـ»، «دَ»)", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = successColor.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, successColor.copy(alpha = 0.28f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("—  بلند", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = successColor)
                    Text("۲ حرف یا مصوت کشیده (مثل «با»، «دَر»)", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.GraphicEq, contentDescription = null, tint = successColor, modifier = Modifier.size(16.dp))
                Text(
                    text = "۵ ریتم (رکن) پایه که بیشتر شعرها با آن ساخته می‌شوند:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
            }
            meters.forEach { (meter, pattern) ->
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = colors.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = meter,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            pattern.forEach { isLong ->
                                Box(
                                    modifier = Modifier
                                        .width(if (isLong) 24.dp else 10.dp)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if (isLong) successColor else Tone.primary)
                                )
                            }
                        }
                    }
                }
            }
        }

        MatrixActionButton(
            label = "باز کردن عروض و قافیه از منفی صفر",
            icon = Icons.Outlined.GraphicEq,
            tint = successColor,
            tag = "smm_open_arooz",
            onClick = onOpenTrack
        )
    }
}

@Composable
internal fun EnglishFinalMethodCard(onOpenTrack: () -> Unit) {
    val successColor = CalmSuccess
    MatrixSubjectCardShell(
        title = "انگلیسی برای امتحان نهایی",
        subtitle = "تمرکز فقط روی چیزهایی که دقیقاً توی برگهٔ نهایی سؤال می‌آید.",
        badge = "مسیر سریع نمره",
        tint = Tone.primary,
        tag = "smm_english_card"
    ) {
        MethodSubBlock(
            heading = "حفظی (با نوشتنِ چندباره در دفتر)",
            tint = Tone.tertiary,
            items = listOf(
                "لغات کلیدی و املای دقیق کلماتِ خود کتاب درسی",
                "شکل سوم افعال بی‌قاعدهٔ پرتکرار (مثل go / went / gone)",
                "یک قالب سادهٔ ۴ جمله‌ای برای بخش Writing که فقط کلماتش عوض می‌شود"
            )
        )
        MethodSubBlock(
            heading = "فهمیدنی (الگو را بفهم، نترس!)",
            tint = Tone.primary,
            items = listOf(
                "زمان‌های پایه (حال ساده، گذشته، آینده)",
                "مجهول (passive)، ضمایر موصولی (who / which) و شرطی نوع ۱ و ۲"
            )
        )
        MethodSubBlock(
            heading = "تمرینی (مهم‌ترین رازِ امتحان نهایی)",
            tint = successColor,
            items = listOf(
                "فقط سؤالات امتحان نهایی ۳ تا ۵ سال اخیر را حل کن — سبک سؤال‌ها دقیقاً تکرار می‌شوند."
            )
        )
        MatrixActionButton(
            label = "شروع انگلیسی از منفی صفر",
            icon = Icons.Outlined.AutoAwesome,
            tint = Tone.primary,
            tag = "smm_open_english",
            onClick = onOpenTrack
        )
    }
}

@Composable
internal fun LogicMethodCard(onOpenTrack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val successColor = CalmSuccess
    val propositions = listOf(
        "همهٔ ... است" to "موجبهٔ کلی",
        "همهٔ ... نیست (هیچ)" to "سالبهٔ کلی",
        "بعضی ... است" to "موجبهٔ جزئی",
        "بعضی ... نیست" to "سالبهٔ جزئی"
    )
    MatrixSubjectCardShell(
        title = "منطق (قوانین فکر کردن)",
        subtitle = "۷۰٪ فهمیدنی + ۳۰٪ تمرینی؛ تقریباً هیچ صفحه‌ای را نباید حفظ کنی!",
        badge = "۷۰٪ فهم · ۳۰٪ تمرین",
        tint = Tone.tertiary,
        tag = "smm_logic_card"
    ) {
        // نوار نسبت گرافیکی ۷۰ / ۳۰
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .clip(RoundedCornerShape(13.dp))
        ) {
            Box(
                modifier = Modifier
                    .weight(0.7f)
                    .fillMaxHeight()
                    .background(Tone.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("۷۰٪ فهمیدنی", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = contrastOn(Tone.primary))
            }
            Box(
                modifier = Modifier
                    .weight(0.3f)
                    .fillMaxHeight()
                    .background(successColor),
                contentAlignment = Alignment.Center
            ) {
                Text("۳۰٪ تمرین", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = contrastOn(successColor))
            }
        }

        Text(
            text = "۴ نوع قضیه (با این ۴ الگو همهٔ جمله‌های منطق حل می‌شوند):",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            propositions.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { (pattern, name) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Tone.tertiary.copy(alpha = 0.09f),
                            border = BorderStroke(1.dp, Tone.tertiary.copy(alpha = 0.24f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(pattern, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
                                Text(name, style = MaterialTheme.typography.labelSmall, color = Tone.tertiary)
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "نسبت‌های چهارگانه با تصویر دایره‌ای (حفظ نکن، فقط ببین!):",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VennRelationCard("تساوی", "دقیقاً روی هم", RelationType.EQUAL, Tone.primary, Modifier.weight(1f))
                VennRelationCard("تباین", "کاملاً جدا از هم", RelationType.DISJOINT, colors.error, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VennRelationCard("مطلق", "یکی توی دلِ دیگری", RelationType.SUBSET, successColor, Modifier.weight(1f))
                VennRelationCard("من‌وجه", "کمی مشترک دارند", RelationType.OVERLAP, Tone.tertiary, Modifier.weight(1f))
            }
        }

        Text(
            text = "نکتهٔ مغالطه‌ها: هر مغالطه را با یک مثال روزمره و خنده‌دار توی ذهنت نگه دار، خودش یادت می‌ماند.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
        MatrixActionButton(
            label = "باز کردن منطق و فلسفه از منفی صفر",
            icon = Icons.Outlined.Lightbulb,
            tint = Tone.tertiary,
            tag = "smm_open_logic",
            onClick = onOpenTrack
        )
    }
}

private enum class RelationType { EQUAL, DISJOINT, SUBSET, OVERLAP }

@Composable
private fun VennRelationCard(
    title: String,
    caption: String,
    type: RelationType,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val secondaryTint = Vivid.hueShift(tint, 48f)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.24f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                val cy = size.height / 2f
                val cx = size.width / 2f
                val r = minOf(size.height * 0.40f, size.width * 0.24f)
                when (type) {
                    RelationType.EQUAL -> {
                        drawCircle(tint.copy(alpha = 0.20f), r, Offset(cx, cy))
                        drawCircle(tint, r, Offset(cx, cy), style = Stroke(3f))
                        drawCircle(secondaryTint, r * 0.80f, Offset(cx, cy), style = Stroke(2.5f))
                    }
                    RelationType.DISJOINT -> {
                        drawCircle(tint.copy(alpha = 0.18f), r * 0.90f, Offset(cx - r * 1.15f, cy))
                        drawCircle(tint, r * 0.90f, Offset(cx - r * 1.15f, cy), style = Stroke(3f))
                        drawCircle(secondaryTint.copy(alpha = 0.18f), r * 0.90f, Offset(cx + r * 1.15f, cy))
                        drawCircle(secondaryTint, r * 0.90f, Offset(cx + r * 1.15f, cy), style = Stroke(3f))
                    }
                    RelationType.SUBSET -> {
                        drawCircle(tint.copy(alpha = 0.15f), r * 1.05f, Offset(cx, cy))
                        drawCircle(tint, r * 1.05f, Offset(cx, cy), style = Stroke(3f))
                        drawCircle(secondaryTint.copy(alpha = 0.28f), r * 0.56f, Offset(cx + r * 0.18f, cy))
                        drawCircle(secondaryTint, r * 0.56f, Offset(cx + r * 0.18f, cy), style = Stroke(2.5f))
                    }
                    RelationType.OVERLAP -> {
                        drawCircle(tint.copy(alpha = 0.20f), r * 0.95f, Offset(cx - r * 0.52f, cy))
                        drawCircle(tint, r * 0.95f, Offset(cx - r * 0.52f, cy), style = Stroke(3f))
                        drawCircle(secondaryTint.copy(alpha = 0.20f), r * 0.95f, Offset(cx + r * 0.52f, cy))
                        drawCircle(secondaryTint, r * 0.95f, Offset(cx + r * 0.52f, cy), style = Stroke(3f))
                    }
                }
            }
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
            Text(caption, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
internal fun PhilosophyMethodCard(
    onOpenTrack: () -> Unit,
    onOpenMindMap: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val pairs = listOf(
        "سؤال اصلی هر درس" to "قبل از حفظ‌کردن، ببین این درس دقیقاً جوابِ کدام «چرا» است.",
        "نام فیلسوف / مکتب" to "این بخش فقط با کدینگ و جدولِ خلاصه حفظ می‌شود (نه پاراگراف طولانی!).",
        "حرفِ اصلی فیلسوف" to "مثل یک دوست در یک جملهٔ خودمونی بگو: «حرفش این بود که...»"
    )
    MatrixSubjectCardShell(
        title = "فلسفه (روش ۲ سؤالی)",
        subtitle = "خط‌به‌خط حفظ نکن! اول دو سؤال بپرس: «بحث سر چیه؟» و «هرکی چی گفته؟»",
        badge = "کلیدواژه + جملهٔ ساده",
        tint = Tone.secondary,
        tag = "smm_philosophy_card"
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceContainerLow,
            border = BorderStroke(1.dp, Tone.secondary.copy(alpha = 0.26f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Tone.secondary.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text("بخش درس", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = Tone.secondary, modifier = Modifier.weight(0.38f))
                    Text("دقیقاً باهاش چیکار کنی؟", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = Tone.secondary, modifier = Modifier.weight(0.62f))
                }
                pairs.forEachIndexed { idx, (left, right) ->
                    if (idx > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Tone.secondary.copy(alpha = 0.18f)))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(left, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.onSurface, modifier = Modifier.weight(0.38f))
                        Spacer(Modifier.width(8.dp))
                        Text(right, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(0.62f))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) {
                MatrixActionButton(
                    label = "درس فلسفه",
                    icon = Icons.Outlined.AutoAwesome,
                    tint = Tone.secondary,
                    tag = "smm_open_philosophy",
                    onClick = onOpenTrack
                )
            }
            Box(Modifier.weight(1f)) {
                MatrixActionButton(
                    label = "کدینگ و مایند مپ",
                    icon = Icons.Outlined.Map,
                    tint = Tone.primary,
                    tag = "smm_open_phil_mindmap",
                    onClick = onOpenMindMap
                )
            }
        }
    }
}
