#!/bin/bash
# JVM screenshots of MyAppCfu (Robolectric native graphics; no emulator — the sandbox has no KVM).
# Renders the real screens (ScreenHarness.kt: home / subjects / subject / lesson / quiz / practice / me / daily plan /
# flashcards) on a 412x915dp phone (+ 360x640 @1.3, 800dp tablet, 240x320 keypad, tall home), light + dark, into /workspace/work/MyAppCfu-shots/<Tehran timestamp>/.
# Usage: tools/screens.sh [light|dark|planner|all]      (runs in the foreground; ~10-25 min on the 2-core sandbox)
#        tools/screens.sh bg [light|dark|all]   (background; log in the shots dir, last line "EXIT=<rc>")
# Uses the RELEASE unit-test variant, so it reuses the classes compiled by tools/build_apk.sh (assembleRelease).
set -e
cd "$(dirname "$(readlink -f "$0")")/.."
source tools/cfu_env.sh
if [ "$1" = bg ]; then shift; ts=$(TZ=Asia/Tehran date +%Y%m%d-%H%M%S); mkdir -p /workspace/work/MyAppCfu-shots/$ts
  SHOTS_TS=$ts nohup setsid "$0" "$@" > /workspace/work/MyAppCfu-shots/$ts/run.log 2>&1 < /dev/null & echo "log: /workspace/work/MyAppCfu-shots/$ts/run.log"; exit 0; fi
wait_other_gradle
ts=${SHOTS_TS:-$(TZ=Asia/Tehran date +%Y%m%d-%H%M%S)}
out=/workspace/work/MyAppCfu-shots/$ts; mkdir -p "$out"
case "${1:-all}" in
  light) filt=(--tests 'com.example.ui.calm.ScreenHarnessLightTest' --tests 'com.example.ui.calm.ScreenHarnessTallLightTest' --tests 'com.example.ui.calm.ScreenHarnessCompactLightTest' --tests 'com.example.ui.calm.ScreenHarnessSmallLightTest' --tests 'com.example.ui.calm.ScreenHarnessTabletLightTest') ;;
  dark)  filt=(--tests 'com.example.ui.calm.ScreenHarnessDarkTest' --tests 'com.example.ui.calm.ScreenHarnessTallDarkTest') ;;
  extra) filt=(--tests 'com.example.ui.calm.ScreenHarnessTall*' --tests 'com.example.ui.calm.ScreenHarnessCompactLightTest' --tests 'com.example.ui.calm.ScreenHarnessSmallLightTest' --tests 'com.example.ui.calm.ScreenHarnessTabletLightTest') ;;
  icon)  filt=(--tests 'com.example.ui.calm.LauncherIconExportTest') ;;
  planner) filt=(--tests 'com.example.ui.calm.ScreenHarnessPlanner*') ;;
  *)     filt=(--tests 'com.example.ui.calm.ScreenHarness*') ;;
esac
echo "sdk.dir=$ANDROID_HOME" > local.properties
set +e
CFU_HEAP=${CFU_HEAP:--Xmx2g} ; source tools/cfu_env.sh
$GRADLE "${GRADLE_ARGS[@]}" -Pandroid.onlyEnableUnitTestForTheTestedBuildType=false :app:testReleaseUnitTest "${filt[@]}" -PtestHeap=${TEST_HEAP:-2g} -PscreensDir="$out" \
  -ProbolectricM2=/workspace/work/.tc-cfu/m2 -ProbolectricVersion=4.18.1 2>&1 | tee "$out/gradle.log" | grep --line-buffered -E '(SCREEN|PASSED|FAILED|SKIPPED|BUILD|Exception|Error:|^e: )'
rc=${PIPESTATUS[0]}
cp -r app/build/reports/tests/testReleaseUnitTest "$out/test-report" 2>/dev/null || true
echo "PNGs ($(ls "$out"/*.png 2>/dev/null | wc -l)) in: $out"
echo "EXIT=$rc"
exit $rc
