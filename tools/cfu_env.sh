#!/bin/bash
# Sandbox toolchain for MyAppCfu (aarch64, 2 cores, ~7 GB, /tmp is RAM-backed so big caches live on /workspace).
# JDK 21 + Gradle 9.3.1 + SDK 36 (platform + build-tools 36.0.0) + static aarch64 aapt2 (lzhiyong 36.0.0)
# in /workspace/work/.tc-cfu (recreate with tools/setup_toolchain_cfu.sh). Gradle home: /workspace/work/.tc-cfu/gh
# (reads /tmp/tc/gh/caches as a read-only dependency cache when it exists).
TC=/workspace/work/.tc-cfu
export JAVA_HOME=$TC/jdk ANDROID_HOME=$TC/sdk ANDROID_SDK_ROOT=$TC/sdk GRADLE_USER_HOME=$TC/gh PATH=$TC/jdk/bin:$PATH
[ -d /tmp/tc/gh/caches/modules-2 ] && export GRADLE_RO_DEP_CACHE=/tmp/tc/gh/caches
GRADLE=$TC/gradle-9.3.1/bin/gradle
GRADLE_ARGS=(--no-daemon -Dorg.gradle.parallel=false -Dorg.gradle.workers.max=1
  -Pandroid.aapt2FromMavenOverride=$TC/aarch/build-tools/aapt2 -Pkotlin.compiler.execution.strategy=in-process
  "-Dorg.gradle.jvmargs=${CFU_HEAP:--Xmx3g} -XX:MaxMetaspaceSize=700m -XX:ReservedCodeCacheSize=200m -XX:+UseSerialGC -Dfile.encoding=UTF-8 -Djava.awt.headless=true")
wait_other_gradle() {
  while pgrep -f '^[^ ]*java .*(GradleMain|GradleDaemon|GradleWorkerMain|GradleWrapperMain)' >/dev/null; do echo "waiting for another Gradle build..."; sleep 20; done
}
