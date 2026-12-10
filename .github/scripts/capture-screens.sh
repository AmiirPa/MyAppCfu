#!/usr/bin/env bash
# Installs the MINIFIED RELEASE APK on the running emulator and captures screenshots.
#
# Order: the KEY shots come first (lesson reader with very-important underlines, light + dark at 360dp,
# Settings › «خط زیر نکته‌های مهم», an exam review with set formulas), then the full visual tour
# (phone portrait light/dark/AMOLED/dynamic, landscape, tablet).
#
# Why it is built this way (runs 47866342384, 47701824241, 47700204980, 47332430170, 47880442245): the emulator
# process crashed (host «Segmentation fault» in the SwiftShader/gfxstream renderer, seen in 47880442245) soon after
# the app started, so the workflow now boots it with `-gpu guest` (rendering inside the guest). Before that it («device offline» → «device 'emulator-5554' not found»), every
# later `screencap` wrote a 0-byte PNG, `adb logcat -d` then waited for the device until the step timed out, and
# the step was continue-on-error, so the run still looked green. Now:
#   * every adb call has a timeout, logcat streams to a file from the start;
#   * before each section the device is health-checked; if it is gone, host diagnostics are saved and the
#     emulator is started again (guest-side rendering) and the section is retried once;
#   * a PNG is only kept if it is a real PNG; at the end the script FAILS (exit 1) when a key shot is missing
#     or most shots are empty.
# Run 47895050840 (gpu guest): all 113 PNGs were real, but the guest renderer draws ~1 frame/s, so a 300–400 ms
# `input swipe` scrolled only ~100 px (Settings never got past «پس‌زمینه», so «خط زیر نکته‌های مهم» was never
# reached), and the lesson search used labels this lesson doesn't have. Now scrolling is a slow finger drag
# (`input motionevent` DOWN/MOVE…/UP spread over several frames, no fling), every UI dump deletes the old
# /sdcard/ui.xml first (a failed dump must not return the previous screen), and the key lesson is opened from
# «امروز › شروع» and checked to really be the reader.
set -x
OUT=screens
mkdir -p "$OUT"
export ANDROID_SERIAL=emulator-5554
PKG=com.aistudio.konkoorensani.fhkzqp
APK=app/build/outputs/apk/release/app-release.apk
# Tap by label; the old dump is removed first so tap.py never reads a stale screen.
tap_by_label() { timeout 90 "$ADB_BIN" shell rm -f /sdcard/ui.xml > /dev/null 2>&1; timeout 120 python3 .github/scripts/tap.py "$@"; }
TAP=tap_by_label
HS="python3 .github/scripts/hswipe.py"
ADB_BIN=$(command -v adb)
EMU_BIN="${ANDROID_HOME:-/usr/local/lib/android/sdk}/emulator/emulator"
RELAUNCHES=0
MAX_RELAUNCHES=3
LOGCAT_PID=""

# Every adb call is bounded: a dead emulator must never hang the run («- waiting for device -»).
adb() { timeout 90 "$ADB_BIN" "$@"; }

host_diag() {
  {
    echo "=== host diagnostics $(date -u +%FT%TZ) ($1) ==="
    free -m || true
    uptime || true
    pgrep -a qemu || echo "no qemu process"
    pgrep -a -f emulator | head -5 || true
    "$ADB_BIN" devices -l || true
    sudo dmesg 2>/dev/null | tail -40 || true
    ls -la /tmp/android-runner/ 2>/dev/null || true
    ls -la /tmp/android-*/ 2>/dev/null | head -20 || true
  } >> "$OUT/host-diag.txt" 2>&1
}

alive() {
  [ "$(timeout 15 "$ADB_BIN" get-state 2>/dev/null)" = "device" ] &&
    [ "$(timeout 15 "$ADB_BIN" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]
}

start_logcat() {
  [ -n "$LOGCAT_PID" ] && kill "$LOGCAT_PID" 2>/dev/null
  ( "$ADB_BIN" logcat -v time >> "$OUT/logcat.txt" 2>&1 & echo $! > /tmp/logcat.pid )
  LOGCAT_PID=$(cat /tmp/logcat.pid)
}

prepare_device() {
  adb shell settings put system screen_off_timeout 1800000
  adb shell svc power stayon true
  adb shell input keyevent KEYCODE_WAKEUP
  adb shell wm dismiss-keyguard || true
  adb shell settings put global window_animation_scale 0.0 || true
  adb shell settings put global transition_animation_scale 0.0 || true
  adb shell settings put global animator_duration_scale 0.0 || true
  # The emulator's Pixel Launcher sometimes raises an ANR dialog over the app; hide/dismiss it so it never covers a shot.
  adb shell settings put global hide_error_dialogs 1 || true
  adb shell settings put global anr_show_background 0 || true
}

# Start the emulator again after it died, rendering inside the guest (no host gfxstream/SwiftShader renderer,
# which segfaulted in run 47880442245).
relaunch_emulator() {
  RELAUNCHES=$((RELAUNCHES + 1))
  host_diag "before relaunch $RELAUNCHES"
  echo "EMULATOR LOST — relaunch $RELAUNCHES/$MAX_RELAUNCHES" | tee -a "$OUT/emulator-events.txt"
  [ "$RELAUNCHES" -gt "$MAX_RELAUNCHES" ] && return 1
  "$ADB_BIN" emu kill > /dev/null 2>&1 || true
  sleep 3
  pkill -f qemu-system > /dev/null 2>&1 || true
  sleep 2
  local gpu=guest
  # Started in a subshell so it is not a child of this script: a later bare `wait` must never wait for it.
  ( nohup "$EMU_BIN" -port 5554 -avd test -no-window -gpu "$gpu" -noaudio -no-boot-anim -camera-back none -no-snapshot \
    > "$OUT/emulator-relaunch-$RELAUNCHES.txt" 2>&1 & )
  timeout 60 "$ADB_BIN" wait-for-device || true
  for i in $(seq 1 90); do
    alive && break
    sleep 4
  done
  if ! alive; then
    echo "relaunch $RELAUNCHES did not boot" | tee -a "$OUT/emulator-events.txt"
    return 1
  fi
  echo "relaunch $RELAUNCHES booted (gpu=$gpu)" | tee -a "$OUT/emulator-events.txt"
  prepare_device
  start_logcat
  # The app stays installed on the AVD's userdata; reinstall only if it is missing.
  adb shell pm list packages | grep -q "$PKG" || adb install -r -g "$APK"
  return 0
}

ensure_alive() {
  alive && return 0
  relaunch_emulator
}

dismiss_dialogs() {
  adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS > /dev/null 2>&1 || true
  timeout 60 python3 .github/scripts/tap.py "Wait" > /dev/null 2>&1 || true
}

W=1080; H=2400
EMPTY_SHOTS=0
shot() {
  sleep "${2:-2}"
  dismiss_dialogs
  local f="$OUT/$1.png"
  for attempt in 1 2 3; do
    adb exec-out screencap -p > "$f.tmp" 2>/dev/null
    # A real PNG starts with \x89PNG and is never tiny.
    if [ "$(head -c 4 "$f.tmp" | od -An -c | tr -d ' ')" = "211PNG" ] && [ "$(wc -c < "$f.tmp")" -gt 2000 ]; then
      mv "$f.tmp" "$f"
      break
    fi
    sleep 2
  done
  if [ -f "$f.tmp" ]; then
    rm -f "$f.tmp"
    echo "EMPTY $1" | tee -a "$OUT/empty-shots.txt"
    EMPTY_SHOTS=$((EMPTY_SHOTS + 1))
    return 1
  fi
  adb shell rm -f /sdcard/ui.xml > /dev/null 2>&1
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  adb exec-out cat /sdcard/ui.xml > "$OUT/$1.xml" 2>/dev/null
  [ -s "$OUT/$1.xml" ] || rm -f "$OUT/$1.xml"
  return 0
}
back() { adb shell input keyevent KEYCODE_BACK; sleep 1.5; }
# drag X Y1 Y2 [STEPS]: a slow finger drag. With `-gpu guest` the app draws about one frame per second, and a
# 300–400 ms `input swipe` arrived inside one or two frames and scrolled only ~100 px. DOWN, several MOVEs with
# pauses and a short rest before UP spread the gesture over many frames (and leave no fling to cancel).
drag() {
  local x=$1 y1=$2 y2=$3 n=${4:-6} i y cmd out
  cmd="input motionevent DOWN $x $y1"
  for i in $(seq 1 "$n"); do
    y=$(( y1 + (y2 - y1) * i / n ))
    cmd="$cmd; sleep 0.25; input motionevent MOVE $x $y"
  done
  cmd="$cmd; sleep 0.8; input motionevent UP $x $y2"
  out=$(adb shell "$cmd" 2>&1)
  if echo "$out" | grep -qiE "error|unknown|usage|exception"; then
    echo "WARN motionevent drag failed, falling back to a slow swipe: $(echo "$out" | head -2)"
    adb shell input swipe "$x" "$y1" "$x" "$y2" 2000
  fi
  sleep 1.5
}
scroll_down() { drag $((W/2)) $((H*7/10)) $((H*3/10)); }
scroll_small() { drag $((W/2)) $((H*6/10)) $((H*4/10)) 4; }
launch() {
  adb shell am force-stop $PKG
  adb shell am start -W -n $PKG/com.example.MainActivity
  sleep 9
  dismiss_dialogs
  [ "${KEEP_ONBOARDING:-0}" = 1 ] || skip_onboarding
}
# «از کجا شروع کنیم؟» stays up until a choice is made; every section except key_onboarding gets past it.
skip_onboarding() {
  if on_screen "از کجا شروع کنیم" > /dev/null; then
    $TAP "از صفر شروع می‌کنم" --contains; sleep 2
    on_screen "از کجا شروع کنیم" > /dev/null && { $TAP "بعداً"; sleep 2; }
  fi
}

# on_screen "A|B|C": prints the first label (of the |-separated list) whose text/content-desc is visible
# on screen, with its centre, e.g. «رابطهٔ کلیدی 540 1210». Exit 1 when none is visible.
on_screen() {
  adb shell rm -f /sdcard/ui.xml > /dev/null 2>&1
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  adb exec-out cat /sdcard/ui.xml 2>/dev/null | python3 -c '
import re, sys, xml.etree.ElementTree as ET
labels = sys.argv[1].split("|")
raw = sys.stdin.buffer.read().decode("utf-8", "ignore")
try:
    root = ET.fromstring(raw or "<hierarchy/>")
except Exception:
    sys.exit(1)
for lab in labels:
    for n in root.iter("node"):
        t = (n.get("text") or "") + " " + (n.get("content-desc") or "")
        if lab in t:
            m = re.findall(r"\d+", n.get("bounds") or "")
            if len(m) == 4:
                x1, y1, x2, y2 = map(int, m)
                if x2 > x1 and y2 > y1:
                    print(lab, (x1 + x2) // 2, (y1 + y2) // 2)
                    sys.exit(0)
sys.exit(1)
' "$1"
}

# scroll_find "A|B" N: scrolls down (small steps) up to N times until one of the labels is visible.
scroll_find() {
  local hit
  for i in $(seq 0 "${2:-10}"); do
    if hit=$(on_screen "$1"); then echo "$hit"; return 0; fi
    scroll_small; sleep 1.2
  done
  return 1
}

# Brings the found label to the upper third of the screen so the content under it is in view.
bring_up() {
  local y=$1
  if [ -n "$y" ] && [ "$y" -gt $((H / 3)) ]; then
    drag $((W/2)) "$y" $((H / 4))
  fi
}

reset_display() {
  adb shell settings put system accelerometer_rotation 0
  adb shell settings put system user_rotation 0
  adb shell wm size reset
  adb shell wm density reset
  W=1080; H=2400
}

# 360dp phone: 1080 px / (480 / 160) = 360 dp.
phone_360dp() {
  reset_display
  adb shell wm density 480
}

FAILED_SECTIONS=""
run_section() {
  local name=$1
  echo "##### section $name #####"
  if ! ensure_alive; then
    echo "SKIP $name: no emulator" | tee -a "$OUT/emulator-events.txt"
    FAILED_SECTIONS="$FAILED_SECTIONS $name"
    return 1
  fi
  "$name"
  if ! alive; then
    echo "emulator lost during $name — retrying the section once" | tee -a "$OUT/emulator-events.txt"
    if ensure_alive; then
      "$name"
    fi
    alive || FAILED_SECTIONS="$FAILED_SECTIONS $name"
  fi
}

# ======================================================================================================
# KEY SHOTS
# ======================================================================================================

# First launch: «از کجا شروع کنیم؟» (v7-ui). The default path for new users is «از صفر».
key_onboarding() {
  reset_display
  adb shell cmd uimode night no
  KEEP_ONBOARDING=1 launch
  shot 00_onboarding 2
  $TAP "از صفر شروع می‌کنم" --contains; sleep 2
  skip_onboarding
  shot 01_today 2
}

# Arabic 10 «پایه از صفر ۱: حروف و حرکت‌ها …» (today's first lesson for a new user). Its very-important lines
# (straight solid underline) are «یادت باشد: …» (step 2) and «قانون طلایی: …» (step 3). Walks the reader page
# by page (scrolling, then «متوجه شدم» to the next step) until one is on screen.
IMPORTANT="قانون طلایی|یادت باشد|رابطهٔ کلیدی|نکتهٔ مهم|قاعدهٔ طلایی"
in_reader() { on_screen "بستن درس" > /dev/null; }
open_arabic10_lesson() {
  # Same path as 09_lesson in the tour, which reliably opened this lesson: «امروز» › «شروع».
  # At 360dp (density 480) «شروع» sits under the bottom bar, so a tap there hit «دروس» (run 48074171111):
  # scroll the card up first.
  local try
  for try in 1 2; do
    launch
    if [ "$try" = 1 ]; then scroll_small; else scroll_down; fi
    $TAP "شروع"; sleep 4
    in_reader && return 0
    $TAP "ادامه"; sleep 4
    in_reader && return 0
  done
  echo "WARN today › «شروع» did not open the reader; trying دروس › عربی"
  launch
  $TAP "دروس"; sleep 1.5
  $TAP "عربی"; sleep 2
  $TAP "عربی، زبان قرآن ۱" --contains; sleep 2
  local hit
  if hit=$(scroll_find "پایه از صفر ۱" 6); then
    adb shell input tap "$(echo "$hit" | awk '{print $(NF-1)}')" "$(echo "$hit" | awk '{print $NF}')"
  fi
  sleep 4
  in_reader
}
lesson_underline() {
  local tag=$1
  open_arabic10_lesson || echo "$tag: lesson reader did not open" | tee -a "$OUT/K_found.txt"
  shot "K1_lesson_reader_${tag}_top" 2
  local hit found=""
  for page in 1 2 3 4 5 6; do
    if hit=$(scroll_find "$IMPORTANT" 6); then
      found="$hit"; break
    fi
    # Next step of the lesson.
    if nx=$(on_screen "متوجه شدم"); then
      adb shell input tap "$(echo "$nx" | awk '{print $(NF-1)}')" "$(echo "$nx" | awk '{print $NF}')"
      sleep 3
    else
      scroll_down; sleep 1
      if nx=$(on_screen "متوجه شدم"); then
        adb shell input tap "$(echo "$nx" | awk '{print $(NF-1)}')" "$(echo "$nx" | awk '{print $NF}')"
        sleep 3
      fi
    fi
  done
  if [ -n "$found" ]; then
    echo "$tag: found «$found»" | tee -a "$OUT/K_found.txt"
    bring_up "$(echo "$found" | awk '{print $NF}')"
    shot "K1_lesson_underline_${tag}" 2
    scroll_small; sleep 1
    shot "K1_lesson_underline_${tag}_2" 2
  else
    echo "$tag: no very-important line found in the first 6 reader pages" | tee -a "$OUT/K_found.txt"
  fi
}
key_lesson_light_360() {
  phone_360dp
  adb shell cmd uimode night no
  lesson_underline light_360dp
}
key_lesson_dark_360() {
  phone_360dp
  adb shell cmd uimode night yes
  lesson_underline dark_360dp
  adb shell cmd uimode night no
}

# Settings › «خط زیر نکته‌های مهم» (straight solid underline under very-important text; default on).
settings_underline() {
  local tag=$1
  launch
  $TAP "من"; sleep 1.5
  $TAP "تنظیمات"; sleep 2
  local hit
  if hit=$(scroll_find "خط زیر نکته‌های مهم" 24); then
    bring_up "$(echo "$hit" | awk '{print $NF}')"
    shot "K2_settings_underline_${tag}" 2
  else
    echo "settings $tag: «خط زیر نکته‌های مهم» not found" | tee -a "$OUT/K_found.txt"
    shot "K2_settings_underline_${tag}_notfound" 2
  fi
}
key_settings_360() {
  phone_360dp
  adb shell cmd uimode night no
  settings_underline light_360dp
  adb shell cmd uimode night yes
  settings_underline dark_360dp
  adb shell cmd uimode night no
}

# Exam hall › «کنکور سراسری ۱۴۰۵» › hand in both booklets blank › «مرور همهٔ سؤال‌ها با پاسخ تشریحی».
# Question 1 (ریاضی و آمار) is a Venn/set question with options like «A' ∩ B' ≠ B'».
tap_label() {   # tap_label "label" [scroll_steps]
  local hit
  if hit=$(scroll_find "$1" "${2:-0}"); then
    adb shell input tap "$(echo "$hit" | awk '{print $(NF-1)}')" "$(echo "$hit" | awk '{print $NF}')"
    return 0
  fi
  echo "WARN tap_label: '$1' not found"
  return 1
}
hand_in_booklet() {
  tap_label "پاسخنامه"; sleep 2
  tap_label "تحویل دفترچه"; sleep 2
  $TAP "تحویل"; sleep 3
}
key_exam_review() {
  phone_360dp
  adb shell cmd uimode night no
  launch
  $TAP "ابزارها"; sleep 1.5
  $TAP "تمرین و آزمون"; sleep 2
  tap_label "کنکور و نهایی" 4; sleep 3
  shot K3_exam_hall 2
  tap_label "کنکور سراسری ۱۴۰۵" 4; sleep 3
  tap_label "شروع دوباره از اول|شروع جلسه" 8; sleep 3
  shot K3_exam_session_q1_sets 2
  hand_in_booklet
  shot K3_exam_booklet2 2
  hand_in_booklet
  shot K3_exam_result 3
  tap_label "مرور همهٔ سؤال‌ها با پاسخ تشریحی" 12; sleep 3
  shot K3_exam_review_sets 2
  scroll_small; sleep 1
  shot K3_exam_review_sets_2 2
  scroll_small; sleep 1
  shot K3_exam_review_sets_3 2
  reset_display
}

pick_bg() {
  launch
  $TAP "من"; sleep 1
  $TAP "تنظیمات"; sleep 1
  for i in 1 2 3 4 5 6 7; do
    if $TAP "$1" | grep -q "^tap"; then sleep 1; return 0; fi
    scroll_small
  done
  echo "WARN background tile '$1' not found"
}

tour_light() {
# ---------------- Phone, portrait, light ----------------
adb shell cmd uimode night no
KEEP_ONBOARDING=1 launch
# First launch: «از کجا شروع کنیم؟» (v7-ui). The default path for new users is «از صفر».
shot 00_onboarding 2
$TAP "شروع می‌کنم" --contains; sleep 1
shot 01_today 2
scroll_down; shot 01b_today_scrolled 2
scroll_down; shot 01c_today_bottom 2

# Horizontal swipe between main tabs. RTL: next tab lives to the LEFT, so the finger moves left -> right.
launch
adb shell input swipe 150 1500 750 1500 1600 &
SWIPE_PID=$!
sleep 0.8
adb exec-out screencap -p > "$OUT/05a_swipe_midway.png"
wait "$SWIPE_PID"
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
}

tour_dark() {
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
}

tour_landscape() {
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
}

tour_tablet() {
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
}


# ======================================================================================================
# PERF (the user: «خیلی هنگ می‌کنه»): per-screen frame stats + cold start, so every change is measured.
# For each scenario: `dumpsys gfxinfo <pkg> reset`, the gesture, then `dumpsys gfxinfo <pkg> framestats`.
# Recorded per scenario (perf/perf.csv, perf/perf.txt):
#   * janky % and 50/90/95/99th percentile frame time (HWUI's own numbers; with `-gpu guest` the guest
#     rasterises in software, so these are much worse than on a phone and mostly show the renderer);
#   * ui_* = main-thread time per frame (framestats SyncQueued − Vsync: input + animation + composition/
#     layout/draw recording), the part the app's code controls; ui_over16 = frames whose main-thread part alone
#     missed a 60 Hz frame. Compare runs with these.
# Two passes: «installed» (as adb install leaves it) and «speed-profile» (after `cmd package compile -m speed-profile`,
# what a phone reaches after its idle dexopt using the app's baseline profile).
# ======================================================================================================
PERF_DIR="$OUT/perf"
mkdir -p "$PERF_DIR"
PERF_PASS=installed
perf_begin() { adb shell dumpsys gfxinfo $PKG reset > /dev/null 2>&1; }
perf_end() {   # perf_end NAME
  local f="$PERF_DIR/${PERF_PASS}_$1.txt"
  adb shell dumpsys gfxinfo $PKG framestats > "$f" 2>&1
  python3 - "$f" "$PERF_PASS" "$1" "$PERF_DIR/perf.csv" <<'PY'
import os, re, sys
path, pss, name, csv = sys.argv[1:5]
raw = open(path, encoding="utf-8", errors="ignore").read()
def first(rx, cast=float):
    m = re.search(rx, raw)
    return cast(m.group(1)) if m else -1
total = first(r"Total frames rendered: (\d+)", int)
janky = first(r"Janky frames: \d+ \(([\d.]+)%\)")
pct = {p: first(r"\n%sth percentile: (\d+)ms" % p, int) for p in (50, 90, 95, 99)}
ui, tot = [], []
hdr = None
for line in raw.splitlines():
    line = line.strip()
    if line.startswith("Flags,"):
        hdr = line.rstrip(",").split(","); continue
    if hdr and line and line[0].isdigit() and "," in line:
        v = line.rstrip(",").split(",")
        if len(v) < len(hdr): continue
        d = dict(zip(hdr, v))
        try:
            if int(d["Flags"]) != 0: continue
            vs = int(d["Vsync"]); sq = int(d["SyncQueued"]); iv = int(d["IntendedVsync"]); fc = int(d["FrameCompleted"])
        except Exception:
            continue
        if sq > vs > 0: ui.append((sq - vs) / 1e6)
        if fc > iv > 0: tot.append((fc - iv) / 1e6)
    elif line.startswith("---PROFILEDATA---"):
        pass
def q(a, p):
    if not a: return -1
    a = sorted(a); return round(a[min(len(a) - 1, int(round(p / 100.0 * (len(a) - 1))))], 1)
row = [pss, name, total, janky, pct[50], pct[90], pct[95], pct[99], len(ui), q(ui, 50), q(ui, 90), q(ui, 95), q(ui, 99),
       round(max(ui), 1) if ui else -1, sum(1 for x in ui if x > 16.7), sum(1 for x in ui if x > 33.4)]
new = not os.path.exists(csv)
with open(csv, "a") as fh:
    if new:
        fh.write("pass,scenario,frames,janky_pct,p50_ms,p90_ms,p95_ms,p99_ms,ui_frames,ui_p50_ms,ui_p90_ms,ui_p95_ms,ui_p99_ms,ui_max_ms,ui_over16,ui_over33\n")
    fh.write(",".join(str(x) for x in row) + "\n")
print("PERF", " ".join(str(x) for x in row))
PY
  # what the measured screen looked like (taken after the numbers, outside the measured window)
  case "$PERF_PASS" in main-installed|branch-installed) shot "P_${PERF_PASS%%-*}_$1" 0 ;; esac
  return 0
}
# nav_xy LABEL [top] -> "x y" of the bottom-most (or with «top», the top-most) node whose text/content-desc is
# exactly LABEL (bottom-most = the bottom bar).
nav_xy() {
  adb shell rm -f /sdcard/ui.xml > /dev/null 2>&1
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
  adb exec-out cat /sdcard/ui.xml 2>/dev/null | python3 -c '
import re, sys, xml.etree.ElementTree as ET
lab = sys.argv[1]
try:
    root = ET.fromstring(sys.stdin.buffer.read().decode("utf-8", "ignore") or "<hierarchy/>")
except Exception:
    sys.exit(1)
best = None
for n in root.iter("node"):
    if (n.get("text") or "").strip() == lab or (n.get("content-desc") or "").strip() == lab:
        m = re.findall(r"\d+", n.get("bounds") or "")
        if len(m) == 4:
            x1, y1, x2, y2 = map(int, m)
            top = len(sys.argv) > 2 and sys.argv[2] == "top"
            if x2 > x1 and y2 > y1 and (best is None or (y1 < best[2] if top else y1 > best[2])):
                best = ((x1 + x2) // 2, (y1 + y2) // 2, y1)
if not best: sys.exit(1)
print(best[0], best[1])
' "$@"
}
tap_xy() { [ -n "$1" ] && adb shell input tap $1; }
scroll_up() { drag $((W/2)) $((H*3/10)) $((H*7/10)); }

perf_cold_start() {
  local i out
  for i in 1 2 3; do
    adb shell am force-stop $PKG; sleep 3
    out=$(adb shell am start -W -n $PKG/com.example.MainActivity 2>&1 | tr -d '\r')
    echo "$out" >> "$PERF_DIR/${PERF_PASS}_cold_start.txt"
    echo "$PERF_PASS,cold_start_$i,TotalTime=$(echo "$out" | sed -n 's/^TotalTime: //p'),WaitTime=$(echo "$out" | sed -n 's/^WaitTime: //p')" | tee -a "$PERF_DIR/startup.csv"
    sleep 8
  done
}

# trace_start NAME / trace_stop NAME: a Perfetto system trace (scheduling, GC, frames, the app's own trace sections)
# around one scenario of the «branch-dminstall» pass, pulled to perf/NAME.pftrace for offline analysis.
TRACE_PID=""
trace_start() {
  [ "$PERF_PASS" = branch-dminstall ] || return 0
  adb shell rm -f "/data/misc/perfetto-traces/$1.pftrace" > /dev/null 2>&1
  timeout 150 "$ADB_BIN" shell perfetto -o "/data/misc/perfetto-traces/$1.pftrace" -t 90s -b 64mb -a $PKG \
    sched freq gfx view dalvik am wm input binder_driver > "$PERF_DIR/trace_$1.log" 2>&1 &
  TRACE_PID=$!
  sleep 3
}
trace_stop() {
  [ "$PERF_PASS" = branch-dminstall ] || return 0
  adb shell pkill -INT -x perfetto > /dev/null 2>&1 || true
  [ -n "$TRACE_PID" ] && wait "$TRACE_PID" 2>/dev/null
  TRACE_PID=""
  timeout 120 "$ADB_BIN" pull "/data/misc/perfetto-traces/$1.pftrace" "$PERF_DIR/$1.pftrace" > /dev/null 2>&1 || echo "trace $1 not pulled" >> "$PERF_DIR/nav.txt"
}
anim_scales() { for k in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $k "$1" || true; done; }
perf_scenarios() {
  reset_display
  adb shell cmd uimode night no
  # Measured like a phone: system animations ON (the rest of the run keeps them off for stable screenshots).
  anim_scales 1.0
  # Today: scroll down/up
  launch; sleep 3
  trace_start today_scroll
  perf_begin; scroll_down; scroll_down; scroll_up; scroll_down; perf_end today_scroll
  trace_stop today_scroll
  # Tab switches through the bottom bar (positions read first, so no UI dump runs inside the measured window)
  launch; sleep 2
  local xp xs xt xm xd
  xp=$(nav_xy "برنامه‌ی امروز"); xs=$(nav_xy "دروس"); xt=$(nav_xy "ابزارها"); xm=$(nav_xy "من"); xd=$(nav_xy "امروز")
  echo "nav: plan=$xp subjects=$xs tools=$xt me=$xm today=$xd" >> "$PERF_DIR/nav.txt"
  trace_start tab_switch
  perf_begin
  tap_xy "$xp"; sleep 4; tap_xy "$xs"; sleep 4; tap_xy "$xt"; sleep 4; tap_xy "$xm"; sleep 4; tap_xy "$xd"; sleep 4
  perf_end tab_switch
  trace_stop tab_switch
  # Subjects list
  tap_xy "$xs"; sleep 4
  perf_begin; scroll_down; scroll_down; scroll_down; scroll_up; perf_end subjects_scroll
  # Planner tab: open + scroll
  launch; sleep 2
  perf_begin; tap_xy "$xp"; sleep 6; perf_end planner_open
  perf_begin; scroll_down; scroll_down; scroll_up; perf_end planner_scroll
  # Settings: open + scroll
  launch; sleep 2
  tap_xy "$xm"; sleep 3
  local xset
  xset=$(nav_xy "تنظیمات" top)
  echo "$PERF_PASS settings entry at: $xset" >> "$PERF_DIR/nav.txt"
  perf_begin; tap_xy "$xset"; sleep 5; perf_end settings_open
  perf_begin; scroll_down; scroll_down; scroll_down; scroll_down; perf_end settings_scroll
  # Lesson reader: open from «امروز › شروع», then scroll
  launch; scroll_small; sleep 2
  local xstart
  xstart=$(on_screen "شروع|ادامه" | awk '{print $(NF-1), $NF}')
  perf_begin; tap_xy "$xstart"; sleep 7; perf_end lesson_open
  if ! in_reader; then
    echo "$PERF_PASS lesson_open: reader not reached by the measured tap; reopening" >> "$PERF_DIR/nav.txt"
    open_arabic10_lesson
  fi
  trace_start lesson_scroll
  perf_begin; scroll_down; scroll_down; scroll_down; scroll_up; perf_end lesson_scroll
  trace_stop lesson_scroll
  anim_scales 0.0
}

# A/B on the SAME emulator (runner speed differs a lot between runs, so numbers of two runs are not comparable):
# «main» = the APK of the latest public release (what is installed on phones now), «branch» = this run's APK.
# Each is installed fresh (uninstall first), measured as adb install leaves it, then again after
# `cmd package compile -m speed-profile`. Last, the branch APK is installed together with a .dm holding its embedded
# profile (assets/art-profile/baseline.prof): this proves ART accepts that profile, and is what Android 15+ phones get at
# install time from the APK alone (this API 34 image ignores the embedded profile).
MAIN_APK=/tmp/main-release.apk
fetch_main_apk() {
  local json url
  json=$(curl -sL --max-time 60 "https://api.github.com/repos/${GITHUB_REPOSITORY:-AmiirPa/MyAppCfu}/releases/latest")
  url=$(echo "$json" | python3 -c 'import json,sys
try:
    d=json.load(sys.stdin)
except Exception:
    sys.exit(0)
print(next((a["browser_download_url"] for a in d.get("assets",[]) if a.get("name","").endswith(".apk")), ""))')
  echo "main release: $(echo "$json" | python3 -c 'import json,sys
try: print(json.load(sys.stdin).get("tag_name",""))
except Exception: print("")') $url" | tee -a "$PERF_DIR/compile.txt"
  [ -n "$url" ] && curl -sL --max-time 300 -o "$MAIN_APK" "$url" && [ "$(wc -c < "$MAIN_APK")" -gt 1000000 ]
}
install_fresh() {  # install_fresh APK [DM]
  adb uninstall $PKG > /dev/null 2>&1 || true
  if [ -n "$2" ]; then
    timeout 240 "$ADB_BIN" install-multiple -g "$1" "$2" 2>&1 | tail -3 | tee -a "$PERF_DIR/compile.txt"
  else
    timeout 240 "$ADB_BIN" install -g "$1" 2>&1 | tail -2
  fi
  echo "--- after install $(basename "$1") ${2:++ $(basename "$2")}" >> "$PERF_DIR/compile.txt"
  adb shell dumpsys package dexopt 2>/dev/null | grep -A3 "\[$PKG\]" | grep -m1 "status=" >> "$PERF_DIR/compile.txt" || true
}
perf_pass() {  # perf_pass NAME
  PERF_PASS=$1
  adb logcat -c || true
  perf_cold_start
  perf_scenarios
  echo "$1 skipped-frame lines: $(adb logcat -d | grep -cE 'Choreographer.*Skipped [0-9]+ frames')" >> "$PERF_DIR/compile.txt"
}
perf_two_passes() {  # perf_two_passes LABEL APK
  install_fresh "$2"
  launch; sleep 3   # first start (onboarding is skipped by launch)
  perf_pass "$1-installed"
  adb shell cmd package compile -f -m speed-profile $PKG >> "$PERF_DIR/compile.txt" 2>&1 || true
  perf_pass "$1-speedprofile"
}
perf_measure() {
  : > "$PERF_DIR/compile.txt"
  if fetch_main_apk; then
    perf_two_passes main "$MAIN_APK"
  else
    echo "main release APK not available: branch only" | tee -a "$PERF_DIR/compile.txt"
  fi
  perf_two_passes branch "$APK"
  # Embedded profile → .dm next to the APK (same base name), installed together.
  local dm=/tmp/app-release.dm apkcopy=/tmp/app-release.apk
  cp "$APK" "$apkcopy"
  if python3 - "$apkcopy" "$dm" <<'DMPY'
import sys, zipfile
apk, dm = sys.argv[1], sys.argv[2]
z = zipfile.ZipFile(apk)
if "assets/art-profile/baseline.prof" not in z.namelist():
    print("no embedded profile in the APK"); sys.exit(1)
with zipfile.ZipFile(dm, "w", zipfile.ZIP_DEFLATED) as out:
    out.writestr("primary.prof", z.read("assets/art-profile/baseline.prof"))
print("dm written")
DMPY
  then
    install_fresh "$apkcopy" "$dm"
    launch; sleep 3
    perf_pass branch-dminstall
  else
    echo "embedded profile missing: no dm pass" | tee -a "$PERF_DIR/compile.txt"
  fi
  # The rest of the run (smoke test, tour) uses this run's APK, installed as before.
  install_fresh "$APK"
  launch; sleep 2
  column -s, -t "$PERF_DIR/perf.csv" > "$PERF_DIR/perf.txt" 2>/dev/null || cp "$PERF_DIR/perf.csv" "$PERF_DIR/perf.txt"
  cat "$PERF_DIR/perf.txt" "$PERF_DIR/startup.csv" "$PERF_DIR/compile.txt"
}

# Settings must visibly work (the user's rule): «حالت نمایش › تیره» must change the settings page, and
# «ظاهر مینیمال مدرن» must change «امروز». Raw screencap diff of the page body (status bar excluded).
SMOKE_FAIL=0
rawcap() { adb exec-out screencap > "$OUT/raw_$1.raw" 2>/dev/null; }
pixel_diff() {
  python3 - "$OUT/raw_$1.raw" "$OUT/raw_$2.raw" <<'PY'
import sys, struct
a = open(sys.argv[1], 'rb').read(); b = open(sys.argv[2], 'rb').read()
w, h = struct.unpack('<II', a[:8]); hdr = 16 if len(a) >= 16 + w * h * 4 else 12
row = w * 4; s = hdr + 320 * row; e = hdr + (h - 260) * row
x, y = a[s:e], b[s:e]
if len(x) != len(y) or not x:
    print("1.0"); sys.exit(0)
step = 16
print("%.4f" % (sum(1 for i in range(0, len(x), step) if x[i] != y[i]) / (len(x) / step)))
PY
}
smoke_check() {
  local d; d=$(pixel_diff "$2" "$3" 2>/dev/null || echo "0")
  echo "$1: changed=$d ($2 -> $3)" | tee -a "$OUT/smoke.txt"
  if python3 -c "import sys; sys.exit(0 if float('$d') > 0.002 else 1)"; then
    echo "SMOKE PASS $1" | tee -a "$OUT/smoke.txt"
  else
    echo "::error::SMOKE FAIL $1: the setting did not visibly change the page" | tee -a "$OUT/smoke.txt"; SMOKE_FAIL=1
  fi
}
settings_open_at() {  # settings_open_at LABEL
  launch
  $TAP "من"; sleep 1.5
  $TAP "تنظیمات"; sleep 2
  local hit
  if hit=$(scroll_find "$1" 16); then bring_up "$(echo "$hit" | awk '{print $NF}')"; sleep 1; return 0; fi
  echo "smoke: settings «$1» not found" | tee -a "$OUT/smoke.txt"; return 1
}
settings_smoke() {
  reset_display
  adb shell cmd uimode night no
  : > "$OUT/smoke.txt"
  if settings_open_at "حالت نمایش"; then
    $TAP "روشن"; sleep 2; shot S1_settings_light 1; rawcap S1
    $TAP "تیره"; sleep 3; shot S2_settings_dark 1; rawcap S2
    smoke_check theme_dark S1 S2
    $TAP "روشن"; sleep 2
  else SMOKE_FAIL=1; fi
  launch; sleep 2; shot S3_today_before 1; rawcap S3
  if settings_open_at "ظاهر مینیمال مدرن"; then
    $TAP "ظاهر مینیمال مدرن"; sleep 2
    launch; sleep 2; shot S4_today_toggled 1; rawcap S4
    smoke_check minimal_modern_toggle S3 S4
    settings_open_at "ظاهر مینیمال مدرن" && { $TAP "ظاهر مینیمال مدرن"; sleep 2; }
  else SMOKE_FAIL=1; fi
  rm -f "$OUT"/raw_*.raw
}

# ======================================================================================================
# RUN
# ======================================================================================================
timeout 120 "$ADB_BIN" wait-for-device
host_diag "start"
prepare_device
adb install -r -g "$APK" || adb install -r "$APK"
adb shell pm list packages | grep -q "$PKG" && echo "INSTALLED_RELEASE_OK" | tee "$OUT/install.txt"
adb logcat -c
adb logcat -b crash -c || true
start_logcat

# PERF_ONLY (branch name contains «perf-only»): only onboarding, perf and the settings smoke test, for a quick
# measurement run; every other branch runs the full tour as well.
PERF_ONLY=0
case "${GITHUB_REF_NAME:-}" in *perf-only*) PERF_ONLY=1 ;; esac
echo "PERF_ONLY=$PERF_ONLY ref=${GITHUB_REF_NAME:-}"

run_section key_onboarding
run_section perf_measure
run_section settings_smoke
if [ "$PERF_ONLY" = 0 ]; then
run_section key_lesson_light_360
run_section key_lesson_dark_360
run_section key_settings_360
run_section key_exam_review

run_section tour_light
run_section tour_dark
run_section tour_landscape
run_section tour_tablet
fi

# ======================================================================================================
# COLLECT + VERIFY
# ======================================================================================================
[ -n "$LOGCAT_PID" ] && kill "$LOGCAT_PID" 2>/dev/null
if alive; then
  adb logcat -d -b crash > "$OUT/crash.txt" 2>&1 || true
  reset_display
fi
host_diag "end"
touch "$OUT/crash.txt" "$OUT/logcat.txt"
grep -E "FATAL EXCEPTION|AndroidRuntime: Process: $PKG" "$OUT/logcat.txt" > "$OUT/fatal.txt" || true
echo "crash.txt bytes: $(wc -c < "$OUT/crash.txt")  logcat.txt bytes: $(wc -c < "$OUT/logcat.txt")  fatal lines: $(wc -l < "$OUT/fatal.txt")"

set +x
OK_PNG=$(find "$OUT" -name '*.png' -size +2k | wc -l)
ZERO_PNG=$(find "$OUT" -name '*.png' ! -size +2k | wc -l)
{
  echo "relaunches: $RELAUNCHES"
  echo "failed sections:${FAILED_SECTIONS:- none}"
  echo "good PNGs: $OK_PNG   empty/tiny PNGs: $ZERO_PNG   empty shot attempts: $EMPTY_SHOTS"
} | tee "$OUT/summary.txt"
ls -la "$OUT"

FAIL=0
[ "$SMOKE_FAIL" = 1 ] && { echo "::error::settings smoke test failed (see smoke.txt)" | tee -a "$OUT/summary.txt"; FAIL=1; }
[ -s "$PERF_DIR/perf.csv" ] || { echo "::error::no perf numbers recorded" | tee -a "$OUT/summary.txt"; FAIL=1; }
if [ -s "$OUT/fatal.txt" ]; then echo "::error::FATAL exception in logcat (see fatal.txt)" | tee -a "$OUT/summary.txt"; FAIL=1; fi
KEY_SHOTS="01_today K1_lesson_reader_light_360dp_top K1_lesson_reader_dark_360dp_top K2_settings_underline_light_360dp K3_exam_review_sets"
[ "$PERF_ONLY" = 1 ] && KEY_SHOTS="01_today"
# Key shots that must exist as real images.
for k in $KEY_SHOTS; do
  f="$OUT/$k.png"
  if [ ! -s "$f" ] || [ "$(wc -c < "$f")" -lt 2000 ]; then
    echo "::error::key screenshot missing or empty: $k.png" | tee -a "$OUT/summary.txt"
    FAIL=1
  fi
done
[ "$PERF_ONLY" = 1 ] || for k in K1_lesson_underline_light_360dp K1_lesson_underline_dark_360dp; do
  [ -s "$OUT/$k.png" ] || echo "::warning::no very-important underline found on screen for $k (see K_found.txt)" | tee -a "$OUT/summary.txt"
done
MIN_PNG=20; [ "$PERF_ONLY" = 1 ] && MIN_PNG=4
if [ "$OK_PNG" -lt "$MIN_PNG" ] || [ "$ZERO_PNG" -gt "$OK_PNG" ]; then
  echo "::error::too few real screenshots (good=$OK_PNG empty=$ZERO_PNG)" | tee -a "$OUT/summary.txt"
  FAIL=1
fi
if [ ! -s "$OUT/logcat.txt" ]; then
  echo "::error::logcat.txt is empty" | tee -a "$OUT/summary.txt"
  FAIL=1
fi
exit $FAIL
