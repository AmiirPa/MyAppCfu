#!/usr/bin/env bash
# Installs the MINIFIED RELEASE APK on the running emulator and captures the main screens
# on phone (portrait + landscape) and tablet (1600x2560 @ 320dpi), light / dark / AMOLED / dynamic color.
set -x
OUT=screens
mkdir -p "$OUT"
PKG=com.aistudio.konkoorensani.fhkzqp
APK=app/build/outputs/apk/release/app-release.apk
TAP="python3 .github/scripts/tap.py"

adb wait-for-device
adb shell settings put system screen_off_timeout 1800000
adb shell svc power stayon true
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard || true
adb install -r -g "$APK" || adb install -r "$APK"
adb shell pm list packages | grep -q "$PKG" && echo "INSTALLED_RELEASE_OK" | tee "$OUT/install.txt"
adb logcat -c
adb logcat -b crash -c || true
# The emulator's Pixel Launcher sometimes raises an ANR dialog over the app; hide/dismiss it so it never covers a shot.
adb shell settings put global hide_error_dialogs 1 || true
adb shell settings put global anr_show_background 0 || true
dismiss_dialogs() {
  adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS > /dev/null 2>&1 || true
  $TAP "Wait" > /dev/null 2>&1 || true
}

W=1080; H=2400
shot() {
  sleep "${2:-2}"
  dismiss_dialogs
  adb exec-out screencap -p > "$OUT/$1.png"
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  adb exec-out cat /sdcard/ui.xml > "$OUT/$1.xml" 2>/dev/null
}
back() { adb shell input keyevent KEYCODE_BACK; sleep 1.5; }
scroll_down() { adb shell input swipe $((W/2)) $((H*7/10)) $((W/2)) $((H*3/10)) 400; }
launch() {
  adb shell am force-stop $PKG
  adb shell am start -W -n $PKG/com.example.MainActivity
  sleep 9
  dismiss_dialogs
}

# ---------------- Phone, portrait, light ----------------
adb shell cmd uimode night no
launch
# First launch: «از کجا شروع کنیم؟» (v7-ui). The default path for new users is «از صفر».
shot 00_onboarding 2
$TAP "شروع می‌کنم" --contains; sleep 1
shot 01_today 2
scroll_down; shot 01b_today_scrolled 2
scroll_down; shot 01c_today_bottom 2

# Horizontal swipe between main tabs. RTL: next tab lives to the LEFT, so the finger moves left -> right.
launch
adb shell input swipe 150 1500 750 1500 1600 &
sleep 0.8
adb exec-out screencap -p > "$OUT/05a_swipe_midway.png"
wait
shot 05b_swipe_to_subjects 2
adb shell input swipe 150 1500 900 1500 500; shot 05c_swipe_to_tools 2
adb shell input swipe 150 1500 900 1500 500; shot 05d_swipe_to_me 2
adb shell input swipe 900 1500 150 1500 500; shot 05e_swipe_back_to_tools 2

# Lessons: subject -> book -> lesson (breadcrumbs; chapters are inline headers since v7-ui)
launch
$TAP "دروس"; shot 02_subjects 2
scroll_down; shot 02b_subjects_scrolled 2
scroll_down; scroll_down; shot 02d_subjects_bottom_optional 2
launch
$TAP "دروس"; sleep 1
$TAP "علوم و فنون ادبی"; shot 08_subject_detail 2
scroll_down; shot 08b_subject_books 2
$TAP "علوم و فنون ادبی ۱"; shot 08d_book 2
scroll_down; shot 08e_book_scrolled 2
$TAP "مبانی تحلیل متن" --contains; shot 08f_lesson_from_book 3
back; shot 08h_back_to_book 1
back; shot 08i_back_to_subject 1
# A grade-11/12 book lesson: the «اول این‌ها رو بلد باش» box at the top
launch
$TAP "دروس"; sleep 1
$TAP "عربی"; sleep 2
$TAP "عربی، زبان قرآن ۲" --contains; sleep 2
$TAP "درس" --contains --index 1; shot 08j_lesson_prereq_box 3
scroll_down; shot 08k_lesson_prereq_box_scrolled 2

# v7-structure: هایلایت/زیرخط ماژیکی در ۳ درس (عربی، فارسی، جامعه‌شناسی) — مقدمه (راهنمای رنگ) + گام ۱
HS="python3 .github/scripts/hswipe.py"
for SUBJ in "عربی|عربی، زبان قرآن ۱|ar" "فارسی|فارسی ۱|fa" "جامعه‌شناسی|جامعه‌شناسی ۱|soc"; do
  S=${SUBJ%%|*}; R=${SUBJ#*|}; B=${R%%|*}; K=${R#*|}
  launch
  $TAP "دروس"; sleep 1
  $TAP "$S"; sleep 2
  $TAP "$B" --contains; sleep 2
  $TAP "درس" --contains --index 1; shot "14_marks_${K}_intro" 3
  scroll_down; shot "14_marks_${K}_intro_2" 2
  $TAP "متوجه شدم"; shot "14_marks_${K}_step1" 3
  scroll_down; shot "14_marks_${K}_step1_2" 2
done
# v7-structure: پیمایش افقی — ردیف فیلتر «انتخاب درس برای آزمون» (قبل/بعد از کشیدن به راست)
launch
$TAP "ابزارها"; sleep 1
$TAP "تمرین و آزمون"; sleep 2
$TAP "آزمون کوتاه"; shot 15_hscroll_before 2
$HS "همه" 700 | tee "$OUT/15_hscroll.txt"; shot 15_hscroll_after 2

# Search in lessons
launch
$TAP "دروس"; sleep 1
$TAP "جستجو در نام درس" --contains; sleep 1
adb shell input text "Vision"; sleep 2
adb shell input keyevent KEYCODE_BACK; shot 02c_subjects_search 2

# Today's pick -> lesson + lesson memorization
launch
$TAP "شروع"; $TAP "ادامه"; shot 09_lesson 3
scroll_down; shot 09a_lesson_intro_scrolled 2
$TAP "قسمت‌های حفظی این درس"; shot 09c_lesson_memorize 2
back
$TAP "متوجه شدم"; shot 09b_lesson_next_section 2
# v7-structure: نمودار درختی/مایندمپ و کارت‌های کدینگ (گام ۱ درس) — باید هیچ متنی بریده یا ناخوانا نباشد
$TAP "نقشهٔ ذهنی، کدینگ و نمودار متحرک" --contains
scroll_down; shot 09m_mindmap_1 2
scroll_down; shot 09m_mindmap_2 2
scroll_down; shot 09m_mindmap_3 2
$TAP "کدینگ و رمزها" --contains; shot 09n_coding_1 2
scroll_down; shot 09n_coding_2 2
$TAP "دیدن = زدن" --contains; shot 09o_reflex 2

# Tools (Practice inside)
launch
$TAP "ابزارها"; shot 03_tools 2
scroll_down; shot 03b_tools_scrolled 2
launch
$TAP "ابزارها"; sleep 1
$TAP "تمرین و آزمون"; shot 10_practice 2
back
launch
$TAP "ابزارها"; sleep 1
$TAP "منابع و ابزارهای درسی"; shot 10b_resources 2
# Optional library: the single entry at the bottom of «دروس»
launch
$TAP "دروس"; sleep 1
scroll_down; scroll_down; scroll_down; sleep 1
$TAP "کتابخانهٔ اختیاری"; shot 10c_optional_library 2
$TAP "نگارش" --contains; shot 10d_optional_shelf 2
$TAP "بخش ۱" --contains; shot 10e_optional_lesson 3

# Me + Settings (one grouped page)
launch
$TAP "من"; shot 04_me 2
scroll_down; shot 04b_me_scrolled 2
launch
$TAP "من"; sleep 1
$TAP "تنظیمات"; shot 06_settings 2
scroll_down; shot 06b_settings_reading 2
scroll_down; shot 06c_settings_study 2
scroll_down; shot 06d_settings_bottom 2

# Background library (ui/calm/art/backgrounds): picker grid + several scenes on Today.
# The picker is a grid inside Settings, so scroll in small steps until the tile label is on screen.
pick_bg() {
  launch
  $TAP "من"; sleep 1
  $TAP "تنظیمات"; sleep 1
  for i in 1 2 3 4 5 6 7; do
    if $TAP "$1" | grep -q "^tap"; then sleep 1; return 0; fi
    adb shell input swipe $((W/2)) $((H*6/10)) $((W/2)) $((H*4/10)) 300; sleep 1
  done
  echo "WARN background tile '$1' not found"
}
launch
$TAP "من"; sleep 1
$TAP "تنظیمات"; sleep 1
adb shell input swipe $((W/2)) $((H*7/10)) $((W/2)) $((H*4/10)) 400; shot 06f_settings_bg_picker 2
for BG in "شفق قطبی:aurora" "آسمان پرستاره:starfield" "موج دریا:ocean" "کاشی گره:girih" "رشته‌کوه:mountains" "کاغذ و جوهر:paper" "شهر در شب:nightcity" "قفسهٔ کتابخانه:library" "سحابی:nebula" "شکوفه‌های بهاری:sakura"; do
  LABEL="${BG%%:*}"; NAME="${BG##*:}"
  pick_bg "$LABEL"
  launch
  shot "06e_today_bg_$NAME" 2
done
pick_bg "سپیده‌دم"

# Memorization hub + subject + search (single entry: Tools tab)
launch
$TAP "ابزارها"; sleep 1
$TAP "قسمت‌های حفظی"; shot 07_memorize_hub 2
$TAP "جستجو در همهٔ حفظی‌ها" --contains; sleep 1
adb shell input text "Vision"; sleep 2
adb shell input keyevent KEYCODE_BACK; shot 07d_memorize_search 2
launch
$TAP "ابزارها"; sleep 1
$TAP "قسمت‌های حفظی"; sleep 1
$TAP "عربی" --contains; shot 07b_memorize_subject 2
scroll_down; shot 07c_memorize_subject_scrolled 2

# ---------------- Dark ----------------
adb shell cmd uimode night yes
launch
shot 11_today_dark 2
$TAP "شروع"; $TAP "ادامه"; sleep 2; $TAP "متوجه شدم"; sleep 2
$TAP "نقشهٔ ذهنی، کدینگ و نمودار متحرک" --contains
scroll_down; shot 11m_mindmap_dark 2
scroll_down; shot 11m_mindmap_dark_2 2
$TAP "کدینگ و رمزها" --contains; shot 11n_coding_dark 2
launch
$TAP "دروس"; shot 11b_subjects_dark 2
$TAP "ابزارها"; shot 11c_tools_dark 2
$TAP "من"; shot 11d_me_dark 2

# Background scenes, dark variants
for BG in "تپه‌های کویر:dunes" "باران روی شیشه:rain" "برف:snow" "ابرهای غروب:sunset"; do
  LABEL="${BG%%:*}"; NAME="${BG##*:}"
  pick_bg "$LABEL"
  launch
  shot "11e_today_dark_bg_$NAME" 2
done
pick_bg "سپیده‌دم"

# AMOLED (theme mode «مشکی» in Settings › ظاهر و نمایش)
launch
$TAP "من"; sleep 1
$TAP "تنظیمات"; sleep 1
$TAP "مشکی"; shot 12a_settings_amoled 2
launch
shot 12_today_amoled 2
$TAP "دروس"; shot 12b_subjects_amoled 2

# Dynamic color (Material You) on
launch
$TAP "من"; sleep 1
$TAP "تنظیمات"; sleep 1
$TAP "خودکار"; sleep 1
$TAP "رنگ پویا" --contains; shot 13a_settings_dynamic 2
adb shell cmd uimode night no
launch
shot 13_today_dynamic 2
$TAP "ابزارها"; shot 13b_tools_dynamic 2
# back to the default (warm built-in palette) for the remaining shots
launch
$TAP "من"; sleep 1
$TAP "تنظیمات"; sleep 1
$TAP "رنگ پویا" --contains; sleep 1

# ---------------- Landscape phone ----------------
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
W=2400; H=1080
launch
shot 14_landscape_today 3
$TAP "دروس"; shot 14b_landscape_subjects 2
scroll_down; sleep 1
$TAP "علوم و فنون ادبی"; shot 14c_landscape_subject 2
launch
$TAP "شروع"; $TAP "ادامه"; shot 14d_landscape_lesson 3
adb shell settings put system user_rotation 0

# ---------------- Tablet (1600x2560 @ 320dpi) ----------------
adb shell wm size 1600x2560
adb shell wm density 320
W=1600; H=2560
launch
shot 15_tablet_today 3
$TAP "دروس"; shot 15b_tablet_subjects 2
$TAP "علوم و فنون ادبی"; shot 15c_tablet_subject 2
launch
$TAP "ابزارها"; shot 15d_tablet_tools 2
launch
$TAP "شروع"; $TAP "ادامه"; shot 15e_tablet_lesson 3
# tablet landscape
adb shell settings put system user_rotation 1
W=2560; H=1600
launch
shot 16_tablet_landscape_today 3
$TAP "دروس"; shot 16b_tablet_landscape_subjects 2
adb shell settings put system user_rotation 0
adb shell wm size reset
adb shell wm density reset

# ---------------- Graphics Pro QA: 360dp, 411dp @ font 1.6, 840dp (practice / quiz / flashcard / review / exam hub / settings) ----------------
qa_pass() {
  P=$1
  launch
  shot "${P}_01_today" 3
  scroll_down; shot "${P}_01b_today_scrolled" 2
  launch
  $TAP "ابزارها"; sleep 1
  $TAP "تمرین و آزمون"; shot "${P}_02_practice" 2
  scroll_down; shot "${P}_02b_practice_scrolled" 2
  $TAP "آزمون کوتاه"; shot "${P}_03_pick_subject" 2
  $TAP "تاریخ" --contains; shot "${P}_04_quiz" 3
  $TAP "۱"; shot "${P}_04b_quiz_answered" 2
  scroll_down; shot "${P}_04c_quiz_solution" 2
  for i in 1 2 3 4 5 6 7 8 9 10; do $TAP "سؤال بعدی" > /dev/null 2>&1 || true; $TAP "رد شو" > /dev/null 2>&1 || true; $TAP "دیدن نتیجه" > /dev/null 2>&1 || true; done
  shot "${P}_05_quiz_result" 4
  launch
  $TAP "ابزارها"; sleep 1
  $TAP "تمرین و آزمون"; sleep 2
  $TAP "فلش‌کارت"; sleep 2
  $TAP "تاریخ" --contains; shot "${P}_06_flashcard" 3
  $TAP "نمایش پاسخ"; shot "${P}_06b_flashcard_answer" 2
  back; back
  $TAP "شروع مرور"; $TAP "وضعیت مرور"; shot "${P}_07_review" 2
  back
  $TAP "کنکور و نهایی"; shot "${P}_08_exam_hub" 3
  scroll_down; shot "${P}_08b_exam_hub_scrolled" 2
  launch
  $TAP "دروس"; shot "${P}_09_subjects" 2
  $TAP "علوم و فنون ادبی"; shot "${P}_09b_subject_books" 2
  launch
  $TAP "من"; sleep 1
  $TAP "تنظیمات"; shot "${P}_10_settings" 2
  scroll_down; shot "${P}_10b_settings_scrolled" 2
}
adb shell wm size 1080x2400; adb shell wm density 480; W=1080; H=2400
qa_pass gp360
adb shell wm size reset; adb shell wm density reset
adb shell settings put system font_scale 1.6
qa_pass gp411f16
adb shell settings put system font_scale 1.0
adb shell wm size 1680x2400; adb shell wm density 320; W=1680; H=2400
qa_pass gp840
adb shell wm size reset; adb shell wm density reset; W=1080; H=2400

adb logcat -d -t 4000 > "$OUT/logcat.txt" || true
adb logcat -d -b crash > "$OUT/crash.txt" || true
grep -E "FATAL EXCEPTION|AndroidRuntime: Process: $PKG" "$OUT/logcat.txt" > "$OUT/fatal.txt" || true
echo "crash.txt bytes: $(wc -c < "$OUT/crash.txt")  fatal lines: $(wc -l < "$OUT/fatal.txt")"
ls -la "$OUT"
