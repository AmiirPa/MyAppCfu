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
  adb shell am start -W -n $PKG/com.example.MainActivity | tee -a "$OUT/startup.txt"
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
exact = len(sys.argv) > 2 and sys.argv[2] == "exact"
for lab in labels:
    for n in root.iter("node"):
        t = (n.get("text") or "") + " " + (n.get("content-desc") or "")
        if (lab in ((n.get("text") or "").strip(), (n.get("content-desc") or "").strip())) if exact else (lab in t):
            m = re.findall(r"\d+", n.get("bounds") or "")
            if len(m) == 4:
                x1, y1, x2, y2 = map(int, m)
                if x2 > x1 and y2 > y1:
                    print(lab, (x1 + x2) // 2, (y1 + y2) // 2)
                    sys.exit(0)
sys.exit(1)
' "$1" "${2:-}"
}
# The reader's hint line «هر بخش را که فهمیدی، «متوجه شدم» را بزن.» also contains «متوجه شدم», and a
# substring match tapped that hint instead of the button (run 48340432206: the page never advanced, the walk
# to the تنوین page took 22 min per pass and the run timed out). Step buttons are matched exactly.
next_btn() { on_screen "متوجه شدم" exact; }
prev_btn() { on_screen "قبلی" exact; }

# scroll_find "A|B" N [exact]: scrolls down (small steps) up to N times until one of the labels is visible.
scroll_find() {
  local hit
  for i in $(seq 0 "${2:-10}"); do
    if hit=$(on_screen "$1" "${3:-}"); then echo "$hit"; return 0; fi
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

# tap_find "LABEL" [N] [--contains]: like $TAP, but scrolls down (small steps, up to N) until LABEL is on screen
# above the bottom tab bar, then taps it. Settings got long (looks preview + «ظاهر و چیدمان» first) and «من» puts
# «تنظیمات» last, so a plain $TAP missed labels below the fold on 360dp screens. Exit 1 when never seen.
tap_find() {
  local lab=$1 n=${2:-10} mode=${3:-exact} hit
  for i in $(seq 0 "$n"); do
    adb shell rm -f /sdcard/ui.xml > /dev/null 2>&1
    adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1
    if hit=$(adb exec-out cat /sdcard/ui.xml 2>/dev/null | python3 -c '
import re, sys, xml.etree.ElementTree as ET
lab, mode, ymax = sys.argv[1], sys.argv[2], int(sys.argv[3])
try:
    root = ET.fromstring(sys.stdin.buffer.read().decode("utf-8", "ignore") or "<hierarchy/>")
except Exception:
    sys.exit(1)
for n in root.iter("node"):
    t = (n.get("text") or "").strip(); d = (n.get("content-desc") or "").strip()
    ok = (lab in t or lab in d) if mode == "--contains" else (t == lab or d == lab)
    m = re.findall(r"\d+", n.get("bounds") or "")
    if ok and len(m) == 4:
        x1, y1, x2, y2 = map(int, m)
        if x2 > x1 and y2 > y1 and (y1 + y2) // 2 < ymax:
            print((x1 + x2) // 2, (y1 + y2) // 2); sys.exit(0)
sys.exit(1)
' "$lab" "$mode" $((H * 3 / 4))); then
      echo "tap_find '$lab' at $hit"
      adb shell input tap $hit
      return 0
    fi
    scroll_small; sleep 1.2
  done
  echo "WARN tap_find: '$lab' not found"
  return 1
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
# The app reopens on the last bottom tab, so after a section that ended on «دروس» (lesson search) a fresh
# launch landed there and «شروع»/«ادامه» missed: 09_lesson/09b were shots of the Subjects tab with its search
# field focused. Paths that start from Today tap the «امروز» tab first.
go_today() { $TAP "امروز"; sleep 1.5; }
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
    if nx=$(next_btn); then
      adb shell input tap "$(echo "$nx" | awk '{print $(NF-1)}')" "$(echo "$nx" | awk '{print $NF}')"
      sleep 3
    else
      scroll_down; sleep 1
      if nx=$(next_btn); then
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
  tap_find "تنظیمات" 12 || $TAP "تنظیمات"; sleep 2
  local hit
  if hit=$(scroll_find "خط زیر نکته‌های مهم" 60); then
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

# ======================================================================================================
# SMOKE TEST (the user: «قبل دادن هر نسخه خودت تست کن»): Arabic lesson page with تشدید/تنوین, step forward/back,
# then Settings › Arabic font / text weight / reading size, each followed by the same lesson page. Every change
# must change the pixels of that page (raw screencap diff, status bar excluded) — otherwise the run fails.
# ======================================================================================================
SMOKE_FAIL=0
rawcap() { adb exec-out screencap > "$OUT/raw_$1.raw" 2>/dev/null; }
# pixel_diff A B -> prints the share of changed bytes in the page body (rows 320 .. H-260)
pixel_diff() {
  python3 - "$OUT/raw_$1.raw" "$OUT/raw_$2.raw" <<'PY'
import sys
a = open(sys.argv[1], 'rb').read(); b = open(sys.argv[2], 'rb').read()
import struct
w, h = struct.unpack('<II', a[:8]); hdr = 16 if len(a) >= 16 + w * h * 4 else 12
row = w * 4; s = hdr + 320 * row; e = hdr + (h - 260) * row
x, y = a[s:e], b[s:e]
if len(x) != len(y) or not x:
    print("1.0"); sys.exit(0)
step = 16
diff = sum(1 for i in range(0, len(x), step) if x[i] != y[i])
print("%.4f" % (diff / (len(x) / step)))
PY
}
smoke_check() {   # smoke_check NAME A B  -> page must change between A and B
  local d; d=$(pixel_diff "$2" "$3" 2>/dev/null || echo "0")
  echo "$1: changed=$d ($2 -> $3)" | tee -a "$OUT/smoke.txt"
  if python3 -c "import sys; sys.exit(0 if float('$d') > 0.002 else 1)"; then
    echo "SMOKE PASS $1" | tee -a "$OUT/smoke.txt"
  else
    echo "::error::SMOKE FAIL $1: the setting did not visibly change the lesson page" | tee -a "$OUT/smoke.txt"
    SMOKE_FAIL=1
  fi
}
tap_hit() { adb shell input tap "$(echo "$1" | awk '{print $(NF-1)}')" "$(echo "$1" | awk '{print $NF}')"; }
# Opens «پایه از صفر ۱» on its first page («مقدمه»): its topic chips carry تشدید/تنوین with harakat
# («تَشْدید (شَدَّة)», «تَنْوین», «تاءٌ مَرْبوطَة»), so the same page is compared before/after every setting
# without walking through the steps (one UI dump per check on a `-gpu guest` emulator costs ~8 s).
TANVIN="تاءٌ مَرْبوطَة|تَنْوین|تَشْدید"
goto_tanvin_page() {
  open_arabic10_lesson || { echo "smoke: reader did not open" | tee -a "$OUT/smoke.txt"; return 1; }
  local i nx
  for i in 1 2 3 4 5 6; do   # the reader reopens on the last section; go back to «مقدمه»
    on_screen "$TANVIN" > /dev/null && return 0
    if nx=$(prev_btn); then tap_hit "$nx"; sleep 3; else break; fi
  done
  on_screen "$TANVIN" > /dev/null && return 0
  echo "smoke: تنوین/تشدید page not found" | tee -a "$OUT/smoke.txt"
  return 1
}
open_settings_find() {  # open_settings_find LABEL
  launch
  $TAP "من"; sleep 1.5
  $TAP "تنظیمات"; sleep 2
  local hit
  if hit=$(scroll_find "$1" 24); then bring_up "$(echo "$hit" | awk '{print $NF}')"; sleep 1; return 0; fi
  echo "smoke: settings «$1» not found" | tee -a "$OUT/smoke.txt"; return 1
}
settings_tap() {  # settings_tap SECTION_LABEL OPTION_LABEL SHOT
  open_settings_find "$1" || return 1
  local hit
  # exact: «پررنگ» is also inside «نیمه‌پررنگ», which a substring match tapped (run 48340432206, S2)
  if hit=$(scroll_find "$2" 8 exact); then tap_hit "$hit"; sleep 2; else echo "smoke: «$2» not found" | tee -a "$OUT/smoke.txt"; fi
  shot "$3" 2
}
tanvin_shot() {  # tanvin_shot NAME
  goto_tanvin_page
  shot "$1" 3
  rawcap "$1"
}
key_arabic_smoke() {
  phone_360dp
  adb shell cmd uimode night no
  : > "$OUT/smoke.txt"
  tanvin_shot A1_arabic_tanvin_light_360dp
  # step back and forward from this page
  # step forward (counter must read «گام ۱ از …») and back to «مقدمه»
  local nx c
  if nx=$(next_btn); then tap_hit "$nx"; sleep 3; fi
  shot A3_arabic_step_forward_light_360dp 2
  if c=$(on_screen "گام ۱ از"); then
    echo "step_counter: $(adb exec-out cat /sdcard/ui.xml 2>/dev/null | grep -o 'text="گام [^"]*"' | head -1) at ${c#گام ۱ از }" | tee -a "$OUT/smoke.txt"; echo "SMOKE PASS step_counter" | tee -a "$OUT/smoke.txt"
  else
    echo "::error::SMOKE FAIL step_counter: «گام ۱ از …» not shown after «متوجه شدم»" | tee -a "$OUT/smoke.txt"; SMOKE_FAIL=1
  fi
  if nx=$(prev_btn); then tap_hit "$nx"; sleep 3; fi
  shot A2_arabic_step_back_light_360dp 2
  # Arabic font: «لطیف» (clearly different from the default «شهرزاد جدید»)
  settings_tap "فونت عبارات عربی" "لطیف" S1_settings_arabic_font_lateef
  tanvin_shot A4_arabic_tanvin_font_lateef
  smoke_check arabic_font A1_arabic_tanvin_light_360dp A4_arabic_tanvin_font_lateef
  settings_tap "فونت عبارات عربی" "شهرزاد جدید" S1b_settings_arabic_font_default
  tanvin_shot A5_arabic_tanvin_font_default_again
  # Text weight: «پررنگ»
  settings_tap "ضخامت متن" "پررنگ" S2_settings_weight_bold
  tanvin_shot A6_arabic_tanvin_weight_bold
  smoke_check text_weight A5_arabic_tanvin_font_default_again A6_arabic_tanvin_weight_bold
  settings_tap "ضخامت متن" "عادی" S2b_settings_weight_normal
  tanvin_shot A7_arabic_tanvin_weight_normal
  # Reading size: «خیلی بزرگ»
  settings_tap "اندازهٔ متن درس" "خیلی بزرگ" S3_settings_size_xl
  tanvin_shot A8_arabic_tanvin_size_xl
  smoke_check reading_size A7_arabic_tanvin_weight_normal A8_arabic_tanvin_size_xl
  settings_tap "اندازهٔ متن درس" "معمولی" S3b_settings_size_normal
  # Dark mode, same page
  adb shell cmd uimode night yes
  tanvin_shot A9_arabic_tanvin_dark_360dp
  adb shell cmd uimode night no
  # Crash check for the smoke part
  if adb logcat -d | grep -E "FATAL EXCEPTION|AndroidRuntime: Process: $PKG" > "$OUT/smoke_fatal.txt"; then
    echo "::error::SMOKE FAIL crash in logcat (see smoke_fatal.txt)" | tee -a "$OUT/smoke.txt"; SMOKE_FAIL=1
  fi
  # Jank counters while opening/scrolling the Arabic lesson
  adb logcat -d | grep -E "Choreographer.*Skipped [0-9]+ frames" > "$OUT/smoke_skipped_frames.txt" || true
  adb shell dumpsys gfxinfo $PKG > "$OUT/smoke_gfxinfo.txt" 2>&1 || true
  echo "skipped-frame lines: $(wc -l < "$OUT/smoke_skipped_frames.txt")" | tee -a "$OUT/smoke.txt"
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
launch; go_today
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
tap_find "مشکی" 30; sleep 1; shot 12a_settings_amoled 2
launch
shot 12_today_amoled 2
$TAP "دروس"; shot 12b_subjects_amoled 2

# Dynamic color (Material You) on
launch
$TAP "من"; sleep 1
$TAP "تنظیمات"; sleep 1
tap_find "خودکار" 30; sleep 1
tap_find "رنگ پویا" 10 --contains; sleep 1; shot 13a_settings_dynamic 2
adb shell cmd uimode night no
launch
shot 13_today_dynamic 2
$TAP "ابزارها"; shot 13b_tools_dynamic 2
# back to the default (warm built-in palette) for the remaining shots
launch
$TAP "من"; sleep 1
$TAP "تنظیمات"; sleep 1
tap_find "رنگ پویا" 40 --contains; sleep 1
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
launch; go_today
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
launch; go_today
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

run_section key_onboarding
run_section key_arabic_smoke
run_section key_lesson_light_360
run_section key_lesson_dark_360
run_section key_settings_360
run_section key_exam_review

run_section tour_light
run_section tour_dark
run_section tour_landscape
run_section tour_tablet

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
# Key shots that must exist as real images.
[ "$SMOKE_FAIL" = 1 ] && { echo "::error::smoke test failed (see smoke.txt)" | tee -a "$OUT/summary.txt"; FAIL=1; }
for k in A1_arabic_tanvin_light_360dp A4_arabic_tanvin_font_lateef A9_arabic_tanvin_dark_360dp; do
  [ -s "$OUT/$k.png" ] || { echo "::error::smoke screenshot missing: $k.png" | tee -a "$OUT/summary.txt"; FAIL=1; }
done
for k in 01_today K1_lesson_reader_light_360dp_top K1_lesson_reader_dark_360dp_top K2_settings_underline_light_360dp K3_exam_review_sets; do
  f="$OUT/$k.png"
  if [ ! -s "$f" ] || [ "$(wc -c < "$f")" -lt 2000 ]; then
    echo "::error::key screenshot missing or empty: $k.png" | tee -a "$OUT/summary.txt"
    FAIL=1
  fi
done
for k in K1_lesson_underline_light_360dp K1_lesson_underline_dark_360dp; do
  [ -s "$OUT/$k.png" ] || echo "::warning::no very-important underline found on screen for $k (see K_found.txt)" | tee -a "$OUT/summary.txt"
done
if [ "$OK_PNG" -lt 20 ] || [ "$ZERO_PNG" -gt "$OK_PNG" ]; then
  echo "::error::too few real screenshots (good=$OK_PNG empty=$ZERO_PNG)" | tee -a "$OUT/summary.txt"
  FAIL=1
fi
if [ ! -s "$OUT/logcat.txt" ]; then
  echo "::error::logcat.txt is empty" | tee -a "$OUT/summary.txt"
  FAIL=1
fi
exit $FAIL
