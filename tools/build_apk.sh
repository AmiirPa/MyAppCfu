#!/bin/bash
# Builds app-release.apk in the sandbox (v70: R8 minify + resource shrinking ON; ~21 min, needs CFU_HEAP≈-Xmx5000m).
# Signing: the "release" signingConfig falls back to ./debug.keystore when there is no upload key / STORE_PASSWORD
# (same as CI). debug.keystore is git-ignored; it is created here when missing.
# Usage: tools/build_apk.sh       (foreground)    tools/build_apk.sh bg   (background, log /workspace/work/.tc-cfu/build.log)
set -e
cd "$(dirname "$(readlink -f "$0")")/.."
if [ "$1" = bg ]; then nohup setsid "$0" > /workspace/work/.tc-cfu/build.log 2>&1 < /dev/null & echo "log: /workspace/work/.tc-cfu/build.log"; exit 0; fi
CFU_HEAP=${CFU_HEAP:--Xmx5000m}
source tools/cfu_env.sh
[ -x "$GRADLE" ] || { echo "toolchain missing: run tools/setup_toolchain_cfu.sh" >&2; exit 1; }
[ -f debug.keystore ] || keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey \
  -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
wait_other_gradle
echo "sdk.dir=$ANDROID_HOME" > local.properties
set +e
$GRADLE "${GRADLE_ARGS[@]}" assembleRelease; rc=$?
set -e
apk=app/build/outputs/apk/release/app-release.apk
if [ $rc = 0 ] && [ -f $apk ]; then
  ls -la $apk; $ANDROID_HOME/build-tools/36.0.0/apksigner verify --print-certs $apk | head -3 && echo "signature OK"
fi
echo "EXIT=$rc"; exit $rc
