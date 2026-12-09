#!/usr/bin/env python3
"""Generates the v4 widget resources (layouts per font, provider infos, drawables, Kotlin layout table).
# v13 NOTE: after v13 the picker labels/descriptions live in res/values{,-fa}/strings.xml (w4_*/w4d_*), the provider infos carry
# hide_from_picker for the 20 non-host kinds and the 10 host previews are written by V13PickerPreviewTest. Re-running this script
# would undo those hand changes - port them first.

Only RemoteViews-allowed classes are used: FrameLayout, LinearLayout, TextView, ImageView, Chronometer.
Run from anywhere:  python3 /workspace/konkur/app/tools/gen_widgets.py
"""
import os, json

APP = "/workspace/konkur/app/app/src/main"
RES = APP + "/res"
KT = APP + "/java/ir/konkur/planner/widget/W4Res.kt"
FONTS = ["vazirmatn", "shabnam", "sahel", "samim"]
A = 'xmlns:android="http://schemas.android.com/apk/res/android"'

# ---------------------------------------------------------------- the 30 widget kinds
# key, provider class, label (one line, short), cells w x h, min cells w x h, route
KINDS = [
    ("TODAY", "WSchedule", "برنامه‌ی امروز", 4, 3, 2, 2, "plan"),
    ("NEXT", "WNext", "جلسه‌ی بعدی", 4, 2, 2, 1, "home"),
    ("CLOCK", "WClock", "ساعت و تاریخ", 4, 2, 2, 1, "home"),
    ("RING", "WRing", "پیشرفت امروز", 2, 2, 1, 1, "stats"),
    ("WEEK", "WWeek", "نمودار هفته", 4, 2, 2, 2, "stats"),
    ("QUICK", "WQuick", "ثبت و ادامه‌ی جلسه", 4, 2, 3, 1, "home"),
    ("REVIEWS", "WReviews", "مرورهای امروز", 3, 2, 2, 1, "plan"),
    ("TESTS", "WTests", "تست‌های امروز", 3, 2, 2, 1, "stats"),
    ("STREAK", "WStreak", "زنجیره‌ی روزها", 2, 2, 1, 1, "stats"),
    ("MONTH", "WMonth", "تقویم ماه", 4, 3, 3, 3, "calendar"),
    ("QUOTE", "WQuote", "جمله‌ی امید", 4, 2, 2, 1, "quotes"),
    ("TIMER", "WTimer", "زمان‌سنج جلسه", 3, 2, 2, 1, "home"),
    ("SUBJECTS", "WSubjects", "حلقه‌ی درس‌ها", 4, 2, 2, 1, "progress"),
    ("OVERALL", "WOverall", "درصد کل خوانده", 2, 2, 1, 1, "progress"),
    ("KONKUR", "WKonkur", "روزهای تا کنکور", 2, 2, 1, 1, "home"),
    ("NAHAEI", "WNahaei", "روزهای تا نهایی", 2, 2, 1, 1, "home"),
    ("FEEDBACK", "WFeedback", "پیام امروز", 4, 1, 2, 1, "report_day"),
    ("TOMORROW", "WTomorrow", "خلاصه‌ی فردا", 4, 2, 2, 1, "plan"),
    ("DAYPROG", "WDayProg", "ساعت امروز و جلسه", 4, 2, 2, 1, "home"),
    ("HEAT", "WHeat", "نقشه‌ی تلاش", 4, 2, 3, 1, "stats"),
    ("REPORT", "WReport", "گزارش کوتاه امروز", 4, 2, 2, 1, "report_day"),
    ("SARBAZ", "WSarbaz", "روز سرباز معلم", 4, 2, 2, 1, "home"),
    ("SARBAZ_QUICK", "WSarbazQuick", "دکمه‌های سرباز", 4, 1, 3, 1, "home"),
    ("TIP", "WTip", "نکته‌ی روز", 4, 2, 2, 1, "advisor"),
    ("BARS", "WBars", "میله‌ی درس‌ها", 4, 3, 2, 2, "progress"),
    ("TIMELINE", "WTimeline", "خط زمانی امروز", 4, 1, 3, 1, "plan"),
    ("NEXT3", "WNext3", "سه جلسه‌ی بعد", 4, 2, 2, 1, "plan"),
    ("DATE", "WDate", "تاریخ امروز", 3, 1, 2, 1, "calendar"),
    ("PASS", "WPass", "دور مطالعه", 3, 2, 2, 1, "progress"),
    ("BOOK", "WBook", "کتاب در دست", 3, 2, 2, 1, "progress"),
]

def cw(n): return 70 * n - 30   # classic min width for n cells (dp)
def ch(n): return 70 * n - 30

def w(path, s):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f: f.write(s)

def font(f, bold=False): return f'android:fontFamily="@font/{f}_{"bold" if bold else "regular"}"'

TV = 'android:includeFontPadding="false" android:textDirection="anyRtl"'

# ---------------------------------------------------------------- per-font child layouts
def layouts(f):
    L = {}
    L["head"] = f'''<LinearLayout {A} android:layout_width="match_parent" android:layout_height="wrap_content"
    android:orientation="horizontal" android:gravity="center_vertical" android:layoutDirection="rtl" android:minHeight="26dp">
    <ImageView android:id="@+id/h_icon" android:layout_width="16dp" android:layout_height="16dp" android:layout_marginEnd="6dp"
        android:src="@drawable/w4_ic_spark" android:importantForAccessibility="no" />
    <TextView android:id="@+id/h_title" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
        android:singleLine="true" android:ellipsize="end" android:textSize="13sp" android:textStyle="normal" {font(f, True)} {TV} />
    <TextView android:id="@+id/h_sub" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginStart="6dp"
        android:singleLine="true" android:textSize="11sp" {font(f)} {TV} />
    <ImageView android:id="@+id/h_refresh" android:layout_width="30dp" android:layout_height="30dp" android:layout_marginStart="2dp"
        android:padding="7dp" android:src="@drawable/w4_ic_refresh" android:background="@drawable/w4_touch" android:contentDescription="به‌روزرسانی" />
</LinearLayout>'''
    L["line"] = f'''<TextView {A} android:id="@+id/l_text" android:layout_width="match_parent" android:layout_height="wrap_content"
    android:singleLine="true" android:ellipsize="end" android:textSize="13sp" android:paddingTop="1dp" android:paddingBottom="1dp" {font(f)} {TV} />'''
    L["lineb"] = f'''<TextView {A} android:id="@+id/l_text" android:layout_width="match_parent" android:layout_height="wrap_content"
    android:singleLine="true" android:ellipsize="end" android:textSize="15sp" android:paddingTop="1dp" android:paddingBottom="1dp" {font(f, True)} {TV} />'''
    L["para"] = f'''<TextView {A} android:id="@+id/l_text" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
    android:maxLines="4" android:ellipsize="end" android:textSize="14sp" android:lineSpacingMultiplier="1.12" android:gravity="center_vertical|start" {font(f)} {TV} />'''
    L["big"] = f'''<LinearLayout {A} android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
    android:orientation="vertical" android:gravity="center">
    <TextView android:id="@+id/b_value" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
        android:gravity="center" android:maxLines="1" android:autoSizeTextType="uniform" android:autoSizeMinTextSize="14sp"
        android:autoSizeMaxTextSize="64sp" android:autoSizeStepGranularity="1sp" {font(f, True)} {TV} />
    <TextView android:id="@+id/b_caption" android:layout_width="match_parent" android:layout_height="wrap_content"
        android:gravity="center" android:singleLine="true" android:ellipsize="end" android:textSize="12sp" {font(f)} {TV} />
</LinearLayout>'''
    L["row"] = f'''<LinearLayout {A} android:id="@+id/r_root" android:layout_width="match_parent" android:layout_height="wrap_content"
    android:orientation="horizontal" android:gravity="center_vertical" android:layoutDirection="rtl" android:paddingTop="3dp" android:paddingBottom="3dp">
    <ImageView android:id="@+id/r_dot" android:layout_width="8dp" android:layout_height="8dp" android:layout_marginEnd="7dp"
        android:src="@drawable/w4_dot" android:importantForAccessibility="no" />
    <TextView android:id="@+id/r_title" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
        android:singleLine="true" android:ellipsize="end" android:textSize="13sp" {font(f, True)} {TV} />
    <TextView android:id="@+id/r_tail" android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginStart="6dp"
        android:singleLine="true" android:textSize="11.5sp" {font(f)} {TV} />
</LinearLayout>'''
    L["stat"] = f'''<LinearLayout {A} android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1"
    android:orientation="vertical" android:gravity="center" android:paddingStart="2dp" android:paddingEnd="2dp">
    <TextView android:id="@+id/s_value" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
        android:gravity="center" android:maxLines="1" android:autoSizeTextType="uniform" android:autoSizeMinTextSize="11sp"
        android:autoSizeMaxTextSize="30sp" android:autoSizeStepGranularity="1sp" {font(f, True)} {TV} />
    <TextView android:id="@+id/s_label" android:layout_width="match_parent" android:layout_height="wrap_content"
        android:gravity="center" android:singleLine="true" android:ellipsize="end" android:textSize="11sp" {font(f)} {TV} />
</LinearLayout>'''
    L["ring"] = f'''<LinearLayout {A} android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1"
    android:orientation="vertical" android:gravity="center" android:paddingStart="2dp" android:paddingEnd="2dp">
    <FrameLayout android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1">
        <ImageView android:id="@+id/g_track" android:layout_width="match_parent" android:layout_height="match_parent"
            android:scaleType="fitCenter" android:src="@drawable/w4_ring_track" android:importantForAccessibility="no" />
        <ImageView android:id="@+id/g_prog" android:layout_width="match_parent" android:layout_height="match_parent"
            android:scaleType="fitCenter" android:src="@drawable/w4_ring_prog" android:importantForAccessibility="no" />
        <TextView android:id="@+id/g_value" android:layout_width="match_parent" android:layout_height="match_parent"
            android:gravity="center" android:maxLines="1" android:autoSizeTextType="uniform" android:autoSizeMinTextSize="9sp"
            android:autoSizeMaxTextSize="26sp" android:autoSizeStepGranularity="1sp" {font(f, True)} {TV} />
    </FrameLayout>
    <TextView android:id="@+id/g_label" android:layout_width="match_parent" android:layout_height="wrap_content"
        android:gravity="center" android:singleLine="true" android:ellipsize="end" android:textSize="11sp" android:layout_marginTop="2dp" {font(f)} {TV} />
</LinearLayout>'''
    L["bar"] = f'''<LinearLayout {A} android:layout_width="match_parent" android:layout_height="wrap_content"
    android:orientation="vertical" android:paddingTop="2dp" android:paddingBottom="3dp">
    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal" android:layoutDirection="rtl">
        <TextView android:id="@+id/a_label" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
            android:singleLine="true" android:ellipsize="end" android:textSize="12sp" {font(f, True)} {TV} />
        <TextView android:id="@+id/a_value" android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:singleLine="true" android:textSize="11.5sp" {font(f)} {TV} />
    </LinearLayout>
    <FrameLayout android:layout_width="match_parent" android:layout_height="7dp" android:layout_marginTop="3dp" android:layoutDirection="rtl">
        <ImageView android:id="@+id/a_track" android:layout_width="match_parent" android:layout_height="match_parent"
            android:scaleType="fitXY" android:src="@drawable/w4_bar_track" android:importantForAccessibility="no" />
        <ImageView android:id="@+id/a_fill" android:layout_width="match_parent" android:layout_height="match_parent"
            android:scaleType="fitXY" android:src="@drawable/w4_bar_clip" android:importantForAccessibility="no" />
    </FrameLayout>
</LinearLayout>'''
    L["col"] = f'''<LinearLayout {A} android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1"
    android:orientation="vertical" android:gravity="center_horizontal" android:paddingStart="3dp" android:paddingEnd="3dp">
    <FrameLayout android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1">
        <ImageView android:id="@+id/c_track" android:layout_width="match_parent" android:layout_height="match_parent"
            android:scaleType="fitXY" android:src="@drawable/w4_col_track" android:importantForAccessibility="no" />
        <ImageView android:id="@+id/c_fill" android:layout_width="match_parent" android:layout_height="match_parent"
            android:scaleType="fitXY" android:src="@drawable/w4_col_clip" android:importantForAccessibility="no" />
    </FrameLayout>
    <TextView android:id="@+id/c_label" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="3dp"
        android:gravity="center" android:singleLine="true" android:textSize="10.5sp" {font(f)} {TV} />
</LinearLayout>'''
    L["cell"] = f'''<FrameLayout {A} android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" android:padding="1.5dp">
    <ImageView android:id="@+id/k_bg" android:layout_width="match_parent" android:layout_height="match_parent"
        android:scaleType="fitXY" android:src="@drawable/w4_cell" android:importantForAccessibility="no" />
    <TextView android:id="@+id/k_text" android:layout_width="match_parent" android:layout_height="match_parent"
        android:gravity="center" android:maxLines="1" android:autoSizeTextType="uniform" android:autoSizeMinTextSize="7sp"
        android:autoSizeMaxTextSize="14sp" android:autoSizeStepGranularity="1sp" {font(f)} {TV} />
</FrameLayout>'''
    L["btn"] = f'''<FrameLayout {A} android:id="@+id/n_root" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1"
    android:paddingStart="3dp" android:paddingEnd="3dp" android:minHeight="34dp">
    <ImageView android:id="@+id/n_bg" android:layout_width="match_parent" android:layout_height="match_parent"
        android:scaleType="fitXY" android:src="@drawable/w4_btn" android:importantForAccessibility="no" />
    <TextView android:id="@+id/n_text" android:layout_width="match_parent" android:layout_height="match_parent"
        android:gravity="center" android:maxLines="1" android:autoSizeTextType="uniform" android:autoSizeMinTextSize="9sp"
        android:autoSizeMaxTextSize="14sp" android:autoSizeStepGranularity="1sp" android:paddingStart="6dp" android:paddingEnd="6dp" {font(f, True)} {TV} />
</FrameLayout>'''
    L["tclock"] = f'''<TextClock {A} android:id="@+id/t_clock" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
    android:gravity="center" android:textSize="44sp" android:singleLine="true" android:format12Hour="HH:mm" android:format24Hour="HH:mm"
    android:layoutDirection="ltr" android:textDirection="ltr" android:autoSizeTextType="uniform" android:autoSizeMinTextSize="16sp"
    android:autoSizeMaxTextSize="64sp" android:autoSizeStepGranularity="1sp" {font(f, True)} android:includeFontPadding="false" />'''
    L["timer"] = f'''<Chronometer {A} android:id="@+id/t_chrono" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
    android:gravity="center" android:textSize="34sp" android:singleLine="true" android:layoutDirection="ltr" android:textDirection="ltr" {font(f, True)} android:includeFontPadding="false" />'''
    # ---- notification content (real TextViews; text colours come from the shade's own notification styles)
    NT = 'android:textAppearance="@android:style/TextAppearance.Material.Notification.Title"'
    NB = 'android:textAppearance="@android:style/TextAppearance.Material.Notification"'
    NI = 'android:textAppearance="@android:style/TextAppearance.Material.Notification.Info"'
    prog = """<LinearLayout android:id="@+id/n_prog_row" android:layout_width="match_parent" android:layout_height="wrap_content"
        android:orientation="horizontal" android:gravity="center_vertical" android:layoutDirection="rtl" android:layout_marginTop="5dp">
        <ProgressBar android:id="@+id/n_prog" style="@android:style/Widget.Material.ProgressBar.Horizontal"
            android:layout_width="0dp" android:layout_height="6dp" android:layout_weight="1" android:max="1000" android:progress="0" />
        <TextView android:id="@+id/n_prog_txt" android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:layout_marginStart="8dp" android:singleLine="true" android:textSize="11.5sp" %s %s %s />
    </LinearLayout>"""
    L["nbig"] = f'''<LinearLayout {A} android:id="@+id/n_root" android:layout_width="match_parent" android:layout_height="wrap_content"
    android:orientation="vertical" android:layoutDirection="rtl">
    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal"
        android:gravity="center_vertical" android:layoutDirection="rtl">
        <TextView android:id="@+id/n_title" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
            android:maxLines="2" android:ellipsize="end" android:textSize="15sp" {NT} {font(f, True)} {TV} />
        <Chronometer android:id="@+id/n_chrono" android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:layout_marginStart="8dp" android:textSize="15sp" android:singleLine="true" android:layoutDirection="ltr"
            android:textDirection="ltr" android:visibility="gone" {NT} {font(f, True)} />
    </LinearLayout>
    <TextView android:id="@+id/n_body" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="2dp"
        android:maxLines="3" android:ellipsize="end" android:textSize="13sp" android:lineSpacingMultiplier="1.1" {NB} {font(f)} {TV} />
    <TextView android:id="@+id/n_facts" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="2dp"
        android:maxLines="2" android:ellipsize="end" android:textSize="12sp" android:visibility="gone" {NI} {font(f)} {TV} />
    {prog % (NI, font(f), TV)}
    <LinearLayout android:id="@+id/n_buttons" android:layout_width="match_parent" android:layout_height="36dp"
        android:layout_marginTop="8dp" android:orientation="horizontal" android:layoutDirection="rtl" android:visibility="gone" />
    <LinearLayout android:id="@+id/n_buttons2" android:layout_width="match_parent" android:layout_height="34dp"
        android:layout_marginTop="5dp" android:orientation="horizontal" android:layoutDirection="rtl" android:visibility="gone" />
</LinearLayout>'''
    L["nsmall"] = f'''<LinearLayout {A} android:id="@+id/n_root" android:layout_width="match_parent" android:layout_height="wrap_content"
    android:orientation="vertical" android:layoutDirection="rtl" android:gravity="center_vertical">
    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal"
        android:gravity="center_vertical" android:layoutDirection="rtl">
        <TextView android:id="@+id/n_title" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1"
            android:singleLine="true" android:ellipsize="end" android:textSize="14sp" {NT} {font(f, True)} {TV} />
        <Chronometer android:id="@+id/n_chrono" android:layout_width="wrap_content" android:layout_height="wrap_content"
            android:layout_marginStart="8dp" android:textSize="14sp" android:singleLine="true" android:layoutDirection="ltr"
            android:textDirection="ltr" android:visibility="gone" {NT} {font(f, True)} />
    </LinearLayout>
    <TextView android:id="@+id/n_body" android:layout_width="match_parent" android:layout_height="wrap_content"
        android:singleLine="true" android:ellipsize="end" android:textSize="12.5sp" {NB} {font(f)} {TV} />
    {prog % (NI, font(f), TV)}
</LinearLayout>'''
    return L

COMMON = {
    "hbox": f'''<LinearLayout {A} android:id="@+id/x_box" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
    android:orientation="horizontal" android:layoutDirection="rtl" />''',
    "hboxw": f'''<LinearLayout {A} android:id="@+id/x_box" android:layout_width="match_parent" android:layout_height="wrap_content"
    android:orientation="horizontal" android:layoutDirection="rtl" />''',
    "hboxl": f'''<LinearLayout {A} android:id="@+id/x_box" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
    android:orientation="horizontal" android:layoutDirection="ltr" />''',
    "vbox": f'''<LinearLayout {A} android:id="@+id/x_box" android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1"
    android:orientation="vertical" />''',
    "vboxw": f'''<LinearLayout {A} android:id="@+id/x_box" android:layout_width="match_parent" android:layout_height="wrap_content"
    android:orientation="vertical" />''',
    "space": f'''<FrameLayout {A} android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1" />''',
    "gap": f'''<FrameLayout {A} android:id="@+id/x_gap" android:layout_width="match_parent" android:layout_height="6dp" />''',
    "img": f'''<ImageView {A} android:id="@+id/i_img" android:layout_width="match_parent" android:layout_height="0dp" android:layout_weight="1"
    android:scaleType="fitCenter" android:importantForAccessibility="no" />''',
    "root": f'''<FrameLayout {A} android:id="@android:id/background" android:layout_width="match_parent" android:layout_height="match_parent"
    android:clipToOutline="true">
    <ImageView android:id="@+id/w_bg" android:layout_width="match_parent" android:layout_height="match_parent"
        android:scaleType="fitXY" android:src="@drawable/w4_bg_sys" android:importantForAccessibility="no" />
    <LinearLayout android:id="@+id/w_content" android:layout_width="match_parent" android:layout_height="match_parent"
        android:orientation="vertical" android:layoutDirection="rtl" android:paddingStart="@dimen/w4_pad" android:paddingEnd="@dimen/w4_pad"
        android:paddingTop="@dimen/w4_pad_v" android:paddingBottom="@dimen/w4_pad_v" />
</FrameLayout>''',
    "loading": f'''<FrameLayout {A} android:id="@android:id/background" android:layout_width="match_parent" android:layout_height="match_parent"
    android:clipToOutline="true" android:background="@drawable/w4_bg_preview">
    <TextView android:layout_width="match_parent" android:layout_height="match_parent" android:gravity="center"
        android:text="برنامه‌ریز کنکور" android:textColor="#FF5B6CF0" android:textSize="14sp" {font("vazirmatn", True)} />
</FrameLayout>''',
}

def drawables():
    D = {}
    shape = lambda body: f'<shape {A} android:shape="rectangle">{body}</shape>'
    D["w4_bg_sys"] = shape('<solid android:color="#FFFFFFFF"/><corners android:radius="@dimen/w4_radius"/>')
    for r in [0, 8, 12, 16, 20, 24, 28, 32, 40]:
        D[f"w4_bg_r{r}"] = shape(f'<solid android:color="#FFFFFFFF"/><corners android:radius="{r}dp"/>')
    D["w4_bg_preview"] = shape('<solid android:color="@color/w4_preview_bg"/><corners android:radius="@dimen/w4_radius"/>')
    D["w4_dot"] = f'<shape {A} android:shape="oval"><solid android:color="#FFFFFFFF"/><size android:width="8dp" android:height="8dp"/></shape>'
    D["w4_bar_track"] = shape('<solid android:color="#FFFFFFFF"/><corners android:radius="4dp"/>')
    D["w4_bar_fill"] = shape('<solid android:color="#FFFFFFFF"/><corners android:radius="4dp"/>')
    D["w4_bar_clip"] = f'<clip {A} android:drawable="@drawable/w4_bar_fill" android:clipOrientation="horizontal" android:gravity="start" />'
    D["w4_col_track"] = shape('<solid android:color="#FFFFFFFF"/><corners android:radius="5dp"/>')
    D["w4_col_fill"] = shape('<solid android:color="#FFFFFFFF"/><corners android:radius="5dp"/>')
    D["w4_col_clip"] = f'<clip {A} android:drawable="@drawable/w4_col_fill" android:clipOrientation="vertical" android:gravity="bottom" />'
    D["w4_cell"] = shape('<solid android:color="#FFFFFFFF"/><corners android:radius="5dp"/>')
    D["w4_btn"] = shape('<solid android:color="#FFFFFFFF"/><corners android:radius="14dp"/>')
    D["w4_touch"] = f'<ripple {A} android:color="#33888888"><item android:id="@android:id/mask"><shape android:shape="oval"><solid android:color="#FFFFFFFF"/></shape></item></ripple>'
    ring = lambda use: (f'<rotate {A} android:fromDegrees="-90" android:toDegrees="-90" android:pivotX="50%" android:pivotY="50%">'
            f'<shape android:shape="ring" android:innerRadiusRatio="2.9" android:thicknessRatio="11" android:useLevel="{use}">'
            '<solid android:color="#FFFFFFFF"/><size android:width="96dp" android:height="96dp"/></shape></rotate>')
    D["w4_ring_track"] = ring("false")
    D["w4_ring_prog"] = ring("true")
    vec = lambda path: (f'<vector {A} android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24" android:autoMirrored="false">'
                        f'<path android:fillColor="#FFFFFFFF" android:pathData="{path}"/></vector>')
    D["w4_ic_refresh"] = vec("M17.65,6.35A7.95,7.95 0,0 0,12 4a8,8 0,1 0,7.75 10h-2.08A6,6 0,1 1,12 6c1.66,0 3.14,0.69 4.22,1.78L13,11h7V4z")
    D["w4_ic_spark"] = vec("M12,2l2.4,6.6L21,11l-6.6,2.4L12,20l-2.4,-6.6L3,11l6.6,-2.4z")
    D["w4_ic_book"] = vec("M4,5.5C6.5,4 9.5,4 12,5.5 14.5,4 17.5,4 20,5.5V19C17.5,17.6 14.5,17.6 12,19 9.5,17.6 6.5,17.6 4,19z")
    D["w4_ic_clock"] = vec("M12,2A10,10 0,1 0,22 12,10,10 0,0 0,12 2zM12,20a8,8 0,1 1,8 -8,8,8 0,0 1,-8 8zM12.5,7H11v6l5.2,3.2 0.8,-1.3 -4.5,-2.7z")
    D["w4_ic_flame"] = vec("M13.5,0.7s0.7,2.6 0.7,4.7c0,2 -1.3,3.6 -3.3,3.6S7.5,7.4 7.5,5.4l0,-0.4C5.5,7.5 4.3,10.6 4.3,14c0,4.4 3.6,8 8,8s8,-3.6 8,-8C20.3,8.6 17.7,3.8 13.5,0.7z")
    D["w4_ic_target"] = vec("M12,2A10,10 0,1 0,22 12,10,10 0,0 0,12 2zM12,20a8,8 0,1 1,8 -8,8,8 0,0 1,-8 8zM12,6a6,6 0,1 0,6 6,6,6 0,0 0,-6 -6zM12,16a4,4 0,1 1,4 -4,4,4 0,0 1,-4 4zM12,10a2,2 0,1 0,2 2,2,2 0,0 0,-2 -2z")
    D["w4_ic_bulb"] = vec("M9,21c0,0.55 0.45,1 1,1h4c0.55,0 1,-0.45 1,-1v-1H9v1zM12,2C8.14,2 5,5.14 5,9c0,2.38 1.19,4.47 3,5.74V17c0,0.55 0.45,1 1,1h6c0.55,0 1,-0.45 1,-1v-2.26c1.81,-1.27 3,-3.36 3,-5.74 0,-3.86 -3.14,-7 -7,-7z")
    D["w4_ic_cal"] = vec("M19,4h-1V2h-2v2H8V2H6v2H5C3.9,4 3,4.9 3,6v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V6C21,4.9 20.1,4 19,4zM19,20H5V9h14z")
    D["w4_ic_chart"] = vec("M5,9.2h3V19H5zM10.6,5h2.8v14h-2.8zM16.2,13H19v6h-2.8z")
    D["w4_ic_quote"] = vec("M6,17h3l2,-4V7H5v6h3zM14,17h3l2,-4V7h-6v6h3z")
    D["w4_ic_star"] = vec("M12,17.3l6.2,3.7 -1.6,-7L22,9.2l-7.2,-0.6L12,2 9.2,8.6 2,9.2l5.4,4.7 -1.6,7z")
    D["w4_ic_school"] = vec("M5,13.2v4L12,21l7,-3.8v-4L12,17zM12,3L1,9l11,6 9,-4.9V17h2V9z")
    D["w4_ic_play"] = vec("M8,5v14l11,-7z")
    D["w4_ic_check"] = vec("M9,16.2L4.8,12l-1.4,1.4L9,19 21,7l-1.4,-1.4z")
    D["w4_ic_word"] = vec("M12.9,15.1l-2.5,-2.5 0,0c1.7,-1.9 3,-4.2 3.7,-6.5H17V4h-7V2H8v2H1v2h11.2c-0.7,1.9 -1.7,3.8 -3.1,5.3 -0.9,-1 -1.7,-2.1 -2.2,-3.3h-2c0.7,1.6 1.7,3.2 2.9,4.5l-5.1,5L4,19l5,-5 3.1,3.1zM18.5,10h-2L12,22h2l1.1,-3h4.8l1.1,3h2zM15.9,17l1.6,-4.3 1.6,4.3z")
    return D

def provider(k):
    key, cls, label, wc, hc, mwc, mhc, route = k
    low = key.lower()
    feats = "reconfigurable|configuration_optional"
    return f'''<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider {A}
    android:minWidth="{cw(wc)}dp" android:minHeight="{ch(hc)}dp"
    android:targetCellWidth="{wc}" android:targetCellHeight="{hc}"
    android:minResizeWidth="{cw(mwc)}dp" android:minResizeHeight="{ch(mhc)}dp"
    android:maxResizeWidth="1200dp" android:maxResizeHeight="1200dp"
    android:resizeMode="horizontal|vertical" android:widgetCategory="home_screen|keyguard"
    android:updatePeriodMillis="3600000"
    android:initialLayout="@layout/w4_loading"
    android:previewLayout="@layout/w4p_{low}"
    android:previewImage="@drawable/w4prev_{low}"
    android:configure="ir.konkur.planner.widget.WidgetConfigActivity"
    android:widgetFeatures="{feats}"
    android:description="@string/w4d_{low}" />
'''

def preview_layout(k):
    low = k[0].lower()
    return f'''<FrameLayout {A} android:id="@android:id/background" android:layout_width="match_parent" android:layout_height="match_parent"
    android:clipToOutline="true" android:background="@drawable/w4_bg_preview">
    <ImageView android:layout_width="match_parent" android:layout_height="match_parent" android:scaleType="fitCenter"
        android:src="@drawable/w4prev_{low}" android:contentDescription="@string/w4d_{low}" />
</FrameLayout>'''

def esc(t): return t.replace("&", "&amp;").replace("<", "&lt;").replace("'", "\\'").replace('"', '\\"')

def main():
    # remove v3 artefacts that are replaced
    for d, names in [("layout", ["widget_root"] + [f"wprev_{n}" for n in "clock month next quick quote reviews ring schedule streak tests week".split()]),
                     ("xml", [f"widget_{n}" for n in "clock month next quick quote reviews ring schedule streak tests week".split()])]:
        for n in names:
            p = f"{RES}/{d}/{n}.xml"
            if os.path.exists(p): os.remove(p)
    for n in "clock month next quick quote reviews ring schedule streak tests week".split():
        p = f"{RES}/drawable-nodpi/wprev_{n}.png"
        if os.path.exists(p): os.remove(p)
    hdr = '<?xml version="1.0" encoding="utf-8"?>\n'
    names = {}
    for i, f in enumerate(FONTS):
        for n, s in layouts(f).items():
            nm = f"w4_{n}_{f[:3]}"
            w(f"{RES}/layout/{nm}.xml", hdr + s + "\n")
            names.setdefault(n, []).append(nm)
    for n, s in COMMON.items():
        w(f"{RES}/layout/w4_{n}.xml", hdr + s + "\n")
    for n, s in drawables().items():
        w(f"{RES}/drawable/{n}.xml", hdr + s + "\n")
    for k in KINDS:
        w(f"{RES}/xml/w4_{k[0].lower()}.xml", provider(k))
        w(f"{RES}/layout/w4p_{k[0].lower()}.xml", hdr + preview_layout(k) + "\n")
    # dimens / colors / styles
    w(f"{RES}/values/w4_dimens.xml", hdr + '''<resources>
    <dimen name="w4_radius">24dp</dimen>
    <dimen name="w4_pad">14dp</dimen>
    <dimen name="w4_pad_v">10dp</dimen>
    <color name="w4_preview_bg">#FFF7F8FC</color>
</resources>
''')
    w(f"{RES}/values-night/w4_colors.xml", hdr + '<resources>\n    <color name="w4_preview_bg">#FF17181F</color>\n</resources>\n')
    w(f"{RES}/values-v31/w4_dimens.xml", hdr + '''<resources>
    <dimen name="w4_radius">@android:dimen/system_app_widget_background_radius</dimen>
</resources>
''')
    # strings (labels + descriptions); same text for fa and default (English phone: label stays Persian-only is wrong → English)
    EN = {"TODAY": "Today's plan", "NEXT": "Next session", "CLOCK": "Clock & date", "RING": "Today's progress", "WEEK": "Week chart",
          "QUICK": "Log and extend", "REVIEWS": "Today's reviews", "TESTS": "Today's tests", "STREAK": "Streak", "MONTH": "Month calendar",
          "QUOTE": "Hopeful quote", "TIMER": "Session timer", "SUBJECTS": "Subject rings", "OVERALL": "Overall read %",
          "KONKUR": "Days to Konkur", "NAHAEI": "Days to finals", "FEEDBACK": "Today's message", "TOMORROW": "Tomorrow",
          "DAYPROG": "Session and day progress", "HEAT": "Effort heatmap", "REPORT": "Mini report", "SARBAZ": "Soldier-teacher day",
          "SARBAZ_QUICK": "Soldier-teacher buttons", "TIP": "Tip of the day", "BARS": "Subject bars", "TIMELINE": "Today timeline",
          "NEXT3": "Next three", "DATE": "Today's date", "PASS": "Study pass", "BOOK": "Current book"}
    fa = "".join(f'    <string name="w4_{k[0].lower()}">{esc(k[2])}</string>\n    <string name="w4d_{k[0].lower()}">{esc(k[2])}</string>\n' for k in KINDS)
    en = "".join(f'    <string name="w4_{k[0].lower()}">{esc(EN[k[0]])}</string>\n    <string name="w4d_{k[0].lower()}">{esc(EN[k[0]])}</string>\n' for k in KINDS)
    w(f"{RES}/values/w4_strings.xml", hdr + "<resources>\n" + en + "</resources>\n")
    w(f"{RES}/values-fa/w4_strings.xml", hdr + "<resources>\n" + fa + "</resources>\n")
    # manifest fragment
    rec = "".join(f'''        <receiver android:name=".widget.{k[1]}" android:exported="true" android:label="@string/w4_{k[0].lower()}">
            <intent-filter><action android:name="android.appwidget.action.APPWIDGET_UPDATE" /></intent-filter>
            <meta-data android:name="android.appwidget.provider" android:resource="@xml/w4_{k[0].lower()}" />
        </receiver>
''' for k in KINDS)
    w("/workspace/konkur/app/tools/w4_manifest_fragment.xml", rec)
    # Kotlin table
    def arr(n): return "intArrayOf(" + ", ".join(f"R.layout.{x}" for x in names[n]) + ")"
    kinds = ",\n    ".join(f'{k[0]}({k[1]}::class.java, "{k[2]}", {k[3]}, {k[4]}, "{k[7]}", R.drawable.w4prev_{k[0].lower()})' for k in KINDS)
    classes = "\n".join(f"class {k[1]} : W4Provider(W4Kind.{k[0]})" for k in KINDS)
    kt = f'''package ir.konkur.planner.widget

import ir.konkur.planner.R

/* GENERATED by app/tools/gen_widgets.py — do not edit by hand. */

/** font index: 0 vazirmatn, 1 shabnam, 2 sahel, 3 samim */
object W4Res {{
    val FONTS = listOf({", ".join(repr(f).replace("'", '"') for f in FONTS)})
{chr(10).join(f"    val {n.upper()} = {arr(n)}" for n in names)}
    fun font(id: String?): Int = FONTS.indexOf(id).coerceAtLeast(0)
}}

enum class W4Kind(val cls: Class<out android.appwidget.AppWidgetProvider>, val fa: String, val cellsW: Int, val cellsH: Int, val route: String, val preview: Int) {{
    {kinds};
    companion object {{ fun of(cls: String?) = entries.firstOrNull {{ it.cls.name == cls }} }}
}}

{classes}
'''
    w(KT, kt)
    json.dump([{"key": k[0], "cls": k[1], "fa": k[2], "w": k[3], "h": k[4]} for k in KINDS], open("/workspace/konkur/app/tools/w4_kinds.json", "w"), ensure_ascii=False, indent=1)
    print("ok", len(KINDS), "kinds")

if __name__ == "__main__":
    main()
