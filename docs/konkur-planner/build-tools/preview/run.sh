#!/bin/bash
# Renders widget/notification previews with the app's own art code (Java2D backend).
# usage: run.sh [outDir] [resDrawableDir]
set -e
C=/workspace/konkur/toolchain/gradle-home/caches/modules-2/files-2.1
J=/workspace/konkur/toolchain/jdk-17.0.21.1+2/bin/java
f() { find $C -name "$1" | head -1; }
STD=$(f kotlin-stdlib-1.9.24.jar)
CP_COMP="$(f kotlin-compiler-embeddable-1.9.24.jar):$STD:$(f kotlin-script-runtime-1.9.24.jar):$(f kotlin-reflect-1.9.22.jar):$(f trove4j-1.0.20200330.jar):$(f kotlinx-coroutines-core-jvm-1.8.1.jar):$(f annotations-13.0.jar):$(f kotlin-daemon-embeddable-1.9.24.jar)"
PLUG=$(f kotlin-serialization-compiler-plugin-embeddable-1.9.24.jar)
LIBS="$STD:$(f kotlinx-serialization-core-jvm-1.6.3.jar):$(f kotlinx-serialization-json-jvm-1.6.3.jar)"
A=/workspace/konkur/app/app/src/main/java/ir/konkur/planner/art
T=/workspace/konkur/app/tools/preview
O=/tmp/prev; rm -rf $O; mkdir -p $O
$J -Xmx2g -cp "$CP_COMP" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 17 -Xplugin=$PLUG -cp "$LIBS" -d $O \
  $A/Gfx.kt $A/Style.kt $A/WidgetArt.kt $A/NotifArt.kt $T/*.kt 2>&1 | grep -v "^warning" || true
$J -Djava.awt.headless=true -cp "$LIBS:$O" preview.MainKt "$@"
