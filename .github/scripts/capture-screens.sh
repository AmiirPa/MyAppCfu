#!/usr/bin/env bash
# Installs the debug APK on the running emulator and captures the main screens.
set -x
OUT=screens
mkdir -p "$OUT"
PKG=com.aistudio.konkoorensani.fhkzqp
APK=app/build/outputs/apk/debug/app-debug.apk
TAP="python3 .github/scripts/tap.py"

adb wait-for-device
adb shell settings put system screen_off_timeout 1800000
adb shell svc power stayon true
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard || true
adb install -r -g "$APK"
adb logcat -c

shot() {
  sleep "${2:-2}"
  adb exec-out screencap -p > "$OUT/$1.png"
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  adb exec-out cat /sdcard/ui.xml > "$OUT/$1.xml" 2>/dev/null
}
back() { adb shell input keyevent KEYCODE_BACK; sleep 1.5; }
scroll_down() { adb shell input swipe 540 1700 540 700 400; }
launch() {
  adb shell am force-stop $PKG
  adb shell am start -W -n $PKG/com.example.MainActivity
  sleep 10
}

adb shell cmd uimode night no
launch
shot 01_today 2
scroll_down; shot 01b_today_scrolled 2
scroll_down; shot 01c_today_bottom 2

# Horizontal swipe between main tabs. RTL: next tab lives to the LEFT, so the finger moves left -> right.
launch
adb shell input swipe 150 1200 750 1200 1600 &
sleep 0.8
adb exec-out screencap -p > "$OUT/05a_swipe_midway.png"
wait
shot 05b_swipe_to_subjects 2
adb shell input swipe 150 1200 950 1200 300
shot 05c_swipe_to_tools 2
adb shell input swipe 950 1200 150 1200 300
shot 05d_swipe_back_to_subjects 2

# Bottom tabs by tapping
launch
$TAP "دروس"; shot 02_subjects 2
scroll_down; shot 02b_subjects_scrolled 2
$TAP "ابزارها"; shot 03_tools 2
scroll_down; shot 03b_tools_scrolled 2
$TAP "من"; shot 04_me 2
scroll_down; shot 04b_me_scrolled 2

# Settings (from "من")
launch
$TAP "من"; sleep 1
$TAP "تنظیمات"; shot 06_settings 2
$TAP "ظاهر و نمایش"; shot 06b_settings_appearance 2
back
$TAP "متن و خواندن"; shot 06c_settings_reading 2
back
scroll_down; shot 06d_settings_scrolled 2

# Memorization (from دروس)
launch
$TAP "دروس"; sleep 1
$TAP "قسمت‌های حفظی"; shot 07_memorize_hub 2
$TAP "عربی" --contains; shot 07b_memorize_subject 2
scroll_down; shot 07c_memorize_subject_scrolled 2

# Subject detail + lesson
launch
$TAP "دروس"; sleep 1
$TAP "علوم و فنون ادبی"; shot 08_subject_detail 2
$TAP "ابزارها و منابع این درس" ; shot 08c_subject_tools 2
back
scroll_down; shot 08b_subject_detail_scrolled 2

launch
$TAP "شروع مطالعه"; $TAP "ادامهٔ مطالعه"; shot 09_lesson 3
$TAP "قسمت‌های حفظی این درس"; shot 09c_lesson_memorize 2
back
$TAP "متوجه شدم"; shot 09b_lesson_next_section 2

# Practice now lives under ابزارها
launch
$TAP "ابزارها"; sleep 1
$TAP "تمرین و آزمون"; shot 10_practice 2
back
$TAP "منابع و ابزارهای درسی"; shot 10b_resources 2

# Dark theme
adb shell cmd uimode night yes
launch
shot 11_today_dark 2
$TAP "دروس"; shot 11b_subjects_dark 2
$TAP "ابزارها"; shot 11c_tools_dark 2
$TAP "من"; shot 11d_me_dark 2
$TAP "تنظیمات"; shot 11e_settings_dark 2
adb shell cmd uimode night no

adb logcat -d -t 3000 > "$OUT/logcat.txt" || true
adb logcat -d -b crash > "$OUT/crash.txt" || true
ls -la "$OUT"
