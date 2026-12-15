package com.example.ui.learn

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.reading.ProvideFigureFont

/*
 * «شگرد حفظ فعل مضارع» (افزوده؛ متن تأییدشدهٔ کاربر ۲۰۲۶-۱۲-۱۴ «اینا رو بصورت گرافیکی تو برنامه بیار کامل»).
 * فقط روی درس «پایه از صفر ۸: فعل مضارع» و درس ۱ عربی دهم (مرور ۱۴ صیغه). تاشو و پیش‌فرض بسته؛ تا باز نشود چیزی ساخته نمی‌شود.
 * همهٔ شکل‌ها برداری (Canvas)، بی ایموجی، بی‌حرکت (باز/بسته شدن آنی، پس «کاهش حرکت» خودبه‌خود رعایت می‌شود)، متن ≥ ۱۴sp.
 * رنگ حرف اول/پایان روی کلمهٔ عربی با همان روش iconfix: کلمه یک بار شکل می‌گیرد و با برش رنگ می‌شود (پیوستگی حروف نمی‌شکند).
 */

internal object MozareTrick {
    val lessonIds = setOf("arabic0-00-paye-08-mozare", "ar1406-01-word-types-sigha")
    const val HOME_LESSON = "arabic0-00-paye-08-mozare"
    const val STEM = "ذْهَب"
    fun appliesTo(id: String) = id in lessonIds
}

internal class TrickColors(
    val prefix: Color, val onPrefix: Color, val prefixTint: Color,
    val ending: Color, val onEnding: Color, val endingTint: Color,
    val middle: Color, val onMiddle: Color, val dark: Boolean
)

@Composable
internal fun trickColors(): TrickColors {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return remember(dark) {
        if (dark) TrickColors(
            prefix = Color(0xFFFBBF24), onPrefix = Color(0xFF1A1300), prefixTint = Color(0xFF3D2E05),
            ending = Color(0xFF34D399), onEnding = Color(0xFF00241A), endingTint = Color(0xFF0B3A2C),
            middle = Color(0xFF4B5563), onMiddle = Color(0xFFFFFFFF), dark = true
        ) else TrickColors(
            prefix = Color(0xFFB45309), onPrefix = Color(0xFFFFFFFF), prefixTint = Color(0xFFFEF3C7),
            ending = Color(0xFF047857), onEnding = Color(0xFFFFFFFF), endingTint = Color(0xFFD1FAE5),
            middle = Color(0xFFD1D5DB), onMiddle = Color(0xFF111827), dark = false
        )
    }
}

private val body @Composable get() = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl)
private val bodySmall @Composable get() = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl)
private val head @Composable get() = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)

// ───────────────────────── کارت اصلی ─────────────────────────

/** دکمهٔ تاشوی «شگرد» روی درس؛ برای درس‌های دیگر هیچ. */
@Composable
fun MozareTrickCard(lessonId: String, modifier: Modifier = Modifier, initiallyOpen: Boolean = false) {
    if (!MozareTrick.appliesTo(lessonId)) return
    val ctx = LocalContext.current
    remember { MozareDrillStore.init(ctx) }
    var open by rememberSaveable(lessonId) {
        val once = MozareDrillStore.openTrickOnce
        MozareDrillStore.openTrickOnce = false
        mutableStateOf(initiallyOpen || once)
    }
    val c = MaterialTheme.colorScheme
    val tc = trickColors()
    val due = MozareDrillStore.isReviewDue()
    Column(
        modifier.fillMaxWidth().padding(vertical = 6.dp)
            .clip(RoundedCornerShape(Radius.l))
            .background(c.surfaceContainerLow)
            .border(2.dp, tc.prefix, RoundedCornerShape(Radius.l))
            .testTag("mozare_trick_card")
    ) {
        Row(
            Modifier.fillMaxWidth()
                .clickable(role = Role.Button, onClickLabel = if (open) "بستن" else "باز کردن") { open = !open }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("mozare_trick_toggle"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(tc.prefix), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = tc.onPrefix, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                FigText("شگرد حفظ فعل مضارع", style = head, color = c.onSurface)
                FigText(
                    if (open) "برای بستن بزن" else "با شکل: فرمول، ۴ حرف اول، ۵ پایان، دام‌ها، جدول، روش یادگیری",
                    style = bodySmall, color = c.onSurfaceVariant
                )
                if (due) ReviewBadge(Modifier.padding(top = 4.dp))
            }
            Icon(
                if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null, tint = c.onSurfaceVariant
            )
        }
        if (open) {
            ProvideFigureFont {
                Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 14.dp)) {
                    MozareTrickBody()
                }
            }
        }
    }
}

@Composable
internal fun ReviewBadge(modifier: Modifier = Modifier) {
    val tc = trickColors()
    Row(
        modifier.clip(RoundedCornerShape(Radius.xs)).background(tc.ending).padding(horizontal = 8.dp, vertical = 2.dp)
            .testTag("mozare_review_badge"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.EventRepeat, contentDescription = null, tint = tc.onEnding, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        FigText("مرور امروز", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = tc.onEnding)
    }
}

/** بدنهٔ شگرد: شش بخش متن تأییدشده + تمرین تسلط. */
@Composable
internal fun MozareTrickBody() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionFormula()
        SectionPrefixes()
        SectionEndings()
        SectionTraps()
        SectionTable()
        SectionMethod()
        MozareDrillSection()
    }
}

@Composable
private fun SectionTitle(text: String, tag: String) {
    val c = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().testTag(tag)) {
        Box(Modifier.width(4.dp).height(28.dp).background(c.primary))
        Spacer(Modifier.width(8.dp))
        // RLM پس از «.»: «۲. ۴ حرف اول» در RTL به «۴ .۲» جابه‌جا نشود
        FigText(text.replaceFirst(". ", ".\u200F "), style = head, color = c.onSurface)
    }
}

// ───────────────────────── ۱. فرمول ─────────────────────────

@Composable
private fun SectionFormula() {
    val c = MaterialTheme.colorScheme
    val tc = trickColors()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("۱. فرمول یک خطی", "mozare_sec_formula")
        FigText("حرف اول + ذْهَب + پایان.", style = body, color = c.onSurface)
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            LegoBlock("حرف اول", tc.prefix, tc.onPrefix, Modifier.weight(1f).fillMaxHeight())
            PlusSign()
            LegoBlock(MozareTrick.STEM, tc.middle, tc.onMiddle, Modifier.weight(1f).fillMaxHeight(), arabic = true)
            PlusSign()
            LegoBlock("پایان", tc.ending, tc.onEnding, Modifier.weight(1f).fillMaxHeight())
        }
        // زیر دو سر: گزینه‌های هر سر (از بخش ۲ و ۳ همین متن)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            FigText("أ ن ی ت", style = body.copy(fontWeight = FontWeight.Bold), color = tc.prefix,
                textAlign = TextAlign.Center, modifier = Modifier.weight(1f), arabic = true)
            Spacer(Modifier.width(20.dp))
            FigText("همیشه همان", style = bodySmall, color = c.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(20.dp))
            FigText("ـُ ـینَ ـانِ ـونَ ـْنَ", style = body.copy(fontWeight = FontWeight.Bold), color = tc.ending,
                textAlign = TextAlign.Center, modifier = Modifier.weight(1f), arabic = true)
        }
        FigText("مثل لگو: وسط همیشه همان است، فقط دو سر عوض می‌شود.", style = body, color = c.onSurface)
    }
}

@Composable
private fun PlusSign() {
    Text("+", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center, modifier = Modifier.width(20.dp))
}

/** قطعهٔ لگو: مستطیل گرد با دو برجستگی بالایش. */
@Composable
private fun LegoBlock(label: String, fill: Color, on: Color, modifier: Modifier = Modifier, arabic: Boolean = false) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.fillMaxWidth().height(8.dp)) {
            val sw = size.width * 0.18f
            val y = 0f
            for (x in listOf(size.width * 0.28f, size.width * 0.72f)) {
                drawRoundRect(fill, topLeft = Offset(x - sw / 2f, y), size = Size(sw, size.height + 2f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx(), 3.dp.toPx()))
            }
        }
        Box(
            Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(min = 56.dp)
                .clip(RoundedCornerShape(Radius.xs)).background(fill).padding(horizontal = 4.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            FigText(label, style = if (arabic) MaterialTheme.typography.headlineSmall else head, color = on,
                textAlign = TextAlign.Center, arabic = arabic)
        }
    }
}

// ───────────────────────── ۲. چهار حرف اول ─────────────────────────

private class PrefixTile(val letter: String, val word: String?, val who: String, val scene: @Composable () -> Unit)

@Composable
private fun SectionPrefixes() {
    val c = MaterialTheme.colorScheme
    val tc = trickColors()
    val tiles = listOf(
        PrefixTile("أ", "أَذْهَبُ", "أ = من") { PeopleScene(listOf(0, 1), SceneMode.SELF, desc = "من: زن یا مرد، دست روی سینه") },
        PrefixTile("ن", "نَذْهَبُ", "ن = ما (ن مثل «نَحنُ»)") { PeopleScene(listOf(0, 1, 0), SceneMode.SELF, desc = "ما: چند نفر، دست روی سینه") },
        PrefixTile("ی", null, "ی = بقیهٔ غائب‌ها (هُوَ، هُما مذکر، هُمْ، هُنَّ)") {
            PeopleScene(listOf(0, 0, 1), SceneMode.AWAY, desc = "غائب‌ها: اینجا نیستند")
        },
        PrefixTile("ت", null, "ت = تو و شما (همهٔ مخاطب‌ها) + زن غائب (هِیَ، هُما مؤنث)") {
            // دو صحنه زیر هم تا در کاشی باریک (۳۲۰dp) هیچ‌کدام کوچک نشود
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PeopleScene(listOf(0, 1), SceneMode.YOU, desc = "تو و شما: روبرو")
                PeopleScene(listOf(1), SceneMode.AWAY, desc = "زن غائب: اینجا نیست")
            }
        }
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("۲. ۴ حرف اول — رمز «أَنَیْت»", "mozare_sec_prefix")
        // رمز «أَنَیْت»: چهار کاشی به ترتیب أ ن ی ت (راست‌به‌چپ)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            listOf("أ", "ن", "ی", "ت").forEach { l ->
                Box(Modifier.padding(horizontal = 3.dp).size(46.dp).clip(RoundedCornerShape(Radius.xs)).background(tc.prefix),
                    contentAlignment = Alignment.Center) {
                    FigText(l, style = MaterialTheme.typography.headlineSmall, color = tc.onPrefix, arabic = true)
                }
            }
            Spacer(Modifier.width(10.dp))
            FigText("= أَنَیْت", style = MaterialTheme.typography.headlineSmall, color = tc.prefix, arabic = true)
        }
        for (row in tiles.chunked(2)) {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { t ->
                    Column(
                        Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(Radius.m)).background(tc.prefixTint)
                            .border(2.dp, tc.prefix, RoundedCornerShape(Radius.m)).padding(8.dp)
                            .semantics(mergeDescendants = true) {},
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(40.dp).clip(CircleShape).background(tc.prefix), contentAlignment = Alignment.Center) {
                                FigText(t.letter, style = MaterialTheme.typography.headlineSmall, color = tc.onPrefix, arabic = true)
                            }
                            Spacer(Modifier.width(8.dp))
                            if (t.word != null) {
                                TwoToneArabic(t.word, sighaColorRanges(t.word, MozareTrick.STEM).take(1), emptyList(),
                                    c.onSurface, tc.prefix, tc.ending, MaterialTheme.typography.titleLarge)
                            }
                        }
                        t.scene()
                        FigText(t.who, style = bodySmall, color = c.onSurface)
                    }
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.tertiaryContainer).padding(12.dp)
        ) {
            FigText("رمز ت: «ت یعنی تو، یا خانمی که اینجا نیست».", style = body.copy(fontWeight = FontWeight.SemiBold), color = c.onTertiaryContainer)
        }
    }
}

// ───────────────────────── ۳. پنج پایان ─────────────────────────

private class EndingChip(val ending: String, val meaning: String, val mnemonic: String?, val count: String, val scene: @Composable () -> Unit)

@Composable
private fun SectionEndings() {
    val c = MaterialTheme.colorScheme
    val tc = trickColors()
    val chips = listOf(
        EndingChip("ـُ", "یک نفر، یا «ما»", null, "۱") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PeopleScene(listOf(0), SceneMode.PLAIN, desc = "یک مرد")
                FigText("یا", style = bodySmall, color = c.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp))
                PeopleScene(listOf(1), SceneMode.PLAIN, desc = "یک زن")
                FigText("یا", style = bodySmall, color = c.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp))
                PeopleScene(listOf(0, 1, 0), SceneMode.SELF, desc = "ما")
            }
        },
        EndingChip("ـینَ", "فقط «أنتِ»", "ی مثل زینب", "۱") { PeopleScene(listOf(1), SceneMode.YOU, desc = "یک زن روبرو") },
        EndingChip("ـانِ", "هر دو نفری، مرد یا زن", "الف مثل عدد ۲ خوابیده", "۲") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PeopleScene(listOf(0, 0), SceneMode.PLAIN, desc = "دو مرد")
                FigText("یا", style = bodySmall, color = c.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp))
                PeopleScene(listOf(1, 1), SceneMode.PLAIN, desc = "دو زن")
            }
        },
        EndingChip("ـونَ", "جمع مردها", "و مثل ولد", "جمع") { PeopleScene(listOf(0, 0, 0), SceneMode.PLAIN, desc = "چند مرد") },
        EndingChip("ـْنَ", "جمع زن‌ها", "ن مثل نساء", "جمع") { PeopleScene(listOf(1, 1, 1), SceneMode.PLAIN, desc = "چند زن") },
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("۳. ۵ پایان — هر حرف یک آدم", "mozare_sec_endings")
        chips.forEach { e ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.surface)
                    .border(2.dp, tc.ending, RoundedCornerShape(Radius.m)).padding(8.dp)
                    .semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.widthIn(min = 64.dp).clip(RoundedCornerShape(Radius.xs)).background(tc.ending).padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center) {
                        FigText(e.ending, style = MaterialTheme.typography.headlineSmall, color = tc.onEnding, arabic = true)
                    }
                    FigText(e.count, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = c.onSurfaceVariant)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FigText(e.meaning, style = body.copy(fontWeight = FontWeight.SemiBold), color = c.onSurface)
                    e.scene()
                    if (e.mnemonic != null) {
                        FigText(e.mnemonic, style = bodySmall.copy(fontWeight = FontWeight.SemiBold), color = tc.onEnding,
                            modifier = Modifier.clip(RoundedCornerShape(Radius.xs)).background(tc.ending).padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
            }
        }
    }
}

// ───────────────────────── ۴. دام‌ها ─────────────────────────

private class TrapSide(val pronoun: String, val people: List<Int>, val mode: SceneMode, val desc: String, val word: String? = null)

@Composable
private fun SectionTraps() {
    val c = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("۴. دام‌ها", "mozare_sec_traps")
        TrapCard("تَذْهَبُ", listOf(
            TrapSide("أنتَ", listOf(0), SceneMode.YOU, "یک مرد روبرو"),
            TrapSide("هِیَ", listOf(1), SceneMode.AWAY, "یک زن غائب")
        ), sameShape = true)
        TrapCard("تَذْهَبانِ", listOf(
            TrapSide("أنتُما", listOf(0, 1), SceneMode.YOU, "دو نفر روبرو"),
            TrapSide("هُما (دو زن غائب)", listOf(1, 1), SceneMode.AWAY, "دو زن غائب")
        ), sameShape = true)
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.tertiaryContainer).padding(12.dp)
        ) {
            FigText("راه فرق: از فاعل یا ضمیر جمله بفهم.", style = body.copy(fontWeight = FontWeight.SemiBold), color = c.onTertiaryContainer)
        }
        TrapCard(null, listOf(
            TrapSide("أنتُنَّ", listOf(1, 1, 1), SceneMode.YOU, "چند زن روبرو", word = "تَذْهَبْنَ"),
            TrapSide("هُنَّ", listOf(1, 1, 1), SceneMode.AWAY, "چند زن غائب", word = "یَذْهَبْنَ")
        ), sameShape = false)
        FigText("دام سوم: تَذْهَبْنَ (أنتُنَّ) و یَذْهَبْنَ (هُنَّ) فقط در حرف اول فرق دارند: ت روبرو، ی غائب.", style = body, color = c.onSurface)
    }
}

@Composable
private fun TrapCard(shared: String?, sides: List<TrapSide>, sameShape: Boolean) {
    val c = MaterialTheme.colorScheme
    val tc = trickColors()
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.errorContainer.copy(alpha = if (tc.dark) 0.35f else 0.45f))
            .border(2.dp, c.error, RoundedCornerShape(Radius.m)).padding(8.dp)
            .testTag(if (sameShape) "mozare_trap_same" else "mozare_trap_diff"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (shared != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TwoToneArabic(shared, sighaColorRanges(shared, MozareTrick.STEM).take(1), sighaColorRanges(shared, MozareTrick.STEM).drop(1),
                    c.onSurface, tc.prefix, tc.ending, MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.width(8.dp))
                FigText("= یک شکل، دو معنا", style = bodySmall, color = c.onSurfaceVariant)
            }
        }
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            sides.forEach { s ->
                Column(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(Radius.s)).background(c.surface).padding(6.dp)
                        .semantics(mergeDescendants = true) {},
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (s.word != null) {
                        TwoToneArabic(s.word, sighaColorRanges(s.word, MozareTrick.STEM).take(1), emptyList(),
                            c.onSurface, tc.prefix, tc.ending, MaterialTheme.typography.titleLarge)
                    }
                    PeopleScene(s.people, s.mode, desc = s.desc)
                    FigText(s.pronoun, style = body.copy(fontWeight = FontWeight.Bold), color = c.onSurface, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

// ───────────────────────── ۵. کدینگ جدولی ─────────────────────────

private class CodeRow(val label: String, val gender: Int, val codes: List<String>)

private val codeRows = listOf(
    CodeRow("غائب مرد", 0, listOf("یـُ", "یـانِ", "یـونَ")),
    CodeRow("غائب زن", 1, listOf("تـُ", "تـانِ", "یـْنَ")),
    CodeRow("مخاطب مرد", 0, listOf("تـُ", "تـانِ", "تـونَ")),
    CodeRow("مخاطب زن", 1, listOf("تـینَ", "تـانِ", "تـْنَ")),
)

@Composable
private fun SectionTable() {
    val c = MaterialTheme.colorScheme
    val tc = trickColors()
    // ۰ = جدول کامل، ۱ = جدول خالی (خودت پر کن)، ۲ = چک شده
    var mode by rememberSaveable { mutableStateOf(0) }
    val hidden = mode == 1
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("۵. کدینگ جدولی", "mozare_sec_table")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TrickButton("جدول کامل", selected = mode != 1, tag = "mozare_table_full") { mode = 0 }
            TrickButton("جدول خالی", selected = mode == 1, tag = "mozare_table_blank") { mode = 1 }
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.surface)
                .border(2.dp, c.outline, RoundedCornerShape(Radius.m)).padding(6.dp)
                .testTag("mozare_code_table")
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1.25f))
                listOf("یک نفر", "دو نفر", "جمع").forEachIndexed { i, h ->
                    FigText(h, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (i == 1) tc.onEnding else c.onSurface, textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).then(if (i == 1) Modifier.clip(RoundedCornerShape(topStart = Radius.xs, topEnd = Radius.xs)).background(tc.ending) else Modifier).padding(vertical = 4.dp))
                }
            }
            codeRows.forEachIndexed { r, row ->
                if (r == 2) Box(Modifier.fillMaxWidth().height(2.dp).background(c.outlineVariant))
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1.25f).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        PeopleScene(listOf(row.gender), SceneMode.PLAIN, height = 30.dp, desc = if (row.gender == 0) "مرد" else "زن")
                        Spacer(Modifier.width(2.dp))
                        FigText(row.label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = if (row.gender == 0) ManBlueText() else WomanPinkText())
                    }
                    row.codes.forEachIndexed { i, code ->
                        Box(
                            Modifier.weight(1f).fillMaxHeight().then(if (i == 1) Modifier.background(tc.endingTint) else Modifier),
                            contentAlignment = Alignment.Center
                        ) {
                            if (hidden) FigText("؟", style = MaterialTheme.typography.titleLarge, color = c.onSurfaceVariant)
                            else CodeWord(code, MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(c.outlineVariant))
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                PeopleScene(listOf(0, 1), SceneMode.SELF, height = 30.dp, desc = "زن یا مرد")
                Spacer(Modifier.width(4.dp))
                FigText("متکلم:", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = c.onSurface)
                Spacer(Modifier.width(8.dp))
                if (hidden) FigText("؟ · ؟", style = MaterialTheme.typography.titleLarge, color = c.onSurfaceVariant)
                else Row(verticalAlignment = Alignment.CenterVertically) {
                    CodeWord("أـُ", MaterialTheme.typography.titleLarge)
                    FigText(" (من) · ", style = bodySmall, color = c.onSurfaceVariant)
                    CodeWord("نـُ", MaterialTheme.typography.titleLarge)
                    FigText(" (ما)", style = bodySmall, color = c.onSurfaceVariant)
                }
            }
        }
        if (mode == 1) {
            FigText("از حافظه بنویس (جدول خالی پر کن، بعد چک کن)", style = body, color = c.onSurface)
            TrickButton("چک کن", selected = true, tag = "mozare_table_check") { mode = 2 }
        }
        FigText("ستون وسط (دو نفر) همیشه «انِ» است.", style = body.copy(fontWeight = FontWeight.SemiBold), color = c.onSurface,
            modifier = Modifier.clip(RoundedCornerShape(Radius.xs)).background(tc.endingTint).padding(horizontal = 8.dp, vertical = 4.dp))
    }
}

@Composable private fun ManBlueText(): Color = if (trickColors().dark) Color(0xFF90CDF4) else ManBlue
@Composable private fun WomanPinkText(): Color = if (trickColors().dark) Color(0xFFF9A8C9) else WomanPink

@Composable
internal fun TrickButton(label: String, selected: Boolean, tag: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(Radius.s))
            .background(if (selected) c.primary else c.surfaceContainerHigh)
            .border(2.dp, if (selected) c.primary else c.outline, RoundedCornerShape(Radius.s))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        FigText(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) c.onPrimary else c.onSurface)
    }
}

/** کد جدول (مثل «تـانِ»): حرف اول رنگ حرف اول، کشیده جوهر، پایان رنگ پایان؛ یک کلمه، یک بار شکل‌گیری. */
@Composable
internal fun CodeWord(code: String, style: TextStyle, modifier: Modifier = Modifier) {
    val tc = trickColors()
    val (p, e) = remember(code) { codeRanges(code) }
    TwoToneArabic(code, p, e, MaterialTheme.colorScheme.onSurface, tc.prefix, tc.ending, style, modifier)
}

/** بازه‌های حرف اول و پایانِ یک کد «حرف + ـ + پایان». */
internal fun codeRanges(code: String): Pair<List<IntRange>, List<IntRange>> {
    val t = code.indexOf('ـ')
    if (t <= 0) return emptyList<IntRange>() to emptyList()
    return listOf(0 until t) to (if (t + 1 < code.length) listOf((t + 1) until code.length) else emptyList())
}

// ───────────────────────── ۶. روش یادگیری ─────────────────────────

@Composable
private fun SectionMethod() {
    val c = MaterialTheme.colorScheme
    val steps: List<Pair<ImageVector, String>> = listOf(
        Icons.Outlined.PanTool to "با دست بگو",
        Icons.Outlined.Edit to "از حافظه بنویس (جدول خالی پر کن، بعد چک کن)",
        Icons.Outlined.EventRepeat to "فاصله‌دار مرور کن (امروز، فردا، ۳ روز بعد، یک هفته بعد)",
        Icons.Outlined.Autorenew to "با فعل دیگر امتحان کن",
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("۶. روش یادگیری", "mozare_sec_method")
        steps.forEachIndexed { i, (icon, text) ->
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.primaryContainer).padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FigText("قدم ${(i + 1).fa()}", style = head, color = c.onPrimary,
                        modifier = Modifier.clip(RoundedCornerShape(Radius.s)).background(c.primary).padding(horizontal = 8.dp, vertical = 2.dp))
                    Spacer(Modifier.width(8.dp))
                    Icon(icon, contentDescription = null, tint = c.onPrimaryContainer, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(8.dp))
                    FigText(text, style = body, color = c.onPrimaryContainer, modifier = Modifier.weight(1f))
                }
                if (i == 2) ReviewTimeline(listOf("امروز", "فردا", "۳ روز بعد", "یک هفته بعد"))
            }
        }
    }
}

/** خط زمان ساده با نقطه‌های برچسب‌دار (بی‌حرکت). */
@Composable
private fun ReviewTimeline(labels: List<String>) {
    val c = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(14.dp)) {
            val y = size.height / 2f
            val n = labels.size
            val step = size.width / n
            drawLine(c.onPrimaryContainer, Offset(step / 2f, y), Offset(size.width - step / 2f, y), strokeWidth = 3.dp.toPx())
            for (i in 0 until n) drawCircle(c.primary, radius = 6.dp.toPx(), center = Offset(step / 2f + i * step, y))
        }
    }
    Row(Modifier.fillMaxWidth()) {
        // Canvas از چپ می‌چیند و Row در RTL از راست؛ تعداد و فاصله یکسان است، پس هر برچسب زیر یک نقطه می‌افتد
        labels.forEach { FigText(it, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = c.onPrimaryContainer, textAlign = TextAlign.Center, modifier = Modifier.weight(1f)) }
    }
}

// ───────────────────────── آدمک‌ها و اشاره ─────────────────────────

internal enum class SceneMode { PLAIN, SELF, YOU, AWAY }

/**
 * آدمک‌ها ([people]: ۰ مرد آبی، ۱ زن صورتی با روسری) با اشاره:
 *  SELF = دست روی سینه (من/ما)، YOU = پیکان پررنگ به سوی آن‌ها (روبرو)، AWAY = کم‌رنگ داخل کادر خط‌چین با پیکان خط‌چین (اینجا نیستند).
 */
@Composable
internal fun PeopleScene(people: List<Int>, mode: SceneMode, modifier: Modifier = Modifier, height: Dp = 46.dp, desc: String) {
    val c = MaterialTheme.colorScheme
    val arrowColor = c.onSurface
    // حالت تیره: آدمک آبی/صورتی روی زمینهٔ تیره کم‌کنتراست است؛ یک صفحهٔ روشن پشت آدمک‌ها (و کادر خط‌چین تیره روی آن)
    val plate = if (c.background.luminance() < 0.5f) Color(0xFFE2E8F0) else null
    val boxColor = if (plate != null) Color(0xFF475569) else c.onSurfaceVariant
    val figW = height / 1.5f
    val step = figW * 0.66f
    val figsW = step * (people.size - 1) + figW
    val arrowW = if (mode == SceneMode.YOU || mode == SceneMode.AWAY) 24.dp else 0.dp
    val pad = if (mode == SceneMode.AWAY) 6.dp else 0.dp
    Canvas(modifier.size(width = figsW + arrowW + pad * 2, height = height).semantics { contentDescription = desc }) {
        // اگر جا کمتر از اندازهٔ خواسته بود (کاشی باریک در ۳۲۰dp)، کل صحنه یکجا کوچک می‌شود تا پیکان و کادر بریده نشوند
        val needW = (figsW + arrowW + pad * 2).toPx()
        val k = if (size.width < needW - 0.5f) size.width / needW else 1f
        val h0 = size.height
        translate(0f, (h0 - h0 * k) / 2f) {
            scale(k, k, pivot = Offset.Zero) {
                val h = h0
                val fw = figW.toPx()
                val st = step.toPx()
                val p = pad.toPx()
                val alpha = if (mode == SceneMode.AWAY) 0.5f else 1f
                val inset = if (mode == SceneMode.AWAY) fw * 0.06f else 0f
                val fwd = fw - inset * 2
                if (plate != null) {
                    drawRoundRect(plate, topLeft = Offset(0f, 0f), size = Size(p * 2 + figsW.toPx(), h),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx()))
                }
                people.forEachIndexed { i, g ->
                    drawPerson(g == 0, p + i * st + inset, inset * 1.5f, fwd, alpha, self = mode == SceneMode.SELF)
                }
                val figsRight = p * 2 + figsW.toPx()
                if (mode == SceneMode.AWAY) {
                    drawRoundRect(
                        boxColor, topLeft = Offset(1f, 1f), size = Size(figsRight - 2f, h - 2f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())))
                    )
                }
                if (arrowW > 0.dp) {
                    val y = h * 0.42f
                    drawArrow(
                        from = Offset(needW - 1.dp.toPx(), y), to = Offset(figsRight + 3.dp.toPx(), y),
                        color = arrowColor, stroke = 3.dp.toPx(), dashed = mode == SceneMode.AWAY
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawArrow(from: Offset, to: Offset, color: Color, stroke: Float, dashed: Boolean) {
    val head = stroke * 2.6f
    val dir = if (to.x < from.x) -1f else 1f
    val lineEnd = Offset(to.x - dir * head * 0.8f, to.y)
    drawLine(color, from, lineEnd, strokeWidth = stroke, cap = StrokeCap.Round,
        pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(stroke * 1.6f, stroke * 1.4f)) else null)
    val p = Path().apply {
        moveTo(to.x, to.y)
        lineTo(to.x - dir * head, to.y - head * 0.75f)
        lineTo(to.x - dir * head, to.y + head * 0.75f)
        close()
    }
    drawPath(p, color)
}

private val manNoRightArm: List<FigPart> by lazy { PersonFigures.man.filterIndexed { i, _ -> i != 4 && i != 10 } }
private val womanNoRightArm: List<FigPart> by lazy { PersonFigures.woman.filterIndexed { i, _ -> i != 3 && i != 8 } }
private val selfArm: Path by lazy { Path().apply { moveTo(70f, 56f); lineTo(75f, 80f); lineTo(56f, 72f) } }

/** آدمک برداری (همان مسیرهای PersonFigures)؛ [self] = دست راست روی سینه. */
internal fun DrawScope.drawPerson(man: Boolean, left: Float, top: Float, width: Float, alpha: Float = 1f, self: Boolean = false) {
    val parts = when {
        self && man -> manNoRightArm
        self -> womanNoRightArm
        man -> PersonFigures.man
        else -> PersonFigures.woman
    }
    val s = width / PersonFigures.BOX_W
    translate(left, top) {
        scale(s, s, pivot = Offset.Zero) {
            for (p in parts) {
                if (p.stroke) drawPath(p.path, p.color, alpha = alpha, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
                else drawPath(p.path, p.color, alpha = alpha)
            }
            if (self) {
                val sleeve = if (man) Color(0xFF1F4F86) else Color(0xFF8E2C4C)
                drawPath(selfArm, sleeve, alpha = alpha, style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawCircle(Color(0xFFFCE3D4), radius = 6f, center = Offset(55f, 72f), alpha = alpha)
            }
        }
    }
}

// ───────────────────────── کلمهٔ عربی دو رنگ ─────────────────────────

/**
 * کلمهٔ عربی با دو بازهٔ رنگی (حرف اول و پایان)، بدون شکستن پیوستگی: متن یک بار شکل می‌گیرد؛ بیرون بازه‌ها با [ink]،
 * داخل [prefix] با [prefixColor] و داخل [ending] با [endingColor] کشیده می‌شود (برش عمودی، همان colorClipPath آیکون‌فیکس).
 */
@Composable
internal fun TwoToneArabic(
    word: String,
    prefix: List<IntRange>,
    ending: List<IntRange>,
    ink: Color,
    prefixColor: Color,
    endingColor: Color,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    val text = rememberFigureText(word, arabic = true)
    var layout by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text,
        modifier = modifier.drawWithContent {
            val l = layout
            if (l == null || (prefix.isEmpty() && ending.isEmpty()) || l.layoutInput.text.text != word) { drawContent(); return@drawWithContent }
            val pClip = colorClipPath(l, prefix, size.height)
            val eClip = colorClipPath(l, ending, size.height)
            val both = Path().apply { addPath(pClip); addPath(eClip) }
            clipPath(both, ClipOp.Difference) { this@drawWithContent.drawContent() }
            if (prefix.isNotEmpty()) clipPath(pClip) { drawText(l, color = prefixColor) }
            if (ending.isNotEmpty()) clipPath(eClip) { drawText(l, color = endingColor) }
        },
        style = style,
        color = ink,
        maxLines = 1,
        onTextLayout = { layout = it }
    )
}
