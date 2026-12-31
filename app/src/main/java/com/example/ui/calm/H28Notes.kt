package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.m28.AppIcons
import com.example.ui.m28.dpadExitField
import com.example.ui.m28.fa

/*
 * v76: Hanofer (keypad 240×320) «درسنامه‌ها» = Moalem28 hanofer/HNotes.HNotesHome, literal: HTopBar «درسنامه‌ها» +
 * «n درس • m فصل», HSearchField «جست‌وجو در درسنامه‌ها», search hits as HRows, otherwise one HSection per group and
 * one HRow per subject (subject band + icon, «x فصل • y خوانده», progress).
 */

@Composable
fun HSearchField(value: String, onChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier) {
    val h = H.c; val t = H.t
    val src = remember { MutableInteractionSource() }
    val f by src.collectIsFocusedAsState()
    androidx.compose.foundation.text.BasicTextField(
        value = value, onValueChange = onChange, singleLine = true, interactionSource = src,
        textStyle = t.body.copy(color = h.ink), cursorBrush = androidx.compose.ui.graphics.SolidColor(h.ink),
        modifier = modifier.fillMaxWidth().dpadExitField(),
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 40.dp).clip(HShape).background(h.bg).border(if (f) 2.dp else 1.5.dp, if (f) h.ink else h.line, HShape).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, null, tint = h.ink, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(hint.fa(), style = t.small, color = h.ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    inner()
                }
                if (value.isNotEmpty()) Icon(
                    Icons.Rounded.Close, "پاک کردن جست‌وجو", tint = h.ink,
                    modifier = Modifier.size(28.dp).clip(HShape).clickable { onChange("") }.padding(4.dp),
                )
            }
        },
    )
}

@Composable
internal fun HNotesHome(
    summaries: List<SubjectSummary>,
    query: String,
    onQuery: (String) -> Unit,
    hits: List<Pair<String, com.example.data.curriculum.ZeroLesson>>,
    nav: CalmNavigator,
) = HLayer { HNotesBody(summaries, query, onQuery, hits, nav) }

@Composable
private fun HNotesBody(
    summaries: List<SubjectSummary>,
    query: String,
    onQuery: (String) -> Unit,
    hits: List<Pair<String, com.example.data.curriculum.ZeroLesson>>,
    nav: CalmNavigator,
) {
    val h = H.c
    val q = query.trim()
    HScreen(
        title = "درسنامه‌ها",
        subtitle = "${summaries.size.fa()} درس • ${summaries.sumOf { it.chapterCount }.fa()} فصل",
        header = { if (summaries.isNotEmpty()) HSearchField(query, onQuery, "جست‌وجو در درسنامه‌ها") },
    ) {
        if (q.length >= 2) {
            if (hits.isEmpty()) item(key = "s_none") { HNote("چیزی پیدا نشد؛ کلمه دیگری را امتحان کن.") }
            else {
                item(key = "s_head") { HSection("${hits.size.fa()} نتیجه") }
                items(hits, key = { "s_${it.second.id}" }) { (subject, l) ->
                    HRow(cleanLessonTitle(l.title), subjectBand(l.subjectId), onClick = { nav.openLesson(l.id) }, sub = subject)
                }
            }
            return@HScreen
        }
        if (summaries.isEmpty()) {
            item { HNote("در حال بارگذاری درسنامه‌ها…") }
            return@HScreen
        }
        val groups = summaries.groupBy { it.group }
        SubjectGroup.entries.forEach { g ->
            val subs = groups[g].orEmpty()
            if (subs.isEmpty()) return@forEach
            val head = when (g) {
                SubjectGroup.GENERAL -> "عمومی (همه رشته‌ها)"
                SubjectGroup.SPECIALIZED -> "تخصصی کنکور انسانی"
                else -> g.title
            }
            item(key = "h_${g.name}") { HSection(head, h.ink) }
            items(subs, key = { "s_${g.name}_${it.meta.id}" }, contentType = { "hsubject" }) { s ->
                HRow(
                    s.meta.shortTitle, subjectBand(s.meta.id), onClick = { nav.push(Route.Subject(s.meta.id)) }, icon = AppIcons.subject(s.meta.id),
                    sub = "${s.chapterCount.fa()} فصل" + (if (s.done > 0) " • ${s.done.fa()} خوانده" else ""),
                    progress = s.fraction,
                )
            }
        }
    }
}
