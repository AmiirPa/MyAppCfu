package com.example.ui.calm.art

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/*
 * کاشی‌های گرافیکی «کدینگ»: هر حرف رمز یک کاشی جواهری رنگی (هر حرف رنگ هم‌خانوادهٔ خودش)
 * که با یک اتصال منحنی رسم‌شونده به معنایش وصل می‌شود. ردیف‌ها پلکانی ظاهر می‌شوند:
 * اول کاشی با فنر، بعد خط اتصال کشیده می‌شود، بعد معنا محو می‌شود. با «کاهش حرکت» همه ایستا.
 * RTL: کاشی در سمت شروع (راست)، معنا در سمت پایان؛ خط اتصال از کاشی به سمت معنا می‌رود.
 */

/** رنگ حرف iام: رنگ پایه با چرخش ملایم فام تا کاشی‌ها رنگین‌کمانی ولی هم‌خانواده باشند. */
fun codeLetterColor(base: Color, index: Int, count: Int): Color {
    if (count <= 1) return Vivid.saturate(base, 0.6f, 0.7f)
    val spread = (150f / (count - 1)).coerceAtMost(32f)
    return Vivid.hueShift(Vivid.saturate(base, 0.6f, 0.7f), (index - (count - 1) / 2f) * spread)
}

/** رنگ پرِ کاشی آن‌قدر تیره که حرف سفید رویش خوانا بماند. */
private fun tileFill(c: Color): Color {
    val lum = c.luminance()
    return if (lum > 0.28f) lerp(c, Color.Black, ((lum - 0.28f) * 1.4f + 0.12f).coerceAtMost(0.55f)) else c
}

/** فهرست کامل «حرف ← معنا» با ورود پلکانی. */
@Composable
fun MnemonicCodeTiles(
    letters: List<CodeLetter>,
    base: Color,
    modifier: Modifier = Modifier,
    tag: String = "mnemonic_code_tiles"
) {
    if (com.example.ui.theme.isMinimalUi()) MnemonicCodeTilesMinimal(letters = letters, base = base, modifier = modifier, tag = tag) else MnemonicCodeTilesClassic(letters = letters, base = base, modifier = modifier, tag = tag)
}

@Composable
private fun MnemonicCodeTilesClassic(
    letters: List<CodeLetter>,
    base: Color,
    modifier: Modifier = Modifier,
    tag: String = "mnemonic_code_tiles"
) {
    if (letters.isEmpty()) return
    Column(modifier.fillMaxWidth().testTag(tag), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        letters.forEachIndexed { i, l ->
            CodeLetterRow(l, codeLetterColor(base, i, letters.size), i)
        }
    }
}

@Composable
private fun MnemonicCodeTilesMinimal(
    letters: List<CodeLetter>,
    base: Color,
    modifier: Modifier = Modifier,
    tag: String = "mnemonic_code_tiles"
) {
    if (letters.isEmpty()) return
    Column(modifier.fillMaxWidth().testTag(tag), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        letters.forEachIndexed { i, l ->
            CodeLetterRow(l, base, i)
        }
    }
}

/** نوار فشردهٔ حروف رمز (مثلاً سرواژهٔ «پ ت ض ج») به‌صورت کاشی‌های کوچک کنار هم. */
@Composable
fun CodeLetterStrip(letters: List<String>, base: Color, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) CodeLetterStripMinimal(letters = letters, base = base, modifier = modifier) else CodeLetterStripClassic(letters = letters, base = base, modifier = modifier)
}

@Composable
private fun CodeLetterStripClassic(letters: List<String>, base: Color, modifier: Modifier = Modifier) {
    if (letters.isEmpty()) return
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        letters.forEachIndexed { i, s ->
            LetterGem(s, codeLetterColor(base, i, letters.size), i, small = true)
        }
    }
}

@Composable
private fun CodeLetterStripMinimal(letters: List<String>, base: Color, modifier: Modifier = Modifier) {
    if (letters.isEmpty()) return
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        letters.forEachIndexed { i, s ->
            LetterGem(s, base, i, small = true)
        }
    }
}

@Composable
private fun CodeLetterRow(item: CodeLetter, color: Color, index: Int) {
    if (com.example.ui.theme.isMinimalUi()) CodeLetterRowMinimal(item = item, color = color, index = index) else CodeLetterRowClassic(item = item, color = color, index = index)
}

@Composable
private fun CodeLetterRowClassic(item: CodeLetter, color: Color, index: Int) {
    val reduce = reduceMotion()
    val p = remember(item) { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(item, reduce) {
        if (reduce) p.snapTo(1f) else {
            delay(90L * index.coerceAtMost(10))
            p.animateTo(1f, tween(620, easing = FastOutSlowInEasing))
        }
    }
    val c = MaterialTheme.colorScheme
    val dark = c.background.luminance() < 0.4f
    val ink = if (dark) lerp(color, Color.White, 0.55f) else lerp(color, Color.Black, 0.55f)
    val rtlLayout = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(
        Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = "${item.letter}: ${item.meaning}" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.graphicsLayer {
                // کاشی: فنر کوچک (۰٫۶→۱) در ثلث اول
                val t = (p.value * 3f).coerceIn(0f, 1f)
                val s = 0.6f + 0.4f * springish(t)
                scaleX = s; scaleY = s
                alpha = t
            }
        ) { LetterGem(item.letter, color, index, small = false) }
        // اتصال «حرف ← معنا»: منحنی خط‌چین رسم‌شونده با نوک پیکان
        Canvas(
            Modifier
                .width(30.dp)
                .height(26.dp)
        ) {
            val t = ((p.value - 0.25f) / 0.4f).coerceIn(0f, 1f)
            if (t <= 0f) return@Canvas
            val rtl = layoutDirection == LayoutDirection.Rtl
            val sx = if (rtl) size.width else 0f
            val ex = if (rtl) 0f else size.width
            val cy = size.height / 2f
            val endX = sx + (ex - sx) * t
            val path = Path().apply {
                moveTo(sx, cy)
                cubicTo(sx + (endX - sx) * 0.35f, cy - size.height * 0.42f, sx + (endX - sx) * 0.65f, cy + size.height * 0.42f, endX, cy)
            }
            drawPath(
                path, Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.55f))),
                style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx())))
            )
            if (t >= 0.98f) {
                val dir = if (rtl) -1f else 1f
                val a = 5.dp.toPx()
                val tip = Offset(endX, cy)
                drawLine(color, tip, Offset(tip.x - dir * a, tip.y - a * 0.8f), 2.2.dp.toPx(), StrokeCap.Round)
                drawLine(color, tip, Offset(tip.x - dir * a, tip.y + a * 0.8f), 2.2.dp.toPx(), StrokeCap.Round)
            }
            drawCircle(color, 3.dp.toPx(), Offset(sx, cy))
        }
        // معنا: کپسول با گرادیان ملایم رنگ همان حرف و نوار رنگی سمت شروع
        val chipShape = RoundedCornerShape(14.dp)
        Box(
            Modifier
                .weight(1f)
                .graphicsLayer {
                    val t = ((p.value - 0.55f) / 0.45f).coerceIn(0f, 1f)
                    alpha = t
                    translationX = (1f - t) * 14.dp.toPx() * if (rtlLayout) 1f else -1f
                }
                .clip(chipShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(color.copy(alpha = if (dark) 0.26f else 0.14f), color.copy(alpha = if (dark) 0.10f else 0.05f))
                    )
                )
                .border(1.dp, color.copy(alpha = if (dark) 0.45f else 0.32f), chipShape)
                .heightIn(min = 44.dp)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                item.meaning,
                style = MaterialTheme.typography.bodyMedium.merge(TextStyle(textDirection = TextDirection.ContentOrRtl)),
                fontWeight = FontWeight.SemiBold,
                color = if (dark) c.onSurface else lerp(ink, c.onSurface, 0.35f)
            )
        }
    }
}

@Composable
private fun CodeLetterRowMinimal(item: CodeLetter, color: Color, index: Int) {
    // minimal-ui: ردیف ایستا و تخت؛ کاشی خطی + خط اتصال نازک + معنا در کادر مویی.
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = "${item.letter}: ${item.meaning}" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        LetterGem(item.letter, color, index, small = false)
        Canvas(
            Modifier
                .width(24.dp)
                .height(26.dp)
        ) {
            val cy = size.height / 2f
            drawLine(c.outlineVariant, Offset(0f, cy), Offset(size.width, cy), 1.dp.toPx(), StrokeCap.Round)
        }
        val chipShape = RoundedCornerShape(8.dp)
        Box(
            Modifier
                .weight(1f)
                .clip(chipShape)
                .border(1.dp, c.outlineVariant, chipShape)
                .heightIn(min = 44.dp)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                item.meaning,
                style = MaterialTheme.typography.bodyMedium.merge(TextStyle(textDirection = TextDirection.ContentOrRtl)),
                fontWeight = FontWeight.Medium,
                color = c.onSurface
            )
        }
    }
}

/** منحنی فنری ساده بدون حالت (برای خواندن در graphicsLayer). */
private fun springish(t: Float): Float {
    if (t >= 1f) return 1f
    // کمی بیش‌جهش در حدود ۷۰٪
    val over = kotlin.math.sin(t * Math.PI * 1.15).toFloat() * 0.12f * (1f - t)
    return (FastOutSlowInEasing.transform(t) + over).coerceIn(0f, 1.12f)
}

/** کاشی جواهری یک حرف: گرادیان مورب، برق بالایی، حلقهٔ داخلی، ذرات تزئینی و سایهٔ رنگی. */
@Composable
fun LetterGem(letter: String, color: Color, index: Int, small: Boolean, modifier: Modifier = Modifier) {
    if (com.example.ui.theme.isMinimalUi()) LetterGemMinimal(letter = letter, color = color, index = index, small = small, modifier = modifier) else LetterGemClassic(letter = letter, color = color, index = index, small = small, modifier = modifier)
}

@Composable
private fun LetterGemClassic(letter: String, color: Color, index: Int, small: Boolean, modifier: Modifier = Modifier) {
    val size = if (small) 30.dp else 50.dp
    val shape = RoundedCornerShape(if (small) 9.dp else 15.dp)
    val fill = tileFill(color)
    val top = lerp(fill, Color.White, 0.20f)
    val bottom = lerp(Vivid.hueShift(fill, 22f), Color.Black, 0.18f)
    Box(
        modifier
            .heightIn(min = size)
            .widthIn(min = size)
            .shadow(if (small) 3.dp else 7.dp, shape, ambientColor = color, spotColor = color)
            .clip(shape)
            .background(Brush.linearGradient(listOf(top, bottom)))
            .drawBehind {
                // برق بالایی
                drawCircle(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.38f), Color.Transparent),
                        center = Offset(this.size.width * 0.28f, this.size.height * 0.05f),
                        radius = this.size.maxDimension * 0.75f
                    ),
                    radius = this.size.maxDimension * 0.75f,
                    center = Offset(this.size.width * 0.28f, this.size.height * 0.05f)
                )
                if (!small) {
                    // ذرات تزئینی (ثابت برای هر اندیس)
                    val seed = (index * 37 + 11)
                    for (k in 0 until 3) {
                        val fx = ((seed * (k + 3)) % 97) / 97f
                        val fy = ((seed * (k + 7)) % 89) / 89f
                        drawCircle(Color.White.copy(alpha = 0.16f + 0.06f * k), this.size.minDimension * (0.035f + 0.015f * k), Offset(this.size.width * (0.15f + 0.7f * fx), this.size.height * (0.55f + 0.38f * fy)))
                    }
                    // نوار پایینی تیره‌تر برای عمق
                    drawRect(
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.18f)), startY = this.size.height * 0.6f),
                        topLeft = Offset(0f, this.size.height * 0.6f)
                    )
                }
            }
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.05f))), shape),
        contentAlignment = Alignment.Center
    ) {
        val long = letter.length > 2
        Text(
            letter,
            modifier = Modifier.padding(horizontal = if (small) 6.dp else 8.dp),
            style = (if (small || long) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleLarge)
                .merge(TextStyle(textAlign = TextAlign.Center, textDirection = TextDirection.ContentOrRtl)),
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun LetterGemMinimal(letter: String, color: Color, index: Int, small: Boolean, modifier: Modifier = Modifier) {
    // minimal-ui: کاشی تخت با کادر رنگ تأکیدی و حرف هم‌رنگ؛ بدون گرادیان، برق، ذرات و سایه.
    val size = if (small) 30.dp else 44.dp
    val shape = RoundedCornerShape(if (small) 6.dp else 8.dp)
    Box(
        modifier
            .heightIn(min = size)
            .widthIn(min = size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, color, shape),
        contentAlignment = Alignment.Center
    ) {
        val long = letter.length > 2
        Text(
            letter,
            modifier = Modifier.padding(horizontal = if (small) 6.dp else 8.dp),
            style = (if (small || long) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium)
                .merge(TextStyle(textAlign = TextAlign.Center, textDirection = TextDirection.ContentOrRtl)),
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            softWrap = false
        )
    }
}
