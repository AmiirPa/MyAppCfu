package com.example.ui.learn

import com.example.ui.calm.atLeast14
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.reading.ProvideFigureFont

/*
 * «همهٔ صیغه‌ها» (افزوده؛ درخواست کاربر ۲۰۲۶-۱۲-۱۶: «چند مدل صیغه داریم؟ همشو توضیح بده تو برنامه»).
 * هیچ کلمه‌ای نوشتهٔ ما نیست: هر رشته عیناً از متن درس‌های خود برنامه بریده شده و درس منبعش کنارش ثبت است
 * (SighaOverviewData، ساختهٔ tools/sigha_overview/gen_sigha.py؛ تست SighaOverviewSourceTest).
 * فقط زمان‌هایی که درسی از برنامه جدولشان را دارد: ماضی، مضارع، امر، نهی. (مستقبل، ماضی منفی و… جدول ۱۴صیغه‌ای در متن درس‌ها ندارند.)
 * همان آدمک‌ها و رنگ‌های «شگرد مضارع»: مرد آبی، زن صورتی با روسری؛ متکلم دست روی سینه، مخاطب با پیکان، غائب کم‌رنگ در کادر خط‌چین.
 * بی‌حرکت (باز/بسته آنی)، بی ایموجی، متن ≥ ۱۴sp. تاشو و پیش‌فرض بسته.
 */

/** یک رشتهٔ نمایشی با شناسهٔ درسی که عیناً از آن آمده. */
internal data class SrcText(val text: String, val src: String)

internal enum class SighaTense { MAZI, MOZARE, AMR, NAHY }

/** جایگاه هر شخص و شکل آدمک‌هایش (۰ مرد، ۱ زن). أَنْتُما در کتاب برای مذکر و مؤنث یک سطر است. */
internal enum class SighaSlot(val people: List<Int>, val mode: SceneMode, val group: Int, val desc: String) {
    ANA(listOf(0, 1), SceneMode.SELF, 0, "من: زن یا مرد"),
    NAHNU(listOf(0, 1, 0), SceneMode.SELF, 0, "ما"),
    ANTA(listOf(0), SceneMode.YOU, 1, "یک مرد روبرو"),
    ANTI(listOf(1), SceneMode.YOU, 1, "یک زن روبرو"),
    ANTUMA(listOf(0, 1), SceneMode.YOU, 1, "دو نفر روبرو"),
    ANTUM(listOf(0, 0, 0), SceneMode.YOU, 1, "چند مرد روبرو"),
    ANTUNNA(listOf(1, 1, 1), SceneMode.YOU, 1, "چند زن روبرو"),
    HUWA(listOf(0), SceneMode.AWAY, 2, "یک مرد غائب"),
    HIYA(listOf(1), SceneMode.AWAY, 2, "یک زن غائب"),
    HUMA_M(listOf(0, 0), SceneMode.AWAY, 2, "دو مرد غائب"),
    HUMA_F(listOf(1, 1), SceneMode.AWAY, 2, "دو زن غائب"),
    HUM(listOf(0, 0, 0), SceneMode.AWAY, 2, "چند مرد غائب"),
    HUNNA(listOf(1, 1, 1), SceneMode.AWAY, 2, "چند زن غائب"),
}

/** یک سطر جدول: [pronoun] ضمیر، [from] مضارعِ پایه (فقط امر/نهی)، [form] صیغه، [meaning] ترجمه؛ همه از متن درس [SighaTable.src]. */
internal data class SighaRow(val slot: SighaSlot, val pronoun: String, val from: String?, val form: String, val meaning: String?)

internal data class SighaTable(
    val tense: SighaTense,
    val title: SrcText,
    /** درسی که سطرهای این جدول (ضمیر، صیغه، ترجمه) عیناً از آن آمده. */
    val src: String,
    val stem: String,
    val sense: SrcText,
    val key: SrcText,
    val rows: List<SighaRow>
)

internal data class SighaName(val slot: SighaSlot, val persian: String, val book: String)

internal object SighaOverview {
    /** درس‌هایی که جدول صیغه را درس می‌دهند (ماضی، مضارع، امر و نهی، درس ۱ عربی دهم، و نسخهٔ کتابخانهٔ اختیاریِ جدول ۱۴ صیغه). */
    val lessonIds = setOf(
        "arabic0-00-paye-07-mazi",
        "arabic0-00-paye-08-mozare",
        "arabic0-00-paye-09-amr-nahy",
        "ar1406-01-word-types-sigha",
        // «پله ۳ عربی: جدول فوق‌منظم ۱۴ صیغه…» فقط در کتابخانهٔ اختیاری، با پیشوند opt- (شناسهٔ اصلی‌اش به درس ماضی نگاشت شده)
        com.example.data.catalog.OptionalLibrary1406.ID_PREFIX + "arabic_step03_complete_14_sigha_tables",
    )
    fun appliesTo(id: String) = id in lessonIds

    /** جدول پیش‌فرض هر درس: همان زمانی که درس درباره‌اش است. */
    fun defaultTense(id: String): SighaTense = when (id) {
        "arabic0-00-paye-08-mozare" -> SighaTense.MOZARE
        "arabic0-00-paye-09-amr-nahy" -> SighaTense.AMR
        else -> SighaTense.MAZI
    }

    /** بازهٔ حرف اول و پایانِ صیغه نسبت به ریشه (همان قاعدهٔ iconfix)؛ پیش از ریشه = حرف اول، پس از ریشه = پایان. */
    fun ranges(form: String, stem: String): Pair<List<IntRange>, List<IntRange>> {
        val r = sighaColorRanges(form, stem)
        return r.filter { it.first == 0 } to r.filter { it.first > 0 }
    }
}

private val ovBody @Composable get() = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl)
private val ovSmall @Composable get() = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl)
private val ovHead @Composable get() = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)

/** کارت تاشوی «همهٔ صیغه‌ها»؛ برای درس‌های دیگر هیچ. */
@Composable
fun SighaOverviewCard(lessonId: String, modifier: Modifier = Modifier, initiallyOpen: Boolean = false) {
    if (!SighaOverview.appliesTo(lessonId)) return
    var open by rememberSaveable(lessonId) { mutableStateOf(initiallyOpen) }
    val c = MaterialTheme.colorScheme
    val tc = trickColors()
    Column(
        modifier.fillMaxWidth().padding(vertical = 6.dp)
            .clip(RoundedCornerShape(Radius.l))
            .background(c.surfaceContainerLow)
            .border(2.dp, tc.ending, RoundedCornerShape(Radius.l))
            .testTag("sigha_overview_card")
    ) {
        Row(
            Modifier.fillMaxWidth()
                .clickable(role = Role.Button, onClickLabel = if (open) "بستن" else "باز کردن") { open = !open }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("sigha_overview_toggle"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(tc.ending), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.TableChart, contentDescription = null, tint = tc.onEnding, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                FigText("همهٔ صیغه‌ها", style = ovHead, color = c.onSurface)
                FigText(
                    if (open) "برای بستن بزن" else SighaOverviewData.tables.joinToString("، ") { it.title.text },
                    style = ovSmall, color = c.onSurfaceVariant
                )
            }
            Icon(
                if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null, tint = c.onSurfaceVariant
            )
        }
        if (open) {
            ProvideFigureFont {
                Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, bottom = 14.dp)) {
                    SighaOverviewBody(SighaOverview.defaultTense(lessonId))
                }
            }
        }
    }
}

@Composable
internal fun SighaOverviewBody(initial: SighaTense) {
    val c = MaterialTheme.colorScheme
    var tense by rememberSaveable { mutableStateOf(initial) }
    val table = SighaOverviewData.tables.first { it.tense == tense }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // چند صیغه؟ (از متن درس ماضی)
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.tertiaryContainer).padding(12.dp)
                .testTag("sigha_overview_count"),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FigText(SighaOverviewData.count.text, style = ovBody.copy(fontWeight = FontWeight.SemiBold), color = c.onTertiaryContainer)
            FigText(SighaOverviewData.what.text, style = ovSmall, color = c.onTertiaryContainer)
        }
        // انتخاب زمان
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SighaOverviewData.tables.forEach { t ->
                val sel = t.tense == tense
                Box(
                    Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(Radius.s))
                        .background(if (sel) c.primary else c.surfaceContainerHigh)
                        .border(2.dp, if (sel) c.primary else c.outline, RoundedCornerShape(Radius.s))
                        .clickable(role = Role.Tab) { tense = t.tense }
                        .semantics { selected = sel }
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .testTag("sigha_tense_${t.tense.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    FigText(t.title.text, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) c.onPrimary else c.onSurface, maxLines = 1)
                }
            }
        }
        // معنای زمان و کلید تشخیص (از درس ۱ عربی دهم)
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.primaryContainer).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FigText(table.sense.text, style = ovBody.copy(fontWeight = FontWeight.SemiBold), color = c.onPrimaryContainer)
            FigText(table.key.text, style = ovSmall, color = c.onPrimaryContainer)
        }
        // سطرها، گروه به گروه: متکلم، مخاطب، غائب (ترتیب جدول کتاب)
        val groups = table.rows.groupBy { it.slot.group }
        for (g in 0..2) {
            val rows = groups[g] ?: continue
            GroupHeader(g)
            rows.forEach { SighaRowView(it, table) }
        }
        FigText("منبع: درس‌های همین برنامه", style = MaterialTheme.typography.bodyMedium.atLeast14(), color = c.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.testTag("sigha_overview_src"))
    }
}

@Composable
private fun GroupHeader(group: Int) {
    val c = MaterialTheme.colorScheme
    val (ar, fa) = when (group) {
        0 -> SighaOverviewData.g_speaker to SighaOverviewData.g_speaker_fa
        1 -> SighaOverviewData.g_listener to SighaOverviewData.g_listener_fa
        else -> SighaOverviewData.g_absent to SighaOverviewData.g_absent_fa
    }
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(28.dp).background(c.primary))
        Spacer(Modifier.width(8.dp))
        FigText(ar.text, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = c.onSurface, arabic = true)
        Spacer(Modifier.width(8.dp))
        FigText(fa.text, style = ovBody, color = c.onSurfaceVariant)
    }
}

@Composable
private fun SighaRowView(row: SighaRow, table: SighaTable) {
    val c = MaterialTheme.colorScheme
    val tc = trickColors()
    val name = SighaOverviewData.names.firstOrNull { it.slot == row.slot }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.m)).background(c.surface)
            .border(1.5.dp, c.outlineVariant, RoundedCornerShape(Radius.m)).padding(8.dp)
            .semantics(mergeDescendants = true) {}
            .testTag("sigha_row"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.widthIn(min = 56.dp), contentAlignment = Alignment.Center) {
            PeopleScene(row.slot.people, row.slot.mode, height = 34.dp, desc = row.slot.desc)
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FigText(row.pronoun, style = ovHead, color = c.onSurface, arabic = true)
                if (name != null) {
                    Spacer(Modifier.width(8.dp))
                    FigText(name.book, style = ovSmall, color = c.onSurfaceVariant, arabic = true, modifier = Modifier.weight(1f, fill = false))
                }
            }
            if (row.from != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FigText(row.from, style = ovSmall, color = c.onSurfaceVariant, arabic = true)
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = c.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp).size(18.dp))
                }
            }
            val (p, e) = SighaOverview.ranges(row.form, table.stem)
            TwoToneArabic(row.form, p, e, c.onSurface, tc.prefix, tc.ending, MaterialTheme.typography.headlineSmall)
            if (row.meaning != null) FigText(row.meaning, style = ovBody, color = c.onSurface)
        }
    }
}
