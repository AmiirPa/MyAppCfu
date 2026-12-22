package ir.konkur.planner.bridge

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp

/**
 * integration (MyAppCfu, «برنامه‌ریز مثل یک برنامه‌ی جدا داخل برنامه است»): the HOST app's own design-system components,
 * handed to the planner so every planner screen is drawn with the same cards, headers, buttons, section titles, pills,
 * progress bars, empty states, icon tiles and subject badges as the rest of the app — not with a second look of its own.
 *
 * The host passes an implementation to [ir.konkur.planner.ui.KonkurPlannerSection] (`ui = …`); the planner's shared
 * components (KCard / V14Card / DepthCard, ScreenHeader / V14Header, SectionTitle / V14Section, GradientButton /
 * V14Button, StatusPill / V14Badge, V14Progress, EmptyState / V14Empty, IconBadge, SubjectBadge) delegate to it whenever
 * it is present, so no planner screen needs to know about it. Without a host kit (tests, previews) the planner keeps its
 * own look. No parameter has a default value: every call passes everything.
 */
interface PlannerUiKit {
    /** a content card; [tonal] = the emphasised (accent-tinted) variant; [padding] = inner padding */
    @Composable fun Card(modifier: Modifier, onClick: (() -> Unit)?, tonal: Boolean, padding: Dp, content: @Composable ColumnScope.() -> Unit)

    /** a pushed screen's header: back button, title, optional subtitle, trailing actions */
    @Composable fun Header(title: String, subtitle: String?, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit)

    /** a section title inside a screen, with an optional trailing action */
    @Composable fun SectionTitle(title: String, modifier: Modifier, action: (@Composable () -> Unit)?)

    /** the main action of a screen / card */
    @Composable fun PrimaryButton(text: String, modifier: Modifier, icon: ImageVector?, enabled: Boolean, onClick: () -> Unit)

    /** a secondary (tonal) action */
    @Composable fun SecondaryButton(text: String, modifier: Modifier, icon: ImageVector?, enabled: Boolean, onClick: () -> Unit)

    /** a small capsule label in [color] */
    @Composable fun Pill(text: String, color: Color, modifier: Modifier)

    /** a thin progress bar, [fraction] 0..1, filled with [color] (Color.Unspecified = the accent) */
    @Composable fun Progress(fraction: Float, modifier: Modifier, color: Color, height: Dp)

    /** an empty state: illustration / icon, optional title, one line */
    @Composable fun Empty(icon: ImageVector, title: String?, text: String, modifier: Modifier)

    /** a coloured icon tile (menu rows, section cards); [color] Color.Unspecified = the accent */
    @Composable fun IconTile(icon: ImageVector, color: Color, size: Dp)

    /** the host's badge of subject [hostSubjectId] (its own icon and colour), as in its lesson lists */
    @Composable fun SubjectBadge(hostSubjectId: String, size: Dp, modifier: Modifier)

    /** the host's own icon of subject [hostSubjectId], or null when it has none */
    fun subjectIcon(hostSubjectId: String): ImageVector?

    /** true when the host's «کاهش حرکت» (or the phone's «حذف انیمیشن‌ها») is on */
    @Composable fun reduceMotion(): Boolean

    /**
     * true when the host runs its small-screen / keypad-phone mode («حالت هانوفر»: 240dp, 2 GB RAM, Mali-T720): no shadows,
     * no per-second clocks (minutes only), rings and big numbers fit 240dp. Default false (hosts that don't know it).
     */
    @Composable fun compact(): Boolean = false

    /**
     * a tappable settings / list row (icon, title, subtitle, chevron) drawn as the host's own row; returns false when the
     * host has none, and the planner then draws its own
     */
    @Composable fun ListRow(title: String, sub: String?, icon: ImageVector?, onClick: () -> Unit): Boolean = false

    /** a single-choice segmented control drawn as the host's own (its Look shapes); false = the planner draws its own */
    @Composable fun Segmented(labels: List<String>, selectedIndex: Int, modifier: Modifier, onSelect: (Int) -> Unit): Boolean = false

    /** the host's shape for small controls (chips, stepper buttons): its Look's button shape; null = the planner's own */
    @Composable fun controlShape(): Shape? = null

    /** the host's shape for text fields; null = the planner's own */
    @Composable fun fieldShape(): Shape? = null

    /** a loading placeholder drawn as the host's own; false = the planner draws its own */
    @Composable fun Skeleton(modifier: Modifier): Boolean = false
}

/** the host's small-screen / keypad-phone mode ([PlannerUiKit.compact]); false without a host kit */
@Composable
fun plannerCompact(): Boolean = LocalPlannerUi.current?.compact() ?: false

/** the host's components while the planner section is shown inside the host; null = the planner's own look */
val LocalPlannerUi = staticCompositionLocalOf<PlannerUiKit?> { null }
