#!/usr/bin/env bash
# Installs the debug app + androidTest APKs and runs LessonOpenSweepTest; keeps logcat; fails when the test fails.
set -u
OUT="$1"; mkdir -p "$OUT"
PKG=com.aistudio.konkoorensani.fhkzqp
adb shell getprop ro.build.version.sdk > "$OUT/sdk.txt"
adb shell cat /proc/meminfo < /dev/null | head -3 > "$OUT/meminfo.txt"
adb install -r -g app/build/outputs/apk/debug/app-debug.apk || adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r -g app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk || adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell settings put system font_scale ${FONT_SCALE:-1.0} || true
adb logcat -c || true
( adb logcat -v threadtime > "$OUT/logcat.txt" 2>&1 & echo $! > /tmp/lc.pid )
timeout 5400 adb shell am instrument -w -r -e class com.example.LessonOpenSweepTest $PKG.test/androidx.test.runner.AndroidJUnitRunner < /dev/null | tee "$OUT/instrument.txt"
sleep 3; kill "$(cat /tmp/lc.pid)" 2>/dev/null
grep "LessonSweep" "$OUT/logcat.txt" > "$OUT/sweep-log.txt" || true
grep -n -A40 "FATAL EXCEPTION" "$OUT/logcat.txt" > "$OUT/fatal.txt" || true
tail -3 "$OUT/sweep-log.txt"
grep -q "^OK (" "$OUT/instrument.txt"
