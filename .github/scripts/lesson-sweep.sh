#!/usr/bin/env bash
# Opens EVERY lesson of an installed APK through the app's own lesson deep link
# (extra com.example.planner.OPEN_LESSON, the same one the planner/notifications use) and records
# any crash (process death / FATAL EXCEPTION) or ANR. Usage: lesson-sweep.sh <apk> <ids-file> <outdir> [wait-seconds]
set -u
APK="$1"; IDS="$2"; OUT="$3"; WAIT="${4:-1.5}"
PKG=com.aistudio.konkoorensani.fhkzqp
ACT=$PKG/com.example.MainActivity
EXTRA=com.example.planner.OPEN_LESSON
mkdir -p "$OUT"
# optional shard: SHARD=k/n keeps every n-th id starting at k (0-based)
if [ -n "${SHARD:-}" ]; then
  k=${SHARD%/*}; nn=${SHARD#*/}
  grep -v '^$' "$IDS" | awk -v k="$k" -v n="$nn" '(NR-1) % n == k' > /tmp/ids-shard.txt; IDS=/tmp/ids-shard.txt
fi
A() { timeout 60 adb "$@" < /dev/null; }
A shell settings put global hide_error_dialogs 1 || true
A shell settings put system screen_off_timeout 1800000 || true
A shell svc power stayon true || true
A shell input keyevent KEYCODE_WAKEUP || true
A shell wm dismiss-keyguard || true
A install -r -g "$APK" || A install -r "$APK" || { echo "install failed"; exit 2; }
A shell getprop ro.build.version.sdk > "$OUT/sdk.txt"
# optional: small Hanofer-like screen (240x320, 120 dpi ≈ 320dp wide)
if [ "${SMALL:-0}" = 1 ]; then A shell wm size 240x320; A shell wm density 120; fi
# optional: preset «سبک خواندن» and «حالت هانوفر» (root on google_apis images; release APK is not debuggable)
if [ -n "${STYLE:-}" ]; then
  timeout 60 adb root; sleep 4; timeout 60 adb wait-for-device
  A shell am start -W -n "$ACT" > /dev/null 2>&1; sleep 6; A shell am force-stop $PKG; sleep 1
  uid=$(A shell stat -c %u /data/data/$PKG | tr -d '\r')
  printf "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n    <string name=\"reading_style\">%s</string>\n</map>\n" "$STYLE" > /tmp/rs.xml
  printf "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n    <string name=\"keypad_mode\">%s</string>\n    <boolean name=\"keypad_offered\" value=\"true\" />\n</map>\n" "${KEYPAD:-AUTO}" > /tmp/kp.xml
  A shell mkdir -p /data/data/$PKG/shared_prefs
  A push /tmp/rs.xml /data/data/$PKG/shared_prefs/reading_style_prefs_v1.xml
  A push /tmp/kp.xml /data/data/$PKG/shared_prefs/keypad_mode_prefs_v1.xml
  A shell chown $uid:$uid /data/data/$PKG/shared_prefs/reading_style_prefs_v1.xml /data/data/$PKG/shared_prefs/keypad_mode_prefs_v1.xml
  A shell chmod 660 /data/data/$PKG/shared_prefs/reading_style_prefs_v1.xml /data/data/$PKG/shared_prefs/keypad_mode_prefs_v1.xml
  A shell cat /data/data/$PKG/shared_prefs/reading_style_prefs_v1.xml > "$OUT/prefs.txt"
fi
A shell cat /proc/meminfo | head -3 > "$OUT/meminfo.txt"
A logcat -c || true
( adb logcat -v threadtime > "$OUT/logcat.txt" 2>&1 & echo $! > /tmp/lc.pid )

launch() {
  A shell am start -W -n "$ACT" > /dev/null 2>&1 < /dev/null
  sleep 6
  # first launch: «از کجا شروع کنیم؟» stays until a choice is made (same path as capture-screens.sh)
  timeout 120 python3 .github/scripts/tap.py "از صفر شروع می‌کنم" --contains < /dev/null; sleep 2
  timeout 120 python3 .github/scripts/tap.py "بعداً" < /dev/null; sleep 2
}
launch
A shell screencap -p /sdcard/s.png && A pull /sdcard/s.png "$OUT/00-start.png" > /dev/null 2>&1
PID=$(A shell pidof $PKG | tr -d '\r')
echo "start pid=$PID"
n=0; crashes=0; slow=0
: > "$OUT/results.tsv"
exec 3< "$IDS"
while read -r id <&3; do
  [ -z "$id" ] && continue
  n=$((n+1))
  t0=$(date +%s%N)
  A shell am start -n "$ACT" -f 0x34000000 --es "$EXTRA" "$id" > /dev/null 2>&1
  sleep "$WAIT"
  # wait until the main thread can handle a trivial binder call (dumpsys of the activity top) — measures hangs
  now=$(A shell pidof $PKG | tr -d '\r')
  t1=$(date +%s%N); ms=$(( (t1-t0)/1000000 ))
  # an adb hiccup can make one pidof come back empty while the app is alive (run 49828730812: "CRASH" with the same
  # pid afterwards, no process start, no FATAL): ask again before calling it a crash; a real crash keeps a new/no pid
  for r in 1 2 3; do
    { [ -n "$now" ] && [ "$now" = "$PID" ]; } && break
    sleep 1; now=$(A shell pidof $PKG | tr -d '\r')
  done
  if [ -z "$now" ] || [ "$now" != "$PID" ]; then
    crashes=$((crashes+1))
    echo -e "$n\t$id\tCRASH\t$ms" | tee -a "$OUT/results.tsv"
    A shell screencap -p /sdcard/s.png && A pull /sdcard/s.png "$OUT/crash-$crashes.png" > /dev/null 2>&1
    sleep 2
    launch
    PID=$(A shell pidof $PKG | tr -d '\r')
    [ "$crashes" -ge "${MAX_CRASHES:-12}" ] && { echo "too many crashes, stopping"; break; }
  else
    echo -e "$n\t$id\tok\t$ms" >> "$OUT/results.tsv"
    # optional: background (saves instance state) + process death + restore, every KILL_EVERY lessons
    if [ "${KILL_EVERY:-0}" -gt 0 ] && [ $((n % KILL_EVERY)) = 0 ]; then
      A shell input keyevent KEYCODE_HOME; sleep 2
      now=$(A shell pidof $PKG | tr -d '\r')
      for r in 1 2 3; do [ "$now" = "$PID" ] && break; sleep 1; now=$(A shell pidof $PKG | tr -d '\r'); done
      if [ "$now" != "$PID" ]; then crashes=$((crashes+1)); echo -e "$n\t$id\tCRASH-ON-SAVE\t0" | tee -a "$OUT/results.tsv"; fi
      A shell am kill $PKG; sleep 1
      A shell am start -n "$ACT" > /dev/null 2>&1; sleep 5
      PID=$(A shell pidof $PKG | tr -d '\r')
      if [ -z "$PID" ]; then crashes=$((crashes+1)); echo -e "$n\t$id\tCRASH-ON-RESTORE\t0" | tee -a "$OUT/results.tsv"; launch; PID=$(A shell pidof $PKG | tr -d '\r'); fi
      A shell screencap -p /sdcard/s.png && A pull /sdcard/s.png "$OUT/restore-$n.png" > /dev/null 2>&1
    fi
  fi
  case $n in 1|2|3|50|400|900|1500) A shell screencap -p /sdcard/s.png && A pull /sdcard/s.png "$OUT/lesson-$n.png" > /dev/null 2>&1;; esac
done
sleep 3
kill "$(cat /tmp/lc.pid)" 2>/dev/null
grep -n -A40 "FATAL EXCEPTION" "$OUT/logcat.txt" > "$OUT/fatal.txt" || true
grep -n -B2 -A30 "ANR in $PKG" "$OUT/logcat.txt" > "$OUT/anr.txt" || true
grep -E "Choreographer.*Skipped [0-9]{3,}" "$OUT/logcat.txt" > "$OUT/skipped-frames.txt" || true
A shell ls /data/anr > "$OUT/anr-files.txt" 2>&1 || true
echo "opened=$n crashes=$crashes" | tee "$OUT/summary.txt"
head -c 20000 "$OUT/fatal.txt"
# fail on any crash (process gone / FATAL EXCEPTION in the app) or ANR of the app
fatal_app=$(grep -c "Process: $PKG" "$OUT/fatal.txt" 2>/dev/null || true)
anr_app=$(grep -c "ANR in $PKG" "$OUT/anr.txt" 2>/dev/null || true)
echo "crashes=$crashes fatal=${fatal_app:-0} anr=${anr_app:-0}" | tee -a "$OUT/summary.txt"
[ "$crashes" = 0 ] && [ "${fatal_app:-0}" = 0 ] && [ "${anr_app:-0}" = 0 ]
