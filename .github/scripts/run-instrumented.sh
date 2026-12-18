#!/usr/bin/env bash
# Installs the debug app + androidTest APKs and runs LessonOpenSweepTest (or one of its methods); keeps logcat;
# fails when the test fails.
#   TEST       test method (everyLessonOpens / lessonsOpenInEveryReadingStyleAndKeypadMode); empty = whole class
#   INSTR_ARGS extra "-e key value" instrumentation arguments (styles, keypad, lessons)
#   SMALL=1    Hanofer-like small screen (240x320, 120 dpi ≈ 320 dp wide)
set -u
OUT="$1"; mkdir -p "$OUT"
PKG=com.aistudio.konkoorensani.fhkzqp
adb shell getprop ro.build.version.sdk > "$OUT/sdk.txt"
adb shell cat /proc/meminfo < /dev/null | head -3 > "$OUT/meminfo.txt"
adb shell getprop dalvik.vm.heapsize >> "$OUT/meminfo.txt" < /dev/null || true
adb shell getprop dalvik.vm.heapgrowthlimit >> "$OUT/meminfo.txt" < /dev/null || true
adb install -r -g app/build/outputs/apk/debug/app-debug.apk || adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r -g app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk || adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell settings put system font_scale ${FONT_SCALE:-1.0} || true
if [ "${SMALL:-0}" = 1 ]; then adb shell wm size 240x320 < /dev/null; adb shell wm density 120 < /dev/null; fi
adb logcat -c || true
( adb logcat -v threadtime > "$OUT/logcat.txt" 2>&1 & echo $! > /tmp/lc.pid )
CLS=com.example.LessonOpenSweepTest
if [ -n "${TEST:-}" ]; then CLS=$(echo "$TEST" | tr "," "\n" | sed "/\./!s/^/com.example.LessonOpenSweepTest#/" | paste -sd, -); fi
# shellcheck disable=SC2086
timeout 6000 adb shell am instrument -w -r ${INSTR_ARGS:-} -e class "$CLS" $PKG.test/androidx.test.runner.AndroidJUnitRunner < /dev/null | tee "$OUT/instrument.txt"
sleep 3; kill "$(cat /tmp/lc.pid)" 2>/dev/null
grep -E "LessonSweep|ScreenSweep" "$OUT/logcat.txt" > "$OUT/sweep-log.txt" || true
grep -n -A40 "FATAL EXCEPTION" "$OUT/logcat.txt" > "$OUT/fatal.txt" || true
grep -n -B2 -A60 -E "(LessonSweep|ScreenSweep): FAIL" "$OUT/logcat.txt" > "$OUT/first-failure.txt" || true
grep -c "GC freed" "$OUT/logcat.txt" > /dev/null || true
tail -3 "$OUT/sweep-log.txt"
grep -q "^OK (" "$OUT/instrument.txt"
